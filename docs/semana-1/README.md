# Entregables Semana 1 — Análisis y Diseño (AsistenciaQR)

Esta carpeta contiene toda la documentación de análisis, modelado, arquitectura y prototipos correspondiente a la **Semana 1** del cronograma.

## Índice de entregables

| # | Entregable | Archivo |
| :-: | :--- | :--- |
| 1 | Identificación del problema, objetivos, perfiles y supuestos | [`01-problema-y-usuarios.md`](01-problema-y-usuarios.md) |
| 2 | Requisitos funcionales (`RF-01`..`RF-22`), reglas de negocio (`RN-01`..`RN-08`) y RNF | [`02-requisitos-funcionales-y-no-funcionales.md`](02-requisitos-funcionales-y-no-funcionales.md) |
| 3 | Historias de usuario (`HU-01`..`HU-12`) con criterios Dado/Cuando/Entonces | [`03-historias-de-usuario.md`](03-historias-de-usuario.md) |
| 4 | Modelo Entidad-Relación (Mermaid + diccionario + mapeo Cloud Firestore) | [`04-modelo-entidad-relacion.md`](04-modelo-entidad-relacion.md) |
| 4b | Diagrama MER editable en Draw.io | [`diagramas/modelo-er.drawio`](diagramas/modelo-er.drawio) |
| 5 | Propuesta de arquitectura MVVM + Firebase + contrato QR | [`05-arquitectura-sistema.md`](05-arquitectura-sistema.md) |
| 6 | Prototipos de interfaces y mapa de navegación | [`06-prototipos-interfaces.md`](06-prototipos-interfaces.md) |
| 6b | Wireframes visuales SVG (Docente y Aprendiz) | [`mockups/flujo-docente.svg`](mockups/flujo-docente.svg) · [`mockups/flujo-aprendiz.svg`](mockups/flujo-aprendiz.svg) |

## Control de calidad ejecutado en Semana 1
- Coherencia verificada entre requisitos (`RF-01`..`RF-22`), historias de usuario (`HU-01`..`HU-12`) y entidades del MER (`USUARIO`, `GRUPO`, `INSCRIPCION`, `SESION_CLASE`, `ASISTENCIA`).
- Validación sintáctica de archivos XML/SVG (`.drawio` y `.svg`) y JSON de ejemplo (`config/google-services.example.json`).
- Verificación de enlaces relativos en Markdown y ausencia de credenciales reales en el repositorio.
