import { randomUUID } from "node:crypto";
import { Auth } from "firebase-admin/auth";
import { FieldValue, Firestore, Timestamp } from "firebase-admin/firestore";
import { HttpsError } from "firebase-functions/v2/https";
import {
  AccionAuditoria,
  AssignInstructorsInput,
  AttendanceDoc,
  COLLECTIONS,
  CreateGroupInput,
  CreateSessionInput,
  CreateUserInput,
  EnrollmentDoc,
  EntidadAuditoria,
  EstadoGrupo,
  EstadoInscripcion,
  EstadoSesion,
  GroupDoc,
  RegenerateQrInput,
  RegisterAttendanceInput,
  RolUsuario,
  SessionAttendanceReport,
  SessionDoc,
  TransitionSessionInput,
  UpdateGroupInput,
  UpdateUserInput,
  UpsertEnrollmentInput,
  UserProfileDoc,
} from "./types";
import {
  assertNoAdminSelfLockout,
  buildQrPayloadV1,
  calculateAttendanceMetrics,
  chunkForWhereIn,
  isValidSessionTransition,
  parseQrPayloadV1,
  VALID_ENROLLMENT_STATES,
  VALID_GROUP_STATES,
  VALID_SESSION_STATES,
  validateCodigoFicha,
  validateDocumento,
  validateEmail,
  validateGroupName,
  validateNombreCompleto,
  validateOptionalText,
  validateQrDurationMinutes,
  validateRol,
  validateSessionSchedule,
  validateSessionTitle,
} from "./validators";

function buildAuditEntry(
  db: Firestore,
  actorUid: string,
  accion: AccionAuditoria,
  entidadTipo: EntidadAuditoria,
  entidadId: string,
  detalle: string
) {
  const ref = db.collection(COLLECTIONS.AUDIT_LOGS).doc();
  return {
    ref,
    data: {
      logId: ref.id,
      actorUid,
      accion,
      entidadTipo,
      entidadId,
      detalle: detalle.slice(0, 300),
      creadoEn: FieldValue.serverTimestamp(),
    },
  };
}

/**
 * RN-01 & RN-02: Verifica que el usuario autenticado tenga perfil activo y uno de los roles permitidos.
 */
export async function verifyActiveCaller(
  db: Firestore,
  callerUid: string | undefined,
  allowedRoles?: readonly RolUsuario[]
): Promise<UserProfileDoc> {
  if (!callerUid) {
    throw new HttpsError("unauthenticated", "Se requiere una sesion autenticada.");
  }
  const snap = await db.collection(COLLECTIONS.USERS).doc(callerUid).get();
  if (!snap.exists) {
    throw new HttpsError("permission-denied", "El usuario no posee un perfil registrado.");
  }
  const profile = snap.data() as UserProfileDoc;
  if (!profile.activo) {
    throw new HttpsError("permission-denied", "La cuenta de usuario se encuentra deshabilitada (RN-02).");
  }
  if (allowedRoles && !allowedRoles.includes(profile.rol)) {
    throw new HttpsError(
      "permission-denied",
      `Operacion no autorizada para el rol ${profile.rol} (RN-01).`
    );
  }
  return profile;
}

/**
 * RF-05, RF-06, RF-09, RN-03, DP-01:
 * Crea un usuario (Administrador, Instructor o Aprendiz) en Firebase Auth + Firestore
 * reservando de forma atomica el indice unique_documents/{documento} y registrando auditoria.
 */
export async function createUserAccount(
  db: Firestore,
  auth: Auth,
  callerUid: string | undefined,
  input: CreateUserInput
): Promise<{ uid: string; rol: RolUsuario; documento: string }> {
  await verifyActiveCaller(db, callerUid, ["ADMINISTRADOR"]);

  const nombreCompleto = validateNombreCompleto(input.nombreCompleto);
  const email = validateEmail(input.email);
  const documento = validateDocumento(input.documento);
  const rol = validateRol(input.rol);
  const especialidad = validateOptionalText(input.especialidad, 100, "especialidad");
  const passwordTemporal = typeof input.passwordTemporal === "string" ? input.passwordTemporal : "";

  if (passwordTemporal.length < 6) {
    throw new HttpsError(
      "invalid-argument",
      "La contrasena temporal debe tener al menos 6 caracteres."
    );
  }

  const docIndexRef = db.collection(COLLECTIONS.UNIQUE_DOCUMENTS).doc(documento);
  const existingDoc = await docIndexRef.get();
  if (existingDoc.exists) {
    throw new HttpsError(
      "already-exists",
      "Ya existe un usuario registrado con ese numero de documento (RN-03)."
    );
  }

  let userRecord;
  try {
    userRecord = await auth.createUser({
      email,
      password: passwordTemporal,
      displayName: nombreCompleto,
      disabled: false,
    });
  } catch (err: unknown) {
    const code = (err as { code?: string })?.code ?? "";
    if (code === "auth/email-already-exists") {
      throw new HttpsError("already-exists", "Ya existe una cuenta con ese correo electronico (RN-03).");
    }
    throw new HttpsError("internal", "No fue posible crear la cuenta en Firebase Authentication.");
  }

  await auth.setCustomUserClaims(userRecord.uid, { rol });

  const now = FieldValue.serverTimestamp();
  const audit = buildAuditEntry(
    db,
    callerUid!,
    "USER_CREATED",
    "USER",
    userRecord.uid,
    `Registro de usuario con rol ${rol}`
  );

  try {
    await db.runTransaction(async (tx) => {
      const freshDocIndex = await tx.get(docIndexRef);
      if (freshDocIndex.exists) {
        throw new HttpsError(
          "already-exists",
          "Ya existe un usuario registrado con ese numero de documento (RN-03)."
        );
      }
      tx.set(db.collection(COLLECTIONS.USERS).doc(userRecord.uid), {
        uid: userRecord.uid,
        nombreCompleto,
        email,
        documento,
        rol,
        especialidad: rol === "INSTRUCTOR" ? especialidad : null,
        activo: true,
        creadoEn: now,
        actualizadoEn: now,
      });
      tx.set(docIndexRef, {
        documento,
        uid: userRecord.uid,
        creadoEn: now,
      });
      tx.set(audit.ref, audit.data);
    });
  } catch (txErr) {
    // Rollback compensatorio en Auth si otra transaccion reservo el documento en paralelo
    await auth.deleteUser(userRecord.uid).catch(() => undefined);
    throw txErr;
  }

  return { uid: userRecord.uid, rol, documento };
}

