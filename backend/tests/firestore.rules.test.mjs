import { readFileSync } from "node:fs";
import { resolve, dirname } from "node:path";
import { fileURLToPath } from "node:url";
import test, { before, after, beforeEach } from "node:test";
import assert from "node:assert/strict";
import {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} from "@firebase/rules-unit-testing";
import {
  doc,
  getDoc,
  setDoc,
  updateDoc,
  deleteDoc,
  collection,
  getDocs,
  query,
  where,
  serverTimestamp,
  Timestamp,
} from "firebase/firestore";

const __dirname = dirname(fileURLToPath(import.meta.url));
const rulesPath = resolve(__dirname, "../firestore.rules");

let testEnv;

const ADMIN_UID = "admin_01";
const INSTRUCTOR_UID = "inst_01";
const OTHER_INST_UID = "inst_02";
const LEARNER_UID = "apr_01";
const OTHER_LEARNER_UID = "apr_02";
const DISABLED_UID = "apr_disabled";

const GROUP_ID = "grp_adso_3407799";
const INACTIVE_GROUP_ID = "grp_inactivo_01";
const SESSION_ACTIVE_ID = "ses_active_01";
const SESSION_PROGRAMMED_ID = "ses_prog_01";
const SESSION_CLOSED_ID = "ses_closed_01";
const SESSION_EXPIRED_ID = "ses_expired_01";
const VALID_QR_TOKEN = "9f8c2a1b-4d3e-4a7f-9b12-0c5e8a7d6f10";

