# Informe de Resultados de Pruebas — Semana 2 (Backend Firebase y Security Rules)

> **Archivo:** `docs/05-pruebas/resultados/resultados-semana-2-backend.md`  
> **Versión:** `0.2.0` (Semana 2 — Ejecución Verificada en Firebase Local Emulator Suite)  
> **Fecha de ejecución:** `2026-12-14`  
> **Suites ejecutadas:** [`backend/tests/validators.unit.test.mjs`](../../../backend/tests/validators.unit.test.mjs) · [`backend/tests/firestore.rules.test.mjs`](../../../backend/tests/firestore.rules.test.mjs) · [`backend/tests/backend.services.test.mjs`](../../../backend/tests/backend.services.test.mjs)

---

## 1. Entorno Real de Ejecución

| Componente | Versión / Configuración Verificada |
| :--- | :--- |
| **Sistema Operativo** | Windows 10/11 x64 |
| **Node.js / npm** | `v24.21.0` / `11.19.0` |
| **Java Runtime (Emuladores)** | Microsoft Build of OpenJDK `21.0.13.1+2-LTS` (64-Bit Server VM) |
| **Firebase CLI / Emuladores** | `firebase-tools 15.0.0` (`cloud-firestore-emulator v1.22.0`, Auth Emulator `:9099`, Firestore Emulator `:8080`) |
| **Compilador TypeScript** | `typescript 5.7.3` (`npm run build` en `backend/functions` con `0` errores) |
| **Comando ejecutado** | `npm test` en `backend/tests` + verificación de semilla `seed-emulator.mjs` |

---

## 2. Resumen Ejecutivo de Ejecución

| Suite | Tipo de Prueba | Total | Aprobadas | Fallidas | Duración Real | Resultado |
| :--- | :--- | :---: | :---: | :---: | :---: | :---: |
| `validators.unit.test.mjs` | Unitaria pura (Validadores, QR v1, Estados, Ausencias, `whereIn <= 30`) | `7` | `7` | `0` | `852.9 ms` | **APROBADO (100%)** |
| `firestore.rules.test.mjs` | Seguridad y RBAC en servidor (`@firebase/rules-unit-testing`) | `12` | `12` | `0` | `~8.4 s` | **APROBADO (100%)** |
| `backend.services.test.mjs` | Integración E2E de servicios (`firebase-admin` + Auth & Firestore Emulators) | `2` | `2` | `0` | `~7.6 s` | **APROBADO (100%)** |
| **Total Semana 2** | **Backend Integral (Compilación + Unitarias + Rules + Integración)** | **`21`** | **`21`** | **`0`** | **`16.82 s`** | **APROBADO (100%)** |

---

## 3. Detalle de Casos Ejecutados y Evidencia Verificada

### 3.1. Pruebas Unitarias de Validaciones y Reglas de Negocio (`validators.unit.test.mjs`)

| ID Prueba | Casos / Reglas Cubiertas | Descripción Verificada | Estado |
| :--- | :--- | :--- | :---: |
| `UNIT-VAL-01` | `RN-03`, `RN-14`, `CP-AUTH-02` | Normalización y validación estricta de `nombreCompleto`, `email`, `documento` y `codigoFicha` | Aprobado (`4.06 ms`) |
| `UNIT-VAL-02` | `RN-08`, `CP-SES-01` | Validación de coherencia horaria (`fin > inicio`) y rango entero `duracionMinutos` en `[1..60]` | Aprobado (`0.88 ms`) |
| `UNIT-VAL-03` | `RN-07`, `CP-SES-03`, `CP-SES-04` | Máquina de estados de sesión (`PROGRAMADA → ACTIVA/CANCELADA`, `ACTIVA → CERRADA/CANCELADA`, bloqueo de reapertura) | Aprobado (`0.39 ms`) |
| `UNIT-VAL-04` | `RN-16`, `CP-USR-02` | Protección contra auto-desactivación o auto-degradación de rol del Administrador | Aprobado (`0.75 ms`) |
| `UNIT-VAL-05` | `RF-20`, `CP-ATT-07` | Parser de payload JSON QR v1 y rechazo inmediato de URLs externas, JSON corrupto o versiones incompatibles | Aprobado (`2.81 ms`) |
| `UNIT-VAL-06` | `RN-11`, `RF-24`, `CP-REP-03` | Cálculo exacto de presentes (`7`), ausentes nominales (`3`), porcentaje (`70.0%`) y control de división por `0` (`null`) | Aprobado (`0.95 ms`) |
| `UNIT-VAL-07` | `RNF-22`, `CP-GRP-03` | Particionamiento automático de consultas `whereIn` en lotes de máximo `30` IDs sin duplicados | Aprobado (`0.59 ms`) |

### 3.2. Pruebas de Reglas de Seguridad en Cloud Firestore (`firestore.rules.test.mjs`)