/**
 * RF-05, RF-07, RF-10, RN-03, RN-16, RN-17, RF-28:
 * Actualiza datos, rol o estado activo de un usuario sincronizando Firebase Auth,
 * unique_documents y bitacora de auditoria.
 */
export async function updateUserAccount(
  db: Firestore,
  auth: Auth,
  callerUid: string | undefined,
  input: UpdateUserInput
): Promise<{ uid: string; rol: RolUsuario; activo: boolean }> {
  await verifyActiveCaller(db, callerUid, ["ADMINISTRADOR"]);

  const targetUid = typeof input.targetUid === "string" ? input.targetUid.trim() : "";
  if (!targetUid) {
    throw new HttpsError("invalid-argument", "El identificador del usuario objetivo es obligatorio.");
  }

  const nextRol = input.rol !== undefined ? validateRol(input.rol) : undefined;
  const nextActivo = input.activo;
  if (nextActivo !== undefined && typeof nextActivo !== "boolean") {
    throw new HttpsError("invalid-argument", "El campo activo debe ser booleano.");
  }

  assertNoAdminSelfLockout(callerUid!, targetUid, nextRol, nextActivo);

  const nextNombre =
    input.nombreCompleto !== undefined ? validateNombreCompleto(input.nombreCompleto) : undefined;
  const nextDocumento =
    input.documento !== undefined ? validateDocumento(input.documento) : undefined;
  const nextEspecialidad =
    input.especialidad !== undefined
      ? validateOptionalText(input.especialidad, 100, "especialidad")
      : undefined;

  let finalRol: RolUsuario = "APRENDIZ";
  let finalActivo = true;
  let finalNombre = "";

  await db.runTransaction(async (tx) => {
    const userRef = db.collection(COLLECTIONS.USERS).doc(targetUid);
    const userSnap = await tx.get(userRef);
    if (!userSnap.exists) {
      throw new HttpsError("not-found", "El usuario solicitado no existe.");
    }
    const current = userSnap.data() as UserProfileDoc;

    finalRol = nextRol ?? current.rol;
    finalActivo = nextActivo ?? current.activo;
    finalNombre = nextNombre ?? current.nombreCompleto;
    const finalDoc = nextDocumento ?? current.documento;
    const finalEsp =
      nextEspecialidad !== undefined ? nextEspecialidad : current.especialidad ?? null;

    if (finalDoc !== current.documento) {
      const newDocRef = db.collection(COLLECTIONS.UNIQUE_DOCUMENTS).doc(finalDoc);
      const newDocSnap = await tx.get(newDocRef);
      if (newDocSnap.exists) {
        throw new HttpsError(
          "already-exists",
          "El nuevo numero de documento ya pertenece a otro usuario (RN-03)."
        );
      }
      tx.delete(db.collection(COLLECTIONS.UNIQUE_DOCUMENTS).doc(current.documento));
      tx.set(newDocRef, {
        documento: finalDoc,
        uid: targetUid,
        creadoEn: FieldValue.serverTimestamp(),
      });
    }

    tx.update(userRef, {
      nombreCompleto: finalNombre,
      documento: finalDoc,
      rol: finalRol,
      especialidad: finalRol === "INSTRUCTOR" ? finalEsp : null,
      activo: finalActivo,
      actualizadoEn: FieldValue.serverTimestamp(),
    });

    if (finalRol !== current.rol) {
      const auditRole = buildAuditEntry(
        db,
        callerUid!,
        "ROLE_CHANGED",
        "USER",
        targetUid,
        `Cambio de rol ${current.rol} -> ${finalRol}`
      );
      tx.set(auditRole.ref, auditRole.data);
    }
    if (finalActivo !== current.activo) {
      const auditStatus = buildAuditEntry(
        db,
        callerUid!,
        "USER_STATUS_CHANGED",
        "USER",
        targetUid,
        `Cambio de estado activo ${current.activo} -> ${finalActivo}`
      );
      tx.set(auditStatus.ref, auditStatus.data);
    }
    if (finalRol === current.rol && finalActivo === current.activo) {
      const auditUpdate = buildAuditEntry(
        db,
        callerUid!,
        "USER_UPDATED",
        "USER",
        targetUid,
        "Actualizacion administrativa de datos de perfil"
      );
      tx.set(auditUpdate.ref, auditUpdate.data);
    }
  });

  await auth
    .updateUser(targetUid, {
      displayName: finalNombre,
      disabled: !finalActivo,
    })
    .catch(() => undefined);
  await auth.setCustomUserClaims(targetUid, { rol: finalRol }).catch(() => undefined);

  return { uid: targetUid, rol: finalRol, activo: finalActivo };
}

