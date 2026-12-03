# ADR-004: Modelo RBAC de 3 Roles y Mitigaciones Anti-Suplantación QR

- **Estado:** Aceptada
- **Fecha:** 2026-12-03
- **Contexto:** El alcance exige gestión explícita de usuarios/roles, instructores, aprendices, grupos y administración global, además de honestidad técnica frente a los límites de los códigos QR.
- **Decisión:** Separar explícitamente tres roles (`ADMINISTRADOR`, `INSTRUCTOR`, `APRENDIZ`) y documentar que un QR estático o capturable no garantiza por sí solo presencia física. Se combinan: TTL corto (defecto 5 min), regeneración manual inmediata de `qrToken`, clave única `{sessionId}_{aprendizUid}`, validación en servidor (`request.time`, `request.auth.uid`, inscripción `ACTIVA`) y conteo en vivo visible para el instructor.
- **Consecuencias:** Evita concentrar permisos administrativos en todos los docentes y establece expectativas de seguridad realistas sin prometer infalibilidad del QR.
