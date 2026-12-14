# Diccionario de Datos — AsistenciaQR

> **Archivo:** `docs/02-modelado/diccionario-datos.md`  
> **Versión:** `0.2.0` (Semana 2 — Diccionario Sincronizado con `firestore.rules` y `firestore.indexes.json`)  
> **Modelo asociado:** [`modelo-datos/modelo-datos.md`](modelo-datos/modelo-datos.md)

---

## 1. Colección `users/{uid}`
Almacena el perfil operativo, rol RBAC y estado de habilitación de Administradores, Instructores y Aprendices.

| Nombre | Descripción | Tipo de Dato | Obligatorio | Restricciones | Validaciones | Relación con otras entidades | Ejemplo |
| :--- | :--- | :--- | :---: | :--- | :--- | :--- | :--- |
| `uid` | Identificador único del usuario | `String` | Sí | PK; igual al `uid` de Firebase Auth | No vacío; longitud `20..128` | FK desde `groups`, `enrollments`, `sessions`, `attendances`, `audit_logs` | `"u7Kx92PqLmN1aB3c"` |
| `nombreCompleto` | Nombres y apellidos del usuario | `String` | Sí | Longitud `3..120` | Trim; sin solo espacios ni dígitos | Usado en UI y denormalizado en `attendances` | `"Laura Gómez Pérez"` |
| `email` | Correo electrónico institucional/personal | `String` | Sí | Único en Firebase Auth; máx. `150` | Formato RFC válido; minúsculas | Vinculado a Firebase Auth | `"laura.gomez@correo.edu.co"` |
| `documento` | Número de documento de identidad | `String` | Sí | Único (`RN-03`); `5..20` chars | Alfanumérico sin espacios (`^[A-Za-z0-9-]+$`) | Referenciado en `unique_documents/{documento}` | `"1004521890"` |
| `rol` | Perfil de autorización RBAC | `String` | Sí | Enum: `ADMINISTRADOR`, `INSTRUCTOR`, `APRENDIZ` | Solo modificable por `ADMINISTRADOR` | Determina permisos en `Rules` y `RoleGuard` | `"APRENDIZ"` |
| `especialidad` | Área académica o técnica (instructores) | `String` | No | `0..100` chars; `null` o vacío en otros roles | Longitud `<= 100` si no es nulo | N/A | `"Desarrollo Móvil Kotlin"` |
| `activo` | Habilitación lógica de la cuenta (`RN-02`, `RN-17`) | `Boolean` | Sí | Default `true` | Admin no puede desactivarse a sí mismo (`RN-16`) | Controla acceso en Login y Rules | `true` |
| `creadoEn` | Fecha y hora de creación del perfil | `Timestamp` | Sí | Inmutable tras creación | Generado con `serverTimestamp()` | N/A | `2026-12-03T14:00:00Z` |
| `actualizadoEn` | Última fecha de actualización | `Timestamp` | Sí | `>= creadoEn` | Generado con `serverTimestamp()` | N/A | `2026-12-07T10:15:00Z` |

---

## 2. Colección `unique_documents/{documento}`
Índice determinista auxiliar para garantizar unicidad de `documento` en Cloud Firestore (`RN-03`).

| Nombre | Descripción | Tipo de Dato | Obligatorio | Restricciones | Validaciones | Relación con otras entidades | Ejemplo |
| :--- | :--- | :--- | :---: | :--- | :--- | :--- | :--- |
| `documento` | Número de documento normalizado (ID del documento) | `String` | Sí | PK; único; `5..20` chars | `^[A-Za-z0-9-]+$` y `!exists()` al crear | 1:1 con `users.documento` | `"1004521890"` |
| `uid` | UID del usuario propietario del documento | `String` | Sí | Not Null | Debe existir o crearse en el mismo batch que `users/{uid}` | FK → `users.uid` | `"u7Kx92PqLmN1aB3c"` |
| `creadoEn` | Marca temporal de reserva | `Timestamp` | Sí | Not Null | `serverTimestamp()` | N/A | `2026-12-03T14:00:00Z` |

---

## 3. Colección `groups/{groupId}`
Representa los grupos o fichas de formación académica.

