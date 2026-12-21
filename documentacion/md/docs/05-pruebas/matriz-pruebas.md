# Matriz de Cobertura de Pruebas — AsistenciaQR

> **Archivo:** `docs/05-pruebas/matriz-pruebas.md`  
> **Versión:** `0.3.0` (Semana 3 — Backend + Capa Domain/ViewModel Android Verificados; Pruebas E2E en dispositivo en Semana 4)  
> **Evidencias de ejecución:** [`resultados-semana-2-backend.md`](resultados/resultados-semana-2-backend.md) · [`resultados-semana-3-android.md`](resultados/resultados-semana-3-android.md)

---

## 1. Cobertura de Requisitos Funcionales (`RF-01` a `RF-28`)

| RF | Caso(s) de Prueba | Tipo | Nivel | Estado Actual (Cierre Semana 2) |
| :---: | :--- | :--- | :--- | :---: |
| `RF-01` | `CP-AUTH-01`, `CP-AUTH-02` | Funcional / Validación | Unitaria + UI + Integración | **Aprobado en JVM (`SignInUseCase`, `AuthViewModel`)**; E2E en dispositivo Semana 4 |
| `RF-02` | `CP-AUTH-03` | Funcional | Integración / UI | **Implementado (`ForgotPasswordScreen` / `AuthViewModel`)**; E2E en dispositivo Semana 4 |
| `RF-03` | `CP-AUTH-04` | Funcional / Seguridad | UI / Integración | **Aprobado en JVM (`AuthViewModel.signOut`) + `RoleGuard` Compose**; E2E Semana 4 |
| `RF-04` | `CP-AUTH-05`, `CP-SEC-01`, `CP-SEC-02` | Funcional / Seguridad | Rules + Integración | **Aprobado en Backend** (`firestore.rules.test.mjs`); UI Semana 3 |
| `RF-05` | `CP-USR-01`, `CP-USR-02`, `CP-SEC-02` | Funcional / Seguridad | Unitaria + Rules + Servicios | **Aprobado en Backend** (`UNIT-VAL-04`, Rules, `SVC-INT-01`) |
| `RF-06` | `CP-INS-01` | Funcional / Integridad | Rules + Servicios | **Aprobado en Backend** (`firestore.rules.test.mjs`, `SVC-INT-01`) |
| `RF-07` | `CP-INS-02` | Funcional | Servicios + UI | **Aprobado en Backend** (`SVC-INT-01`); UI Semana 3 |
| `RF-08` | `CP-GRP-02`, `CP-SEC-03` | Funcional / Seguridad | Rules + Servicios | **Aprobado en Backend** (`firestore.rules.test.mjs`, `SVC-INT-02`) |
| `RF-09` | `CP-APR-01` | Funcional / Validación | Unitaria + Servicios | **Aprobado en Backend** (`UNIT-VAL-01`, `SVC-INT-01`, `SVC-INT-02`) |
| `RF-10` | `CP-APR-02` | Funcional / Seguridad | Rules + UI | **Aprobado en Backend** (RBAC Rules); UI Semana 3 |
| `RF-11` | `CP-ENR-01`, `CP-ENR-02` | Integridad / Negocio | Rules + Servicios | **Aprobado en Backend** (`firestore.rules.test.mjs`, `SVC-INT-02`) |
| `RF-12` | `CP-GRP-01` | Funcional / Integridad | Unitaria + Rules + Servicios | **Aprobado en Backend** (`UNIT-VAL-01`, Rules, `SVC-INT-02`) |
| `RF-13` | `CP-GRP-03`, `CP-SEC-04` | Funcional / Seguridad | Unitaria + Rules | **Aprobado en Backend** (`UNIT-VAL-07`, `CP-SEC-04`); UI Semana 3 |
| `RF-14` | `CP-GRP-04` | Funcional / Integridad | Rules + Servicios | **Aprobado en Backend** (`firestore.rules.test.mjs`, `SVC-INT-02`) |
| `RF-15` | `CP-SES-01`, `CP-SEC-03` | Funcional / Validación | Unitaria + Rules + Servicios | **Aprobado en Backend** (`UNIT-VAL-02`, Rules, `SVC-INT-02`) |
| `RF-16` | `CP-SES-02` | Funcional | Índices + UI | Índices configurados; UI Semana 3 |
| `RF-17` | `CP-SES-03`, `CP-SES-04` | Funcional / Estados | Unitaria + Rules + Servicios | **Aprobado en Backend** (`UNIT-VAL-03`, Rules, `SVC-INT-02`) |
| `RF-18` | `CP-QR-01`, `CP-QR-02` | Funcional / Accesibilidad | Servicios + UI | Emisión token aprobada (`SVC-INT-02`); Bitmap UI Semana 3 |
| `RF-19` | `CP-QR-03` | Funcional / Seguridad | Rules + Servicios | **Aprobado en Backend** (`firestore.rules.test.mjs`, `SVC-INT-02`) |
| `RF-20` | `CP-SCAN-01`, `CP-SCAN-02` | Usabilidad / Privacidad | UI / Dispositivo físico | Planificado (Semanas 3–4) |
| `RF-21` | `CP-ATT-01` .. `CP-ATT-07` | Integración / Negocio / Seguridad | Unitaria + Rules + Servicios | **Aprobado en Backend** (`CP-ATT-01`..`07`, `SVC-INT-02`); UI Semana 3 |
| `RF-22` | `CP-REP-01`, `CP-SEC-05` | Funcional / Privacidad | Rules + Integración | **Aprobado en Backend** (`firestore.rules.test.mjs`); UI Semana 3 |
| `RF-23` | `CP-REP-02` | Funcional / Tiempo Real | Servicios + UI | Consulta nominal aprobada (`SVC-INT-02`); Snapshot UI Semana 3 |
| `RF-24` | `CP-REP-03` | Funcional / Cálculo | Unitaria JVM (`Domain`) | **Aprobado en Backend (`UNIT-VAL-06`) y Android JVM (`UseCasesTest`)** |
| `RF-25` | `CP-REP-04` | Funcional / Validación | Unitaria + UI | **Aprobado en JVM (`validarRangoFechas`, `calculateForGroup`)**; UI E2E Semana 4 |
| `RF-26` | `CP-ADM-01`, `CP-SEC-06` | Funcional / Seguridad | Rules + Integración | **Aprobado en Backend** (acceso global Admin en Rules); UI Semana 3 |
| `RF-27` | `CP-ADM-02` | Funcional | Servicios + UI | **Aprobado en Backend** (`getAdminDashboardStats` en `SVC-INT-02`); UI Semana 3 |
| `RF-28` | `CP-ADM-03`, `CP-SEC-06` | Funcional / Auditoría | Rules + Servicios | **Aprobado en Backend** (`firestore.rules.test.mjs`, `SVC-INT-01`/`02`) |

