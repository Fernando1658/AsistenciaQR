# Diccionario de Datos — AsistenciaQR

> **Archivo:** `docs/02-modelado/diccionario-datos.md`  
> **Versión:** `0.1.0` (Semana 1 — Modelado)

---

## 1. Colección `users/{uid}`
| Campo | Tipo Firestore | Obligatorio | Restricciones | Descripción |
| :--- | :--- | :---: | :--- | :--- |
| `uid` | `String` | Sí | PK (= Firebase Auth `uid`) | Identificador único del usuario |
| `nombreCompleto` | `String` | Sí | Longitud `3..120` | Nombre y apellidos |
| `email` | `String` | Sí | Único, formato email | Correo de autenticación |
| `documento` | `String` | Sí | Único, alfanumérico `5..20` | Cédula / TI / identificación |
| `rol` | `String` | Sí | Enum: `ADMINISTRADOR`, `INSTRUCTOR`, `APRENDIZ` | Rol RBAC asignado |
| `especialidad` | `String` | No | Longitud `0..100` | Área académica (principalmente `INSTRUCTOR`) |
| `activo` | `Boolean` | Sí | Default `true` | Habilitación de acceso al sistema |
| `creadoEn` | `Timestamp` | Sí | `serverTimestamp()` | Fecha de creación |
| `actualizadoEn` | `Timestamp` | Sí | `serverTimestamp()` | Última modificación |

## 2. Colección `groups/{groupId}`
| Campo | Tipo Firestore | Obligatorio | Restricciones | Descripción |
| :--- | :--- | :---: | :--- | :--- |
| `groupId` | `String` | Sí | PK (ID documento) | Identificador único del grupo |
| `codigoFicha` | `String` | Sí | Único, `3..30` | Código/ficha institucional |
| `nombre` | `String` | Sí | `3..120` | Nombre del programa o grupo |
| `descripcion` | `String` | No | `0..300` | Jornada o detalle adicional |
| `estado` | `String` | Sí | Enum: `ACTIVO`, `INACTIVO` | Control de vigencia operativa (`RN-06`) |
| `instructorUids` | `Array<String>` | Sí | UIDs válidos de `INSTRUCTOR` | Instructores responsables asignados (`RN-04`) |
| `creadoEn` | `Timestamp` | Sí | `serverTimestamp()` | Fecha de creación |

## 3. Colección `enrollments/{groupId}_{aprendizUid}`
| Campo | Tipo Firestore | Obligatorio | Restricciones | Descripción |
| :--- | :--- | :---: | :--- | :--- |
| `enrollmentId` | `String` | Sí | PK determinista | Formato `{groupId}_{aprendizUid}` |
| `groupId` | `String` | Sí | FK → `groups.groupId` | Grupo matriculado |
| `aprendizUid` | `String` | Sí | FK → `users.uid` | Aprendiz inscrito |
| `estado` | `String` | Sí | Enum: `ACTIVA`, `INACTIVA` | Habilitación para registrar asistencia (`RN-05`) |
| `fechaInscripcion` | `Timestamp` | Sí | `serverTimestamp()` | Fecha de matrícula |
| `actualizadoEn` | `Timestamp` | Sí | `serverTimestamp()` | Último cambio de estado |

## 4. Colección `sessions/{sessionId}`
| Campo | Tipo Firestore | Obligatorio | Restricciones | Descripción |
| :--- | :--- | :---: | :--- | :--- |
| `sessionId` | `String` | Sí | PK (ID documento) | Identificador de la sesión |
| `groupId` | `String` | Sí | FK → `groups.groupId` | Grupo al que pertenece la sesión |
| `instructorUid` | `String` | Sí | FK → `users.uid` | Instructor responsable |
| `titulo` | `String` | Sí | `3..120` | Tema o título de la sesión |
| `descripcion` | `String` | No | `0..300` | Observaciones de la sesión |
| `inicioProgramado` | `Timestamp` | Sí | Not Null | Fecha/hora de inicio |
| `finProgramado` | `Timestamp` | Sí | `> inicioProgramado` | Fecha/hora de finalización |
| `estado` | `String` | Sí | `PROGRAMADA \| ACTIVA \| CERRADA \| CANCELADA` | Estado actual (`RN-07`) |
| `qrToken` | `String` | No | UUID cuando `ACTIVA` | Token único vigente del QR (`RN-09`) |
| `duracionMinutos` | `Number` (Int) | Sí | Rango `1..60` (default `5`) | Vigencia del QR en minutos (`RN-08`) |
| `qrExpiresAt` | `Timestamp` | No | Calculado al activar/regenerar | Instante límite de validez |
| `creadaEn` | `Timestamp` | Sí | `serverTimestamp()` | Fecha de creación |
| `cerradaEn` | `Timestamp` | No | Null hasta cierre/cancelación | Instante de cierre |

## 5. Colección `attendances/{sessionId}_{aprendizUid}`
| Campo | Tipo Firestore | Obligatorio | Restricciones | Descripción |
| :--- | :--- | :---: | :--- | :--- |
| `attendanceId` | `String` | Sí | PK determinista | Formato `{sessionId}_{aprendizUid}` (`RN-10`) |
| `sessionId` | `String` | Sí | FK → `sessions.sessionId` | Sesión asistida |
| `groupId` | `String` | Sí | FK → `groups.groupId` | Grupo asociado (para consultas/reportes) |
| `aprendizUid` | `String` | Sí | FK → `users.uid` | Aprendiz que registra |
| `aprendizNombre` | `String` | Sí | Not Null | Snapshot legible para listados |
| `aprendizDocumento` | `String` | Sí | Not Null | Snapshot de documento para reportes |
| `qrTokenUsado` | `String` | Sí | `== session.qrToken` | Token validado al registrar |
| `estado` | `String` | Sí | `PRESENTE` | Estado registrado |
| `registradoEn` | `Timestamp` | Sí | `serverTimestamp()` | Marca temporal oficial de servidor |

## 6. Colección `audit_logs/{logId}`
| Campo | Tipo Firestore | Obligatorio | Restricciones | Descripción |
| :--- | :--- | :---: | :--- | :--- |
| `logId` | `String` | Sí | PK | Identificador del evento |
| `actorUid` | `String` | Sí | FK → `users.uid` | Usuario que originó la acción |
| `accion` | `String` | Sí | Not Null | Ej. `ROLE_CHANGED`, `SESSION_CLOSED`, `GROUP_DISABLED` |
| `entidadTipo` | `String` | Sí | `USER \| GROUP \| SESSION \| ENROLLMENT` | Tipo de recurso afectado |
| `entidadId` | `String` | Sí | Not Null | ID del recurso |
| `detalle` | `String` | No | `0..300` | Resumen descriptivo sin secretos |
| `creadoEn` | `Timestamp` | Sí | `serverTimestamp()` | Fecha/hora en servidor |

## 7. Índices Compuestos Planificados (Firestore)
1. `sessions`: `(groupId ASC, inicioProgramado DESC)` y `(instructorUid ASC, inicioProgramado DESC)`.
2. `attendances`: `(aprendizUid ASC, registradoEn DESC)` y `(groupId ASC, registradoEn DESC)`.
3. `enrollments`: `(aprendizUid ASC, estado ASC)` y `(groupId ASC, estado ASC)`.
