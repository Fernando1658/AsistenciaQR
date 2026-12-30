# Matriz de Cobertura de Pruebas — AsistenciaQR

> **Archivo:** `docs/05-pruebas/matriz-pruebas.md`  
> **Versión:** `1.0.0` (Semana 4 — Regresión Backend + Android JVM/JaCoCo/Lint Verificada; Checklist de Campo Documentado sin Dispositivo Físico)  
> **Evidencias de ejecución:** [`resultados-semana-2-backend.md`](resultados/resultados-semana-2-backend.md) · [`resultados-semana-3-android.md`](resultados/resultados-semana-3-android.md) · [`resultados-semana-4-entrega.md`](resultados/resultados-semana-4-entrega.md)

---

## 1. Cobertura de Requisitos Funcionales (`RF-01` a `RF-28`)

| RF | Caso(s) de Prueba | Tipo | Nivel | Estado Final Verificado (`v1.0.0`) |
| :---: | :--- | :--- | :--- | :--- |
| `RF-01` | `CP-AUTH-01`, `CP-AUTH-02` | Funcional / Validación | Unitaria + UI + Integración | **Aprobado automatizado** (`AuthUseCases`, `AuthViewModel`, Emulator); checklist E2E en dispositivo real |
| `RF-02` | `CP-AUTH-03` | Funcional | Integración / UI | **Aprobado automatizado** (`SendPasswordResetUseCase`, `AuthViewModel` + UI `P-02`) |
| `RF-03` | `CP-AUTH-04` | Funcional / Seguridad | UI / Integración | **Aprobado automatizado** (`AuthViewModel.signOut` + `RoleGuard` + limpieza de *back stack*) |
| `RF-04` | `CP-AUTH-05`, `CP-SEC-01`, `CP-SEC-02` | Funcional / Seguridad | Rules + Integración | **Aprobado automatizado** (`firestore.rules.test.mjs` + `UpdateOwnProfileUseCase` + `P-14`) |
| `RF-05` | `CP-USR-01`, `CP-USR-02`, `CP-SEC-02` | Funcional / Seguridad | Unitaria + Rules + Servicios | **Aprobado automatizado** (`UNIT-VAL-04`, Rules, `SVC-INT-01`, `AdminViewModel`) |
| `RF-06` | `CP-INS-01` | Funcional / Integridad | Rules + Servicios | **Aprobado automatizado** (`firestore.rules.test.mjs`, `SVC-INT-01`, `UserAndGroupUseCases`) |
| `RF-07` | `CP-INS-02` | Funcional | Servicios + UI | **Aprobado automatizado** (`SVC-INT-01`, `UpdateUserByAdminUseCase`, `P-04`/`P-14`) |
| `RF-08` | `CP-GRP-02`, `CP-SEC-03` | Funcional / Seguridad | Rules + Servicios | **Aprobado automatizado** (`firestore.rules.test.mjs`, `SVC-INT-02`, `AssignInstructorsToGroupUseCase`) |
| `RF-09` | `CP-APR-01` | Funcional / Validación | Unitaria + Servicios | **Aprobado automatizado** (`UNIT-VAL-01`, `SVC-INT-01`/`02`, `CreateUserUseCase`) |
| `RF-10` | `CP-APR-02` | Funcional / Seguridad | Rules + UI | **Aprobado automatizado** (RBAC Rules + `SearchUsersUseCase` + UI `P-04`/`P-07`) |
| `RF-11` | `CP-ENR-01`, `CP-ENR-02` | Integridad / Negocio | Rules + Servicios | **Aprobado automatizado** (`firestore.rules.test.mjs`, `SVC-INT-02`, `EnrollLearnerUseCase`) |
| `RF-12` | `CP-GRP-01` | Funcional / Integridad | Unitaria + Rules + Servicios | **Aprobado automatizado** (`UNIT-VAL-01`, Rules, `SVC-INT-02`, `AdminViewModel`) |
| `RF-13` | `CP-GRP-03`, `CP-SEC-04` | Funcional / Seguridad | Unitaria + Rules | **Aprobado automatizado** (`UNIT-VAL-07` `whereIn<=30`, `CP-SEC-04`, `LearnerViewModel`) |
| `RF-14` | `CP-GRP-04` | Funcional / Integridad | Rules + Servicios | **Aprobado automatizado** (`firestore.rules.test.mjs`, `SVC-INT-02`, `ToggleGroupStatusUseCase`) |
| `RF-15` | `CP-SES-01`, `CP-SEC-03` | Funcional / Validación | Unitaria + Rules + Servicios | **Aprobado automatizado** (`UNIT-VAL-02`, Rules, `SVC-INT-02`, `SessionAndQrUseCases`) |
| `RF-16` | `CP-SES-02` | Funcional | Índices + UI | **Aprobado en estructura e índices** (`12` índices + `InstructorViewModel` / `LearnerViewModel`) |
| `RF-17` | `CP-SES-03`, `CP-SES-04` | Funcional / Estados | Unitaria + Rules + Servicios | **Aprobado automatizado** (`UNIT-VAL-03`, Rules, `SVC-INT-02`, `SessionStateMachine`) |
| `RF-18` | `CP-QR-01`, `CP-QR-02` | Funcional / Accesibilidad | Servicios + UI | **Aprobado automatizado en dominio/backend** (`SVC-INT-02`, `QrGenerator` ZXing); inspección visual en hardware en checklist |
| `RF-19` | `CP-QR-03` | Funcional / Seguridad | Rules + Servicios | **Aprobado automatizado** (`firestore.rules.test.mjs`, `SVC-INT-02`, `RegenerateSessionQrUseCase`) |
| `RF-20` | `CP-SCAN-01`, `CP-SCAN-02` | Usabilidad / Privacidad | UI / Dispositivo físico | **Código integrado (`CameraX + ML Kit` + `Manifest` `CAMERA`)**; lectura real con cámara en checklist físico (sin dispositivo Android conectado) |
| `RF-21` | `CP-ATT-01` .. `CP-ATT-07` | Integración / Negocio / Seguridad | Unitaria + Rules + Servicios | **Aprobado automatizado** (`CP-ATT-01`..`07`, `SVC-INT-02`, `RegisterAttendanceUseCase`, `LearnerViewModel`) |
| `RF-22` | `CP-REP-01`, `CP-SEC-05` | Funcional / Privacidad | Rules + Integración | **Aprobado automatizado** (`firestore.rules.test.mjs`, `LearnerViewModel`, `P-13`) |
| `RF-23` | `CP-REP-02` | Funcional / Tiempo Real | Servicios + UI | **Aprobado automatizado** (`SVC-INT-02`, `ObserveSessionAttendanceUseCase`, `InstructorViewModel`) |
| `RF-24` | `CP-REP-03` | Funcional / Cálculo | Unitaria JVM (`Domain`) | **Aprobado automatizado** (`UNIT-VAL-06` Backend + `CalculateAttendanceStatsUseCase` Android) |
| `RF-25` | `CP-REP-04` | Funcional / Validación | Unitaria + UI | **Aprobado automatizado** (`validarRangoFechas`, `calculateForGroup`, `InstructorViewModel`) |
| `RF-26` | `CP-ADM-01`, `CP-SEC-06` | Funcional / Seguridad | Rules + Integración | **Aprobado automatizado** (`firestore.rules.test.mjs` Admin global + `AdminViewModel`) |
| `RF-27` | `CP-ADM-02` | Funcional | Servicios + UI | **Aprobado automatizado** (`getAdminDashboardStats` `SVC-INT-02` + `AdminViewModel` `P-03`) |
| `RF-28` | `CP-ADM-03`, `CP-SEC-06` | Funcional / Auditoría | Rules + Servicios | **Aprobado automatizado** (`firestore.rules.test.mjs`, `SVC-INT-01`/`02`, `audit_logs` inmutable) |

