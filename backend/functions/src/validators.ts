import { HttpsError } from "firebase-functions/v2/https";
import {
  EstadoGrupo,
  EstadoInscripcion,
  EstadoSesion,
  LearnerAttendanceSummaryItem,
  QrPayloadV1,
  RolUsuario,
} from "./types";

const EMAIL_REGEX = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
const DOCUMENTO_REGEX = /^[A-Za-z0-9-]{5,20}$/;
const CODIGO_FICHA_REGEX = /^[A-Z0-9-]{3,30}$/;
const UUID_OR_TOKEN_REGEX = /^[A-Za-z0-9-]{16,128}$/;

export const VALID_ROLES: readonly RolUsuario[] = [
  "ADMINISTRADOR",
  "INSTRUCTOR",
  "APRENDIZ",
];

export const VALID_GROUP_STATES: readonly EstadoGrupo[] = ["ACTIVO", "INACTIVO"];
export const VALID_ENROLLMENT_STATES: readonly EstadoInscripcion[] = ["ACTIVA", "INACTIVA"];
export const VALID_SESSION_STATES: readonly EstadoSesion[] = [
  "PROGRAMADA",
  "ACTIVA",
  "CERRADA",
  "CANCELADA",
];

export function validateNombreCompleto(raw: unknown): string {
  const value = typeof raw === "string" ? raw.trim().replace(/\s+/g, " ") : "";
  if (value.length < 3 || value.length > 120 || /^\d+$/.test(value)) {
    throw new HttpsError(
      "invalid-argument",
      "El nombre completo debe tener entre 3 y 120 caracteres y no contener solo numeros."
    );
  }
  return value;
}

export function validateEmail(raw: unknown): string {
  const value = typeof raw === "string" ? raw.trim().toLowerCase() : "";
  if (value.length < 5 || value.length > 150 || !EMAIL_REGEX.test(value)) {
    throw new HttpsError("invalid-argument", "El formato del correo electronico es invalido.");
  }
  return value;
}

export function validateDocumento(raw: unknown): string {
  const value = typeof raw === "string" ? raw.trim() : "";
  if (!DOCUMENTO_REGEX.test(value)) {
    throw new HttpsError(
      "invalid-argument",
      "El documento debe tener entre 5 y 20 caracteres alfanumericos sin espacios."
    );
  }
  return value;
}

export function validateRol(raw: unknown): RolUsuario {
  if (typeof raw !== "string" || !VALID_ROLES.includes(raw as RolUsuario)) {
    throw new HttpsError("invalid-argument", "El rol especificado no es valido.");
  }
  return raw as RolUsuario;
}

export function validateOptionalText(
  raw: unknown,
  maxLen: number,
  fieldName: string
): string | null {
  if (raw === undefined || raw === null) {
    return null;
  }
  if (typeof raw !== "string") {
    throw new HttpsError("invalid-argument", `El campo ${fieldName} debe ser texto.`);
  }
  const trimmed = raw.trim();
  if (trimmed.length === 0) {
    return null;
  }
  if (trimmed.length > maxLen) {
    throw new HttpsError(
      "invalid-argument",
      `El campo ${fieldName} no puede superar ${maxLen} caracteres.`
    );
  }
  return trimmed;
}

export function validateCodigoFicha(raw: unknown): string {
  const normalized = typeof raw === "string" ? raw.trim().toUpperCase() : "";
  if (!CODIGO_FICHA_REGEX.test(normalized)) {
    throw new HttpsError(
      "invalid-argument",
      "El codigo o ficha debe tener entre 3 y 30 caracteres alfanumericos en mayusculas o guiones."
    );
  }
  return normalized;
}

export function validateGroupName(raw: unknown): string {
  const value = typeof raw === "string" ? raw.trim().replace(/\s+/g, " ") : "";
  if (value.length < 3 || value.length > 120) {
    throw new HttpsError(
      "invalid-argument",
      "El nombre del grupo debe tener entre 3 y 120 caracteres."
    );
  }
  return value;
}

