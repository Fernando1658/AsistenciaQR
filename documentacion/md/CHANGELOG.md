# Registro de Cambios (CHANGELOG) — AsistenciaQR

Todas las modificaciones relevantes de **AsistenciaQR** se documentan siguiendo [Keep a Changelog](https://keepachangelog.com/es-ES/1.0.0/) y [Semantic Versioning](https://semver.org/lang/es/).

---

## [0.1.0] - 2026-12-03 — Semana 1: Análisis, Requisitos y Diseño Integral

### Agregado
- **Reconstrucción documental completa desde cero (`docs/`):**
  - `docs/01-analisis/`: Visión y alcance (con decisiones pendientes y alternativas), identificación de actores (3 perfiles: `ADMINISTRADOR`, `INSTRUCTOR`, `APRENDIZ`), reglas de negocio (`RN-01`–`RN-15`), SRS completo en 12 secciones (`RF-01`–`RF-28`, `RNF-01`–`RNF-20`) y 28 historias de usuario (`HU-01`–`HU-28`).
  - `docs/02-modelado/`: Catálogo de casos de uso (`CU-01`–`CU-28`), diagramas UML modulares en Draw.io (casos de uso `CU_00`–`CU_07`, actividades, secuencia y clases de dominio), modelo entidad-relación (`modelo-er.drawio`), diseño en Cloud Firestore, diccionario de datos y matriz de trazabilidad bidireccional.
  - `docs/03-arquitectura/`: Arquitectura limpia en capas (`Presentation`, `Domain`, `Data`), diagramas de componentes y despliegue, análisis de seguridad anti-suplantación QR y 5 registros de decisión arquitectónica (`ADR-001` a `ADR-005`).
  - `docs/04-diseno/`: Especificación de interfaz de usuario (`P-01`–`P-12`), guía visual Material Design 3 y prototipos wireframe SVG para los flujos de Administrador, Instructor y Aprendiz (identidad `#258d19` en Aprendiz).
  - `docs/05-pruebas/`: Plan de pruebas integral, casos de prueba críticos y matriz de cobertura inicial.
  - `docs/06-gestion/`: Cronograma de 4 semanas, matriz de riesgos, control de cambios y política de control de versiones.
  - `docs/07-manuales/`: Índice base para los manuales de usuario, técnico e instalación/despliegue (Semana 4).
- **Gestión de configuración:** Estandarización de `README.md`, `CHANGELOG.md`, `config/google-services.example.json` y flujo `dev → QA → main`.

### Reestructurado
- Se reemplazó en la rama `dev` la estructura previa preliminar (`docs/semana-1/` y `documentacion/`) por la arquitectura documental unificada de 7 carpetas (`docs/01-analisis/` a `docs/07-manuales/`) para eliminar duplicidades y reflejar el nuevo modelo de 3 roles y arquitectura limpia por capas.
