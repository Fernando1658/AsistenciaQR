# Catálogo de Casos de Uso — AsistenciaQR

> **Archivo:** `docs/02-modelado/casos-uso/catalogo-casos-uso.md`  
> **Versión:** `0.1.0` (Semana 1 — Modelado)  
> **Diagramas UML asociados:** [`../diagramas-uml/`](../diagramas-uml/README.md)

---

## 1. Organización Modular de Casos de Uso (`CU-01` a `CU-28`)

| Módulo | Frontera del Sistema | Casos de Uso | Diagrama UML |
| :---: | :--- | :---: | :--- |
| **Macro** | Visión global AsistenciaQR | `M01` – `M07` | [`CU_00_Macro_General.drawio`](../../../../../docs/02-modelado/diagramas-uml/CU_00_Macro_General.drawio) |
| **M01** | Usuarios, Autenticación y Roles | `CU-01` – `CU-05` | [`CU_01_Usuarios_y_Acceso.drawio`](../../../../../docs/02-modelado/diagramas-uml/CU_01_Usuarios_y_Acceso.drawio) |
| **M02** | Instructores y Aprendices | `CU-06` – `CU-11` | [`CU_02_Instructores_y_Aprendices.drawio`](../../../../../docs/02-modelado/diagramas-uml/CU_02_Instructores_y_Aprendices.drawio) |
| **M03** | Grupos de Formación | `CU-12` – `CU-14` | [`CU_03_Grupos_Formacion.drawio`](../../../../../docs/02-modelado/diagramas-uml/CU_03_Grupos_Formacion.drawio) |
| **M04** | Sesiones y Generación de Códigos QR | `CU-15` – `CU-19` | [`CU_04_Sesiones_y_Generacion_QR.drawio`](../../../../../docs/02-modelado/diagramas-uml/CU_04_Sesiones_y_Generacion_QR.drawio) |
| **M05** | Escaneo QR y Registro de Asistencia | `CU-20` – `CU-21b` | [`CU_05_Registro_Asistencia_QR.drawio`](../../../../../docs/02-modelado/diagramas-uml/CU_05_Registro_Asistencia_QR.drawio) |
| **M06** | Consultas, Ausencias y Reportes | `CU-22` – `CU-25` | [`CU_06_Consultas_y_Reportes.drawio`](../../../../../docs/02-modelado/diagramas-uml/CU_06_Consultas_y_Reportes.drawio) |
| **M07** | Administración, Supervisión y Auditoría | `CU-26` – `CU-28` | [`CU_07_Administracion_y_Auditoria.drawio`](../../../../../docs/02-modelado/diagramas-uml/CU_07_Administracion_y_Auditoria.drawio) |

---

## 2. Especificación por Módulo

### M01 — Usuarios, Autenticación y Roles
- **CU-01 · Iniciar Sesión (`RF-01` / `HU-01`):** Actor *Usuario No Autenticado*. Valida formato local de correo/contraseña, autentica en Firebase Auth e incluye (`«include»`) **CU-04 (Validar Rol y Estado Activo)**.
- **CU-02 · Recuperar Contraseña (`RF-02` / `HU-02`):** Actor *Usuario No Autenticado*. Envía enlace de recuperación vía Firebase Auth mostrando confirmación neutra.
- **CU-03 · Cerrar Sesión (`RF-03` / `HU-03`):** Actor *Usuario Autenticado*. Cancela listeners Firestore, cierra sesión en Firebase Auth y reinicia navegación en Login.
- **CU-04 · Validar Rol, Estado Activo y Gestionar Perfil (`RF-04` / `HU-04`):** Consulta `users/{uid}`, verifica `activo == true` y permite actualizar nombre propio. Extiende (`«extend»`) **CU-04b (Rechazar Acceso Inactivo/Sin Permisos)** si falla verificación.
- **CU-05 · Administrar Usuarios y Roles (`RF-05` / `HU-05`):** Actor `ADMINISTRADOR`. Registra cuentas, asigna rol (`ADMINISTRADOR`, `INSTRUCTOR`, `APRENDIZ`) y activa/desactiva usuarios (impidiendo auto-desactivación).

### M02 — Instructores y Aprendices
- **CU-06 · Registrar Instructor (`RF-06` / `HU-06`):** Actor `ADMINISTRADOR`. Registra usuario con `rol = INSTRUCTOR`, documento único y especialidad.
- **CU-07 · Consultar y Actualizar Instructores (`RF-07` / `HU-07`):** Actores `ADMINISTRADOR` e `INSTRUCTOR` (lectura propia). Permite búsqueda y edición validada por Admin.
- **CU-08 · Asociar Instructores a Grupos y Consultar Carga (`RF-08` / `HU-08`):** Actores `ADMINISTRADOR` (asigna/desvincula) e `INSTRUCTOR` (consulta grupos y sesiones asignados).
- **CU-09 · Registrar Aprendiz (`RF-09` / `HU-09`):** Actor `ADMINISTRADOR`. Da de alta aprendiz con `rol = APRENDIZ`, documento único y correo válido.
- **CU-10 · Consultar y Actualizar Aprendices (`RF-10` / `HU-10`):** Actores `ADMINISTRADOR` (consulta/edita), `INSTRUCTOR` (consulta integrantes de sus grupos) y `APRENDIZ` (consulta propia).
- **CU-11 · Asociar y Desvincular Aprendices a Grupos (`RF-11` / `HU-11`):** Actor `ADMINISTRADOR`. Gestiona `enrollments/{groupId}_{aprendizUid}` (`ACTIVA` / `INACTIVA`).