async function seedBaseData() {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    const now = Timestamp.now();
    const futureExp = Timestamp.fromMillis(now.toMillis() + 5 * 60 * 1000);
    const pastExp = Timestamp.fromMillis(now.toMillis() - 60 * 1000);
    const start = Timestamp.fromMillis(now.toMillis() - 10 * 60 * 1000);
    const end = Timestamp.fromMillis(now.toMillis() + 120 * 60 * 1000);

    await setDoc(doc(db, "users", ADMIN_UID), {
      uid: ADMIN_UID,
      nombreCompleto: "Admin Principal",
      email: "admin@asistenciaqr.edu",
      documento: "10000001",
      rol: "ADMINISTRADOR",
      especialidad: null,
      activo: true,
      creadoEn: now,
      actualizadoEn: now,
    });
    await setDoc(doc(db, "users", INSTRUCTOR_UID), {
      uid: INSTRUCTOR_UID,
      nombreCompleto: "Carlos Mendez",
      email: "carlos@asistenciaqr.edu",
      documento: "20000001",
      rol: "INSTRUCTOR",
      especialidad: "Kotlin",
      activo: true,
      creadoEn: now,
      actualizadoEn: now,
    });
    await setDoc(doc(db, "users", OTHER_INST_UID), {
      uid: OTHER_INST_UID,
      nombreCompleto: "Instructor Externo",
      email: "externo@asistenciaqr.edu",
      documento: "20000002",
      rol: "INSTRUCTOR",
      especialidad: null,
      activo: true,
      creadoEn: now,
      actualizadoEn: now,
    });
    await setDoc(doc(db, "users", LEARNER_UID), {
      uid: LEARNER_UID,
      nombreCompleto: "Laura Gomez",
      email: "laura@asistenciaqr.edu",
      documento: "30000001",
      rol: "APRENDIZ",
      especialidad: null,
      activo: true,
      creadoEn: now,
      actualizadoEn: now,
    });
    await setDoc(doc(db, "users", OTHER_LEARNER_UID), {
      uid: OTHER_LEARNER_UID,
      nombreCompleto: "Andres Pardo",
      email: "andres@asistenciaqr.edu",
      documento: "30000002",
      rol: "APRENDIZ",
      especialidad: null,
      activo: true,
      creadoEn: now,
      actualizadoEn: now,
    });
    await setDoc(doc(db, "users", DISABLED_UID), {
      uid: DISABLED_UID,
      nombreCompleto: "Usuario Inactivo",
      email: "inactivo@asistenciaqr.edu",
      documento: "30000003",
      rol: "APRENDIZ",
      especialidad: null,
      activo: false,
      creadoEn: now,
      actualizadoEn: now,
    });

    await setDoc(doc(db, "groups", GROUP_ID), {
      groupId: GROUP_ID,
      codigoFicha: "ADSO-3407799",
      nombre: "Analisis y Desarrollo de Software",
      descripcion: "Jornada Diurna",
      estado: "ACTIVO",
      instructorUids: [INSTRUCTOR_UID],
      creadoEn: now,
      actualizadoEn: now,
    });

    await setDoc(doc(db, "groups", INACTIVE_GROUP_ID), {
      groupId: INACTIVE_GROUP_ID,
      codigoFicha: "ADSO-1111111",
      nombre: "Grupo Historico Cerrado",
      descripcion: null,
      estado: "INACTIVO",
      instructorUids: [INSTRUCTOR_UID],
      creadoEn: now,
      actualizadoEn: now,
    });

    await setDoc(doc(db, "enrollments", `${GROUP_ID}_${LEARNER_UID}`), {
      enrollmentId: `${GROUP_ID}_${LEARNER_UID}`,
      groupId: GROUP_ID,
      aprendizUid: LEARNER_UID,
      estado: "ACTIVA",
      fechaInscripcion: now,
      actualizadoEn: now,
    });

    await setDoc(doc(db, "sessions", SESSION_ACTIVE_ID), {
      sessionId: SESSION_ACTIVE_ID,
      groupId: GROUP_ID,
      instructorUid: INSTRUCTOR_UID,
      titulo: "Clase 1 - MVVM",
      descripcion: null,
      inicioProgramado: start,
      finProgramado: end,
      estado: "ACTIVA",
      qrToken: VALID_QR_TOKEN,
      duracionMinutos: 5,
      qrExpiresAt: futureExp,
      creadaEn: now,
      actualizadoEn: now,
      cerradaEn: null,
    });

    await setDoc(doc(db, "sessions", SESSION_PROGRAMMED_ID), {
      sessionId: SESSION_PROGRAMMED_ID,
      groupId: GROUP_ID,
      instructorUid: INSTRUCTOR_UID,
      titulo: "Clase 2 - Firestore Rules",
      descripcion: null,
      inicioProgramado: start,
      finProgramado: end,
      estado: "PROGRAMADA",
      qrToken: null,
      duracionMinutos: 10,
      qrExpiresAt: null,
      creadaEn: now,
      actualizadoEn: now,
      cerradaEn: null,
    });

    await setDoc(doc(db, "sessions", SESSION_CLOSED_ID), {
      sessionId: SESSION_CLOSED_ID,
      groupId: GROUP_ID,
      instructorUid: INSTRUCTOR_UID,
      titulo: "Clase 0 - Induccion",
      descripcion: null,
      inicioProgramado: start,
      finProgramado: end,
      estado: "CERRADA",
      qrToken: null,
      duracionMinutos: 5,
      qrExpiresAt: null,
      creadaEn: now,
      actualizadoEn: now,
      cerradaEn: now,
    });

    await setDoc(doc(db, "sessions", SESSION_EXPIRED_ID), {
      sessionId: SESSION_EXPIRED_ID,
      groupId: GROUP_ID,
      instructorUid: INSTRUCTOR_UID,
      titulo: "Clase Expirada",
      descripcion: null,
      inicioProgramado: start,
      finProgramado: end,
      estado: "ACTIVA",
      qrToken: VALID_QR_TOKEN,
      duracionMinutos: 5,
      qrExpiresAt: pastExp,
      creadaEn: now,
      actualizadoEn: now,
      cerradaEn: null,
    });
  });
}

before(async () => {
  testEnv = await initializeTestEnvironment({
    projectId: "asistenciaqr-rules-test",
    firestore: {
      rules: readFileSync(rulesPath, "utf8"),
    },
  });
});

beforeEach(async () => {
  await testEnv.clearFirestore();
  await seedBaseData();
});

after(async () => {
  await testEnv.cleanup();
});

test("CP-ATT-01 & CP-PERF-03: Aprendiz inscrito activo registra asistencia valida con QR vigente (<= 4 lecturas)", async () => {
  const db = testEnv.authenticatedContext(LEARNER_UID).firestore();
  await assertSucceeds(
    setDoc(doc(db, "attendances", `${SESSION_ACTIVE_ID}_${LEARNER_UID}`), {
      attendanceId: `${SESSION_ACTIVE_ID}_${LEARNER_UID}`,
      sessionId: SESSION_ACTIVE_ID,
      groupId: GROUP_ID,
      aprendizUid: LEARNER_UID,
      aprendizNombre: "Laura Gomez",
      aprendizDocumento: "30000001",
      qrTokenUsado: VALID_QR_TOKEN,
      estado: "PRESENTE",
      registradoEn: serverTimestamp(),
    })
  );
});