| Nombre | Descripción | Tipo de Dato | Obligatorio | Restricciones | Validaciones | Relación con otras entidades | Ejemplo |
| :--- | :--- | :--- | :---: | :--- | :--- | :--- | :--- |
| `groupId` | Identificador único del grupo | `String` | Sí | PK (ID autogenerado) | No vacío | FK desde `enrollments`, `sessions`, `attendances` | `"grp_adso_3407799"` |
| `codigoFicha` | Código o ficha institucional | `String` | Sí | Único (`RN-03`); `3..30` chars | Mayúsculas/alfanumérico (`^[A-Z0-9-]+$`) | 1:1 con `group_codes/{codigoFicha}` | `"ADSO-3407799"` |
| `nombre` | Nombre del programa o curso | `String` | Sí | `3..120` chars | No vacío tras trim | N/A | `"Análisis y Desarrollo de Software"` |
| `descripcion` | Jornada, sede o detalle operativo | `String` | No | `0..300` chars | Longitud `<= 300` | N/A | `"Jornada Diurna - Bloque B"` |
| `estado` | Vigencia operativa del grupo (`RN-06`) | `String` | Sí | Enum: `ACTIVO`, `INACTIVO` | Solo `ACTIVO` admite nuevas sesiones | Controlado en `RF-14` y `RN-06` | `"ACTIVO"` |
| `instructorUids` | Lista de instructores responsables (`RN-04`) | `Array<String>` | Sí | `>= 1` UID válido al activar | Cada UID debe corresponder a un `INSTRUCTOR` activo | FK N:M → `users.uid` | `["uIns01", "uIns02"]` |
| `creadoEn` | Fecha de creación del grupo | `Timestamp` | Sí | Inmutable | `serverTimestamp()` | N/A | `2026-12-03T14:05:00Z` |
| `actualizadoEn` | Última edición o cambio de estado | `Timestamp` | Sí | `>= creadoEn` | `serverTimestamp()` | N/A | `2026-12-07T11:00:00Z` |

---

## 4. Colección `group_codes/{codigoFicha}`
Índice determinista auxiliar para garantizar unicidad de `codigoFicha` (`RN-03`, `RF-12`).

| Nombre | Descripción | Tipo de Dato | Obligatorio | Restricciones | Validaciones | Relación con otras entidades | Ejemplo |
| :--- | :--- | :--- | :---: | :--- | :--- | :--- | :--- |
| `codigoFicha` | Código normalizado en mayúsculas (ID del documento) | `String` | Sí | PK; único; `3..30` chars | `^[A-Z0-9-]+$` y `!exists()` al crear | 1:1 con `groups.codigoFicha` | `"ADSO-3407799"` |
| `groupId` | Identificador del grupo asociado | `String` | Sí | Not Null | Coincide con `groups/{groupId}` en batch | FK → `groups.groupId` | `"grp_adso_3407799"` |
| `creadoEn` | Marca temporal de creación | `Timestamp` | Sí | Not Null | `serverTimestamp()` | N/A | `2026-12-03T14:05:00Z` |

---

## 5. Colección `enrollments/{groupId}_{aprendizUid}`
Representa la matrícula de un aprendiz en un grupo específico (`RN-05`).

| Nombre | Descripción | Tipo de Dato | Obligatorio | Restricciones | Validaciones | Relación con otras entidades | Ejemplo |
| :--- | :--- | :--- | :---: | :--- | :--- | :--- | :--- |
| `enrollmentId` | Clave determinista de inscripción | `String` | Sí | PK; formato exacto `{groupId}_{aprendizUid}` | Debe coincidir con `groupId + "_" + aprendizUid` | N/A | `"grp_adso_3407799_u7Kx92"` |
| `groupId` | Identificador del grupo | `String` | Sí | Not Null | Grupo existente en `groups` | FK → `groups.groupId` | `"grp_adso_3407799"` |
| `aprendizUid` | UID del aprendiz inscrito | `String` | Sí | Not Null | Usuario con `rol == APRENDIZ` | FK → `users.uid` | `"u7Kx92PqLmN1aB3c"` |
| `estado` | Estado de la matrícula | `String` | Sí | Enum: `ACTIVA`, `INACTIVA` | Solo `ACTIVA` permite registrar asistencia (`RN-05`) | Verificado en `Rules` al crear asistencia | `"ACTIVA"` |
| `fechaInscripcion` | Fecha inicial de matrícula | `Timestamp` | Sí | Inmutable | `serverTimestamp()` | N/A | `2026-12-03T14:10:00Z` |
| `actualizadoEn` | Último cambio de vinculación/desvinculación | `Timestamp` | Sí | `>= fechaInscripcion` | `serverTimestamp()` | N/A | `2026-12-03T14:10:00Z` |

---

## 6. Colección `sessions/{sessionId}`
Representa las sesiones de clase/formación y el estado de su código QR temporal.

