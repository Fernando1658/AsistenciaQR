# Matriz de Riesgos — AsistenciaQR

> **Archivo:** `docs/06-gestion/matriz-riesgos.md`  
> **Versión:** `0.1.2` (Semana 1 — Gestión Auditada)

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
| **R-02** | Cierre de la sesión del Administrador si crea usuarios Auth en cliente con `createUserWithEmailAndPassword`. | Técnico | Alta | Medio | **Alto** | Resolver `DP-01` al inicio de Semana 2: Cloud Function con Admin SDK (Blaze) o instancia secundaria de `FirebaseApp` / flujo de activación controlada (Spark). | Desarrollador Backend | Abierto (`DP-01`) |
| **R-03** | Alcance de 3 roles + reportes + auditoría exceda el tiempo disponible en Semana 3. | Operativo / Gestión | Media | Alto | **Alto** | Priorización MoSCoW (`Must` primero), arquitectura modular por capas y componentes Compose reutilizables. *Contingencia:* postergar `Could` (`RF-28` avanzada / CSV `DP-04`) tras aprobación formal. | Líder Técnico / PM | En monitoreo |
| **R-04** | Pérdida o inestabilidad de conectividad Wi-Fi/datos en el aula durante el escaneo QR. | Conectividad | Media | Alto | **Alto** | Payloads compactos JSON v1, bloqueo de doble envío (`isLoading`), mensajes claros sin confirmar falsos positivos (`RN-14`, `RN-18`). *Contingencia:* el instructor extiende/regenera QR al restablecer red. | Desarrollador Android | En monitoreo |
| **R-05** | Exposición accidental de `google-services.json`, API keys o keystores en GitHub. | Seguridad | Baja | Crítico | **Alto** | `.gitignore` estricto desde Semana 1, plantilla `config/google-services.example.json` y revisión `git diff` antes de cada commit (`RN-15`). *Contingencia:* revocar credenciales en Firebase Console y rotar claves. | Config. y Versiones | Mitigado (preventivo) |
| **R-06** | Eliminación accidental o pérdida de historial de asistencias al inactivar grupos o usuarios. | Pérdida de Información | Media | Crítico | **Alto** | Desactivación lógica obligatoria (`activo = false`, `estado = INACTIVO`), prohibición `allow delete` en Firestore Rules (`RN-06`, `RN-12`, `RN-17`) y respaldos antes de editar documentos/ramas. | Arquitecto / Backend | Mitigado en diseño |
| **R-07** | Condición de carrera o límites de Firestore (`whereIn > 30` o duplicidad en `documento`/`codigoFicha`). | Integración | Media | Alto | **Alto** | Colecciones índice deterministas (`unique_documents`, `group_codes`) con `WriteBatch` (`RN-03`) y particionamiento de `whereIn` en lotes `<= 30` (`RNF-22`). | Desarrollador Backend/Android | Mitigado en diseño |
| **R-08** | Incompatibilidad de versión entre CameraX (`1.7.0`), ML Kit (`17.3.0`), Firebase BoM (`35.2.0`) y `minSdk 24`. | Integración / Técnico | Baja | Alto | **Medio** | Compatibilidad verificada desde Semana 1 (`jvmTarget = 11`, `minSdk 24 >= 23` requerido por ML Kit, sin artefactos `-ktx`). *Contingencia:* fijar catálogo en `libs.versions.toml`. | Desarrollador Android | Mitigado en diseño |
| **R-09** | Falla de lectura QR en dispositivos de gama baja o aulas con poca iluminación / reflejo de proyector. | Operativo | Media | Medio | **Medio** | QR de alto contraste `#000000` sobre `#FFFFFF` (`RNF-16`), control de linterna en `P-12`, modelo ML Kit *bundled* (`ADR-003`) y pruebas obligatorias en dispositivo físico. | QA / Android | Abierto (Semana 3–4) |
| **R-10** | Divergencia entre documentación de Semana 1 y código implementado en Semanas 2–4. | Operativo / Calidad | Media | Medio | **Medio** | Sincronización obligatoria de `trazabilidad.md`, `CHANGELOG.md` y `control-cambios.md` como criterio de entrada en `QA` (`R-06` de calidad). | QA / Documentador | En monitoreo |