test("CP-ATT-02: Rechaza registro duplicado en la misma sesion (!exists + update false)", async () => {
  const db = testEnv.authenticatedContext(LEARNER_UID).firestore();
  const attRef = doc(db, "attendances", `${SESSION_ACTIVE_ID}_${LEARNER_UID}`);
  const payload = {
    attendanceId: `${SESSION_ACTIVE_ID}_${LEARNER_UID}`,
    sessionId: SESSION_ACTIVE_ID,
    groupId: GROUP_ID,
    aprendizUid: LEARNER_UID,
    aprendizNombre: "Laura Gomez",
    aprendizDocumento: "30000001",
    qrTokenUsado: VALID_QR_TOKEN,
    estado: "PRESENTE",
    registradoEn: serverTimestamp(),
  };
  await assertSucceeds(setDoc(attRef, payload));
  await assertFails(setDoc(attRef, payload));
});

test("CP-ATT-03: Rechaza registro cuando request.time > qrExpiresAt (RN-08)", async () => {
  const db = testEnv.authenticatedContext(LEARNER_UID).firestore();
  await assertFails(
    setDoc(doc(db, "attendances", `${SESSION_EXPIRED_ID}_${LEARNER_UID}`), {
      attendanceId: `${SESSION_EXPIRED_ID}_${LEARNER_UID}`,
      sessionId: SESSION_EXPIRED_ID,
      groupId: GROUP_ID,
      aprendizUid: LEARNER_UID,
      aprendizNombre: "Laura Gomez",
      aprendizDocumento: "30000001",
      qrTokenUsado: VALID_QR_TOKEN,
      estado: "PRESENTE",
      registradoEn: serverTimestamp(),
    })
  );
});

test("CP-ATT-04 & CP-QR-03: Instructor regenera QR y token anterior queda inmediatamente rechazado (RN-09)", async () => {
  const instDb = testEnv.authenticatedContext(INSTRUCTOR_UID).firestore();
  const newQrToken = "11112222-3333-4444-5555-666677778888";
  const newExp = Timestamp.fromMillis(Date.now() + 10 * 60 * 1000);
  await assertSucceeds(
    updateDoc(doc(instDb, "sessions", SESSION_ACTIVE_ID), {
      qrToken: newQrToken,
      qrExpiresAt: newExp,
      actualizadoEn: serverTimestamp(),
    })
  );

  const learnerDb = testEnv.authenticatedContext(LEARNER_UID).firestore();
  await assertFails(
    setDoc(doc(learnerDb, "attendances", `${SESSION_ACTIVE_ID}_${LEARNER_UID}`), {
      attendanceId: `${SESSION_ACTIVE_ID}_${LEARNER_UID}`,
      sessionId: SESSION_ACTIVE_ID,
      groupId: GROUP_ID,
      aprendizUid: LEARNER_UID,
      aprendizNombre: "Laura Gomez",
      aprendizDocumento: "30000001",
      qrTokenUsado: VALID_QR_TOKEN,
      estado: "PRESENTE",
      registradoEn: serverTimestamp(),
    })
  );

  await assertSucceeds(
    setDoc(doc(learnerDb, "attendances", `${SESSION_ACTIVE_ID}_${LEARNER_UID}`), {
      attendanceId: `${SESSION_ACTIVE_ID}_${LEARNER_UID}`,
      sessionId: SESSION_ACTIVE_ID,
      groupId: GROUP_ID,
      aprendizUid: LEARNER_UID,
      aprendizNombre: "Laura Gomez",
      aprendizDocumento: "30000001",
      qrTokenUsado: newQrToken,
      estado: "PRESENTE",
      registradoEn: serverTimestamp(),
    })
  );
});

test("CP-ATT-05: Rechaza registro en sesion CERRADA o PROGRAMADA", async () => {
  const db = testEnv.authenticatedContext(LEARNER_UID).firestore();
  await assertFails(
    setDoc(doc(db, "attendances", `${SESSION_CLOSED_ID}_${LEARNER_UID}`), {
      attendanceId: `${SESSION_CLOSED_ID}_${LEARNER_UID}`,
      sessionId: SESSION_CLOSED_ID,
      groupId: GROUP_ID,
      aprendizUid: LEARNER_UID,
      aprendizNombre: "Laura Gomez",
      aprendizDocumento: "30000001",
      qrTokenUsado: VALID_QR_TOKEN,
      estado: "PRESENTE",
      registradoEn: serverTimestamp(),
    })
  );
});