| Nombre | Descripción | Tipo de Dato | Obligatorio | Restricciones | Validaciones | Relación con otras entidades | Ejemplo |
| :--- | :--- | :--- | :---: | :--- | :--- | :--- | :--- |
| `sessionId` | Identificador único de sesión | `String` | Sí | PK (ID autogenerado) | No vacío | FK desde `attendances` | `"ses_20261207_ab12cd"` |
| `groupId` | Grupo al que corresponde la sesión | `String` | Sí | Not Null | Grupo existente en estado `ACTIVO` al crear | FK → `groups.groupId` | `"grp_adso_3407799"` |
| `instructorUid` | Instructor responsable de la sesión | `String` | Sí | Not Null | Debe estar contenido en `group.instructorUids` (`RN-04`) | FK → `users.uid` | `"uIns01"` |
| `titulo` | Tema o nombre de la sesión | `String` | Sí | `3..120` chars | No vacío tras trim | N/A | `"Clase #4 - Kotlin Flows"` |
| `descripcion` | Notas u objetivos de la sesión | `String` | No | `0..300` chars | Longitud `<= 300` | N/A | `"Taller práctico en laboratorio 2"` |
| `inicioProgramado` | Fecha y hora de inicio planificado | `Timestamp` | Sí | Not Null | Fecha válida | N/A | `2026-12-07T14:00:00Z` |
| `finProgramado` | Fecha y hora de fin planificado | `Timestamp` | Sí | `> inicioProgramado` | Validado en `SessionValidator` | N/A | `2026-12-07T17:00:00Z` |
| `estado` | Estado del ciclo de vida (`RN-07`) | `String` | Sí | `PROGRAMADA \| ACTIVA \| CERRADA \| CANCELADA` | Transiciones válidas únicamente | Controla visibilidad y admisión QR | `"ACTIVA"` |
| `qrToken` | Token aleatorio vigente del QR (`RN-09`) | `String` | No | UUID v4 cuando `estado == ACTIVA`; nulo si `PROGRAMADA` | Coincidencia exacta exigida en Rules | Referenciado en `QrPayload.qrToken` | `"9f8c2a1b-4d3e-4a7f-9b12-0c5e8a7d6f10"` |
| `duracionMinutos` | Ventana de validez del QR en minutos (`RN-08`) | `Number` (Int) | Sí | Entero en rango `1..60` (default `5`) | `duracionMinutos in 1..60` | Base para calcular `qrExpiresAt` | `5` |
| `qrExpiresAt` | Instante límite de validez del QR | `Timestamp` | No | Obligatorio si `ACTIVA`; `> ahora` al emitir | Evaluado contra `request.time` en servidor (`RN-08`) | N/A | `2026-12-07T14:05:00Z` |
| `creadaEn` | Fecha de creación del registro | `Timestamp` | Sí | Inmutable | `serverTimestamp()` | N/A | `2026-12-07T13:50:00Z` |
| `actualizadoEn` | Última modificación o regeneración QR | `Timestamp` | Sí | `>= creadaEn` | `serverTimestamp()` | N/A | `2026-12-07T14:02:00Z` |
| `cerradaEn` | Fecha/hora de cierre o cancelación | `Timestamp` | No | Nulo mientras sea `PROGRAMADA` o `ACTIVA` | Obligatorio al pasar a `CERRADA`/`CANCELADA` | N/A | `2026-12-07T17:00:00Z` |

---

## 7. Colección `attendances/{sessionId}_{aprendizUid}`
Registra las asistencias válidas capturadas mediante escaneo QR.

| Nombre | Descripción | Tipo de Dato | Obligatorio | Restricciones | Validaciones | Relación con otras entidades | Ejemplo |
| :--- | :--- | :--- | :---: | :--- | :--- | :--- | :--- |
| `attendanceId` | Clave compuesta determinista (`RN-10`) | `String` | Sí | PK; formato `{sessionId}_{aprendizUid}` | `!exists()` al crear en Rules | N/A | `"ses_20261207_ab12cd_u7Kx92"` |
| `sessionId` | Sesión asistida | `String` | Sí | Not Null | Sesión existente y `ACTIVA` | FK → `sessions.sessionId` | `"ses_20261207_ab12cd"` |
| `groupId` | Grupo al que pertenece la sesión | `String` | Sí | Not Null | Debe igualar `session.groupId` | FK → `groups.groupId` | `"grp_adso_3407799"` |
| `aprendizUid` | UID del aprendiz que registra | `String` | Sí | Not Null | Debe igualar `request.auth.uid`; rol `APRENDIZ` activo | FK → `users.uid` | `"u7Kx92PqLmN1aB3c"` |
| `aprendizNombre` | Snapshot del nombre del aprendiz | `String` | Sí | `3..120` chars | Denormalizado desde perfil activo | Derivado de `users.nombreCompleto` | `"Laura Gómez Pérez"` |
| `aprendizDocumento` | Snapshot del documento del aprendiz | `String` | Sí | `5..20` chars | Denormalizado desde perfil activo | Derivado de `users.documento` | `"1004521890"` |
| `qrTokenUsado` | Token QR presentado al escanear | `String` | Sí | Not Null | Debe igualar `session.qrToken` en servidor (`RN-09`) | Validado contra `sessions.qrToken` | `"9f8c2a1b-4d3e-4a7f-9b12-0c5e8a7d6f10"` |
| `estado` | Estado del registro de asistencia | `String` | Sí | Constante `"PRESENTE"` | Solo `"PRESENTE"` permitido en creación (`RN-12`) | N/A | `"PRESENTE"` |
| `registradoEn` | Marca temporal oficial de registro | `Timestamp` | Sí | Inmutable (`RN-12`) | Exige `request.resource.data.registradoEn == request.time` | N/A | `2026-12-07T14:04:11Z` |