/**
 * Valida que todos los UIDs proporcionados correspondan a usuarios INSTRUCTOR activos.
 */
async function validateActiveInstructors(
  db: Firestore,
  instructorUids: readonly string[]
): Promise<string[]> {
  const cleanUids = Array.from(
    new Set(instructorUids.map((u) => (typeof u === "string" ? u.trim() : "")).filter(Boolean))
  );
  for (const uid of cleanUids) {
    const snap = await db.collection(COLLECTIONS.USERS).doc(uid).get();
    if (!snap.exists) {
      throw new HttpsError("not-found", `El instructor ${uid} no existe.`);
    }
    const data = snap.data() as UserProfileDoc;
    if (!data.activo || data.rol !== "INSTRUCTOR") {
      throw new HttpsError(
        "failed-precondition",
        `El usuario ${data.nombreCompleto} no es un INSTRUCTOR activo.`
      );
    }
  }
  return cleanUids;
}

/**
 * RF-12, RN-03, RF-28: Crea un grupo de formacion garantizando unicidad de codigoFicha.
 */
export async function createGroupWithUniqueCode(
  db: Firestore,
  callerUid: string | undefined,
  input: CreateGroupInput
): Promise<{ groupId: string; codigoFicha: string }> {
  await verifyActiveCaller(db, callerUid, ["ADMINISTRADOR"]);

  const codigoFicha = validateCodigoFicha(input.codigoFicha);
  const nombre = validateGroupName(input.nombre);
  const descripcion = validateOptionalText(input.descripcion, 300, "descripcion");
  const instructorUids = await validateActiveInstructors(db, input.instructorUids ?? []);

  const groupRef = db.collection(COLLECTIONS.GROUPS).doc();
  const codeRef = db.collection(COLLECTIONS.GROUP_CODES).doc(codigoFicha);
  const audit = buildAuditEntry(
    db,
    callerUid!,
    "GROUP_CREATED",
    "GROUP",
    groupRef.id,
    `Creacion de grupo ${codigoFicha} - ${nombre}`
  );

  await db.runTransaction(async (tx) => {
    const codeSnap = await tx.get(codeRef);
    if (codeSnap.exists) {
      throw new HttpsError(
        "already-exists",
        `Ya existe un grupo registrado con el codigo ${codigoFicha} (RN-03).`
      );
    }
    const now = FieldValue.serverTimestamp();
    tx.set(groupRef, {
      groupId: groupRef.id,
      codigoFicha,
      nombre,
      descripcion,
      estado: "ACTIVO" as EstadoGrupo,
      instructorUids,
      creadoEn: now,
      actualizadoEn: now,
    });
    tx.set(codeRef, {
      codigoFicha,
      groupId: groupRef.id,
      creadoEn: now,
    });
    tx.set(audit.ref, audit.data);
  });

  return { groupId: groupRef.id, codigoFicha };
}

/**
 * RF-14, RN-03, RN-06, RF-28: Modifica metadatos o estado logico ACTIVO/INACTIVO de un grupo.
 */
export async function updateGroupAndStatus(
  db: Firestore,
  callerUid: string | undefined,
  input: UpdateGroupInput
): Promise<{ groupId: string; codigoFicha: string; estado: EstadoGrupo }> {
  await verifyActiveCaller(db, callerUid, ["ADMINISTRADOR"]);

  const groupId = typeof input.groupId === "string" ? input.groupId.trim() : "";
  if (!groupId) {
    throw new HttpsError("invalid-argument", "El groupId es obligatorio.");
  }

  const nextCode =
    input.codigoFicha !== undefined ? validateCodigoFicha(input.codigoFicha) : undefined;
  const nextNombre = input.nombre !== undefined ? validateGroupName(input.nombre) : undefined;
  const nextDesc =
    input.descripcion !== undefined
      ? validateOptionalText(input.descripcion, 300, "descripcion")
      : undefined;
  const nextEstado = input.estado;
  if (nextEstado !== undefined && !VALID_GROUP_STATES.includes(nextEstado)) {
    throw new HttpsError("invalid-argument", "Estado de grupo invalido.");
  }

  let finalCode = "";
  let finalEstado: EstadoGrupo = "ACTIVO";

  await db.runTransaction(async (tx) => {
    const groupRef = db.collection(COLLECTIONS.GROUPS).doc(groupId);
    const groupSnap = await tx.get(groupRef);
    if (!groupSnap.exists) {
      throw new HttpsError("not-found", "El grupo solicitado no existe.");
    }
    const current = groupSnap.data() as GroupDoc;

    finalCode = nextCode ?? current.codigoFicha;
    finalEstado = nextEstado ?? current.estado;
    const finalNombre = nextNombre ?? current.nombre;
    const finalDesc = nextDesc !== undefined ? nextDesc : current.descripcion ?? null;

    if (finalCode !== current.codigoFicha) {
      const newCodeRef = db.collection(COLLECTIONS.GROUP_CODES).doc(finalCode);
      const newCodeSnap = await tx.get(newCodeRef);
      if (newCodeSnap.exists) {
        throw new HttpsError(
          "already-exists",
          `El codigo de ficha ${finalCode} ya esta asignado a otro grupo (RN-03).`
        );
      }
      tx.delete(db.collection(COLLECTIONS.GROUP_CODES).doc(current.codigoFicha));
      tx.set(newCodeRef, {
        codigoFicha: finalCode,
        groupId,
        creadoEn: FieldValue.serverTimestamp(),
      });
    }

    tx.update(groupRef, {
      codigoFicha: finalCode,
      nombre: finalNombre,
      descripcion: finalDesc,
      estado: finalEstado,
      actualizadoEn: FieldValue.serverTimestamp(),
    });

    const action: AccionAuditoria =
      finalEstado !== current.estado ? "GROUP_STATUS_CHANGED" : "GROUP_UPDATED";
    const audit = buildAuditEntry(
      db,
      callerUid!,
      action,
      "GROUP",
      groupId,
      finalEstado !== current.estado
        ? `Cambio de estado de grupo ${current.codigoFicha}: ${current.estado} -> ${finalEstado}`
        : `Actualizacion de grupo ${finalCode}`
    );
    tx.set(audit.ref, audit.data);
  });

  return { groupId, codigoFicha: finalCode, estado: finalEstado };
}

