import { getApps, initializeApp } from "firebase-admin/app";
import { getAuth } from "firebase-admin/auth";
import { getFirestore } from "firebase-admin/firestore";
import { CallableOptions, onCall } from "firebase-functions/v2/https";
import {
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
} from "./services";
import {
  AssignInstructorsInput,
  CreateGroupInput,
  CreateSessionInput,
  CreateUserInput,
  RegenerateQrInput,
  RegisterAttendanceInput,
  TransitionSessionInput,
  UpdateGroupInput,
  UpdateUserInput,
  UpsertEnrollmentInput,
} from "./types";

if (getApps().length === 0) {
  initializeApp();
}

const auth = getAuth();
const db = getFirestore();

/**
 * DP-03: App Check preparado para produccion (ENFORCE_APP_CHECK=true) sin bloquear emulador local.
 */
const callableOptions: CallableOptions = {
  enforceAppCheck: process.env.ENFORCE_APP_CHECK === "true",
};

export const adminCreateUser = onCall<CreateUserInput>(callableOptions, async (request) =>
  createUserAccount(db, auth, request.auth?.uid, request.data)
);

export const adminUpdateUser = onCall<UpdateUserInput>(callableOptions, async (request) =>
  updateUserAccount(db, auth, request.auth?.uid, request.data)
);

export const adminCreateGroup = onCall<CreateGroupInput>(callableOptions, async (request) =>
  createGroupWithUniqueCode(db, request.auth?.uid, request.data)
);

export const adminUpdateGroup = onCall<UpdateGroupInput>(callableOptions, async (request) =>
  updateGroupAndStatus(db, request.auth?.uid, request.data)
);

export const adminAssignGroupInstructors = onCall<AssignInstructorsInput>(
  callableOptions,
  async (request) => assignInstructorsToGroup(db, request.auth?.uid, request.data)
);

export const adminUpsertEnrollment = onCall<UpsertEnrollmentInput>(
  callableOptions,
  async (request) => upsertLearnerEnrollmentHandler(request.auth?.uid, request.data)
);

async function upsertLearnerEnrollmentHandler(
  callerUid: string | undefined,
  data: UpsertEnrollmentInput
) {
  const { upsertLearnerEnrollment } = await import("./services");
  return upsertLearnerEnrollment(db, callerUid, data);
}

export const createSession = onCall<CreateSessionInput>(callableOptions, async (request) =>
  createTrainingSession(db, request.auth?.uid, request.data)
);

export const regenerateSessionQr = onCall<RegenerateQrInput>(callableOptions, async (request) =>
  regenerateSessionQrToken(db, request.auth?.uid, request.data)
);

export const transitionSessionState = onCall<TransitionSessionInput>(
  callableOptions,
  async (request) => changeSessionState(db, request.auth?.uid, request.data)
);

export const registerAttendance = onCall<RegisterAttendanceInput>(
  callableOptions,
  async (request) => registerQrAttendance(db, request.auth?.uid, request.data)
);

export const sessionAttendanceReport = onCall<{ sessionId: string }>(
  callableOptions,
  async (request) => getSessionAttendanceReport(db, request.auth?.uid, request.data?.sessionId)
);

export const adminDashboardStats = onCall(callableOptions, async (request) =>
  getAdminDashboardStats(db, request.auth?.uid)
);

export * from "./types";
export * from "./validators";
export * from "./services";