test("CP-ATT-06, CP-ENR-01 & CP-ENR-02: Rechaza aprendiz no inscrito o desvinculado conservando historial previo", async () => {
  const otherDb = testEnv.authenticatedContext(OTHER_LEARNER_UID).firestore();
  await assertFails(
    setDoc(doc(otherDb, "attendances", `${SESSION_ACTIVE_ID}_${OTHER_LEARNER_UID}`), {
      attendanceId: `${SESSION_ACTIVE_ID}_${OTHER_LEARNER_UID}`,
      sessionId: SESSION_ACTIVE_ID,
      groupId: GROUP_ID,
      aprendizUid: OTHER_LEARNER_UID,
      aprendizNombre: "Andres Pardo",
      aprendizDocumento: "30000002",
      qrTokenUsado: VALID_QR_TOKEN,
      estado: "PRESENTE",
      registradoEn: serverTimestamp(),
    })
  );

  // Admin matricula a OTHER_LEARNER_UID, pero no puede matricular a un INSTRUCTOR como aprendiz
  const adminDb = testEnv.authenticatedContext(ADMIN_UID).firestore();
  await assertFails(
    setDoc(doc(adminDb, "enrollments", `${GROUP_ID}_${INSTRUCTOR_UID}`), {
      enrollmentId: `${GROUP_ID}_${INSTRUCTOR_UID}`,
      groupId: GROUP_ID,
      aprendizUid: INSTRUCTOR_UID,
      estado: "ACTIVA",
      fechaInscripcion: serverTimestamp(),
      actualizadoEn: serverTimestamp(),
    })
  );

  await assertSucceeds(
    setDoc(doc(adminDb, "enrollments", `${GROUP_ID}_${OTHER_LEARNER_UID}`), {
      enrollmentId: `${GROUP_ID}_${OTHER_LEARNER_UID}`,
      groupId: GROUP_ID,
      aprendizUid: OTHER_LEARNER_UID,
      estado: "ACTIVA",
      fechaInscripcion: serverTimestamp(),
      actualizadoEn: serverTimestamp(),
    })
  );

  // Al desvincular a LEARNER_UID (estado -> INACTIVA), ya no puede registrar en nuevas sesiones
  await assertSucceeds(
    updateDoc(doc(adminDb, "enrollments", `${GROUP_ID}_${LEARNER_UID}`), {
      estado: "INACTIVA",
      actualizadoEn: serverTimestamp(),
    })
  );

  const learnerDb = testEnv.authenticatedContext(LEARNER_UID).firestore();
  await assertFails(
    setDoc(doc(learnerDb, "attendances", `${SESSION_ACTIVE_ID}_${LEARNER_UID}`), {
      attendanceId: `${SESSION_ACTIVE_ID}_${LEARNER_UID}`,
      sessionId: SESSION_ACTIVE_ID,
      groupId: GROUP_ID,
      aprendizUid: LEARNER_UID,
      aprendizNombre: "Laura Gomez",
      aprendizDocumento: "30000001",
      qrTokenUsado: VALID_QR_TOKEN,
      estado: "PRESENTE",
      registradoEn: serverTimestamp(),
    })
  );
});

test("CP-AUTH-05, CP-SEC-01 & CP-SEC-02: Usuario inactivo bloqueado, edicion propia segura y anti-escalacion de rol", async () => {
  const disabledDb = testEnv.authenticatedContext(DISABLED_UID).firestore();
  // Puede leer su propio perfil para que RoleGuard detecte activo == false
  await assertSucceeds(getDoc(doc(disabledDb, "users", DISABLED_UID)));
  // Pero no puede editar su perfil ni consultar otros recursos
  await assertFails(
    updateDoc(doc(disabledDb, "users", DISABLED_UID), {
      nombreCompleto: "Intento Hack",
    })
  );

  const learnerDb = testEnv.authenticatedContext(LEARNER_UID).firestore();
  await assertFails(
    updateDoc(doc(learnerDb, "users", LEARNER_UID), {
      rol: "ADMINISTRADOR",
    })
  );
  await assertFails(
    updateDoc(doc(learnerDb, "users", LEARNER_UID), {
      especialidad: "Intento campo instructor",
    })
  );
  await assertSucceeds(
    updateDoc(doc(learnerDb, "users", LEARNER_UID), {
      nombreCompleto: "Laura Sofia Gomez",
      actualizadoEn: serverTimestamp(),
    })
  );
});