/**
 * RF-08, RN-04: Asigna o actualiza la lista de instructores responsables de un grupo.
 */
export async function assignInstructorsToGroup(
  db: Firestore,
  callerUid: string | undefined,
  input: AssignInstructorsInput
): Promise<{ groupId: string; instructorUids: string[] }> {
  await verifyActiveCaller(db, callerUid, ["ADMINISTRADOR"]);

  const groupId = typeof input.groupId === "string" ? input.groupId.trim() : "";
  if (!groupId || !Array.isArray(input.instructorUids)) {
    throw new HttpsError("invalid-argument", "Debe indicar groupId y lista de instructorUids.");
  }

  const instructorUids = await validateActiveInstructors(db, input.instructorUids);
  const groupRef = db.collection(COLLECTIONS.GROUPS).doc(groupId);
  const groupSnap = await groupRef.get();
  if (!groupSnap.exists) {
    throw new HttpsError("not-found", "El grupo solicitado no existe.");
  }

  const audit = buildAuditEntry(
    db,
    callerUid!,
    "INSTRUCTOR_ASSIGNED",
    "GROUP",
    groupId,
    `Instructores asignados (${instructorUids.length})`
  );

  const batch = db.batch();
  batch.update(groupRef, {
    instructorUids,
    actualizadoEn: FieldValue.serverTimestamp(),
  });
  batch.set(audit.ref, audit.data);
  await batch.commit();

  return { groupId, instructorUids };
}

/**
 * RF-11, RN-05: Matricula, reactiva o desvincula (ACTIVA / INACTIVA) un aprendiz en un grupo
 * conservando su clave determinista {groupId}_{aprendizUid} y su historial.
 */
export async function upsertLearnerEnrollment(
  db: Firestore,
  callerUid: string | undefined,
  input: UpsertEnrollmentInput
): Promise<{ enrollmentId: string; estado: EstadoInscripcion }> {
  await verifyActiveCaller(db, callerUid, ["ADMINISTRADOR"]);

  const groupId = typeof input.groupId === "string" ? input.groupId.trim() : "";
  const aprendizUid = typeof input.aprendizUid === "string" ? input.aprendizUid.trim() : "";
  const estado = input.estado;

  if (!groupId || !aprendizUid || !VALID_ENROLLMENT_STATES.includes(estado)) {
    throw new HttpsError("invalid-argument", "Datos de inscripcion invalidos.");
  }

  const enrollmentId = `${groupId}_${aprendizUid}`;

  await db.runTransaction(async (tx) => {
    const groupRef = db.collection(COLLECTIONS.GROUPS).doc(groupId);
    const learnerRef = db.collection(COLLECTIONS.USERS).doc(aprendizUid);
    const enrollmentRef = db.collection(COLLECTIONS.ENROLLMENTS).doc(enrollmentId);

    const [groupSnap, learnerSnap, enrollmentSnap] = await Promise.all([
      tx.get(groupRef),
      tx.get(learnerRef),
      tx.get(enrollmentRef),
    ]);

    if (!groupSnap.exists) {
      throw new HttpsError("not-found", "El grupo indicado no existe.");
    }
    if (estado === "ACTIVA" && (groupSnap.data() as GroupDoc).estado !== "ACTIVO") {
      throw new HttpsError(
        "failed-precondition",
        "No se pueden activar matriculas en un grupo INACTIVO (RN-06)."
      );
    }
    if (!learnerSnap.exists) {
      throw new HttpsError("not-found", "El aprendiz indicado no existe.");
    }
    const learner = learnerSnap.data() as UserProfileDoc;
    if (learner.rol !== "APRENDIZ" || (estado === "ACTIVA" && !learner.activo)) {
      throw new HttpsError(
        "failed-precondition",
        "El usuario debe tener rol APRENDIZ y estar activo para matricularse."
      );
    }

    const now = FieldValue.serverTimestamp();
    if (!enrollmentSnap.exists) {
      tx.set(enrollmentRef, {
        enrollmentId,
        groupId,
        aprendizUid,
        estado,
        fechaInscripcion: now,
        actualizadoEn: now,
      });
    } else {
      tx.update(enrollmentRef, {
        estado,
        actualizadoEn: now,
      });
    }

    const audit = buildAuditEntry(
      db,
      callerUid!,
      "ENROLLMENT_CHANGED",
      "ENROLLMENT",
      enrollmentId,
      `Inscripcion ${enrollmentId} -> ${estado}`
    );
    tx.set(audit.ref, audit.data);
  });

  return { enrollmentId, estado };
}

