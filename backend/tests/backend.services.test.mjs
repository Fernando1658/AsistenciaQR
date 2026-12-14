import test, { before, after } from "node:test";
import assert from "node:assert/strict";
import { createRequire } from "node:module";

process.env.FIREBASE_AUTH_EMULATOR_HOST = process.env.FIREBASE_AUTH_EMULATOR_HOST || "127.0.0.1:9099";
process.env.FIRESTORE_EMULATOR_HOST = process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8080";

const requireFromFunctions = createRequire(new URL("../functions/package.json", import.meta.url));
const { initializeApp, deleteApp, getApps } = requireFromFunctions("firebase-admin/app");
const { getAuth } = requireFromFunctions("firebase-admin/auth");
const { getFirestore, FieldValue, Timestamp } = requireFromFunctions("firebase-admin/firestore");
const {
  assignInstructorsToGroup,
  changeSessionState,
  createGroupWithUniqueCode,
  createTrainingSession,
  createUserAccount,
  getAdminDashboardStats,
  getSessionAttendanceReport,
  regenerateSessionQrToken,
  registerQrAttendance,
  updateGroupAndStatus,
  updateUserAccount,
  upsertLearnerEnrollment,
} = requireFromFunctions("./lib/services.js");

let app;
let auth;
let db;
const ADMIN_UID = "admin_root_svc";

before(async () => {
  app =
    getApps()[0] ??
    initializeApp({
      projectId: "asistenciaqr-rules-test",
    });
  auth = getAuth(app);
  db = getFirestore(app);

  // Semilla del Administrador inicial
  await auth
    .createUser({
      uid: ADMIN_UID,
      email: "root.admin@asistenciaqr.edu.co",
      password: "RootPassword123!",
      displayName: "Admin Integracion",
      disabled: false,
    })
    .catch(() => undefined);

  const now = FieldValue.serverTimestamp();
  await db.collection("users").doc(ADMIN_UID).set({
    uid: ADMIN_UID,
    nombreCompleto: "Admin Integracion",
    email: "root.admin@asistenciaqr.edu.co",
    documento: "10000099",
    rol: "ADMINISTRADOR",
    especialidad: null,
    activo: true,
    creadoEn: now,
    actualizadoEn: now,
  });
  await db.collection("unique_documents").doc("10000099").set({
    documento: "10000099",
    uid: ADMIN_UID,
    creadoEn: now,
  });
});

after(async () => {
  if (app) {
    await deleteApp(app).catch(() => undefined);
  }
});

test("SVC-INT-01: Creacion de instructores y aprendices, unicidad de documento/correo y anti-autobloqueo (RF-05..RF-10)", async () => {
  const inst = await createUserAccount(db, auth, ADMIN_UID, {
    nombreCompleto: "Instructora Sofia Rios",
    email: "sofia.rios@asistenciaqr.edu.co",
    documento: "20500100",
    passwordTemporal: "TempPass123!",
    rol: "INSTRUCTOR",
    especialidad: "Arquitectura Android",
  });
  assert.equal(inst.rol, "INSTRUCTOR");

  // Documento duplicado rechazado (RN-03)
  await assert.rejects(
    () =>
      createUserAccount(db, auth, ADMIN_UID, {
        nombreCompleto: "Clon Documento",
        email: "otro.correo@asistenciaqr.edu.co",
        documento: "20500100",
        passwordTemporal: "TempPass123!",
        rol: "APRENDIZ",
      }),
    (err) => err.code === "already-exists"
  );

  // Correo duplicado rechazado (RN-03)
  await assert.rejects(
    () =>
      createUserAccount(db, auth, ADMIN_UID, {
        nombreCompleto: "Clon Correo",
        email: "sofia.rios@asistenciaqr.edu.co",
        documento: "20500999",
        passwordTemporal: "TempPass123!",
        rol: "APRENDIZ",
      }),
    (err) => err.code === "already-exists"
  );

  // Auto-desactivacion del Admin rechazada (RN-16)
  await assert.rejects(
    () =>
      updateUserAccount(db, auth, ADMIN_UID, {
        targetUid: ADMIN_UID,
        activo: false,
      }),
    (err) => err.code === "failed-precondition"
  );

  // Actualizacion de documento libera el anterior y sincroniza Auth
  await updateUserAccount(db, auth, ADMIN_UID, {
    targetUid: inst.uid,
    documento: "20500101",
    nombreCompleto: "Sofia Rios Actualizada",
  });
  const oldDoc = await db.collection("unique_documents").doc("20500100").get();
  const newDoc = await db.collection("unique_documents").doc("20500101").get();
  assert.equal(oldDoc.exists, false);
  assert.equal(newDoc.exists, true);
});

