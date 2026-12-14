import { Timestamp } from "firebase-admin/firestore";

export const COLLECTIONS = {
  USERS: "users",
  UNIQUE_DOCUMENTS: "unique_documents",
  GROUPS: "groups",
  GROUP_CODES: "group_codes",
  ENROLLMENTS: "enrollments",
  SESSIONS: "sessions",
  ATTENDANCES: "attendances",
  AUDIT_LOGS: "audit_logs",
} as const;

export type RolUsuario = "ADMINISTRADOR" | "INSTRUCTOR" | "APRENDIZ";
export type EstadoGrupo = "ACTIVO" | "INACTIVO";
export type EstadoInscripcion = "ACTIVA" | "INACTIVA";
export type EstadoSesion = "PROGRAMADA" | "ACTIVA" | "CERRADA" | "CANCELADA";
export type EntidadAuditoria = "USER" | "GROUP" | "SESSION" | "ENROLLMENT";

export type AccionAuditoria =
  | "USER_CREATED"
  | "USER_UPDATED"
  | "ROLE_CHANGED"
  | "USER_STATUS_CHANGED"
  | "GROUP_CREATED"
  | "GROUP_UPDATED"
  | "GROUP_STATUS_CHANGED"
  | "INSTRUCTOR_ASSIGNED"
  | "ENROLLMENT_CHANGED"
  | "SESSION_CREATED"
  | "SESSION_ACTIVATED"
  | "SESSION_QR_REGENERATED"
  | "SESSION_CLOSED"
  | "SESSION_CANCELLED";

export interface UserProfileDoc {
  uid: string;
  nombreCompleto: string;
  email: string;
  documento: string;
  rol: RolUsuario;
  especialidad: string | null;
  activo: boolean;
  creadoEn: Timestamp;
  actualizadoEn: Timestamp;
}

export interface GroupDoc {
  groupId: string;
  codigoFicha: string;
  nombre: string;
  descripcion: string | null;
  estado: EstadoGrupo;
  instructorUids: string[];
  creadoEn: Timestamp;
  actualizadoEn: Timestamp;
}

export interface EnrollmentDoc {
  enrollmentId: string;
  groupId: string;
  aprendizUid: string;
  estado: EstadoInscripcion;
  fechaInscripcion: Timestamp;
  actualizadoEn: Timestamp;
}

export interface SessionDoc {
  sessionId: string;
  groupId: string;
  instructorUid: string;
  titulo: string;
  descripcion: string | null;
  inicioProgramado: Timestamp;
  finProgramado: Timestamp;
  estado: EstadoSesion;
  qrToken: string | null;
  duracionMinutos: number;
  qrExpiresAt: Timestamp | null;
  creadaEn: Timestamp;
  actualizadoEn: Timestamp;
  cerradaEn: Timestamp | null;
}

export interface AttendanceDoc {
  attendanceId: string;
  sessionId: string;
  groupId: string;
  aprendizUid: string;
  aprendizNombre: string;
  aprendizDocumento: string;
  qrTokenUsado: string;
  estado: "PRESENTE";
  registradoEn: Timestamp;
}

export interface QrPayloadV1 {
  v: 1;
  sessionId: string;
  groupId: string;
  qrToken: string;
}

export interface CreateUserInput {
  nombreCompleto: string;
  email: string;
  documento: string;
  passwordTemporal: string;
  rol: RolUsuario;
  especialidad?: string | null;
}

export interface UpdateUserInput {
  targetUid: string;
  nombreCompleto?: string;
  documento?: string;
  rol?: RolUsuario;
  especialidad?: string | null;
  activo?: boolean;
}

export interface CreateGroupInput {
  codigoFicha: string;
  nombre: string;
  descripcion?: string | null;
  instructorUids?: string[];
}

export interface UpdateGroupInput {
  groupId: string;
  codigoFicha?: string;
  nombre?: string;
  descripcion?: string | null;
  estado?: EstadoGrupo;
}

export interface AssignInstructorsInput {
  groupId: string;
  instructorUids: string[];
}

export interface UpsertEnrollmentInput {
  groupId: string;
  aprendizUid: string;
  estado: EstadoInscripcion;
}

export interface CreateSessionInput {
  groupId: string;
  instructorUid?: string;
  titulo: string;
  descripcion?: string | null;
  inicioProgramadoMillis: number;
  finProgramadoMillis: number;
  duracionMinutos?: number;
  iniciarAhora?: boolean;
}

export interface RegenerateQrInput {
  sessionId: string;
  duracionMinutos?: number;
}

export interface TransitionSessionInput {
  sessionId: string;
  nuevoEstado: EstadoSesion;
  duracionMinutos?: number;
}

export interface RegisterAttendanceInput {
  sessionId?: string;
  groupId?: string;
  qrToken?: string;
  rawQrPayload?: string;
}

export interface LearnerAttendanceSummaryItem {
  aprendizUid: string;
  nombreCompleto: string;
  documento: string;
  estado: "PRESENTE" | "AUSENTE";
  registradoEnMillis: number | null;
}

export interface SessionAttendanceReport {
  sessionId: string;
  groupId: string;
  estadoSesion: EstadoSesion;
  totalInscritosActivos: number;
  totalPresentes: number;
  totalAusentes: number;
  porcentajeAsistencia: number | null;
  presentes: LearnerAttendanceSummaryItem[];
  ausentes: LearnerAttendanceSummaryItem[];
}
