# Entregables Semana 1 — Análisis y Diseño (AsistenciaQR)

Esta carpeta contiene toda la documentación de especificación (SRS), casos de uso UML modulares, modelado de datos, arquitectura y prototipos correspondiente a la **Semana 1** del cronograma.

## Índice de entregables

| # | Entregable | Archivo |
| :-: | :--- | :--- |
| 0 | **SRS Maestro (IEEE 830)** — Especificación formal y matriz maestra de trazabilidad | [`00-SRS-AsistenciaQR.md`](00-SRS-AsistenciaQR.md) |
| 1 | Identificación del problema, objetivos, perfiles y supuestos | [`01-problema-y-usuarios.md`](01-problema-y-usuarios.md) |
| 2 | Requisitos funcionales (`RF-01`..`RF-22`), reglas de negocio (`RN-01`..`RN-08`) y RNF | [`02-requisitos-funcionales-y-no-funcionales.md`](02-requisitos-funcionales-y-no-funcionales.md) |
| 3 | Historias de usuario (`HU-01`..`HU-23`) con criterios Dado/Cuando/Entonces | [`03-historias-de-usuario.md`](03-historias-de-usuario.md) |
| 4 | Modelo Entidad-Relación (Mermaid + diccionario + mapeo Cloud Firestore) | [`04-modelo-entidad-relacion.md`](04-modelo-entidad-relacion.md) |
| 4b | Diagrama MER editable en Draw.io | [`diagramas/modelo-er.drawio`](../../docs/semana-1/diagramas/modelo-er.drawio) |
| 5 | Propuesta de arquitectura MVVM + Firebase + contrato QR | [`05-arquitectura-sistema.md`](05-arquitectura-sistema.md) |
| 6 | Prototipos de interfaces y mapa de navegación (`#1D4ED8` Docente / `#258d19` Aprendiz) | [`06-prototipos-interfaces.md`](06-prototipos-interfaces.md) |
| 6b | Wireframes visuales SVG (Docente y Aprendiz) | [`mockups/flujo-docente.svg`](../../docs/semana-1/mockups/flujo-docente.svg) · [`mockups/flujo-aprendiz.svg`](../../docs/semana-1/mockups/flujo-aprendiz.svg) |
| 7 | Especificación formal de Casos de Uso (`CU-01`..`CU-22`) | [`07-casos-de-uso.md`](07-casos-de-uso.md) |
| 7b | Diagramas UML de Casos de Uso divididos por módulos (Draw.io) | [`CU_00 Macro`](../../docs/semana-1/diagramas/casos-de-uso/CU_00_Macro_General_AsistenciaQR.drawio) · [`M01`](../../docs/semana-1/diagramas/casos-de-uso/CU_01_Autenticacion_y_Acceso.drawio) · [`M02`](../../docs/semana-1/diagramas/casos-de-uso/CU_02_Gestion_Grupos_y_Aprendices.drawio) · [`M03`](../../docs/semana-1/diagramas/casos-de-uso/CU_03_Sesiones_y_Generacion_QR.drawio) · [`M04`](../../docs/semana-1/diagramas/casos-de-uso/CU_04_Escaneo_QR_y_Registro_Asistencia.drawio) · [`M05`](../../docs/semana-1/diagramas/casos-de-uso/CU_05_Consulta_Historial_Asistencia.drawio) |

## Control de calidad ejecutado en Semana 1
- Coherencia verificada entre **SRS**, requisitos (`RF-01`..`RF-22`), historias de usuario (`HU-01`..`HU-23`), casos de uso (`CU-01`..`CU-22`) y entidades del MER (`USUARIO`, `GRUPO`, `INSCRIPCION`, `SESION_CLASE`, `ASISTENCIA`).
- Validación sintáctica de los 9 archivos XML/SVG (7 `.drawio` y 2 `.svg`) y JSON de ejemplo (`config/google-services.example.json`).
- Verificación de todos los enlaces relativos en Markdown y ausencia de credenciales reales en el repositorio.
