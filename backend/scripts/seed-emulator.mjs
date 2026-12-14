/**
 * Script de inicializacion (seed) para Firebase Local Emulator Suite (Auth: 9099, Firestore: 8080).
 * Uso (con los emuladores corriendo):
 *   node scripts/seed-emulator.mjs
 */
import { createRequire } from "node:module";

const requireFromFunctions = createRequire(new URL("../functions/package.json", import.meta.url));
const { initializeApp, getApps } = requireFromFunctions("firebase-admin/app");
const { getAuth } = requireFromFunctions("firebase-admin/auth");
const { getFirestore, FieldValue, Timestamp } = requireFromFunctions("firebase-admin/firestore");
const {
  createUserAccount,
  createGroupWithUniqueCode,
  upsertLearnerEnrollment,
  createTrainingSession,
} = requireFromFunctions("./lib/services.js");

process.env.FIREBASE_AUTH_EMULATOR_HOST = process.env.FIREBASE_AUTH_EMULATOR_HOST || "127.0.0.1:9099";
process.env.FIRESTORE_EMULATOR_HOST = process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8080";
const projectId = process.env.GCLOUD_PROJECT || "asistenciaqr-mvp-ejemplo";

if (getApps().length === 0) {
  initializeApp({ projectId });
}

const auth = getAuth();
const db = getFirestore();

async function ensureBootstrapAdmin() {
  const email = "admin@asistenciaqr.edu.co";
  const documento = "1000000001";
  let adminUser;
  try {
    adminUser = await auth.getUserByEmail(email);
  } catch {
    adminUser = await auth.createUser({
      uid: "admin_bootstrap_01",
      email,
      password: "AdminQr2026!",
      displayName: "Administrador General",
      disabled: false,
    });
  }
  await auth.setCustomUserClaims(adminUser.uid, { rol: "ADMINISTRADOR" });
  const now = FieldValue.serverTimestamp();
  const batch = db.batch();
  batch.set(
    db.collection("users").doc(adminUser.uid),
    {
      uid: adminUser.uid,
      nombreCompleto: "Administrador General",
      email,
      documento,
      rol: "ADMINISTRADOR",
      especialidad: null,
      activo: true,
      creadoEn: now,
      actualizadoEn: now,
    },
    { merge: true }
  );
  batch.set(
    db.collection("unique_documents").doc(documento),
    {
      documento,
      uid: adminUser.uid,
      creadoEn: now,
    },
    { merge: true }
  );
  await batch.commit();
  return adminUser.uid;
}

async function main() {
  console.log(`[Seed] Conectando a emuladores Firebase (proyecto: ${projectId})...`);
  const adminUid = await ensureBootstrapAdmin();
  console.log(`[Seed] Administrador inicial listo: ${adminUid}`);

  const instructor = await createUserAccount(db, auth, adminUid, {
    nombreCompleto: "Carlos Andres Mendez",
    email: "instructor.carlos@asistenciaqr.edu.co",
    documento: "2000000001",
    passwordTemporal: "InstQr2026!",
    rol: "INSTRUCTOR",
    especialidad: "Desarrollo Movil Kotlin y Firebase",
  });
  console.log(`[Seed] Instructor creado: ${instructor.uid}`);

  const learner1 = await createUserAccount(db, auth, adminUid, {
    nombreCompleto: "Laura Sofia Gomez",
    email: "aprendiz.laura@asistenciaqr.edu.co",
    documento: "3000000001",
    passwordTemporal: "AprenQr2026!",
    rol: "APRENDIZ",
  });
  const learner2 = await createUserAccount(db, auth, adminUid, {
    nombreCompleto: "Andres Felipe Pardo",
    email: "aprendiz.andres@asistenciaqr.edu.co",
    documento: "3000000002",
    passwordTemporal: "AprenQr2026!",
    rol: "APRENDIZ",
  });
  console.log(`[Seed] Aprendices creados: ${learner1.uid}, ${learner2.uid}`);

  const group = await createGroupWithUniqueCode(db, adminUid, {
    codigoFicha: "ADSO-3407799",
    nombre: "Analisis y Desarrollo de Software",
    descripcion: "Jornada Diurna - Ambiente 204",
    instructorUids: [instructor.uid],
  });
  console.log(`[Seed] Grupo creado: ${group.groupId} (${group.codigoFicha})`);

  await upsertLearnerEnrollment(db, adminUid, {
    groupId: group.groupId,
    aprendizUid: learner1.uid,
    estado: "ACTIVA",
  });
  await upsertLearnerEnrollment(db, adminUid, {
    groupId: group.groupId,
    aprendizUid: learner2.uid,
    estado: "ACTIVA",
  });

  const nowMillis = Timestamp.now().toMillis();
  const session = await createTrainingSession(db, instructor.uid, {
    groupId: group.groupId,
    titulo: "Sesion 1 - Arquitectura MVVM y Firebase",
    descripcion: "Sesion inicial de prueba en emulador",
    inicioProgramadoMillis: nowMillis,
    finProgramadoMillis: nowMillis + 2 * 60 * 60 * 1000,
    duracionMinutos: 10,
    iniciarAhora: true,
  });
  console.log(`[Seed] Sesion ACTIVA creada: ${session.sessionId}`);
  console.log(`[Seed] Payload QR v1 de prueba: ${session.qrPayloadJson}`);
}

main().catch((err) => {
  console.error("[Seed] Error durante la carga inicial:", err);
  process.exitCode = 1;
});