function assertCallerManagesGroup(caller: UserProfileDoc, group: GroupDoc): void {
  if (caller.rol === "ADMINISTRADOR") {
    return;
  }
  if (caller.rol === "INSTRUCTOR" && group.instructorUids.includes(caller.uid)) {
    return;
  }
  throw new HttpsError(
    "permission-denied",
    "Solo un Instructor asignado al grupo o un Administrador puede gestionar sus sesiones (RN-04)."
  );
}

/**
 * RF-15, RF-18, RN-04, RN-06, RN-08:
 * Crea una sesion PROGRAMADA o inmediatamente ACTIVA con token QR temporal y expiracion calculada en servidor.
 */
export async function createTrainingSession(
  db: Firestore,
  callerUid: string | undefined,
  input: CreateSessionInput
): Promise<{
  sessionId: string;
  estado: "PROGRAMADA" | "ACTIVA";
  qrToken: string | null;
  qrExpiresAtMillis: number | null;
  qrPayloadJson: string | null;
}> {
  const caller = await verifyActiveCaller(db, callerUid, ["ADMINISTRADOR", "INSTRUCTOR"]);

  const groupId = typeof input.groupId === "string" ? input.groupId.trim() : "";
  if (!groupId) {
    throw new HttpsError("invalid-argument", "El groupId es obligatorio.");
  }
  const titulo = validateSessionTitle(input.titulo);
  const descripcion = validateOptionalText(input.descripcion, 300, "descripcion");
  const { inicioMillis, finMillis } = validateSessionSchedule(
    input.inicioProgramadoMillis,
    input.finProgramadoMillis
  );
  const duracionMinutos = validateQrDurationMinutes(input.duracionMinutos, 5);
  const iniciarAhora = Boolean(input.iniciarAhora);

  const groupSnap = await db.collection(COLLECTIONS.GROUPS).doc(groupId).get();
  if (!groupSnap.exists) {
    throw new HttpsError("not-found", "El grupo indicado no existe.");
  }
  const group = groupSnap.data() as GroupDoc;
  assertCallerManagesGroup(caller, group);

  if (group.estado !== "ACTIVO") {
    throw new HttpsError(
      "failed-precondition",
      "No se pueden crear sesiones en un grupo INACTIVO (RN-06)."
    );
  }

  const instructorUid =
    caller.rol === "INSTRUCTOR"
      ? caller.uid
      : (input.instructorUid?.trim() || group.instructorUids[0] || "");

  if (!instructorUid || !group.instructorUids.includes(instructorUid)) {
    throw new HttpsError(
      "failed-precondition",
      "El instructor responsable debe estar asignado al grupo (RN-04)."
    );
  }

  const sessionRef = db.collection(COLLECTIONS.SESSIONS).doc();
  const serverNowMillis = Date.now();
  const qrToken = iniciarAhora ? randomUUID() : null;
  const qrExpiresAtMillis = iniciarAhora
    ? serverNowMillis + duracionMinutos * 60 * 1000
    : null;
  const estado = iniciarAhora ? "ACTIVA" : "PROGRAMADA";

  const now = FieldValue.serverTimestamp();
  const batch = db.batch();
  batch.set(sessionRef, {
    sessionId: sessionRef.id,
    groupId,
    instructorUid,
    titulo,
    descripcion,
    inicioProgramado: Timestamp.fromMillis(inicioMillis),
    finProgramado: Timestamp.fromMillis(finMillis),
    estado,
    qrToken,
    duracionMinutos,
    qrExpiresAt: qrExpiresAtMillis ? Timestamp.fromMillis(qrExpiresAtMillis) : null,
    creadaEn: now,
    actualizadoEn: now,
    cerradaEn: null,
  });

  const audit = buildAuditEntry(
    db,
    caller.uid,
    iniciarAhora ? "SESSION_ACTIVATED" : "SESSION_CREATED",
    "SESSION",
    sessionRef.id,
    `Sesion ${estado}: ${titulo}`
  );
  batch.set(audit.ref, audit.data);
  await batch.commit();

  const qrPayloadJson =
    qrToken !== null
      ? JSON.stringify(buildQrPayloadV1(sessionRef.id, groupId, qrToken))
      : null;

  return {
    sessionId: sessionRef.id,
    estado,
    qrToken,
    qrExpiresAtMillis,
    qrPayloadJson,
  };
}

/**
 * RF-19, RN-08, RN-09:
 * Regenera el token QR de una sesion ACTIVA invalidando inmediatamente cualquier codigo anterior.
 */