test("SVC-INT-02: Flujo integral Grupos -> Matricula -> Sesion -> Regeneracion QR -> Asistencia -> Cierre -> Reporte y Estadisticas", async () => {
  const inst = await createUserAccount(db, auth, ADMIN_UID, {
    nombreCompleto: "Mario Mendoza",
    email: "mario.mendoza@asistenciaqr.edu.co",
    documento: "20600100",
    passwordTemporal: "TempPass123!",
    rol: "INSTRUCTOR",
    especialidad: "Firebase",
  });
  const apr1 = await createUserAccount(db, auth, ADMIN_UID, {
    nombreCompleto: "Camila Torres",
    email: "camila.torres@asistenciaqr.edu.co",
    documento: "30600101",
    passwordTemporal: "TempPass123!",
    rol: "APRENDIZ",
  });
  const apr2 = await createUserAccount(db, auth, ADMIN_UID, {
    nombreCompleto: "Mateo Silva",
    email: "mateo.silva@asistenciaqr.edu.co",
    documento: "30600102",
    passwordTemporal: "TempPass123!",
    rol: "APRENDIZ",
  });
  const aprExterno = await createUserAccount(db, auth, ADMIN_UID, {
    nombreCompleto: "Aprendiz No Inscrito",
    email: "externo.apr@asistenciaqr.edu.co",
    documento: "30600103",
    passwordTemporal: "TempPass123!",
    rol: "APRENDIZ",
  });

  // Crear grupo con codigo unico y rechazar duplicado
  const grp = await createGroupWithUniqueCode(db, ADMIN_UID, {
    codigoFicha: "ADSO-2891044",
    nombre: "Tecnologo en Desarrollo de Software",
    descripcion: "Sede Centro",
  });
  await assert.rejects(
    () =>
      createGroupWithUniqueCode(db, ADMIN_UID, {
        codigoFicha: "adso-2891044",
        nombre: "Grupo Duplicado",
      }),
    (err) => err.code === "already-exists"
  );

  // Asignar instructor y matricular 2 aprendices
  await assignInstructorsToGroup(db, ADMIN_UID, {
    groupId: grp.groupId,
    instructorUids: [inst.uid],
  });
  await upsertLearnerEnrollment(db, ADMIN_UID, {
    groupId: grp.groupId,
    aprendizUid: apr1.uid,
    estado: "ACTIVA",
  });
  await upsertLearnerEnrollment(db, ADMIN_UID, {
    groupId: grp.groupId,
    aprendizUid: apr2.uid,
    estado: "ACTIVA",
  });

  // Instructor crea sesion ACTIVA con QR inicial
  const startMillis = Date.now();
  const ses = await createTrainingSession(db, inst.uid, {
    groupId: grp.groupId,
    titulo: "Backend Seguro con Firestore",
    inicioProgramadoMillis: startMillis,
    finProgramadoMillis: startMillis + 2 * 60 * 60 * 1000,
    duracionMinutos: 5,
    iniciarAhora: true,
  });
  assert.equal(ses.estado, "ACTIVA");
  assert.ok(ses.qrPayloadJson);

  // Instructor regenera QR -> el payload anterior debe fallar inmediatamente (RN-09)
  const oldPayload = ses.qrPayloadJson;
  const regen = await regenerateSessionQrToken(db, inst.uid, {
    sessionId: ses.sessionId,
    duracionMinutos: 10,
  });
  assert.notEqual(regen.qrToken, ses.qrToken);

  await assert.rejects(
    () => registerQrAttendance(db, apr1.uid, { rawQrPayload: oldPayload }),
    (err) => err.code === "permission-denied"
  );

  // Aprendiz externo (no inscrito) es rechazado (RN-05)
  await assert.rejects(
    () => registerQrAttendance(db, aprExterno.uid, { rawQrPayload: regen.qrPayloadJson }),
    (err) => err.code === "permission-denied"
  );

  // Aprendiz 1 escanea QR vigente -> PRESENTE
  const att = await registerQrAttendance(db, apr1.uid, {
    rawQrPayload: regen.qrPayloadJson,
  });
  assert.equal(att.status, "PRESENTE");

  // Doble escaneo del mismo aprendiz rechazado (RN-10)
  await assert.rejects(
    () => registerQrAttendance(db, apr1.uid, { rawQrPayload: regen.qrPayloadJson }),
    (err) => err.code === "already-exists"
  );

  // Simulacion de reloj vencido -> rechazado por deadline-exceeded (RN-08)
  const futureExpired = Timestamp.fromMillis(regen.qrExpiresAtMillis + 60_000);
  await assert.rejects(
    () =>
      registerQrAttendance(
        db,
        apr2.uid,
        { rawQrPayload: regen.qrPayloadJson },
        futureExpired
      ),
    (err) => err.code === "deadline-exceeded"
  );

  // Cierre de sesion e intento de reabrir rechazado (RN-07)
  const closed = await changeSessionState(db, inst.uid, {
    sessionId: ses.sessionId,
    nuevoEstado: "CERRADA",
  });
  assert.equal(closed.nuevoEstado, "CERRADA");

  await assert.rejects(
    () =>
      changeSessionState(db, inst.uid, {
        sessionId: ses.sessionId,
        nuevoEstado: "ACTIVA",
      }),
    (err) => err.code === "failed-precondition"
  );

  // Reporte nominal de sesion cerrada: 2 inscritos, 1 presente (Camila), 1 ausente (Mateo) -> 50%
  const report = await getSessionAttendanceReport(db, inst.uid, ses.sessionId);
  assert.equal(report.totalInscritosActivos, 2);
  assert.equal(report.totalPresentes, 1);
  assert.equal(report.totalAusentes, 1);
  assert.equal(report.porcentajeAsistencia, 50);
  assert.equal(report.presentes[0].aprendizUid, apr1.uid);
  assert.equal(report.ausentes[0].aprendizUid, apr2.uid);

  // Inactivacion logica del grupo impide nuevas sesiones pero preserva reporte historico (RN-06)
  await updateGroupAndStatus(db, ADMIN_UID, {
    groupId: grp.groupId,
    estado: "INACTIVO",
  });
  await assert.rejects(
    () =>
      createTrainingSession(db, inst.uid, {
        groupId: grp.groupId,
        titulo: "Sesion bloqueada por grupo inactivo",
        inicioProgramadoMillis: startMillis,
        finProgramadoMillis: startMillis + 3600000,
      }),
    (err) => err.code === "failed-precondition"
  );
  const historicalReport = await getSessionAttendanceReport(db, ADMIN_UID, ses.sessionId);
  assert.equal(historicalReport.totalPresentes, 1);

  // Estadisticas globales del tablero Admin (RF-27)
  const dashboard = await getAdminDashboardStats(db, ADMIN_UID);
  assert.ok(dashboard.usuariosActivosPorRol.ADMINISTRADOR >= 1);
  assert.ok(dashboard.usuariosActivosPorRol.INSTRUCTOR >= 2);
  assert.ok(dashboard.usuariosActivosPorRol.APRENDIZ >= 3);
  assert.ok(dashboard.totalAsistenciasRegistradas >= 1);
});
