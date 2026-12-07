# Catálogo Detallado de Casos de Uso — AsistenciaQR

> **Archivo:** `docs/02-modelado/casos-uso/catalogo-casos-uso.md`  
> **Versión:** `0.1.2` (Semana 1 — Modelado Auditado y Reconstruido)  
> **Diagramas UML asociados:** [`../diagramas-uml/`](../diagramas-uml/README.md)

---

## 1. Correspondencia entre Bloques Funcionales (`4.1`–`4.9`) y Módulos UML (`M01`–`M07`)

| Módulo UML | Bloques SRS | Frontera del Sistema | Casos de Uso | Diagrama UML |
| :---: | :---: | :--- | :---: | :--- |
| **Macro** | `4.1`–`4.9` | Visión global AsistenciaQR | `M01` – `M07` | [`CU_00_Macro_General.drawio`](../diagramas-uml/CU_00_Macro_General.drawio) |
| **M01** | `4.1` | Usuarios, Autenticación y Roles | `CU-01` – `CU-05` (+`CU-04b`) | [`CU_01_Usuarios_y_Acceso.drawio`](../diagramas-uml/CU_01_Usuarios_y_Acceso.drawio) |
| **M02** | `4.2`, `4.3` | Instructores y Aprendices | `CU-06` – `CU-11` | [`CU_02_Instructores_y_Aprendices.drawio`](../diagramas-uml/CU_02_Instructores_y_Aprendices.drawio) |
| **M03** | `4.4` | Grupos de Formación | `CU-12` – `CU-14` | [`CU_03_Grupos_Formacion.drawio`](../diagramas-uml/CU_03_Grupos_Formacion.drawio) |
| **M04** | `4.5`, `4.6` | Sesiones y Generación de Códigos QR | `CU-15` – `CU-19` | [`CU_04_Sesiones_y_Generacion_QR.drawio`](../diagramas-uml/CU_04_Sesiones_y_Generacion_QR.drawio) |
| **M05** | `4.7` | Escaneo QR y Registro de Asistencia | `CU-20` – `CU-21b` | [`CU_05_Registro_Asistencia_QR.drawio`](../diagramas-uml/CU_05_Registro_Asistencia_QR.drawio) |
| **M06** | `4.8` | Consultas, Ausencias y Reportes | `CU-22` – `CU-25` | [`CU_06_Consultas_y_Reportes.drawio`](../diagramas-uml/CU_06_Consultas_y_Reportes.drawio) |
| **M07** | `4.9` | Administración, Supervisión y Auditoría | `CU-26` – `CU-28` | [`CU_07_Administracion_y_Auditoria.drawio`](../diagramas-uml/CU_07_Administracion_y_Auditoria.drawio) |

---

## 2. Especificación Estructurada de Casos de Uso (`CU-01` a `CU-28`)

### M01 — Usuarios, Autenticación y Roles