export async function regenerateSessionQrToken(
  db: Firestore,
  callerUid: string | undefined,
  input: RegenerateQrInput
): Promise<{
  sessionId: string;
  qrToken: string;
  duracionMinutos: number;
  qrExpiresAtMillis: number;
  qrPayloadJson: string;
}> {
  const caller = await verifyActiveCaller(db, callerUid, ["ADMINISTRADOR", "INSTRUCTOR"]);
  const sessionId = typeof input.sessionId === "string" ? input.sessionId.trim() : "";
  if (!sessionId) {
    throw new HttpsError("invalid-argument", "El sessionId es obligatorio.");
  }

  let groupId = "";
  let duracionMinutos = 5;
  const qrToken = randomUUID();
  let qrExpiresAtMillis = 0;

  await db.runTransaction(async (tx) => {
    const sessionRef = db.collection(COLLECTIONS.SESSIONS).doc(sessionId);
    const sessionSnap = await tx.get(sessionRef);
    if (!sessionSnap.exists) {
      throw new HttpsError("not-found", "La sesion indicada no existe.");
    }
    const session = sessionSnap.data() as SessionDoc;
    groupId = session.groupId;

    const groupSnap = await tx.get(db.collection(COLLECTIONS.GROUPS).doc(session.groupId));
    if (!groupSnap.exists) {
      throw new HttpsError("not-found", "El grupo de la sesion no existe.");
    }
    assertCallerManagesGroup(caller, groupSnap.data() as GroupDoc);

    if (session.estado !== "ACTIVA") {
      throw new HttpsError(
        "failed-precondition",
        "Solo se puede regenerar el codigo QR de una sesion ACTIVA (RN-07, RF-19)."
      );
    }

    duracionMinutos = validateQrDurationMinutes(
      input.duracionMinutos,
      session.duracionMinutos
    );
    qrExpiresAtMillis = Date.now() + duracionMinutos * 60 * 1000;

    tx.update(sessionRef, {
      qrToken,
      duracionMinutos,
      qrExpiresAt: Timestamp.fromMillis(qrExpiresAtMillis),
      actualizadoEn: FieldValue.serverTimestamp(),
    });

    const audit = buildAuditEntry(
      db,
      caller.uid,
      "SESSION_QR_REGENERATED",
      "SESSION",
      sessionId,
      `Regeneracion de token QR (${duracionMinutos} min)`
    );
    tx.set(audit.ref, audit.data);
  });

  return {
    sessionId,
    qrToken,
    duracionMinutos,
    qrExpiresAtMillis,
    qrPayloadJson: JSON.stringify(buildQrPayloadV1(sessionId, groupId, qrToken)),
  };
}

/**
 * RF-17, RN-07, RF-28:
 * Ejecuta transiciones validas de estado de sesion (PROGRAMADA -> ACTIVA/CANCELADA; ACTIVA -> CERRADA/CANCELADA).
 */
export async function changeSessionState(
  db: Firestore,
  callerUid: string | undefined,
  input: TransitionSessionInput
): Promise<{
  sessionId: string;
  estadoAnterior: EstadoSesion;
  nuevoEstado: EstadoSesion;
  qrToken: string | null;
  qrExpiresAtMillis: number | null;
}> {
  const caller = await verifyActiveCaller(db, callerUid, ["ADMINISTRADOR", "INSTRUCTOR"]);
  const sessionId = typeof input.sessionId === "string" ? input.sessionId.trim() : "";
  const nuevoEstado = input.nuevoEstado;

  if (!sessionId || !VALID_SESSION_STATES.includes(nuevoEstado)) {
    throw new HttpsError("invalid-argument", "Parametros de transicion de sesion invalidos.");
  }

  let estadoAnterior: EstadoSesion = "PROGRAMADA";
  let qrToken: string | null = null;
  let qrExpiresAtMillis: number | null = null;

  await db.runTransaction(async (tx) => {
    const sessionRef = db.collection(COLLECTIONS.SESSIONS).doc(sessionId);
    const sessionSnap = await tx.get(sessionRef);
    if (!sessionSnap.exists) {
      throw new HttpsError("not-found", "La sesion no existe.");
    }
    const session = sessionSnap.data() as SessionDoc;
    estadoAnterior = session.estado;

    const groupSnap = await tx.get(db.collection(COLLECTIONS.GROUPS).doc(session.groupId));
    if (!groupSnap.exists) {
      throw new HttpsError("not-found", "El grupo asociado no existe.");
    }
    const group = groupSnap.data() as GroupDoc;
    assertCallerManagesGroup(caller, group);

    if (!isValidSessionTransition(session.estado, nuevoEstado)) {
      throw new HttpsError(
        "failed-precondition",
        `Transicion de estado no permitida: ${session.estado} -> ${nuevoEstado} (RN-07).`
      );
    }

    if (nuevoEstado === "ACTIVA") {
      if (group.estado !== "ACTIVO") {
        throw new HttpsError(
          "failed-precondition",
          "No se puede activar una sesion cuyo grupo esta INACTIVO (RN-06)."
        );
      }
      const duracion = validateQrDurationMinutes(
        input.duracionMinutos,
        session.duracionMinutos
      );
      qrToken = randomUUID();
      qrExpiresAtMillis = Date.now() + duracion * 60 * 1000;
      tx.update(sessionRef, {
        estado: "ACTIVA",
        qrToken,
        duracionMinutos: duracion,
        qrExpiresAt: Timestamp.fromMillis(qrExpiresAtMillis),
        actualizadoEn: FieldValue.serverTimestamp(),
      });
    } else {
      // CERRADA o CANCELADA: invalida token y registra cerradaEn
      tx.update(sessionRef, {
        estado: nuevoEstado,
        qrToken: null,
        qrExpiresAt: null,
        cerradaEn: FieldValue.serverTimestamp(),
        actualizadoEn: FieldValue.serverTimestamp(),
      });
    }

    const actionMap: Record<Exclude<EstadoSesion, "PROGRAMADA">, AccionAuditoria> = {
      ACTIVA: "SESSION_ACTIVATED",
      CERRADA: "SESSION_CLOSED",
      CANCELADA: "SESSION_CANCELLED",
    };
    const audit = buildAuditEntry(
      db,
      caller.uid,
      actionMap[nuevoEstado as Exclude<EstadoSesion, "PROGRAMADA">],
      "SESSION",
      sessionId,
      `Transicion de sesion ${session.estado} -> ${nuevoEstado}`
    );
    tx.set(audit.ref, audit.data);
  });

  return {
    sessionId,
    estadoAnterior,
    nuevoEstado,
    qrToken,
    qrExpiresAtMillis,
  };
}

