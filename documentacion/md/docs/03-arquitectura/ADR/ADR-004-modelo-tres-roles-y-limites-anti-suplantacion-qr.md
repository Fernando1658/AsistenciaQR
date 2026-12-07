# ADR-004: Modelo RBAC de 3 Roles y Mitigaciones Anti-Suplantación QR

- **Estado:** Aceptada
- **Fecha:** `2026-12-03` *(Revisado `2026-12-07`)*
- **Alcance:** Modelo de autorización y postura realista de seguridad frente al escaneo QR

## 1. Contexto
El alcance funcional del sistema distingue claramente administración global (`4.9`), gestión de usuarios/instructores/aprendices/grupos (`4.1`–`4.4`), impartición de sesiones y proyección QR (`4.5`–`4.6`) y escaneo de asistencia personal (`4.7`). Adicionalmente, es un riesgo conocido en sistemas basados en QR que un estudiante presente fotografíe el QR y lo reenvíe a un compañero ausente.

## 2. Opciones Evaluadas

| Opción | Ventajas | Desventajas |
| :--- | :--- | :--- |
| **A) RBAC estricto de 3 roles (`ADMINISTRADOR`, `INSTRUCTOR`, `APRENDIZ`) + Controles combinados anti-suplantación** | Principio de menor privilegio; evita que cualquier docente edite usuarios globales o roles; comunica con transparencia los límites del QR. | Requiere flujo administrativo claro para crear usuarios/grupos y mantener reglas RBAC separadas por rol. |
| **B) Modelo simplificado de 2 roles (Docente=Admin y Aprendiz)** | Menor cantidad de pantallas iniciales. | Viola el alcance de administración separada (`4.9`), otorga permisos excesivos a todos los instructores y carece de segregación de funciones. |
| **C) Prometer anti-suplantación absoluta mediante GPS o biometría** | Aparente mayor rigor. | Fuera de alcance, alta tasa de falsos rechazos en interiores (GPS impreciso) y falsa sensación de seguridad ante dispositivos emulados/rooteados. |

## 3. Decisión
1. Mantener separación estricta de **3 roles** (`ADMINISTRADOR`, `INSTRUCTOR`, `APRENDIZ`) aplicados en `RoleGuard` (UI) y obligatoriamente en **Firestore Security Rules**.
2. Documentar explícitamente que **el código QR por sí solo no prueba presencia física** y aplicar defensa por capas dentro del alcance MVP:
   - TTL corto por defecto (`5` min, configurable `1..60` min) validado con `request.time`.
   - Botón de regeneración inmediata de `qrToken` en aula (`RF-19`), invalidando capturas previas al instante.
   - Vinculación estricta `request.auth.uid == aprendizUid` + matrícula `ACTIVA` + clave única `{sessionId}_{uid}`.
   - Contador y lista nominal en vivo en la pantalla del Instructor (`P-09`) para contraste visual con el aula.
   - Evaluación de **Firebase App Check** (`DP-03`) para mitigar clientes falsificados.

## 4. Consecuencias e Impacto
- **Positivas:** Segregación de responsabilidades clara, auditoría de eventos administrativos (`audit_logs`) y expectativas de seguridad técnicamente honestas.
- **Riesgos residuales:** Si un aprendiz comparte su contraseña personal o reenvía un QR antes de que expire, el instructor depende del conteo en vivo y rotación de token para detectarlo.
