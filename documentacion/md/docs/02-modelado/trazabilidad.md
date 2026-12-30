# Matriz Maestra de Trazabilidad — AsistenciaQR

> **Archivo:** `docs/02-modelado/trazabilidad.md`  
> **Versión:** `1.0.0` (Semana 4 — Trazabilidad Integral Verificada de Requisitos, Implementación, Pruebas y Manuales)  
> **Alcance `v1.0.0`:** Requisito (`RF`/`RNF`) → Historia de Usuario (`HU`) → Caso de Uso (`CU`) → Reglas de Negocio (`RN`) → Diseño UI (`P-01`..`P-14`) → Implementación Real (`backend/` + `app/`) → Colecciones → Casos de Prueba (`CP-*`).

---

## 1. Trazabilidad Funcional Completa (`RF-01` a `RF-28`)

| Bloque | RF | HU | CU | Reglas | Diseño UI | Implementación Verificada (`backend/` y `app/`) | Colecciones | Casos de Prueba |
| :---: | :---: | :---: | :---: | :--- | :---: | :--- | :--- | :--- |
| **4.1** | `RF-01` | `HU-01` | `CU-01` | `RN-14`, `RN-15` | `P-01` | `LoginScreen` → `AuthViewModel` → `SignInUseCase` → `AuthRepository` | `users` | `CP-AUTH-01`, `CP-AUTH-02` |
| **4.1** | `RF-02` | `HU-02` | `CU-02` | `RN-14` | `P-02` | `ForgotPasswordScreen` → `AuthViewModel` → `SendPasswordResetUseCase` | `Firebase Auth` | `CP-AUTH-03` |
| **4.1** | `RF-03` | `HU-03` | `CU-03` | `RN-14` | `P-03`, `P-07`, `P-11`, `P-14` | `TopBar` / `ProfileScreen` → `SignOutUseCase` → `AuthRepository` | `Firebase Auth` | `CP-AUTH-04` |
| **4.1** | `RF-04` | `HU-04` | `CU-04`, `CU-04b` | `RN-01`, `RN-02` | `P-01`, `P-14` | `RoleGuard` / `ProfileScreen` → `ValidateCurrentUserUseCase` / `UpdateOwnProfileUseCase` | `users` | `CP-AUTH-05`, `CP-SEC-01`, `CP-SEC-02` |
| **4.1** | `RF-05` | `HU-05` | `CU-05` | `RN-01`–`RN-03`, `RN-12`, `RN-16`, `RN-17` | `P-04` | `AdminUsersScreen` → `AdminUsersViewModel` → `ManageUserRoleAndStatusUseCase` | `users`, `unique_documents`, `audit_logs` | `CP-USR-01`, `CP-USR-02`, `CP-SEC-02` |
| **4.2** | `RF-06` | `HU-06` | `CU-06` | `RN-01`, `RN-03` | `P-04` | `UserFormDialog` → `CreateUserUseCase` → `UserRepository` | `users`, `unique_documents` | `CP-INS-01` |
| **4.2** | `RF-07` | `HU-07` | `CU-07` | `RN-01`, `RN-03` | `P-04`, `P-14` | `AdminUsersScreen` → `SearchAndUpdateUserUseCase` | `users`, `unique_documents` | `CP-INS-02` |
| **4.2** | `RF-08` | `HU-08` | `CU-08` | `RN-01`, `RN-04` | `P-05`, `P-07` | `GroupDetailScreen` → `AssignInstructorsToGroupUseCase` | `groups`, `sessions` | `CP-GRP-02`, `CP-SEC-03` |
| **4.3** | `RF-09` | `HU-09` | `CU-09` | `RN-01`, `RN-03` | `P-04` | `UserFormDialog` → `CreateUserUseCase` | `users`, `unique_documents` | `CP-APR-01` |
| **4.3** | `RF-10` | `HU-10` | `CU-10` | `RN-01`, `RN-03`, `RN-17` | `P-04`, `P-07`, `P-14` | `UsersViewModel` → `SearchLearnersUseCase` / `UpdateUserUseCase` | `users` | `CP-APR-02` |
| **4.3** | `RF-11` | `HU-11` | `CU-11` | `RN-01`, `RN-05` | `P-05` | `GroupMembersScreen` → `ManageEnrollmentUseCase` | `enrollments` | `CP-ENR-01`, `CP-ENR-02` |
| **4.4** | `RF-12` | `HU-12` | `CU-12` | `RN-01`, `RN-03`, `RN-14` | `P-05` | `GroupsViewModel` → `CreateGroupUseCase` → `GroupRepository` | `groups`, `group_codes` | `CP-GRP-01` |
| **4.4** | `RF-13` | `HU-13` | `CU-13` | `RN-01`, `RN-04`, `RN-05` | `P-05`, `P-07`, `P-11` | `GroupsScreen` → `GetAuthorizedGroupsUseCase` | `groups`, `enrollments`, `users` | `CP-GRP-03`, `CP-SEC-04` |
| **4.4** | `RF-14` | `HU-14` | `CU-14` | `RN-01`, `RN-03`, `RN-06`, `RN-12` | `P-05` | `GroupsViewModel` → `UpdateGroupAndStatusUseCase` | `groups`, `group_codes`, `audit_logs` | `CP-GRP-04` |
| **4.5** | `RF-15` | `HU-15` | `CU-15` | `RN-04`, `RN-06`, `RN-07`, `RN-08` | `P-08` | `SessionFormScreen` → `CreateSessionUseCase` → `SessionRepository` | `sessions` | `CP-SES-01`, `CP-SEC-03` |
| **4.5** | `RF-16` | `HU-16` | `CU-16` | `RN-01`, `RN-04`, `RN-05` | `P-07`, `P-08`, `P-11` | `SessionsScreen` → `ObserveSessionsByRoleUseCase` | `sessions` | `CP-SES-02` |
| **4.5** | `RF-17` | `HU-17` | `CU-17` | `RN-04`, `RN-07`, `RN-12` | `P-08`, `P-09` | `SessionViewModel` → `TransitionSessionStateUseCase` | `sessions`, `audit_logs` | `CP-SES-03`, `CP-SES-04` |
| **4.6** | `RF-18` | `HU-18` | `CU-18` | `RN-07`, `RN-08`, `RN-13` | `P-09` | `QrDisplayScreen` → `QrGenerator` (ZXing) + `ObserveSessionUseCase` | `sessions` | `CP-QR-01`, `CP-QR-02` |
| **4.6** | `RF-19` | `HU-19` | `CU-19` | `RN-08`, `RN-09`, `RN-13` | `P-09` | `QrDisplayViewModel` → `RegenerateSessionQrUseCase` | `sessions` | `CP-QR-03` |
| **4.7** | `RF-20` | `HU-20` | `CU-20` | `RN-14` | `P-12` | `QrScannerScreen` → `QrAnalyzer` (CameraX+ML Kit) + `QrPayloadParser` | Hardware cámara | `CP-SCAN-01`, `CP-SCAN-02` |
| **4.7** | `RF-21` | `HU-21` | `CU-21`, `CU-21b` | `RN-02`, `RN-05`, `RN-07`–`RN-10`, `RN-12`–`RN-14`, `RN-18` | `P-12` | `QrScannerViewModel` → `RegisterAttendanceUseCase` → `AttendanceRepository` | `sessions`, `enrollments`, `attendances` | `CP-ATT-01`..`CP-ATT-07` |
| **4.8** | `RF-22` | `HU-22` | `CU-22` | `RN-01` | `P-10`, `P-13` | `HistoryViewModel` → `GetLearnerAttendanceHistoryUseCase` | `attendances` | `CP-REP-01`, `CP-SEC-05` |
| **4.8** | `RF-23` | `HU-23` | `CU-23` | `RN-01`, `RN-04` | `P-09`, `P-10` | `SessionReportScreen` → `ObserveSessionAttendanceUseCase` | `attendances`, `sessions` | `CP-REP-02` |
| **4.8** | `RF-24` | `HU-24` | `CU-24` | `RN-11` | `P-10`, `P-11`, `P-13` | `CalculateAttendanceStatsUseCase` | `attendances`, `enrollments`, `sessions` | `CP-REP-03` |
| **4.8** | `RF-25` | `HU-25` | `CU-25` | `RN-01`, `RN-11` | `P-06`, `P-10` | `ReportsViewModel` → `GenerateGroupReportUseCase` | `attendances`, `groups`, `sessions` | `CP-REP-04` |
| **4.9** | `RF-26` | `HU-26` | `CU-26` | `RN-01` | `P-06` | `AdminRecordsScreen` → `QueryGlobalRecordsUseCase` | `groups`, `sessions`, `attendances` | `CP-ADM-01`, `CP-SEC-06` |
| **4.9** | `RF-27` | `HU-27` | `CU-27` | `RN-01`, `RN-14` | `P-03` | `AdminDashboardViewModel` → `GetGlobalDashboardStatsUseCase` | `users`, `groups`, `sessions`, `attendances` | `CP-ADM-02` |
| **4.9** | `RF-28` | `HU-28` | `CU-28` | `RN-01`, `RN-12` | `P-06` | `AuditScreen` → `ObserveAuditLogsUseCase` | `audit_logs` | `CP-ADM-03`, `CP-SEC-06` |