export function validateSessionTitle(raw: unknown): string {
  const value = typeof raw === "string" ? raw.trim().replace(/\s+/g, " ") : "";
  if (value.length < 3 || value.length > 120) {
    throw new HttpsError(
      "invalid-argument",
      "El titulo de la sesion debe tener entre 3 y 120 caracteres."
    );
  }
  return value;
}

export function validateQrDurationMinutes(raw: unknown, defaultMinutes = 5): number {
  if (raw === undefined || raw === null) {
    return defaultMinutes;
  }
  if (typeof raw !== "number" || !Number.isInteger(raw) || raw < 1 || raw > 60) {
    throw new HttpsError(
      "invalid-argument",
      "La duracion del codigo QR debe ser un entero entre 1 y 60 minutos (RN-08)."
    );
  }
  return raw;
}

export function validateSessionSchedule(inicioMillis: unknown, finMillis: unknown): {
  inicioMillis: number;
  finMillis: number;
} {
  if (
    typeof inicioMillis !== "number" ||
    typeof finMillis !== "number" ||
    !Number.isFinite(inicioMillis) ||
    !Number.isFinite(finMillis)
  ) {
    throw new HttpsError("invalid-argument", "Las fechas de inicio y fin de sesion son obligatorias.");
  }
  if (finMillis <= inicioMillis) {
    throw new HttpsError(
      "invalid-argument",
      "La hora de finalizacion debe ser posterior a la hora de inicio."
    );
  }
  return { inicioMillis, finMillis };
}

/**
 * RN-07: Maquina de estados de sesiones de formacion.
 * Transiciones permitidas:
 * - PROGRAMADA -> ACTIVA | CANCELADA
 * - ACTIVA -> CERRADA | CANCELADA
 * Estados terminales (CERRADA, CANCELADA) no pueden reabrirse ni cambiar.
 */
export function isValidSessionTransition(
  estadoActual: EstadoSesion,
  nuevoEstado: EstadoSesion
): boolean {
  if (estadoActual === "PROGRAMADA") {
    return nuevoEstado === "ACTIVA" || nuevoEstado === "CANCELADA";
  }
  if (estadoActual === "ACTIVA") {
    return nuevoEstado === "CERRADA" || nuevoEstado === "CANCELADA";
  }
  return false;
}

/**
 * RN-16: Proteccion contra autobloqueo administrativo.
 */
export function assertNoAdminSelfLockout(
  callerUid: string,
  targetUid: string,
  nextRol?: RolUsuario,
  nextActivo?: boolean
): void {
  if (callerUid !== targetUid) {
    return;
  }
  if (nextActivo === false || (nextRol !== undefined && nextRol !== "ADMINISTRADOR")) {
    throw new HttpsError(
      "failed-precondition",
      "Un Administrador no puede desactivar su propia cuenta ni degradar su propio rol (RN-16)."
    );
  }
}

/**
 * Construye y serializa un payload QR v1 estandarizado.
 */
export function buildQrPayloadV1(
  sessionId: string,
  groupId: string,
  qrToken: string
): QrPayloadV1 {
  return {
    v: 1,
    sessionId: sessionId.trim(),
    groupId: groupId.trim(),
    qrToken: qrToken.trim(),
  };
}

/**
 * Valida un payload QR v1 crudo (JSON) o estructurado antes de consultar Firestore (RF-20, CP-ATT-07).
 */
