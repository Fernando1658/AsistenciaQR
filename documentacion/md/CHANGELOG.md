# Registro de Cambios (CHANGELOG) — AsistenciaQR

Todas las modificaciones relevantes de **AsistenciaQR** se documentan siguiendo [Keep a Changelog](https://keepachangelog.com/es-ES/1.0.0/) y [Semantic Versioning](https://semver.org/lang/es/).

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