---

## 2. Trazabilidad de Requisitos No Funcionales (`RNF-01` a `RNF-24`)

| RNF | Categoría | Decisión / Artefacto de Diseño Asociado | Caso de Prueba / Verificación |
| :--- | :--- | :--- | :--- |
| `RNF-01`, `RNF-02` | Rendimiento | `ADR-003` (CameraX+ML Kit), `LazyColumn`, `modelo-datos.md` | `CP-PERF-01`, `CP-PERF-02` |
| `RNF-03`–`RNF-05`, `RNF-18` | Seguridad / Privacidad | `ADR-002`, `ADR-004`, `.gitignore`, Firestore Security Rules | `CP-SEC-01`..`CP-SEC-06` |
| `RNF-06`, `RNF-07`, `RNF-15`, `RNF-16` | Usabilidad / Accesibilidad | `guia-visual.md` (Material 3, contraste, `48dp`, QR `#000000`/`#FFFFFF`) | `CP-UI-01`, `CP-UI-02` |
| `RNF-08`, `RNF-23` | Compatibilidad | `diagrama-despliegue.drawio` (API 24–35), `guia-visual.md` (`imePadding`, `fontScale`) | `CP-COMP-01`, `CP-COMP-02` |
| `RNF-09`, `RNF-13`, `RNF-14`, `RNF-24` | Disponibilidad / Confiabilidad | Claves deterministas, bloqueo doble envío, validación online (`RN-18`) | `CP-ATT-02`, `CP-ATT-07`, `CP-UI-03` |
| `RNF-10`, `RNF-11`, `RNF-19`–`RNF-21` | Mantenibilidad / Verificabilidad | `ADR-001`, `ADR-005` (Clean MVVM + Hilt), Kotlin puro en `Domain` | `CP-REP-03` + Suite JVM `Domain` |
| `RNF-12`, `RNF-22` | Escalabilidad | Presupuesto `<= 4` `get()` en Rules, particionamiento `whereIn <= 30` | `CP-PERF-03`, `CP-GRP-03` |
| `RNF-17` | Privacidad Cámara | Solicitud `CAMERA` just-in-time sin almacenar imágenes | `CP-SCAN-01`, `CP-SCAN-02` |

