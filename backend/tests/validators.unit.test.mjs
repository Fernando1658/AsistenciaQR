import test from "node:test";
import assert from "node:assert/strict";
import { createRequire } from "node:module";

const requireFromFunctions = createRequire(new URL("../functions/package.json", import.meta.url));
const {
  assertNoAdminSelfLockout,
  buildQrPayloadV1,
  calculateAttendanceMetrics,
  chunkForWhereIn,
  isValidSessionTransition,
  parseQrPayloadV1,
  validateCodigoFicha,
  validateDocumento,
  validateEmail,
  validateNombreCompleto,
  validateQrDurationMinutes,
  validateSessionSchedule,
} = requireFromFunctions("./lib/validators.js");

test("UNIT-VAL-01: Validacion estricta de nombre, correo, documento y codigoFicha (RN-03, RN-14)", () => {
  assert.equal(validateNombreCompleto("  Laura   Gomez  "), "Laura Gomez");
  assert.throws(() => validateNombreCompleto("AB"));
  assert.throws(() => validateNombreCompleto("1234567"));

  assert.equal(validateEmail("  LAURA@AsistenciaQR.edu.co "), "laura@asistenciaqr.edu.co");
  assert.throws(() => validateEmail("correo-invalido"));

  assert.equal(validateDocumento(" 1004521890 "), "1004521890");
  assert.throws(() => validateDocumento("12 34"));
  assert.throws(() => validateDocumento("123"));

  assert.equal(validateCodigoFicha(" adso-3407799 "), "ADSO-3407799");
  assert.throws(() => validateCodigoFicha("a!"));
});

test("UNIT-VAL-02: Validacion de horario de sesion y TTL de QR 1..60 min (RN-08, CP-SES-01)", () => {
  assert.equal(validateQrDurationMinutes(undefined), 5);
  assert.equal(validateQrDurationMinutes(1), 1);
  assert.equal(validateQrDurationMinutes(60), 60);
  assert.throws(() => validateQrDurationMinutes(0));
  assert.throws(() => validateQrDurationMinutes(61));
  assert.throws(() => validateQrDurationMinutes(5.5));

  const schedule = validateSessionSchedule(1000, 5000);
  assert.equal(schedule.finMillis, 5000);
  assert.throws(() => validateSessionSchedule(5000, 5000));
  assert.throws(() => validateSessionSchedule(6000, 5000));
});

test("UNIT-VAL-03: Maquina de estados de sesiones impide reabrir CERRADA o CANCELADA (RN-07, CP-SES-03/04)", () => {
  assert.equal(isValidSessionTransition("PROGRAMADA", "ACTIVA"), true);
  assert.equal(isValidSessionTransition("PROGRAMADA", "CANCELADA"), true);
  assert.equal(isValidSessionTransition("PROGRAMADA", "CERRADA"), false);

  assert.equal(isValidSessionTransition("ACTIVA", "CERRADA"), true);
  assert.equal(isValidSessionTransition("ACTIVA", "CANCELADA"), true);
  assert.equal(isValidSessionTransition("ACTIVA", "PROGRAMADA"), false);

  assert.equal(isValidSessionTransition("CERRADA", "ACTIVA"), false);
  assert.equal(isValidSessionTransition("CERRADA", "CANCELADA"), false);
  assert.equal(isValidSessionTransition("CANCELADA", "ACTIVA"), false);
});

test("UNIT-VAL-04: Proteccion contra autobloqueo administrativo (RN-16, CP-USR-02)", () => {
  assert.doesNotThrow(() => assertNoAdminSelfLockout("admin_1", "user_2", "APRENDIZ", false));
  assert.doesNotThrow(() => assertNoAdminSelfLockout("admin_1", "admin_1", "ADMINISTRADOR", true));
  assert.throws(() => assertNoAdminSelfLockout("admin_1", "admin_1", "INSTRUCTOR", true));
  assert.throws(() => assertNoAdminSelfLockout("admin_1", "admin_1", "ADMINISTRADOR", false));
});

test("UNIT-VAL-05: Parser de payload QR v1 rechaza JSON corrupto, version distinta o QR ajeno (CP-ATT-07)", () => {
  const validPayload = buildQrPayloadV1(
    "ses_20261214_01",
    "grp_adso_3407799",
    "9f8c2a1b-4d3e-4a7f-9b12-0c5e8a7d6f10"
  );
  const parsed = parseQrPayloadV1(JSON.stringify(validPayload));
  assert.deepEqual(parsed, validPayload);

  assert.throws(() => parseQrPayloadV1("https://ejemplo.externo/qr"));
  assert.throws(() => parseQrPayloadV1(JSON.stringify({ v: 2, sessionId: "s", groupId: "g", qrToken: "9f8c2a1b-4d3e-4a7f-9b12-0c5e8a7d6f10" })));
  assert.throws(() => parseQrPayloadV1(JSON.stringify({ v: 1, sessionId: "", groupId: "g", qrToken: "9f8c2a1b-4d3e-4a7f-9b12-0c5e8a7d6f10" })));
  assert.throws(() => parseQrPayloadV1(JSON.stringify({ v: 1, sessionId: "s", groupId: "g", qrToken: "corto" })));
});

test("UNIT-VAL-06: Calculo exacto de presentes, ausentes y porcentaje sin division por cero (RN-11, CP-REP-03)", () => {
  const enrolled = Array.from({ length: 10 }, (_, idx) => ({
    uid: `apr_${idx + 1}`,
    nombreCompleto: `Aprendiz ${idx + 1}`,
    documento: `300000${idx + 1}`,
  }));
  const presentRecords = enrolled.slice(0, 7).map((l, i) => ({
    aprendizUid: l.uid,
    aprendizNombre: l.nombreCompleto,
    aprendizDocumento: l.documento,
    registradoEnMillis: 1700000000000 + i * 1000,
  }));

  const stats = calculateAttendanceMetrics(enrolled, presentRecords);
  assert.equal(stats.totalInscritosActivos, 10);
  assert.equal(stats.totalPresentes, 7);
  assert.equal(stats.totalAusentes, 3);
  assert.equal(stats.porcentajeAsistencia, 70);
  assert.equal(stats.ausentes.length, 3);
  assert.equal(stats.ausentes[0].estado, "AUSENTE");

  const emptyStats = calculateAttendanceMetrics([], []);
  assert.equal(emptyStats.totalInscritosActivos, 0);
  assert.equal(emptyStats.porcentajeAsistencia, null);
});

test("UNIT-VAL-07: Particionamiento automatico whereIn <= 30 elementos sin duplicados (RNF-22, CP-GRP-03)", () => {
  const ids = Array.from({ length: 65 }, (_, i) => `grp_${i}`);
  ids.push("grp_0", "grp_1");
  const batches = chunkForWhereIn(ids, 30);
  assert.equal(batches.length, 3);
  assert.equal(batches[0].length, 30);
  assert.equal(batches[1].length, 30);
  assert.equal(batches[2].length, 5);
  assert.throws(() => chunkForWhereIn(ids, 31));
});