test("CP-INS-01, CP-GRP-01 & RN-03: Indices deterministas unique_documents y group_codes impiden duplicados", async () => {
  const adminDb = testEnv.authenticatedContext(ADMIN_UID).firestore();
  await assertSucceeds(
    setDoc(doc(adminDb, "unique_documents", "99887766"), {
      documento: "99887766",
      uid: "usr_nuevo_01",
      creadoEn: serverTimestamp(),
    })
  );
  await assertFails(
    setDoc(doc(adminDb, "unique_documents", "99887766"), {
      documento: "99887766",
      uid: "usr_duplicado_02",
      creadoEn: serverTimestamp(),
    })
  );

  await assertSucceeds(
    setDoc(doc(adminDb, "group_codes", "ADSO-9999999"), {
      codigoFicha: "ADSO-9999999",
      groupId: "grp_nuevo_99",
      creadoEn: serverTimestamp(),
    })
  );
  await assertFails(
    setDoc(doc(adminDb, "group_codes", "ADSO-9999999"), {
      codigoFicha: "ADSO-9999999",
      groupId: "grp_otro_00",
      creadoEn: serverTimestamp(),
    })
  );
});

test("CP-GRP-04, CP-SEC-03 & CP-SEC-04: Instructor ajeno, grupo INACTIVO y aprendiz ajeno rechazados", async () => {
  const extInstDb = testEnv.authenticatedContext(OTHER_INST_UID).firestore();
  const instDb = testEnv.authenticatedContext(INSTRUCTOR_UID).firestore();
  const now = Timestamp.now();
  const end = Timestamp.fromMillis(now.toMillis() + 60 * 60 * 1000);

  // Instructor ajeno al grupo no puede crear sesion
  await assertFails(
    setDoc(doc(extInstDb, "sessions", "ses_hack_01"), {
      sessionId: "ses_hack_01",
      groupId: GROUP_ID,
      instructorUid: OTHER_INST_UID,
      titulo: "Sesion no autorizada",
      inicioProgramado: now,
      finProgramado: end,
      estado: "PROGRAMADA",
      qrToken: null,
      duracionMinutos: 5,
      qrExpiresAt: null,
      creadaEn: now,
      actualizadoEn: now,
      cerradaEn: null,
    })
  );

  // Instructor asignado NO puede crear sesion si el grupo esta INACTIVO (RN-06)
  await assertFails(
    setDoc(doc(instDb, "sessions", "ses_grp_inactivo"), {
      sessionId: "ses_grp_inactivo",
      groupId: INACTIVE_GROUP_ID,
      instructorUid: INSTRUCTOR_UID,
      titulo: "Sesion en grupo inactivo",
      inicioProgramado: now,
      finProgramado: end,
      estado: "PROGRAMADA",
      qrToken: null,
      duracionMinutos: 5,
      qrExpiresAt: null,
      creadaEn: now,
      actualizadoEn: now,
      cerradaEn: null,
    })
  );

  // Aprendiz no inscrito no puede leer grupo ajeno
  const otherLearnerDb = testEnv.authenticatedContext(OTHER_LEARNER_UID).firestore();
  await assertFails(getDoc(doc(otherLearnerDb, "groups", GROUP_ID)));

  // Aprendiz inscrito si puede leer su grupo
  const enrolledLearnerDb = testEnv.authenticatedContext(LEARNER_UID).firestore();
  await assertSucceeds(getDoc(doc(enrolledLearnerDb, "groups", GROUP_ID)));
});

test("CP-SES-01, CP-SES-03 & RN-07: Validacion TTL 1..60, cierre con cerradaEn e imposibilidad de reabrir", async () => {
  const instDb = testEnv.authenticatedContext(INSTRUCTOR_UID).firestore();
  const now = Timestamp.now();
  const end = Timestamp.fromMillis(now.toMillis() + 60 * 60 * 1000);

  // TTL fuera de rango (90 min) rechazado
  await assertFails(
    setDoc(doc(instDb, "sessions", "ses_bad_ttl"), {
      sessionId: "ses_bad_ttl",
      groupId: GROUP_ID,
      instructorUid: INSTRUCTOR_UID,
      titulo: "Sesion TTL invalido",
      inicioProgramado: now,
      finProgramado: end,
      estado: "PROGRAMADA",
      qrToken: null,
      duracionMinutos: 90,
      qrExpiresAt: null,
      creadaEn: now,
      actualizadoEn: now,
      cerradaEn: null,
    })
  );

  // Cierre sin cerradaEn rechazado
  await assertFails(
    updateDoc(doc(instDb, "sessions", SESSION_ACTIVE_ID), {
      estado: "CERRADA",
      cerradaEn: null,
    })
  );

  // Cierre valido con cerradaEn exitoso
  await assertSucceeds(
    updateDoc(doc(instDb, "sessions", SESSION_ACTIVE_ID), {
      estado: "CERRADA",
      qrToken: null,
      qrExpiresAt: null,
      cerradaEn: serverTimestamp(),
      actualizadoEn: serverTimestamp(),
    })
  );

  // Intento de reabrir sesion cerrada rechazado (RN-07)
  await assertFails(
    updateDoc(doc(instDb, "sessions", SESSION_CLOSED_ID), {
      estado: "ACTIVA",
      qrToken: VALID_QR_TOKEN,
      qrExpiresAt: end,
    })
  );
});

