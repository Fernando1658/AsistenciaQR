# Casos de Prueba Críticos (Diseño Inicial) — AsistenciaQR

> **Archivo:** `docs/05-pruebas/casos-prueba/casos-prueba-criticos.md`  
> **Versión:** `0.1.0` (Semana 1 — Diseño QA)

---

## 1. Validación de Registro de Asistencia y QR (`RF-20`, `RF-21`)

| ID | Escenario | Precondición | Resultado Esperado | Regla |
| :--- | :--- | :--- | :--- | :---: |
| `CP-ATT-01` | Registro válido exitoso | Aprendiz activo inscrito, sesión `ACTIVA`, QR v1 vigente, sin asistencia previa | Crea `attendances/{sessionId}_{uid}` con `serverTimestamp()` y muestra confirmación `#258d19` | `RN-05`, `RN-08`, `RN-10` |
| `CP-ATT-02` | Bloqueo de registro duplicado | Aprendiz ya registró asistencia en la sesión | Rechaza escritura (`!exists`) y muestra *"Ya registraste tu asistencia en esta sesión"* | `RN-10` |
| `CP-ATT-03` | Código QR vencido | `request.time > session.qrExpiresAt` | Rechaza escritura y muestra *"El código QR ha expirado"* | `RN-08` |
| `CP-ATT-04` | Código QR regenerado/reemplazado | Instructor regeneró QR; aprendiz escanea captura del token previo | Rechaza escritura (`qrTokenUsado != session.qrToken`) | `RN-09` |
| `CP-ATT-05` | Sesión cerrada o cancelada | Sesión en estado `CERRADA` o `CANCELADA` | Rechaza escritura (`estado != ACTIVA`) | `RN-07` |
| `CP-ATT-06` | Aprendiz no inscrito en el grupo | Aprendiz sin `INSCRIPCION` o con estado `INACTIVA` | Rechaza escritura (`RN-05`) | `RN-05` |
| `CP-ATT-07` | QR ajeno o formato inválido | QR externo o JSON corrupto | Parser rechaza localmente sin llamar a Firestore ni lanzar excepción | `RN-14` |

## 2. Seguridad y Control RBAC (`RF-04`, `RF-05`, `RF-08`, `RF-22`, `RF-26`)

| ID | Escenario | Operación intentada | Resultado Esperado | Regla |
| :--- | :--- | :--- | :--- | :---: |
| `CP-SEC-01` | Usuario deshabilitado | Login o escritura con `activo = false` | Sesión cerrada/rechazada por Security Rules | `RN-02` |
| `CP-SEC-02` | Escalación de privilegios | Aprendiz o Instructor intenta modificar su `rol` a `ADMINISTRADOR` | Denegado (`PERMISSION_DENIED`) en Firestore Rules | `RN-01` |
| `CP-SEC-03` | Instructor ajeno al grupo | Instructor intenta abrir sesión en un grupo no asignado | Denegado por `RN-04` en Firestore Rules | `RN-04` |
| `CP-SEC-04` | Aprendiz consulta grupo ajeno | Lectura directa de grupo o inscritos sin matrícula activa | Denegado en Firestore Rules | `RN-05` |
| `CP-SEC-05` | Aprendiz lee asistencias de terceros | Consulta a `attendances` con `aprendizUid != auth.uid` | Denegado (`RNF-18`) | `RN-01` |
| `CP-SEC-06` | Modificación de asistencia o auditoría | Aprendiz intenta editar/borrar asistencia o `audit_logs` | Denegado (`RN-12`) | `RN-12` |
