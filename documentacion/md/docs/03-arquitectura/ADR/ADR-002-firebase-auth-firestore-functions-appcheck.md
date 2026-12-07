# ADR-002: Firebase Auth, Cloud Firestore, Security Rules, Cloud Functions y App Check

- **Estado:** Aceptada *(con cierre operativo de `DP-01`, `DP-02`, `DP-03` al inicio de Semana 2)*
- **Fecha:** `2026-12-03` *(Revisado `2026-12-07`)*
- **Alcance:** Backend BaaS, autorización RBAC, consistencia temporal y seguridad en servidor

## 1. Contexto
El proyecto requiere autenticación segura, almacenamiento en tiempo real de usuarios, grupos, matrículas, sesiones y asistencias, además de validación estricta en servidor del reloj oficial, expiración QR, pertenencia al grupo y unicidad sin depender de la integridad del dispositivo Android. Adicionalmente debe considerarse la viabilidad económica (plan gratuito Spark vs plan Blaze) y la ausencia de servidor backend propio administrado.

## 2. Opciones Evaluadas

| Opción | Ventajas | Desventajas / Riesgos |
| :--- | :--- | :--- |
| **A) Firebase Auth + Cloud Firestore + Security Rules declarativas (+ evaluación opcional de Functions/App Check)** | Cero servidores propios; tiempo real nativo (`SnapshotListener`); `request.time` y `!exists` en Security Rules validan QR sin costo extra de Functions; compatible con plan Spark en el núcleo MVP. | Sin Admin SDK en cliente, crear usuarios Auth para terceros desde el panel Admin requiere Cloud Function (`DP-01` Alt A) o flujo de pre-registro/instancia secundaria (`DP-01` Alt B). |
| **B) Backend REST propio (Node/Spring + PostgreSQL)** | Control total SQL y `UNIQUE` nativos. | Exige desplegar, asegurar y mantener servidor/hosting externo, aumentando el riesgo del cronograma de 4 semanas y saliéndose de la referencia Firebase. |
| **C) Realtime Database en lugar de Firestore** | Baja latencia básica. | Consultas compuestas e indexadas mucho más limitadas para filtros por grupo, instructor, aprendiz y rangos de fechas. |

## 3. Decisión
1. Adoptar **Firebase Android BoM (`35.2.0`)** con los módulos principales **`firebase-auth`** y **`firebase-firestore`** (sin sufijo `-ktx`, eliminado oficialmente desde BoM `34.0.0+`).
2. Imponer la barra de seguridad obligatoria en **Firestore Security Rules**:
   - Verificación RBAC (`ADMINISTRADOR`, `INSTRUCTOR`, `APRENDIZ`) y `activo == true`.
   - Validación de sesión `ACTIVA`, `qrTokenUsado == session.qrToken`, `request.time <= session.qrExpiresAt`, matrícula `ACTIVA` y `!exists(attendances/{sessionId}_{uid})`.
   - Presupuesto máximo de **4 llamadas `get()`/`exists()`** por registro de asistencia (límite oficial: 10).
3. Evaluar al inicio de Semana 2:
   - **`DP-01`:** Provisión de cuentas Auth por Administrador (Cloud Function Admin SDK vs instancia secundaria / pre-registro en Spark).
   - **`DP-02`:** Mantener Security Rules como barrera obligatoria y evaluar Cloud Function transaccional si se habilita Blaze.
   - **`DP-03`:** Habilitar **Firebase App Check** (Debug Provider en pruebas/emulador y Play Integrity en entrega).

## 4. Consecuencias e Impacto
- **Positivas:** Seguridad garantizada en servidor incluso ante APK modificado; respuesta en tiempo real en el monitor del instructor (`P-09`).
- **Riesgos residuales:** Si el proyecto permanece en plan Spark sin Cloud Functions, `DP-01` debe resolverse mediante instancia secundaria controlada de `FirebaseApp` o flujo de activación por el propio usuario para no cerrar la sesión del Administrador (`R-02`).