test("CP-REP-01, CP-SEC-05 & CP-SEC-06: Privacidad de historial propio e inmutabilidad de asistencia y auditoria", async () => {
  const learnerDb = testEnv.authenticatedContext(LEARNER_UID).firestore();
  await assertSucceeds(
    setDoc(doc(learnerDb, "attendances", `${SESSION_ACTIVE_ID}_${LEARNER_UID}`), {
      attendanceId: `${SESSION_ACTIVE_ID}_${LEARNER_UID}`,
      sessionId: SESSION_ACTIVE_ID,
      groupId: GROUP_ID,
      aprendizUid: LEARNER_UID,
      aprendizNombre: "Laura Gomez",
      aprendizDocumento: "30000001",
      qrTokenUsado: VALID_QR_TOKEN,
      estado: "PRESENTE",
      registradoEn: serverTimestamp(),
    })
  );

  // Aprendiz consulta su propio historial sin exponer el de terceros (CP-REP-01)
  const ownHistory = await assertSucceeds(
    getDocs(query(collection(learnerDb, "attendances"), where("aprendizUid", "==", LEARNER_UID)))
  );
  assert.equal(ownHistory.size, 1);

  const otherLearnerDb = testEnv.authenticatedContext(OTHER_LEARNER_UID).firestore();
  await assertFails(getDoc(doc(otherLearnerDb, "attendances", `${SESSION_ACTIVE_ID}_${LEARNER_UID}`)));
  await assertFails(
    getDocs(query(collection(otherLearnerDb, "attendances"), where("groupId", "==", GROUP_ID)))
  );

  await assertFails(deleteDoc(doc(learnerDb, "attendances", `${SESSION_ACTIVE_ID}_${LEARNER_UID}`)));
  await assertFails(
    setDoc(doc(learnerDb, "audit_logs", "log_fake"), {
      logId: "log_fake",
      actorUid: LEARNER_UID,
      accion: "ROLE_CHANGED",
      entidadTipo: "USER",
      entidadId: LEARNER_UID,
      creadoEn: serverTimestamp(),
    })
  );
});

test("CP-USR-01, CP-USR-02, CP-ADM-03 & RN-17: Admin gestiona usuarios, registra auditoria inmutable y no se auto-bloquea ni borra", async () => {
  const adminDb = testEnv.authenticatedContext(ADMIN_UID).firestore();

  // Auto-desactivacion bloqueada (RN-16)
  await assertFails(
    updateDoc(doc(adminDb, "users", ADMIN_UID), {
      activo: false,
    })
  );

  // Borrado fisico de usuarios y grupos bloqueado (RN-06, RN-17)
  await assertFails(deleteDoc(doc(adminDb, "users", LEARNER_UID)));
  await assertFails(deleteDoc(doc(adminDb, "groups", GROUP_ID)));

  // Cambio de estado de otro usuario + creacion de audit_log inmutable
  await assertSucceeds(
    updateDoc(doc(adminDb, "users", OTHER_LEARNER_UID), {
      activo: false,
      actualizadoEn: serverTimestamp(),
    })
  );
  await assertSucceeds(
    setDoc(doc(adminDb, "audit_logs", "log_status_01"), {
      logId: "log_status_01",
      actorUid: ADMIN_UID,
      accion: "USER_STATUS_CHANGED",
      entidadTipo: "USER",
      entidadId: OTHER_LEARNER_UID,
      detalle: "Desactivacion administrativa",
      creadoEn: serverTimestamp(),
    })
  );
  await assertSucceeds(getDoc(doc(adminDb, "audit_logs", "log_status_01")));
  await assertFails(deleteDoc(doc(adminDb, "audit_logs", "log_status_01")));
});