| Caso(s) Cubierto(s) | Escenario Evaluado contra Firestore Emulator | Estado |
| :--- | :--- | :---: |
| `CP-ATT-01`, `CP-PERF-03` | Aprendiz activo con matrícula `ACTIVA` registra asistencia válida con QR vigente consumiendo `<= 4` lecturas `get()`/`exists()` | Aprobado |
| `CP-ATT-02` | Bloqueo estricto de doble registro en la misma sesión (`!exists` + `allow update: if false`) | Aprobado |
| `CP-ATT-03` | Rechazo en servidor cuando `request.time > session.qrExpiresAt` (`RN-08`) | Aprobado |
| `CP-ATT-04`, `CP-QR-03` | Regeneración de `qrToken` por el instructor invalida instantáneamente capturas del token previo (`RN-09`) | Aprobado |
| `CP-ATT-05` | Rechazo de registro de asistencia sobre sesiones en estado `CERRADA` o `PROGRAMADA` | Aprobado |
| `CP-ATT-06`, `CP-ENR-01`, `CP-ENR-02` | Rechazo de aprendiz no inscrito, prohibición de matricular un `INSTRUCTOR` como aprendiz y bloqueo tras pasar matrícula a `INACTIVA` | Aprobado |
| `CP-AUTH-05`, `CP-SEC-01`, `CP-SEC-02` | Cuenta `activo = false` bloqueada para escrituras, edición propia segura de `nombreCompleto` y bloqueo de auto-escalación a `ADMINISTRADOR` | Aprobado |
| `CP-INS-01`, `CP-GRP-01`, `RN-03` | Reserva atómica y rechazo de duplicados en `unique_documents/{documento}` y `group_codes/{codigoFicha}` | Aprobado |
| `CP-GRP-04`, `CP-SEC-03`, `CP-SEC-04` | Instructor ajeno denegado, bloqueo de nuevas sesiones en grupo `INACTIVO` (`RN-06`) y privacidad de grupos frente a aprendices no inscritos | Aprobado |
| `CP-SES-01`, `CP-SES-03`, `RN-07` | Rechazo de TTL fuera de `1..60`, exigencia de `cerradaEn` al cerrar e imposibilidad de reabrir sesiones cerradas | Aprobado |
| `CP-REP-01`, `CP-SEC-05`, `CP-SEC-06` | Consulta de historial propio del aprendiz, bloqueo de lectura de asistencias de terceros (`RNF-18`) e inmutabilidad de `attendances` y `audit_logs` | Aprobado |
| `CP-USR-01`, `CP-USR-02`, `CP-ADM-03`, `RN-17` | Gestión administrativa con registro de auditoría inmutable, bloqueo de auto-desactivación Admin (`RN-16`) y prohibición de borrado físico | Aprobado |

### 3.3. Pruebas de Integración de Servicios Backend (`backend.services.test.mjs`)

| ID Prueba | Flujo Extremo a Extremo Validado (Auth Emulator + Firestore Emulator) | Estado |
| :--- | :--- | :---: |
| `SVC-INT-01` | Alta de usuarios en Auth + Custom Claims + Firestore (`createUserAccount`), rechazo transaccional de `documento` y `email` duplicados, rotación de `unique_documents` al actualizar documento y bloqueo `RN-16` en `updateUserAccount` | Aprobado |
| `SVC-INT-02` | Creación de grupo con código único → asignación de instructor → matrícula de aprendices → creación de sesión `ACTIVA` → regeneración de QR e invalidación de token viejo → rechazo de aprendiz externo → asistencia válida → rechazo de duplicado → rechazo por expiración temporal → cierre de sesión y bloqueo de reapertura → reporte nominal (`50.0%`, 1 presente / 1 ausente) → inactivación lógica del grupo preservando reporte histórico → métricas globales del tablero Admin (`getAdminDashboardStats`) | Aprobado |

---

## 4. Incidencias Detectadas y Resueltas durante las Pruebas

1. **Requisito de Java Runtime en `firebase-tools 15.0.0`:** La ejecución inicial con JDK 17 fue rechazada por `firebase-tools 15`, que exige **JDK 21+**. Se aprovisionó localmente OpenJDK `21.0.13.1+2-LTS` en el directorio de usuario `.jdks`, habilitando la ejecución completa de Cloud Firestore Emulator.
2. **Aislamiento secuencial entre suites sobre `singleProjectMode`:** Al ejecutar `node --test` con concurrencia por defecto entre `firestore.rules.test.mjs` y `backend.services.test.mjs`, el `clearFirestore()` del ciclo `beforeEach` de reglas limpiaba la base mientras corría la suite de servicios. Se configuró `--test-concurrency=1` en `backend/tests/package.json`, logrando ejecución determinista y 100% reproducible (`21/21` aprobadas).

---

## 5. Pruebas Pendientes para Semanas 3 y 4

Quedan programadas conforme al cronograma oficial las pruebas dependientes de la interfaz móvil Android y hardware físico:
- **Semana 3:** Integración cliente Android (`Presentation`/`Domain`/`Data`), navegación con `RoleGuard`, cámara `CameraX + ML Kit` (`CP-SCAN-01`, `CP-SCAN-02`) y generación visual `ZXing Core` (`CP-QR-01`, `CP-QR-02`).
- **Semana 4:** Accesibilidad Compose (`CP-UI-01`..`CP-UI-03`), compatibilidad API 24–35 (`CP-COMP-01`, `CP-COMP-02`), latencia en dispositivo físico (`CP-PERF-01`, `CP-PERF-02`) y pruebas integrales de regresión previa a `v1.0.0`.