---

## 3. Verificación de Integridad de Cobertura (Cierre Semana 4 — `v1.0.0`)

| Criterio de Auditoría | Resultado Verificado |
| :--- | :--- |
| Requisitos funcionales sin Historia de Usuario | **0** (`RF-01`..`RF-28` ↔ `HU-01`..`HU-28`) |
| Historias de Usuario sin Requisito asociado | **0** |
| Casos de Uso sin Requisito relacionado | **0** (`CU-01`..`CU-28`, `CU-04b`, `CU-21b` trazados a `RF-*`) |
| Pantallas UI implementadas vs diseño (`P-01`..`P-14`) | **14/14** pantallas implementadas en Compose (`app/src/main/java/com/asistenciaqr/app/presentation/`) |
| Imports prohibidos en `Domain` (`android.*` / `firebase.*`, `RNF-11`) | **0** (verificado mediante análisis estático `git grep` sobre `domain/`) |
| Colecciones de datos sin reglas de seguridad implementadas | **0** (`8/8` colecciones protegidas y probadas en `backend/firestore.rules`) |
| Cobertura JaCoCo de la capa `Domain` | **87.48%** instrucciones (`2607/2980`) · **95.9%** líneas (`351/366`) · **81.63%** clases (`40/49`) |
| Regresión automatizada aprobada (`v1.0.0`) | **`21/21`** Backend (Firebase Emulator) + **`15/15`** Android JVM (`0` fallos) + `lintDebug` (`0` errores) |
| Manuales y material de entrega (`docs/07-manuales/`) | **4/4** generados (`manual-usuario.md`, `manual-tecnico.md`, `instalacion-despliegue.md`, `material-sustentacion.md`) |