---

## 8. Colección `audit_logs/{logId}`
Bitácora inmutable de eventos sensibles (`RF-28`, `RN-12`).

| Nombre | Descripción | Tipo de Dato | Obligatorio | Restricciones | Validaciones | Relación con otras entidades | Ejemplo |
| :--- | :--- | :--- | :---: | :--- | :--- | :--- | :--- |
| `logId` | Identificador único del evento | `String` | Sí | PK (ID autogenerado) | Inmutable | N/A | `"log_992103ab"` |
| `actorUid` | UID del usuario que ejecutó la acción | `String` | Sí | Not Null | Igual a `request.auth.uid` en Rules | FK → `users.uid` | `"uAdmin01"` |
| `accion` | Código estándar del evento | `String` | Sí | Enum controlado (`USER_CREATED`, `USER_UPDATED`, `ROLE_CHANGED`, `USER_STATUS_CHANGED`, `GROUP_CREATED`, `GROUP_UPDATED`, `GROUP_STATUS_CHANGED`, `INSTRUCTOR_ASSIGNED`, `ENROLLMENT_CHANGED`, `SESSION_CREATED`, `SESSION_ACTIVATED`, `SESSION_QR_REGENERATED`, `SESSION_CLOSED`, `SESSION_CANCELLED`) | Lista blanca en `Domain`, `services.ts` y `firestore.rules` | N/A | `"ROLE_CHANGED"` |
| `entidadTipo` | Categoría de recurso afectado | `String` | Sí | `USER \| GROUP \| SESSION \| ENROLLMENT` | Enum válido | N/A | `"USER"` |
| `entidadId` | Identificador del documento afectado | `String` | Sí | Not Null | No vacío | Referencia polimórfica | `"uIns01"` |
| `detalle` | Resumen descriptivo legible sin secretos | `String` | No | `0..300` chars | Sin correos sensibles completos/contraseñas | N/A | `"Cambio de rol APRENDIZ -> INSTRUCTOR"` |
| `creadoEn` | Fecha/hora oficial del evento | `Timestamp` | Sí | Inmutable | `request.resource.data.creadoEn == request.time` | N/A | `2026-12-07T09:14:00Z` |

---

## 9. Esquema Lógico del Payload QR (`QrPayload v1`)

| Campo | Descripción | Tipo | Obligatorio | Restricciones | Validaciones | Ejemplo |
| :--- | :--- | :--- | :---: | :--- | :--- | :--- |
| `v` | Versión del formato JSON QR | `Int` | Sí | Valor constante `1` | `v == 1` en `QrPayloadParser` | `1` |
| `sessionId` | ID de la sesión activa | `String` | Sí | No vacío; `<= 128` chars | Trim no blanco | `"ses_20261207_ab12cd"` |
| `groupId` | ID del grupo de la sesión | `String` | Sí | No vacío; `<= 128` chars | Trim no blanco | `"grp_adso_3407799"` |
| `qrToken` | Token temporal UUID vigente | `String` | Sí | Formato UUID v4 (`36` chars) | Regex UUID válido | `"9f8c2a1b-4d3e-4a7f-9b12-0c5e8a7d6f10"` |

---

## 10. Índices Compuestos Implementados (`backend/firestore.indexes.json`)
1. **`users`:** `(rol ASC, activo ASC)`.
2. **`sessions`:** `(groupId ASC, inicioProgramado DESC)`, `(groupId ASC, estado ASC, inicioProgramado DESC)` y `(instructorUid ASC, inicioProgramado DESC)`.
3. **`attendances`:** `(aprendizUid ASC, registradoEn DESC)`, `(aprendizUid ASC, groupId ASC, registradoEn DESC)`, `(groupId ASC, registradoEn DESC)` y `(sessionId ASC, registradoEn ASC)`.
4. **`enrollments`:** `(aprendizUid ASC, estado ASC)` y `(groupId ASC, estado ASC)`.
5. **`audit_logs`:** `(entidadTipo ASC, creadoEn DESC)` y `(accion ASC, creadoEn DESC)`.