/**
 * RF-21, RN-02, RN-05, RN-07..RN-10, RN-12, DP-02:
 * Valida atomicamente un escaneo QR (crudo JSON v1 o campos separados) y registra asistencia unica.
 */
export async function registerQrAttendance(
  db: Firestore,
  callerUid: string | undefined,
  input: RegisterAttendanceInput,
  nowOverride?: Timestamp
): Promise<{
  attendanceId: string;
  sessionId: string;
  groupId: string;
  status: "PRESENTE";
}> {
  if (!callerUid) {
    throw new HttpsError("unauthenticated", "Se requiere sesion autenticada.");
  }

  let sessionId = "";
  let groupId = "";
  let qrToken = "";

  if (typeof input.rawQrPayload === "string" && input.rawQrPayload.trim().length > 0) {
    const parsed = parseQrPayloadV1(input.rawQrPayload);
    sessionId = parsed.sessionId;
    groupId = parsed.groupId;
    qrToken = parsed.qrToken;
  } else {
    sessionId = typeof input.sessionId === "string" ? input.sessionId.trim() : "";
    groupId = typeof input.groupId === "string" ? input.groupId.trim() : "";
    qrToken = typeof input.qrToken === "string" ? input.qrToken.trim() : "";
    if (!sessionId || !groupId || !qrToken) {
      throw new HttpsError("invalid-argument", "Payload QR incompleto.");
    }
  }

  const attendanceId = `${sessionId}_${callerUid}`;
  const serverNow = nowOverride ?? Timestamp.now();

  await db.runTransaction(async (tx) => {
    const userRef = db.collection(COLLECTIONS.USERS).doc(callerUid);
    const sessionRef = db.collection(COLLECTIONS.SESSIONS).doc(sessionId);
    const enrollmentRef = db.collection(COLLECTIONS.ENROLLMENTS).doc(`${groupId}_${callerUid}`);
    const attendanceRef = db.collection(COLLECTIONS.ATTENDANCES).doc(attendanceId);

    const [userSnap, sessionSnap, enrollmentSnap, attendanceSnap] = await Promise.all([
      tx.get(userRef),
      tx.get(sessionRef),
      tx.get(enrollmentRef),
      tx.get(attendanceRef),
    ]);

    if (!userSnap.exists) {
      throw new HttpsError("permission-denied", "Perfil de usuario no encontrado.");
    }
    const user = userSnap.data() as UserProfileDoc;
    if (!user.activo || user.rol !== "APRENDIZ") {
      throw new HttpsError(
        "permission-denied",
        "Solo un Aprendiz con cuenta activa puede registrar asistencia (RN-01, RN-02)."
      );
    }
    if (!sessionSnap.exists) {
      throw new HttpsError("not-found", "La sesion escaneada no existe.");
    }
    const session = sessionSnap.data() as SessionDoc;
    if (session.estado !== "ACTIVA") {
      throw new HttpsError(
        "failed-precondition",
        "La sesion no se encuentra habilitada para recibir asistencias (RN-07)."
      );
    }
    if (session.groupId !== groupId || !session.qrToken || session.qrToken !== qrToken) {
      throw new HttpsError(
        "permission-denied",
        "El codigo QR ha sido reemplazado o no corresponde a la sesion actual (RN-09)."
      );
    }
    if (!session.qrExpiresAt || serverNow.toMillis() > session.qrExpiresAt.toMillis()) {
      throw new HttpsError("deadline-exceeded", "El codigo QR ha expirado (RN-08).");
    }
    if (!enrollmentSnap.exists || (enrollmentSnap.data() as EnrollmentDoc).estado !== "ACTIVA") {
      throw new HttpsError(
        "permission-denied",
        "No perteneces al grupo de esta sesion o tu matricula esta inactiva (RN-05)."
      );
    }
    if (attendanceSnap.exists) {
      throw new HttpsError(
        "already-exists",
        "Ya registraste tu asistencia en esta sesion (RN-10)."
      );
    }

    tx.set(attendanceRef, {
      attendanceId,
      sessionId,
      groupId,
      aprendizUid: callerUid,
      aprendizNombre: user.nombreCompleto,
      aprendizDocumento: user.documento,
      qrTokenUsado: qrToken,
      estado: "PRESENTE",
      registradoEn: FieldValue.serverTimestamp(),
    });
  });

  return { attendanceId, sessionId, groupId, status: "PRESENTE" };
}