| ID / Nombre | Actor(es) | Precondiciones | Flujo Básico | Alternativos / Excepciones | Postcondiciones | Reglas / UI |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| **CU-01** · Iniciar Sesión (`RF-01`/`HU-01`) | Usuario No Autenticado, Firebase Auth | Cuenta creada en Auth y conectividad | 1. Ingresa correo y contraseña.<br/>2. Valida formato local.<br/>3. `signInWithEmailAndPassword`.<br/>4. `«include»` **CU-04**. | **FA:** Sesión previa persistida omite Login.<br/>**EX:** Credenciales inválidas o sin red. | Sesión Auth activa y redirección por rol | `RN-01`, `RN-02`, `RN-14` · `P-01` |
| **CU-02** · Recuperar Contraseña (`RF-02`/`HU-02`) | Usuario No Autenticado, Firebase Auth | Correo con formato RFC válido | 1. Abre recuperación.<br/>2. Ingresa correo.<br/>3. Envía `sendPasswordResetEmail`.<br/>4. Muestra mensaje neutro. | **FA:** Cancela y regresa.<br/>**EX:** Formato inválido o fallo de red. | Correo de recuperación despachado si existe cuenta | `RN-14` · `P-02` |
| **CU-03** · Cerrar Sesión (`RF-03`/`HU-03`) | Usuario Autenticado | Sesión activa en la app | 1. Pulsa *"Cerrar sesión"*.<br/>2. Confirma diálogo.<br/>3. Cancela listeners Firestore y ejecuta `signOut()`. | **FA:** Cancela diálogo.<br/>**EX:** Error de limpieza local fuerza `signOut`. | Sesión cerrada y back stack limpio en Login | `RN-14` · `P-03`, `P-07`, `P-11`, `P-14` |
| **CU-04** · Validar Rol, Estado Activo y Gestionar Perfil (`RF-04`/`HU-04`) | Usuario Autenticado, Firestore | Token Auth vigente | 1. Lee `users/{uid}`.<br/>2. Verifica `activo == true` y rol.<br/>3. Permite consultar y editar nombre propio en `P-14`. | **EX:** Cuenta inactiva/sin perfil dispara `«extend»` **CU-04b**; intento de cambiar `rol` bloqueado. | Acceso autorizado a ruta del rol o perfil actualizado | `RN-01`, `RN-02` · `P-14` |
| **CU-04b** · Rechazar Acceso Inactivo o Sin Permisos (`RF-04`/`HU-04`) | Sistema / Firebase | Falla en verificación de `CU-04` | 1. Detecta `activo == false` o perfil ausente.<br/>2. Cierra sesión Auth.<br/>3. Informa motivo claro en Login. | **EX:** Error temporal de red ofrece reintento antes de expulsar. | Usuario sin acceso operativo | `RN-02`, `RN-14` · `P-01` |
| **CU-05** · Administrar Usuarios y Roles (`RF-05`/`HU-05`) | `ADMINISTRADOR`, Auth/Firestore | Admin autenticado activo | 1. Lista/filtra usuarios.<br/>2. Crea cuenta (según `DP-01`) o edita rol/estado.<br/>3. Valida unicidad (`RN-03`) y guarda.<br/>4. Registra evento en `audit_logs`. | **EX:** Correo/documento duplicado; intento de auto-desactivación (`RN-16`). | Usuario creado/actualizado con auditoría | `RN-01`, `RN-03`, `RN-12`, `RN-16`, `RN-17` · `P-04` |

### M02 — Instructores y Aprendices

| ID / Nombre | Actor(es) | Precondiciones | Flujo Básico | Alternativos / Excepciones | Postcondiciones | Reglas / UI |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| **CU-06** · Registrar Instructor (`RF-06`/`HU-06`) | `ADMINISTRADOR`, Auth/Firestore | Admin activo | 1. Abre formulario nuevo instructor.<br/>2. Ingresa nombre, documento, correo y especialidad.<br/>3. Valida formato y unicidad (`unique_documents`).<br/>4. Persiste con `rol = INSTRUCTOR`. | **FA:** Promover usuario existente en `CU-05`.<br/>**EX:** Duplicidad o campos vacíos. | Instructor activo elegible para grupos | `RN-01`, `RN-03` · `P-04` |
| **CU-07** · Consultar y Actualizar Instructores (`RF-07`/`HU-07`) | `ADMINISTRADOR`, `INSTRUCTOR` (propia) | Registros de instructores existentes | 1. Busca por nombre o documento.<br/>2. Abre ficha y grupos asignados.<br/>3. Admin edita datos permitidos y guarda. | **FA:** Instructor consulta su propia ficha.<br/>**EX:** Documento duplicado contra otro usuario. | Datos de instructor actualizados | `RN-01`, `RN-03` · `P-04`, `P-14` |
| **CU-08** · Asociar Instructores a Grupos y Consultar Carga (`RF-08`/`HU-08`) | `ADMINISTRADOR`, `INSTRUCTOR` | Grupo e instructor en estado activo | 1. Admin selecciona grupo y asigna uno o más instructores (`instructorUids`).<br/>2. Instructor consulta sus grupos y sesiones asignadas. | **FA:** Desvincular instructor manteniendo sesiones históricas.<br/>**EX:** Instructor inactivo no elegible. | Instructor habilitado para operar sesiones del grupo | `RN-01`, `RN-04` · `P-05`, `P-07` |
| **CU-09** · Registrar Aprendiz (`RF-09`/`HU-09`) | `ADMINISTRADOR`, Auth/Firestore | Admin activo | 1. Abre formulario nuevo aprendiz.<br/>2. Ingresa nombre, documento y correo.<br/>3. Valida unicidad (`RN-03`) y guarda con `rol = APRENDIZ`. | **FA:** `«extend»` matricular inmediatamente en grupo (**CU-11**).<br/>**EX:** Documento/correo repetido. | Aprendiz registrado y listo para matrícula | `RN-01`, `RN-03` · `P-04` |
| **CU-10** · Consultar y Actualizar Aprendices (`RF-10`/`HU-10`) | `ADMINISTRADOR`, `INSTRUCTOR` (lectura grupo), `APRENDIZ` (propia) | Aprendices registrados | 1. Busca por nombre, documento o grupo.<br/>2. Abre detalle.<br/>3. Admin edita nombre/documento/estado y guarda. | **EX:** Instructor intenta editar → acción bloqueada en UI y Rules. | Información actualizada sin perder asistencias | `RN-01`, `RN-03`, `RN-17` · `P-04`, `P-07`, `P-14` |
| **CU-11** · Asociar y Desvincular Aprendices a Grupos (`RF-11`/`HU-11`) | `ADMINISTRADOR`, Firestore | Grupo activo y aprendiz activo | 1. Selecciona grupo → *"Matricular"*.<br/>2. Elige aprendices.<br/>3. Crea `enrollments/{groupId}_{uid}` en `ACTIVA`. | **FA:** Cambiar a `INACTIVA` o reactivar inscripción previa.<br/>**EX:** Aprendiz ya activo en grupo. | Matrícula actualizada sin duplicados | `RN-01`, `RN-05` · `P-05` |