---

## 2. Cobertura de Requisitos No Funcionales (`RNF-01` a `RNF-24`)

| RNF | Caso(s) / Verificación Asociada | Tipo | Estado Final Verificado (`v1.0.0`) |
| :--- | :--- | :--- | :--- |
| `RNF-01`, `RNF-02` | `CP-PERF-01`, `CP-PERF-02` | Rendimiento móvil | Código optimizado (`LazyColumn`, `ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST`); medición cronometrada en hardware real en checklist |
| `RNF-12`, `RNF-22` | `CP-PERF-03` (`<= 4` lecturas Rules), `UNIT-VAL-07` (`whereIn <= 30`) | Escalabilidad Firestore | **Aprobado en Backend (regresión Semana 4 `21/21`)** |
| `RNF-03`–`RNF-05`, `RNF-18` | `CP-SEC-01`..`CP-SEC-06` + Auditoría `.gitignore`/`git grep`/`lintDebug` + `allowBackup="false"` | Seguridad / Privacidad | **Aprobado automatizado** (`0` secretos en Git, `0` errores Lint, APKs `debug` y `release-unsigned` generados) |
| `RNF-06`, `RNF-07`, `RNF-15`, `RNF-16` | `CP-UI-01`, `CP-UI-02`, `CP-QR-01` | Usabilidad / Accesibilidad | **Verificado en código Compose** (`minHeight = 48dp`, `contentDescription`, `#258d19`, `#000000/#FFFFFF`); inspección Accessibility Scanner en checklist |
| `RNF-08`, `RNF-23` | `CP-COMP-01`, `CP-COMP-02` | Compatibilidad Android | **Compilado (`minSdk 24`, `targetSdk 35`, `compileSdk 35`)** + `imePadding`; pruebas en APIs físicas/emuladores en checklist |
| `RNF-09`, `RNF-13`, `RNF-14`, `RNF-24` | `CP-ATT-02`, `CP-ATT-07`, `CP-UI-03`, claves deterministas | Confiabilidad | **Aprobado automatizado** en Backend, `Domain` y `ViewModels` (`isLoading`, validación online `RN-18`) |
| `RNF-10`, `RNF-11`, `RNF-19`–`RNF-21` | Backend `21/21` + Android JVM `15/15` + JaCoCo `Domain` (`87.48%` instr., `95.9%` líneas) + `0` imports prohibidos en `Domain` | Mantenibilidad / Verificabilidad | **Aprobado (100% cumplimiento `>= 80%` `Domain`)** |
| `RNF-17` | `CP-SCAN-01`, `CP-SCAN-02` | Privacidad Cámara | Implementado (`CAMERA` *just-in-time*, análisis en memoria sin guardar fotos); prueba con hardware en checklist |