### M03 — Grupos de Formación
- **CU-12 · Crear Grupo de Formación (`RF-12` / `HU-12`):** Actor `ADMINISTRADOR`. Crea grupo con `codigoFicha` único, nombre, descripción e instructores iniciales.
- **CU-13 · Consultar Grupos e Integrantes (`RF-13` / `HU-13`):** Actores `ADMINISTRADOR` (todos), `INSTRUCTOR` (asignados) y `APRENDIZ` (inscritos activos).
- **CU-14 · Modificar Grupo y Administrar Estado (`RF-14` / `HU-14`):** Actor `ADMINISTRADOR`. Edita datos del grupo o cambia estado `ACTIVO` ↔ `INACTIVO` preservando historial (`RN-06`).

### M04 — Sesiones y Generación de Códigos QR
- **CU-15 · Crear y Programar Sesión (`RF-15` / `HU-15`):** Actores `INSTRUCTOR` (grupos asignados) y `ADMINISTRADOR`. Registra grupo, fecha, horario, responsable y duración QR (`1..60` min) en estado `PROGRAMADA` o `ACTIVA`.
- **CU-16 · Consultar Sesiones Anteriores, Activas y Futuras (`RF-16` / `HU-16`):** Actores `ADMINISTRADOR`, `INSTRUCTOR` y `APRENDIZ` (de sus grupos). Filtra por estado y fechas.
- **CU-17 · Controlar Estado y Editar Sesión (`RF-17` / `HU-17`):** Actores `INSTRUCTOR` y `ADMINISTRADOR`. Ejecuta `PROGRAMADA → ACTIVA` (incluye `CU-18`), edita datos, cierra (`CERRADA`) o cancela (`CANCELADA`).
- **CU-18 · Generar y Proyectar Código QR Temporal (`RF-18` / `HU-18`):** Actores `INSTRUCTOR` y `ADMINISTRADOR`. Genera `qrToken` + `qrExpiresAt`, renderiza QR v1 con ZXing Core y escucha conteo en vivo.
- **CU-19 · Regenerar Token QR en Sesión Activa (`RF-19` / `HU-19`):** Extiende (`«extend»`) `CU-18` e incluye (`«include»`) actualización en Firestore para invalidar el token previo.

### M05 — Escaneo QR y Registro de Asistencia
- **CU-20 · Solicitar Permiso de Cámara y Escanear QR (`RF-20` / `HU-20`):** Actor `APRENDIZ`. Verifica `CAMERA`, abre CameraX + ML Kit (`FORMAT_QR_CODE`) y valida esquema JSON v1. Incluye (`«include»`) **CU-21**.
- **CU-21 · Validar Reglas y Registrar Asistencia (`RF-21` / `HU-21`):** Actor `APRENDIZ` + `Firebase`. Valida en app y servidor: rol `APRENDIZ` activo, sesión `ACTIVA`, token exacto, `request.time <= qrExpiresAt`, inscripción `ACTIVA` y `!exists(attendances/{sessionId}_{uid})`. Guarda documento y muestra confirmación `#258d19`.
- **CU-21b · Notificar Rechazo de Validación (`RF-21` / `HU-21`):** Extiende (`«extend»`) `CU-21` informando el motivo exacto ante QR vencido, duplicado, token reemplazado, sesión cerrada/cancelada, usuario sin pertenencia o fallo de conexión.

### M06 — Consultas, Ausencias y Reportes
- **CU-22 · Consultar Asistencias por Aprendiz (`RF-22` / `HU-22`):** Actores `APRENDIZ` (solo propias), `INSTRUCTOR` (sus grupos) y `ADMINISTRADOR`.
- **CU-23 · Consultar Asistencias por Grupo y Sesión (`RF-23` / `HU-23`):** Actores `INSTRUCTOR` y `ADMINISTRADOR`. Listado en vivo o histórico por sesión y consolidado por grupo.
- **CU-24 · Calcular Ausencias y Porcentajes (`RF-24` / `HU-24`):** Actores `ADMINISTRADOR`, `INSTRUCTOR` y `APRENDIZ` (propio). Cruza inscritos activos contra presentes en sesiones cerradas (`RN-11`).
- **CU-25 · Generar Reporte Consolidado (`RF-25` / `HU-25`):** Actores `INSTRUCTOR` y `ADMINISTRADOR`. Resumen por rango de fechas y grupo (con opción CSV `DP-04`).

### M07 — Administración, Supervisión y Auditoría
- **CU-26 · Consultar Registros Generales (`RF-26` / `HU-26`):** Actor `ADMINISTRADOR`. Acceso global filtrado a grupos, sesiones y asistencias.
- **CU-27 · Consultar Estadísticas y Supervisión (`RF-27` / `HU-27`):** Actor `ADMINISTRADOR`. Tablero de métricas globales y sesiones activas.
- **CU-28 · Consultar Auditoría de Eventos Críticos (`RF-28` / `HU-28`):** Actor `ADMINISTRADOR`. Lectura cronológica de `audit_logs`.