### M03 — Grupos de Formación

| ID / Nombre | Actor(es) | Precondiciones | Flujo Básico | Alternativos / Excepciones | Postcondiciones | Reglas / UI |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| **CU-12** · Crear Grupo de Formación (`RF-12`/`HU-12`) | `ADMINISTRADOR`, Firestore | Admin activo | 1. Ingresa `codigoFicha`, nombre, descripción e instructores.<br/>2. Valida unicidad en `group_codes/{codigoFicha}`.<br/>3. Guarda en `groups/{groupId}` como `ACTIVO`. | **FA:** Continuar a matricular aprendices.<br/>**EX:** `codigoFicha` duplicado o sin nombre. | Grupo creado y visible para sus instructores | `RN-01`, `RN-03`, `RN-14` · `P-05` |
| **CU-13** · Consultar Grupos e Integrantes (`RF-13`/`HU-13`) | `ADMINISTRADOR`, `INSTRUCTOR`, `APRENDIZ` | Usuario autenticado activo | 1. Consulta grupos autorizados según rol.<br/>2. Abre detalle de grupo.<br/>3. Muestra instructores y aprendices con inscripción `ACTIVA`. | **FA:** Filtro `ACTIVO`/`INACTIVO` para Admin.<br/>**EX:** Aprendiz consulta grupo no inscrito → denegado. | Integrantes y métricas básicas desplegadas | `RN-01`, `RN-04`, `RN-05` · `P-05`, `P-07`, `P-11` |
| **CU-14** · Modificar Grupo y Administrar Estado (`RF-14`/`HU-14`) | `ADMINISTRADOR`, Firestore | Grupo existente | 1. Selecciona grupo → editar datos o cambiar estado (`ACTIVO` ↔ `INACTIVO`).<br/>2. Actualiza `actualizadoEn` y registra en `audit_logs`. | **EX:** Nuevo `codigoFicha` repetido o intento de borrar grupo con historial (`RN-06`). | Grupo actualizado preservando sesiones y reportes | `RN-01`, `RN-03`, `RN-06`, `RN-12` · `P-05` |

### M04 — Sesiones y Generación de Códigos QR