---

## 2. Cobertura de Requisitos No Funcionales (`RNF-01` a `RNF-24`)

| RNF | Caso(s) / Verificación Asociada | Tipo | Estado Actual (Cierre Semana 2) |
| :--- | :--- | :--- | :---: |
| `RNF-01`, `RNF-02` | `CP-PERF-01`, `CP-PERF-02` | Rendimiento móvil | Planificado (Semana 4) |
| `RNF-12`, `RNF-22` | `CP-PERF-03` (`<= 4` lecturas Rules), `UNIT-VAL-07` (`whereIn <= 30`) | Escalabilidad Firestore | **Aprobado en Backend (Semana 2)** |
| `RNF-03`–`RNF-05`, `RNF-18` | `CP-SEC-01`..`CP-SEC-06` + Auditoría `.gitignore` sin secretos | Seguridad / Privacidad | **Aprobado en Backend (Semana 2)**; verificación APK en Semana 4 |
| `RNF-06`, `RNF-07`, `RNF-15`, `RNF-16` | `CP-UI-01`, `CP-UI-02`, `CP-QR-01` | Usabilidad / Accesibilidad | Planificado (Semanas 3–4) |
| `RNF-08`, `RNF-23` | `CP-COMP-01`, `CP-COMP-02` | Compatibilidad Android | Planificado (Semanas 3–4) |
| `RNF-09`, `RNF-13`, `RNF-14`, `RNF-24` | `CP-ATT-02`, `CP-ATT-07`, claves deterministas | Confiabilidad | **Idempotencia e integridad aprobadas en Backend**; UI `isLoading` en Semana 3 |
| `RNF-10`, `RNF-11`, `RNF-19`–`RNF-21` | Suites automatizadas backend (`21/21`) + Android JVM (`13/13`) + análisis `0` imports `android.*`/`firebase.*` en `Domain` | Mantenibilidad / Verificabilidad | **Backend (`v0.2.0`) y JVM Android (`v0.3.0`) aprobados**; cobertura JaCoCo en Semana 4 |
| `RNF-17` | `CP-SCAN-01`, `CP-SCAN-02` | Privacidad Cámara | Planificado (Semanas 3–4) |