/**
 * RF-23, RF-24, RN-11, RNF-22:
 * Obtiene el reporte nominal de presentes, ausentes y porcentaje de asistencia de una sesion,
 * usando particionamiento whereIn <= 30 al cargar perfiles de aprendices inscritos.
 */
export async function getSessionAttendanceReport(
  db: Firestore,
  callerUid: string | undefined,
  sessionIdRaw: string
): Promise<SessionAttendanceReport> {
  const caller = await verifyActiveCaller(db, callerUid, ["ADMINISTRADOR", "INSTRUCTOR"]);
  const sessionId = typeof sessionIdRaw === "string" ? sessionIdRaw.trim() : "";
  if (!sessionId) {
    throw new HttpsError("invalid-argument", "El sessionId es obligatorio.");
  }

  const sessionSnap = await db.collection(COLLECTIONS.SESSIONS).doc(sessionId).get();
  if (!sessionSnap.exists) {
    throw new HttpsError("not-found", "La sesion solicitada no existe.");
  }
  const session = sessionSnap.data() as SessionDoc;

  const groupSnap = await db.collection(COLLECTIONS.GROUPS).doc(session.groupId).get();
  if (!groupSnap.exists) {
    throw new HttpsError("not-found", "El grupo asociado no existe.");
  }
  assertCallerManagesGroup(caller, groupSnap.data() as GroupDoc);

  const [enrollmentsSnap, attendancesSnap] = await Promise.all([
    db
      .collection(COLLECTIONS.ENROLLMENTS)
      .where("groupId", "==", session.groupId)
      .where("estado", "==", "ACTIVA")
      .get(),
    db
      .collection(COLLECTIONS.ATTENDANCES)
      .where("sessionId", "==", sessionId)
      .get(),
  ]);

  const enrolledUids = enrollmentsSnap.docs.map(
    (d) => (d.data() as EnrollmentDoc).aprendizUid
  );
  const learnerProfiles: Array<{ uid: string; nombreCompleto: string; documento: string }> = [];

  for (const batchUids of chunkForWhereIn(enrolledUids, 30)) {
    const usersSnap = await db
      .collection(COLLECTIONS.USERS)
      .where("uid", "in", batchUids)
      .get();
    for (const uDoc of usersSnap.docs) {
      const u = uDoc.data() as UserProfileDoc;
      learnerProfiles.push({
        uid: u.uid,
        nombreCompleto: u.nombreCompleto,
        documento: u.documento,
      });
    }
  }

  learnerProfiles.sort((a, b) => a.nombreCompleto.localeCompare(b.nombreCompleto, "es"));

  const attendanceRecords = attendancesSnap.docs.map((d) => {
    const att = d.data() as AttendanceDoc;
    return {
      aprendizUid: att.aprendizUid,
      aprendizNombre: att.aprendizNombre,
      aprendizDocumento: att.aprendizDocumento,
      registradoEnMillis: att.registradoEn ? att.registradoEn.toMillis() : null,
    };
  });

  const metrics = calculateAttendanceMetrics(learnerProfiles, attendanceRecords);

  return {
    sessionId,
    groupId: session.groupId,
    estadoSesion: session.estado,
    ...metrics,
  };
}

/**
 * RF-27: Tablero consolidado de estadisticas operativas para el Administrador.
 */
export async function getAdminDashboardStats(
  db: Firestore,
  callerUid: string | undefined
): Promise<{
  usuariosActivosPorRol: Record<RolUsuario, number>;
  gruposActivos: number;
  sesionesActivasEnCurso: number;
  totalAsistenciasRegistradas: number;
}> {
  await verifyActiveCaller(db, callerUid, ["ADMINISTRADOR"]);

  const [usersSnap, activeGroupsSnap, activeSessionsSnap, attendancesCountSnap] =
    await Promise.all([
      db.collection(COLLECTIONS.USERS).where("activo", "==", true).get(),
      db.collection(COLLECTIONS.GROUPS).where("estado", "==", "ACTIVO").get(),
      db.collection(COLLECTIONS.SESSIONS).where("estado", "==", "ACTIVA").get(),
      db.collection(COLLECTIONS.ATTENDANCES).count().get(),
    ]);

  const usuariosActivosPorRol: Record<RolUsuario, number> = {
    ADMINISTRADOR: 0,
    INSTRUCTOR: 0,
    APRENDIZ: 0,
  };

  for (const docSnap of usersSnap.docs) {
    const u = docSnap.data() as UserProfileDoc;
    if (u.rol in usuariosActivosPorRol) {
      usuariosActivosPorRol[u.rol] += 1;
    }
  }

  return {
    usuariosActivosPorRol,
    gruposActivos: activeGroupsSnap.size,
    sesionesActivasEnCurso: activeSessionsSnap.size,
    totalAsistenciasRegistradas: attendancesCountSnap.data().count,
  };
}