| ID / Nombre | Actor(es) | Precondiciones | Flujo Básico | Alternativos / Excepciones | Postcondiciones | Reglas / UI |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| **CU-15** · Crear y Programar Sesión (`RF-15`/`HU-15`) | `INSTRUCTOR`, `ADMINISTRADOR`, Firestore | Grupo `ACTIVO` y usuario autorizado (`RN-04`) | 1. Selecciona grupo.<br/>2. Ingresa tema, fecha, inicio/fin y duración QR (`1..60` min).<br/>3. Guarda como `PROGRAMADA` o inicia de inmediato (`«include»` **CU-18**). | **EX:** `finProgramado <= inicioProgramado`, duración fuera de `[1..60]` o grupo `INACTIVO`. | Sesión creada en `sessions/{sessionId}` | `RN-04`, `RN-06`, `RN-07`, `RN-08` · `P-08` |
| **CU-16** · Consultar Sesiones Anteriores, Activas y Futuras (`RF-16`/`HU-16`) | `ADMINISTRADOR`, `INSTRUCTOR`, `APRENDIZ` | Acceso autorizado al menos a un grupo | 1. Abre pestañas *Activas*, *Próximas* y *Pasadas*.<br/>2. Visualiza tema, horario, instructor y estado. | **FA:** Filtro por rango de fechas.<br/>**EX:** Sin sesiones → estado vacío informativo. | Sesiones clasificadas cronológicamente | `RN-01`, `RN-04`, `RN-05` · `P-07`, `P-08`, `P-11` |
| **CU-17** · Controlar Estado y Editar Sesión (`RF-17`/`HU-17`) | `INSTRUCTOR`, `ADMINISTRADOR`, Firestore | Sesión existente del grupo asignado | 1. Inicia `PROGRAMADA → ACTIVA` (`«include»` **CU-18**), edita metadatos, cierra (`CERRADA`) o cancela (`CANCELADA`).<br/>2. Registra `cerradaEn`/`actualizadoEn` y auditoría si cierra/cancela. | **EX:** Reabrir sesión `CERRADA` o `CANCELADA` rechazado (`RN-07`). | Estado persistido; cierre bloquea nuevos escaneos | `RN-04`, `RN-07`, `RN-12` · `P-08`, `P-09` |
| **CU-18** · Generar y Proyectar QR Temporal (`RF-18`/`HU-18`) | `INSTRUCTOR`, `ADMINISTRADOR`, ZXing Core | Sesión en estado `ACTIVA` | 1. Genera `qrToken` (UUID) y `qrExpiresAt = ahora + duracionMinutos`.<br/>2. Persiste en Firestore.<br/>3. Renderiza Bitmap QR v1 sobre `#FFFFFF` con temporizador y conteo en vivo. | **FA:** Al llegar a `00:00`, muestra *"Código QR expirado"* y botón **CU-19**.<br/>**EX:** Fallo de red impide mostrar QR no persistido. | QR v1 activo proyectado en aula | `RN-07`, `RN-08`, `RN-13` · `P-09` |
| **CU-19** · Regenerar Token QR en Sesión Activa (`RF-19`/`HU-19`) | `INSTRUCTOR`, `ADMINISTRADOR`, Firestore | Sesión aún `ACTIVA` | 1. Pulsa *"Regenerar Código QR"* (`«extend»` **CU-18**).<br/>2. Genera nuevo `qrToken` y `qrExpiresAt`.<br/>3. Actualiza documento en Firestore y redibuja Bitmap. | **EX:** Sesión cerrada previamente → acción deshabilitada. | Token previo invalidado al instante | `RN-08`, `RN-09`, `RN-13` · `P-09` |

### M05 — Escaneo QR y Registro de Asistencia

| ID / Nombre | Actor(es) | Precondiciones | Flujo Básico | Alternativos / Excepciones | Postcondiciones | Reglas / UI |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| **CU-20** · Solicitar Permiso de Cámara y Escanear QR (`RF-20`/`HU-20`) | `APRENDIZ`, CameraX + ML Kit | Aprendiz activo autenticado | 1. Toca *"Escanear Código QR"*.<br/>2. Verifica/solicita permiso `CAMERA`.<br/>3. CameraX + ML Kit decodifican QR y pausa lector.<br/>4. Parsea JSON v1 y ejecuta `«include»` **CU-21**. | **FA:** Alternar linterna.<br/>**EX:** Permiso denegado (enlace a Ajustes) o QR ajeno/corrupto (mensaje local sin red). | Payload QR v1 validado localmente | `RN-14`, `RNF-17` · `P-12` |
| **CU-21** · Validar Reglas y Registrar Asistencia (`RF-21`/`HU-21`) | `APRENDIZ`, Firebase Firestore + Rules | Payload v1 válido y conexión a internet | 1. Verifica sesión `ACTIVA`, inscripción `ACTIVA` y no duplicado.<br/>2. Escribe `attendances/{sessionId}_{uid}` con `serverTimestamp()`.<br/>3. Rules validan rol, `activo`, token, `request.time <= qrExpiresAt`, matrícula y `!exists`.<br/>4. Muestra pantalla verde `#258d19`. | **EX:** Falla cualquier regla o red → `«extend»` **CU-21b**. | Asistencia `PRESENTE` única guardada con hora de servidor | `RN-02`, `RN-05`, `RN-07`–`RN-10`, `RN-12`–`RN-14`, `RN-18` · `P-12` |
| **CU-21b** · Notificar Rechazo de Validación (`RF-21`/`HU-21`) | Sistema / `APRENDIZ` | Rechazo en `Domain` o `Firestore Rules` | 1. Traduce `AppError` / `FirebaseFirestoreException`.<br/>2. Muestra motivo exacto (duplicado, QR expirado/reemplazado, sesión cerrada, no inscrito o sin red) y opción de reintentar/volver. | — | Sin escritura en base de datos; usuario informado | `RN-14` · `P-12` |

