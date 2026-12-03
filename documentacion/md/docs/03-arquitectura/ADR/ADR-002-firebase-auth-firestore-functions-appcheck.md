# ADR-002: Firebase Auth, Cloud Firestore, Security Rules, Cloud Functions y App Check

- **Estado:** Aceptada (con evaluación abierta en `DP-01`/`DP-02`/`DP-03` para Semana 2)
- **Fecha:** 2026-12-03
- **Contexto:** El backend debe autenticar usuarios, almacenar entidades educativas, aplicar control RBAC, validar QR con reloj oficial del servidor y prevenir abuso.
- **Decisión:** Utilizar **Firebase BoM (`35.2.0`)** con `firebase-auth` y `firebase-firestore` + **Firestore Security Rules** declarativas (`request.time`, `request.auth`, `!exists`, `get`). Evaluar en Semana 2 la activación de **Cloud Functions** para provisión de cuentas sin cerrar la sesión del Administrador y **Firebase App Check** (Debug Provider en pruebas / Play Integrity en entrega).
- **Justificación de compatibilidad:** En Firebase BoM actual, las extensiones KTX vienen incluidas directamente en los módulos principales sin sufijo `-ktx`. El diseño de reglas consume <= 4 consultas por escritura de asistencia (límite Firestore: 10).
- **Consecuencias:** Cero administración de servidores propios; seguridad garantizada en servidor incluso si el cliente Android fuese manipulado.
