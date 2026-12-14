# ADR-002: Firebase Auth, Cloud Firestore, Security Rules, Cloud Functions y App Check

- **Estado:** Aceptada e Implementada *(cierre operativo de `DP-01`, `DP-02`, `DP-03` completado en Semana 2 — `v0.2.0`)*
- **Fecha:** `2026-12-03` *(Revisado `2026-12-07`; Implementado `2026-12-14`)*
- **Alcance:** Backend BaaS, autorización RBAC, consistencia temporal y seguridad en servidor

## 1. Contexto
El proyecto requiere autenticación segura, almacenamiento en tiempo real de usuarios, grupos, matrículas, sesiones y asistencias, además de validación estricta en servidor del reloj oficial, expiración QR, pertenencia al grupo y unicidad sin depender de la integridad del dispositivo Android. Adicionalmente debe considerarse la viabilidad económica (plan gratuito Spark vs plan Blaze) y la ausencia de servidor backend propio administrado.

## 2. Opciones Evaluadas

| Opción | Ventajas | Desventajas / Riesgos |
| :--- | :--- | :--- |
| **A) Firebase Auth + Cloud Firestore + Security Rules declarativas (+ Cloud Functions v2 y App Check configurables)** | Cero servidores propios; tiempo real nativo (`SnapshotListener`); `request.time` y `!exists` en Security Rules validan QR sin costo extra de Functions; compatible 100% con plan Spark en el núcleo MVP y escalable a Blaze con servicios transaccionales. | En plan Spark sin Cloud Functions desplegadas, crear usuarios Auth para terceros desde el panel Admin requiere instancia secundaria nombrada de `FirebaseApp`. |
| **B) Backend REST propio (Node/Spring + PostgreSQL)** | Control total SQL y `UNIQUE` nativos. | Exige desplegar, asegurar y mantener servidor/hosting externo, aumentando el riesgo del cronograma de 4 semanas y saliéndose de la referencia Firebase. |
| **C) Realtime Database en lugar de Firestore** | Baja latencia básica. | Consultas compuestas e indexadas mucho más limitadas para filtros por grupo, instructor, aprendiz y rangos de fechas. |

## 3. Decisión Consolidada en Semana 2
1. Adoptar **Firebase Android BoM (`35.2.0`)** con los módulos principales **`firebase-auth`** y **`firebase-firestore`** (sin sufijo `-ktx`, eliminado oficialmente desde BoM `34.0.0+`).
2. Imponer la barra de seguridad obligatoria en **Firestore Security Rules (`backend/firestore.rules`)**:
   - Verificación RBAC (`ADMINISTRADOR`, `INSTRUCTOR`, `APRENDIZ`) y `activo == true`.
   - Validación de sesión `ACTIVA`, `qrTokenUsado == session.qrToken`, `request.time <= session.qrExpiresAt`, matrícula `ACTIVA` y `!exists(attendances/{sessionId}_{uid})`.
   - Presupuesto optimizado mediante caché de `get()` por ruta: **4 llamadas por registro de asistencia** (`<= 4`, cumpliendo `CP-PERF-03` y `RNF-12`, límite oficial: 10).
3. Cierre definitivo de decisiones técnicas en Semana 2:
   - **`DP-01` (Provisión Auth):** Soporte dual implementado — Cloud Function `adminCreateUser` (`backend/functions/src/services.ts`) con Firebase Admin SDK + Custom Claims para plan Blaze, complementada por provisión mediante instancia secundaria nombrada de `FirebaseApp` + `WriteBatch` validado por `firestore.rules` para operación 100% gratuita en plan Spark (`R-02` mitigado).
   - **`DP-02` (Validación QR):** `backend/firestore.rules` actúa como barrera obligatoria de servidor en cualquier plan, acompañada de los 12 endpoints `onCall` v2 (`registerAttendance`, `createSession`, `regenerateSessionQr`, `sessionAttendanceReport`, etc.) para entornos Blaze.
   - **`DP-03` (App Check):** Configurado en Cloud Functions v2 mediante `enforceAppCheck: process.env.ENFORCE_APP_CHECK === "true"` (`Play Integrity` en producción / `Debug Provider` en desarrollo, desacoplado en emuladores locales).

## 4. Consecuencias e Impacto
- **Positivas:** Seguridad garantizada en servidor incluso ante cliente modificado; operación viable tanto en plan gratuito Spark como en plan Blaze; cobertura automatizada verificable localmente con Firebase Local Emulator Suite (`backend/tests/`).
- **Artefactos asociados:** [`backend/firestore.rules`](../../../backend/firestore.rules), [`backend/firestore.indexes.json`](../../../backend/firestore.indexes.json), [`backend/functions/src/`](../../../backend/functions/src/index.ts) y [`docs/03-arquitectura/servicios-backend.md`](../servicios-backend.md).
