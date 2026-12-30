# Registro de Cambios (CHANGELOG) — AsistenciaQR

Todas las modificaciones relevantes de **AsistenciaQR** se documentan siguiendo [Keep a Changelog](https://keepachangelog.com/es-ES/1.0.0/) y [Semantic Versioning](https://semver.org/lang/es/).

---

## [1.0.1] - 2026-12-29 — Parche de Empaquetado Release en Git

### Corregido
- **Regla `.gitignore` y variante `release` (`app/src/release/java/com/asistenciaqr/app/AppCheckInstaller.kt`):** Se acotó la regla `release/` en `.gitignore` a `/release/` y `app/release/` para incluir en control de versiones el código fuente de `AppCheckInstaller` para producción (`PlayIntegrityAppCheckProviderFactory`), garantizando compilación `assembleRelease` limpia tras clonar el repositorio.

---

## [1.0.0] - 2026-12-29 — Semana 4: Pruebas Finales, Seguridad, Manuales y Entrega Estable

### Agregado
- **Cobertura de Pruebas y JaCoCo (`app/build.gradle.kts`, `app/src/test/`):** Configuración de JaCoCo `0.8.12` con tarea `jacocoDomainReport` (`87.48%` instrucciones, `95.90%` líneas, `81.63%` clases en `Domain`) y ampliación de pruebas unitarias Android JVM a **`15/15` aprobadas** (`ValidatorsAndQrParserTest`, `UseCasesTest`, `ViewModelsTest`).
- **Informe Final QA, Auditoría de Seguridad y Trazabilidad (`docs/05-pruebas/resultados/resultados-semana-4-entrega.md`, `matriz-pruebas.md`, `trazabilidad.md`):** Regresión completa verificada (`21/21` Backend + `15/15` Android JVM + `0` errores `lintDebug` + `0` imports prohibidos `RNF-11` + `0` credenciales filtradas en Git), junto con checklist honesto de campo para pruebas dependientes de cámara física.
- **Manuales Finales y Material de Sustentación (`docs/07-manuales/`):** `manual-usuario.md`, `manual-tecnico.md`, `instalacion-despliegue.md`, `material-sustentacion.md` e índice actualizado en `docs/07-manuales/README.md`, exportados también a `documentacion/{md,word,pdf}`.
- **Artefactos Android Compilados (`v1.0.0`, `versionCode = 1`):** Generación verificada de `app-debug.apk` (`47,437,560` bytes) y `app-release-unsigned.apk` (`39,663,355` bytes).

### Corregido
- **Separación de App Check `debug`/`release` (`AppCheckInstaller.kt`, `AsistenciaQrApp.kt`):** Se aisló la inicialización de Firebase App Check en fuentes por variante (`src/debug/.../AppCheckInstaller.kt` con `DebugAppCheckProviderFactory` y `src/release/.../AppCheckInstaller.kt` con `PlayIntegrityAppCheckProviderFactory`), corrigiendo el fallo de compilación `assembleRelease` sin introducir dependencias de depuración en producción (`DEF-S4-01`).

---

## [0.3.0] - 2026-12-21 — Semana 3: Desarrollo de la Aplicación Android (Kotlin + Compose)

### Agregado
- **Proyecto Android Gradle + Hilt + Clean MVVM (`app/`, `gradle/`):** Configuración completa de compilación reproducible con Gradle Wrapper `8.11.1`, AGP `8.8.2`, Kotlin `2.1.0`, KSP `2.1.0-1.0.29`, Jetpack Compose Material 3, Navigation Compose y Dagger Hilt (`AppModules.kt`, `AsistenciaQrApp.kt`, `MainActivity.kt`, `AsistenciaQrNavGraph`).
- **Capas `Domain` pura y `Data` Firebase (`domain/`, `data/`):** Entidades de dominio (`EstadisticasAprendiz` añadida), validadores de formularios (`FormValidator`, `SessionStateMachine`, `QrPayloadParser`), casos de uso (`AuthUseCases`, `UserAndGroupUseCases`, `SessionAndQrUseCases`, `AttendanceAndStatsUseCases`), mapeadores (`FirebaseErrorMapper`, `FirestoreMappers`) y repositorios conectados a Firebase Auth + Cloud Firestore con provisión secundaria Spark (`secondary-provisioning-*`), lotes `whereIn <= 30`, bitácora `audit_logs` y Firebase App Check configurable (`DP-03`).
- **Motor QR e Interfaces por Rol (`P-01`–`P-14` en `presentation/`):**
  - **Acceso y Perfil (`P-01`, `P-02`, `P-14`):** Inicio de sesión con validación local, recuperación neutra de contraseña y edición segura de perfil con cierre de sesión protegido (`RoleGuard` y limpieza de *back stack*).
  - **Administrador (`P-03`–`P-06`, `#1E3A8A`):** Tablero con *pull-to-refresh*, gestión CRUD de usuarios/instructores/aprendices, grupos/matrículas, exportación CSV (`DP-04`) y bitácora de auditoría.
  - **Instructor (`P-07`–`P-10`, `#1D4ED8`):** Panel de grupos asignados, sesiones programadas/activas/pasadas, generador QR `ZXing Core` `#000000/#FFFFFF` con temporizador y conteo en vivo, y reportes de presentes/ausentes/porcentajes.
  - **Aprendiz (`P-11`–`P-13`, `#258d19`):** Panel verde institucional con acceso directo en 1 toque al escáner, visor `CameraX + ML Kit` (`FORMAT_QR_CODE`) con solicitud `CAMERA` just-in-time, control de linterna, pantallas de éxito/rechazo e historial personal con ausencias y porcentaje.
- **Pruebas unitarias JVM y evidencia (`app/src/test/`, `resultados-semana-3-android.md`):** `13/13` pruebas unitarias aprobadas (`ValidatorsAndQrParserTest`, `UseCasesTest`, `ViewModelsTest`), `0` violaciones `RNF-11` en `Domain` y compilación exitosa `app-debug.apk`.

### Cambiado (Compatibilidad Verificada en Compilación Real)
- **`gradle/libs.versions.toml` y `settings.gradle.kts`:** Ajuste de CameraX `1.7.0 → 1.4.2` (compatibilidad con `compileSdk = 35` y `AGP 8.8.2`), Firebase BoM `35.2.0 → 34.12.0` (compatibilidad de metadatos Kotlin `2.1.0` + KSP), incorporación de `guava:33.3.1-android` para `ListenableFuture` y espejos oficiales Maven Central en `settings.gradle.kts`.

---

## [0.2.0] - 2026-12-14 — Semana 2: Configuración e Implementación del Backend Firebase

### Agregado
- **Configuración del Proyecto Firebase (`backend/firebase.json`, `backend/.firebaserc.example`, `backend/README.md`):** Configuración de Cloud Firestore, Cloud Functions v2 (Node.js 20 + TypeScript) y Firebase Local Emulator Suite (Auth `:9099`, Firestore `:8080`, Functions `:5001`, UI `:4000`), excluyendo secretos y artefactos compilados en `.gitignore`.
- **Reglas de Seguridad e Índices Compuestos (`backend/firestore.rules`, `backend/firestore.indexes.json`):** Implementación declarativa RBAC para los 3 roles (`ADMINISTRADOR`, `INSTRUCTOR`, `APRENDIZ`) sobre las 8 colecciones (`users`, `unique_documents`, `groups`, `group_codes`, `enrollments`, `sessions`, `attendances`, `audit_logs`), optimizando el presupuesto de registro de asistencia QR a `<= 4` lecturas cacheadas (`RNF-12`, `CP-PERF-03`) y definiendo `12` índices compuestos.
- **Servicios Transaccionales y Cloud Functions v2 (`backend/functions/src/`):** Módulos tipados (`types.ts`, `validators.ts`, `services.ts`, `index.ts`) con 12 endpoints `onCall` y App Check configurable (`DP-01`, `DP-02`, `DP-03`): gestión de usuarios/roles/estados sincronizada con Firebase Auth (`RN-16`, `RN-17`), grupos con código único e inactivación lógica (`RN-03`, `RN-06`), asignación de instructores (`RN-04`), matrícula determinista de aprendices (`RN-05`), sesiones y rotación/expiración de tokens QR (`RN-07`–`RN-09`), registro atómico anti-duplicados (`RN-10`), reporte nominal de presentes/ausentes/porcentaje con particionamiento `whereIn <= 30` (`RN-11`, `RNF-22`), estadísticas globales (`RF-27`) y semilla `backend/scripts/seed-emulator.mjs`.
- **Suites de Pruebas Automatizadas y Evidencias (`backend/tests/`, `docs/05-pruebas/resultados/resultados-semana-2-backend.md`):** `21` pruebas automatizadas ejecutadas y aprobadas al `100%` (`7` unitarias de validadores, `12` de Firestore Security Rules y `2` flujos integrales E2E sobre emuladores de Auth y Firestore).
- **Documentación Técnica y Sincronización Multi-Formato (`docs/03-arquitectura/servicios-backend.md`, `documentacion/`):** Contratos completos de colecciones, reglas, endpoints y códigos `HttpsError`, actualización de `ADR-002`, `arquitectura-software.md`, `diagrama-despliegue.drawio`, `diccionario-datos.md`, `trazabilidad.md`, `matriz-pruebas.md`, `matriz-riesgos.md`, `cronograma.md`, `control-cambios.md` y regeneración en `documentacion/{md,word,pdf}`.

---

## [0.1.2] - 2026-12-07 — Semana 1: Auditoría, Validación y Reconstrucción Integral

### Corregido
- **Coherencia visual y SRS (`docs/01-analisis/requisitos/SRS.md`, `docs/04-diseno/guia-visual.md`):** Alineación del color primario del perfil Administrador a `#1E3A8A` (texto neutro `#0F172A`) y verificación matemática de contraste WCAG AA para `#258d19` (`4.28:1` con `#FFFFFF` en texto grande/bold >= 14sp; `#1B6912` sobre fondos claros).
- **Pantallas y navegación (`docs/04-diseno/interfaz-usuario.md`):** Asignación del identificador `P-14 · Mi Perfil y Seguridad` (antes nodo `PROFILE` sin código) y documentación completa de las 14 pantallas (`P-01`–`P-14`).
- **Modelos Draw.io (`modelo-er.drawio`, `clases-dominio.drawio`):** Corrección de `ADMIN` → `ADMINISTRADOR`, incorporación de `actualizadoEn` en `GRUPO` y `SESION_FORMACION`, y adición de `Inscripcion`, estados de dominio e interfaces `AuthRepository`/`GroupRepository`/`SessionRepository`.
- **Matriz RBAC (`docs/01-analisis/identificacion-actores.md`):** Eliminación de ambigüedad en matrícula de aprendices por instructores.

### Agregado y Reconstruido
- **Análisis y Reglas (`SRS.md`, `reglas-negocio.md`, `historias-usuario.md`):** Incorporación de `RN-16` (anti-autobloqueo Admin), `RN-17` (conservación lógica de usuarios), `RN-18` (validación online obligatoria QR), `RNF-21`–`RNF-24`, detalle de integración `DP-01` en `RF-05`/`RF-06`/`RF-09` y ampliación del glosario a 15 términos.
- **Modelado y Datos (`catalogo-casos-uso.md`, `modelo-datos.md`, `diccionario-datos.md`, `trazabilidad.md`):** Fichas completas de los 30 casos de uso (`CU-01`–`CU-28`, `CU-04b`, `CU-21b`), justificación NoSQL y estrategia de consultas con lotes `whereIn <= 30`, colecciones índice de unicidad (`unique_documents`, `group_codes`), diccionario completo con validaciones/relaciones/ejemplos, y matriz de trazabilidad hasta diseño/componentes/pruebas incluyendo `RNF-01`–`RNF-24`.
- **Arquitectura y ADRs (`arquitectura-software.md`, `ADR-001`–`ADR-005`):** Matriz de seguridad por colección, flujo extremo a extremo, compatibilidad verificada de dependencias (`Firebase BoM 35.2.0`, `CameraX 1.7.0`, `ML Kit 17.3.0`, `ZXing Core 3.5.3`) y reconstrucción completa de los 5 ADRs.
- **Prototipos UI (`flujo-acceso-perfil-formularios.svg`):** Nuevo wireframe SVG para `P-02`, `P-08 Formulario`, `P-14` y estados transversales (`Loading`, `Empty`, `Error`, `Permiso cámara`).
- **Pruebas y Riesgos (`plan-pruebas.md`, `casos-prueba-criticos.md`, `matriz-pruebas.md`, `matriz-riesgos.md`):** Plan de pruebas de 7 niveles (incluyendo Interfaz, Compatibilidad y Rendimiento), entorno/responsabilidades/evidencias, catálogo ampliado de casos planificados (`CP-AUTH`, `CP-USR`, `CP-INS`, `CP-APR`, `CP-ENR`, `CP-GRP`, `CP-SES`, `CP-QR`, `CP-SCAN`, `CP-ATT`, `CP-REP`, `CP-ADM`, `CP-SEC`, `CP-UI`, `CP-COMP`, `CP-PERF`) y matriz de 10 riesgos con nivel, responsable y estado.
- **Gestión (`control-cambios.md`, `control-versiones.md`, `cronograma.md`):** Registro `CC-002` y regularización de historial `0.1.1`/`0.1.2`.

---

## [0.1.1] - 2026-12-03 — Exportación Multi-Formato Documental

### Agregado
- Exportación inicial de la documentación de Semana 1 hacia `documentacion/` en formatos Markdown (`md/`), Word (`word/`) y PDF (`pdf/`). *(Regularizado retrospectivamente desde el commit `7bb7fe3`)*.

---

## [0.1.0] - 2026-12-03 — Semana 1: Análisis, Requisitos y Diseño Integral

### Agregado
- **Reconstrucción documental completa desde cero (`docs/`):**
  - `docs/01-analisis/`: Visión y alcance (`DP-01`–`DP-05`), identificación de actores (`ADMINISTRADOR`, `INSTRUCTOR`, `APRENDIZ`), reglas de negocio (`RN-01`–`RN-15`), SRS (`RF-01`–`RF-28`, `RNF-01`–`RNF-20`) y 28 historias de usuario (`HU-01`–`HU-28`).
  - `docs/02-modelado/`: Catálogo de casos de uso, diagramas UML modulares en Draw.io, modelo ER, diseño Firestore, diccionario y trazabilidad.
  - `docs/03-arquitectura/`: Arquitectura limpia MVVM (`Presentation`, `Domain`, `Data`), diagramas y 5 ADRs.
  - `docs/04-diseno/`: Guía visual, diseño UI y prototipos SVG para Administrador, Instructor y Aprendiz.
  - `docs/05-pruebas/` y `docs/06-gestion/`: Plan de pruebas inicial, casos críticos, cronograma, riesgos, control de cambios y versiones.
  - `docs/07-manuales/`: Índice base para manuales de Semana 4.
