# Matriz de Riesgos — AsistenciaQR

> **Archivo:** `docs/06-gestion/matriz-riesgos.md`  
> **Versión:** `1.0.0` (Semana 4 — Evaluación de Riesgos al Cierre del MVP)

---

## 1. Criterio de Nivel de Riesgo
- **Crítico:** Impacto Crítico o Probabilidad Alta × Impacto Alto en seguridad/integridad.
- **Alto:** Probabilidad Alta × Impacto Medio o Probabilidad Media × Impacto Alto.
- **Medio:** Combinaciones intermedias sin compromiso irreversible de seguridad.
- **Bajo:** Probabilidad Baja × Impacto Bajo/Medio.

---

## 2. Registro de Riesgos (`R-01` a `R-10`)

| ID | Descripción del Riesgo | Categoría | Prob. | Impacto | Nivel de Riesgo | Estrategia de Mitigación y Contingencia | Responsable | Estado |
| :--- | :--- | :--- | :---: | :---: | :---: | :--- | :--- | :--- |
| **R-01** | Reenvío de fotografía del código QR a aprendices ausentes dentro de la ventana de vigencia (suplantación de asistencia). | Seguridad | Alta | Alto | **Crítico** | TTL corto (defecto `5` min), botón de regeneración inmediata (`RF-19`), clave única `{sessionId}_{uid}`, conteo en vivo visible en aula (`RN-13`) y evaluación de App Check (`DP-03`). *Contingencia:* regenerar token y contrastar lista vs presentes físicos. | Arquitecto / Backend | En monitoreo |
| **R-02** | Cierre de la sesión del Administrador si crea usuarios Auth en cliente con `createUserWithEmailAndPassword`. | Técnico | Alta | Medio | **Alto** | Resuelto en Semana 2 (`DP-01`): Cloud Function `adminCreateUser` con Admin SDK (Blaze) + diseño de instancia secundaria nombrada de `FirebaseApp` para plan Spark. | Desarrollador Backend | Mitigado (`v0.2.0`) |
| **R-03** | Alcance de 3 roles + reportes + auditoría exceda el tiempo disponible en Semana 3–4. | Operativo / Gestión | Baja | Alto | **Medio** | Mitigado al cierre `v1.0.0`: los 3 roles (`P-01`–`P-14`), reportes, exportación CSV y auditoría quedaron implementados, compilados y cubiertos por pruebas automatizadas sin recortar el núcleo `Must`. | Líder Técnico / PM | Mitigado (`v1.0.0`) |
| **R-04** | Pérdida o inestabilidad de conectividad Wi-Fi/datos en el aula durante el escaneo QR. | Conectividad | Media | Alto | **Alto** | Payloads compactos JSON v1, bloqueo de doble envío (`isLoading`), mensajes claros sin confirmar falsos positivos (`RN-14`, `RN-18`). *Contingencia:* el instructor extiende/regenera QR al restablecer red. | Desarrollador Android | En monitoreo |
| **R-05** | Exposición accidental de `google-services.json`, API keys o keystores en GitHub. | Seguridad | Baja | Crítico | **Alto** | `.gitignore` estricto desde Semana 1, plantilla `config/google-services.example.json` y revisión `git diff` antes de cada commit (`RN-15`). *Contingencia:* revocar credenciales en Firebase Console y rotar claves. | Config. y Versiones | Mitigado (preventivo) |
| **R-06** | Eliminación accidental o pérdida de historial de asistencias al inactivar grupos o usuarios. | Pérdida de Información | Media | Crítico | **Alto** | Desactivación lógica obligatoria (`activo = false`, `estado = INACTIVO`) y prohibición `allow delete: if false` verificadas con pruebas automatizadas en `backend/firestore.rules` (`RN-06`, `RN-12`, `RN-17`). | Arquitecto / Backend | Mitigado y verificado (`v0.2.0`) |
| **R-07** | Condición de carrera o límites de Firestore (`whereIn > 30` o duplicidad en `documento`/`codigoFicha`). | Integración | Media | Alto | **Alto** | Colecciones índice deterministas (`unique_documents`, `group_codes`) con transacción/batch (`RN-03`) y función `chunkForWhereIn(..., 30)` verificadas con pruebas en Semana 2 (`RNF-22`). | Desarrollador Backend/Android | Mitigado y verificado (`v0.2.0`) |
| **R-08** | Incompatibilidad de versión entre CameraX, ML Kit, Firebase BoM y `compileSdk 35` / `Kotlin 2.1.0`. | Integración / Técnico | Baja | Alto | **Medio** | Ajustado y verificado en compilación real Gradle (`v0.3.0`): CameraX `1.4.2`, Firebase BoM `34.12.0`, ML Kit `17.3.0`, ZXing `3.5.3` y `guava:33.3.1-android` (`assembleDebug` OK). | Desarrollador Android | Mitigado y compilado (`v0.3.0`) |
| **R-09** | Falla de lectura QR en dispositivos de gama baja o aulas con poca iluminación / reflejo de proyector. | Operativo | Media | Medio | **Medio** | QR de alto contraste `#000000` sobre `#FFFFFF` (`RNF-16`), control de linterna en `P-12` y modelo ML Kit *bundled* (`ADR-003`) implementados. Pendiente únicamente verificación en dispositivo físico con cámara (`CP-SCAN-01`) por ausencia de hardware Android conectado en el entorno. | QA / Android | Abierto (requiere dispositivo físico) |
| **R-10** | Divergencia entre documentación de Semana 1 y código implementado en Semanas 2–4. | Operativo / Calidad | Baja | Medio | **Bajo** | Mitigado al cierre `v1.0.0`: sincronización íntegra de `trazabilidad.md`, `matriz-pruebas.md`, `CHANGELOG.md`, `control-cambios.md`, manuales (`docs/07-manuales/`) y espejos `documentacion/{md,word,pdf}`. | QA / Documentador | Mitigado (`v1.0.0`) |
