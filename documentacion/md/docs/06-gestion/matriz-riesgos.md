# Matriz de Riesgos — AsistenciaQR

> **Archivo:** `docs/06-gestion/matriz-riesgos.md`  
> **Versión:** `0.1.0` (Semana 1 — Gestión)

| ID | Riesgo | Categoría | Prob. | Imp. | Mitigación preventiva | Plan de contingencia |
| :--- | :--- | :--- | :---: | :---: | :--- | :--- |
| **R-01** | Reenvío de foto del código QR a aprendices ausentes (suplantación) | Seguridad | Alta | Alto | TTL corto (defecto 5 min), botón de regeneración instantánea, clave única por cuenta, conteo en vivo visible en aula (`RN-13`). | Cerrar sesión y regenerar QR; revisión manual de presentes vs aula por el instructor. |
| **R-02** | Cierre de sesión del Administrador al crear otra cuenta con `createUserWithEmailAndPassword` en cliente | Técnico | Alta | Medio | Evaluar Cloud Function con Admin SDK (`DP-01`) o instancia secundaria de `FirebaseApp` / activación controlada. | Pre-registro en Firestore + flujo de invitación/auto-registro controlado en plan Spark. |
| **R-03** | Alcance de 3 roles + reportes exceda el tiempo de Semana 3 | Gestión | Media | Alto | Arquitectura modular por capas, priorización MoSCoW (`Must` primero) y reutilización de componentes Compose. | Postergar mejoras `Could` (`RF-28`, exportación CSV) tras aprobación explícita de cambio. |
| **R-04** | Inestabilidad o falta de internet en aula al escanear QR | Operativo | Media | Alto | Payloads compactos, tiempos de espera controlados, bloqueo de doble envío y mensajes claros de reintento (`RN-14`). | El instructor puede extender vigencia o regenerar brevemente el QR cuando vuelva la red. |
| **R-05** | Exposición accidental de `google-services.json` o claves en Git | Seguridad | Baja | Crítico | `.gitignore` estricto desde Semana 1, plantilla `config/google-services.example.json` y revisión `git status` previa a cada commit. | Revocar inmediatamente la API key / regenerar credenciales en Firebase Console y limpiar historial. |
| **R-06** | Divergencia entre documentación y código implementado | Calidad | Media | Medio | Sincronización continua por hitos y verificación obligatoria antes de mover ramas a `QA` y `main`. | Bloquear merge a `main` hasta alinear `SRS`, modelos y `trazabilidad.md`. |