export function parseQrPayloadV1(rawJson: string): QrPayloadV1 {
  if (typeof rawJson !== "string" || rawJson.trim().length === 0) {
    throw new HttpsError("invalid-argument", "Codigo QR vacio o no reconocido por AsistenciaQR.");
  }
  let parsed: unknown;
  try {
    parsed = JSON.parse(rawJson);
  } catch {
    throw new HttpsError("invalid-argument", "Codigo QR no reconocido por AsistenciaQR (JSON invalido).");
  }
  if (typeof parsed !== "object" || parsed === null || Array.isArray(parsed)) {
    throw new HttpsError("invalid-argument", "Estructura de codigo QR invalida.");
  }
  const obj = parsed as Record<string, unknown>;
  if (obj.v !== 1) {
    throw new HttpsError("invalid-argument", "Version de codigo QR no compatible.");
  }
  const sessionId = typeof obj.sessionId === "string" ? obj.sessionId.trim() : "";
  const groupId = typeof obj.groupId === "string" ? obj.groupId.trim() : "";
  const qrToken = typeof obj.qrToken === "string" ? obj.qrToken.trim() : "";

  if (
    sessionId.length === 0 ||
    sessionId.length > 128 ||
    groupId.length === 0 ||
    groupId.length > 128 ||
    !UUID_OR_TOKEN_REGEX.test(qrToken)
  ) {
    throw new HttpsError("invalid-argument", "Campos del codigo QR incompletos o mal formados.");
  }

  return { v: 1, sessionId, groupId, qrToken };
}

/**
 * RNF-22: Particiona listas de IDs en lotes de <= 30 elementos para consultas Firestore whereIn.
 */
export function chunkForWhereIn<T>(items: readonly T[], chunkSize = 30): T[][] {
  if (chunkSize < 1 || chunkSize > 30) {
    throw new RangeError("El tamano de lote para Firestore whereIn debe estar entre 1 y 30.");
  }
  const unique = Array.from(new Set(items));
  const chunks: T[][] = [];
  for (let i = 0; i < unique.length; i += chunkSize) {
    chunks.push(unique.slice(i, i + chunkSize));
  }
  return chunks;
}

/**
 * RN-11 / RF-24 / CP-REP-03: Calculo puro de presentes, ausentes nominales y porcentaje de asistencia.
 * Controla division por cero devolviendo null cuando totalInscritosActivos === 0.
 */
export function calculateAttendanceMetrics(
  enrolledActiveLearners: ReadonlyArray<{
    uid: string;
    nombreCompleto: string;
    documento: string;
  }>,
  attendanceRecords: ReadonlyArray<{
    aprendizUid: string;
    aprendizNombre: string;
    aprendizDocumento: string;
    registradoEnMillis: number | null;
  }>
): {
  totalInscritosActivos: number;
  totalPresentes: number;
  totalAusentes: number;
  porcentajeAsistencia: number | null;
  presentes: LearnerAttendanceSummaryItem[];
  ausentes: LearnerAttendanceSummaryItem[];
} {
  const attendanceMap = new Map(
    attendanceRecords.map((rec) => [rec.aprendizUid, rec])
  );

  const presentes: LearnerAttendanceSummaryItem[] = [];
  const ausentes: LearnerAttendanceSummaryItem[] = [];

  for (const learner of enrolledActiveLearners) {
    const match = attendanceMap.get(learner.uid);
    if (match) {
      presentes.push({
        aprendizUid: learner.uid,
        nombreCompleto: learner.nombreCompleto,
        documento: learner.documento,
        estado: "PRESENTE",
        registradoEnMillis: match.registradoEnMillis,
      });
    } else {
      ausentes.push({
        aprendizUid: learner.uid,
        nombreCompleto: learner.nombreCompleto,
        documento: learner.documento,
        estado: "AUSENTE",
        registradoEnMillis: null,
      });
    }
  }

  const totalInscritosActivos = enrolledActiveLearners.length;
  const totalPresentes = presentes.length;
  const totalAusentes = ausentes.length;
  const porcentajeAsistencia =
    totalInscritosActivos === 0
      ? null
      : Math.round((totalPresentes / totalInscritosActivos) * 1000) / 10;

  return {
    totalInscritosActivos,
    totalPresentes,
    totalAusentes,
    porcentajeAsistencia,
    presentes,
    ausentes,
  };
}