### M06 — Consultas, Ausencias y Reportes

| ID / Nombre | Actor(es) | Precondiciones | Flujo Básico | Alternativos / Excepciones | Postcondiciones | Reglas / UI |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| **CU-22** · Consultar Asistencias por Aprendiz (`RF-22`/`HU-22`) | `APRENDIZ` (propio), `INSTRUCTOR`, `ADMINISTRADOR` | Usuario autorizado | 1. Selecciona *"Mi Historial"* o un aprendiz autorizado.<br/>2. Filtra por grupo/fecha.<br/>3. Lista estado `PRESENTE`/`AUSENTE` con hora de servidor. | **FA:** Sin registros → estado vacío.<br/>**EX:** Aprendiz consulta UID ajeno → denegado. | Historial individual desplegado | `RN-01`, `RNF-18` · `P-10`, `P-13` |
| **CU-23** · Consultar Asistencias por Grupo y Sesión (`RF-23`/`HU-23`) | `INSTRUCTOR`, `ADMINISTRADOR`, Firestore | Grupo y sesión existentes | 1. Selecciona grupo y sesión.<br/>2. Consulta `attendances` e inscripciones.<br/>3. Presenta lista en vivo (si `ACTIVA`) o histórica. | **EX:** Instructor consulta grupo ajeno → denegado. | Listado de asistentes sincronizado | `RN-01`, `RN-04` · `P-09`, `P-10` |
| **CU-24** · Identificar Ausencias y Porcentajes (`RF-24`/`HU-24`) | `ADMINISTRADOR`, `INSTRUCTOR`, `APRENDIZ` (propio) | Grupo con inscritos activos y sesiones evaluadas | 1. `CalculateAttendanceStatsUseCase` cruza inscritos activos vs `attendances`.<br/>2. Identifica nominalmente ausentes y calcula porcentaje (`0%`–`100%`). | **FA:** 0 sesiones cerradas → muestra `N/A` evitando división por cero. | Métricas exactas presentadas | `RN-11` · `P-10`, `P-11`, `P-13` |
| **CU-25** · Generar Reporte Consolidado (`RF-25`/`HU-25`) | `INSTRUCTOR`, `ADMINISTRADOR` | Datos históricos en Firestore | 1. Selecciona grupo y rango de fechas.<br/>2. Agrega totales de sesiones, presentes, ausentes y porcentaje por aprendiz.<br/>3. Opción de exportar CSV (`DP-04`). | **EX:** Rango inválido (`hasta < desde`) → validación local bloquea consulta. | Reporte consistente renderizado/compartido | `RN-01`, `RN-11`, `DP-04` · `P-06`, `P-10` |

### M07 — Administración, Supervisión y Auditoría

| ID / Nombre | Actor(es) | Precondiciones | Flujo Básico | Alternativos / Excepciones | Postcondiciones | Reglas / UI |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| **CU-26** · Consultar Registros Generales (`RF-26`/`HU-26`) | `ADMINISTRADOR`, Firestore | Admin activo | 1. Abre *"Registros Generales"*.<br/>2. Aplica filtros por grupo, instructor, estado o fecha.<br/>3. Inspecciona detalles consolidados. | **EX:** Rol distinto a `ADMINISTRADOR` → denegado. | Consulta global sin restricción por docente | `RN-01` · `P-06` |
| **CU-27** · Tablero de Estadísticas y Supervisión (`RF-27`/`HU-27`) | `ADMINISTRADOR`, Firestore | Admin activo | 1. Ingresa al Panel Admin.<br/>2. Consulta conteos de usuarios por rol, grupos activos, sesiones abiertas y promedio global.<br/>3. Muestra alertas operativas. | **FA:** *Pull-to-refresh*.<br/>**EX:** Sin red → tarjeta de error recuperable. | Indicadores institucionales actualizados | `RN-01`, `RN-14` · `P-03` |
| **CU-28** · Consultar Auditoría de Eventos Críticos (`RF-28`/`HU-28`) | `ADMINISTRADOR`, Firestore | Admin activo | 1. Abre pestaña *"Auditoría"*.<br/>2. Filtra por tipo de acción o fecha.<br/>3. Consulta eventos inmutables de `audit_logs`. | **EX:** Intento de editar/borrar logs → prohibido (`RN-12`). | Trazabilidad de acciones sensibles verificada | `RN-01`, `RN-12` · `P-06` |
