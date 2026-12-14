# Documentación Técnica del Backend Firebase y Servicios Expuestos — AsistenciaQR

> **Archivo:** `docs/03-arquitectura/servicios-backend.md`  
> **Versión:** `0.2.0` (Semana 2 — Configuración e Implementación del Backend)  
> **Artefactos implementados:** [`backend/firebase.json`](../../backend/firebase.json) · [`backend/firestore.rules`](../../backend/firestore.rules) · [`backend/firestore.indexes.json`](../../backend/firestore.indexes.json) · [`backend/functions/src/`](../../backend/functions/src/index.ts) · [`backend/tests/`](../../backend/tests/package.json)

---

## 1. Cierre de Decisiones Arquitectónicas Pendientes (`DP-01`, `DP-02`, `DP-03`)

Al iniciar la Semana 2 se evaluaron y cerraron las decisiones técnicas identificadas durante el análisis:

| ID | Decisión Adoptada | Implementación en Semana 2 | Justificación Técnica |
| :---: | :--- | :--- | :--- |
| **DP-01** | **Provisión dual de cuentas Auth (Spark + Blaze)** | 1) **Modo Blaze:** Cloud Function `adminCreateUser` (`backend/functions/src/services.ts`) con Firebase Admin SDK + Custom Claims + transacción `unique_documents` + `audit_logs`.<br/>2) **Modo Spark (100% gratuito):** Instancia secundaria nombrada de `FirebaseApp` (`secondary-provisioning`) en el cliente Android para registrar usuarios en Firebase Auth sin invalidar la sesión activa del `ADMINISTRADOR`, seguida de escritura atómica validada por `backend/firestore.rules`. | Permite operar el MVP completo sin costos obligatorios en plan Spark y escalar de forma transparente a provisión centralizada en servidor bajo plan Blaze. |
| **DP-02** | **Doble capa de validación QR (Security Rules obligatorias + Servicio Transaccional)** | `backend/firestore.rules` impone obligatoriamente en servidor `isLearner()`, `activo == true`, matrícula `ACTIVA`, sesión `ACTIVA`, coincidencia exacta de `qrToken`, vigencia contra reloj oficial (`request.time <= qrExpiresAt`) y clave única `!exists(attendances/{sessionId}_{uid})`. Adicionalmente, `registerAttendance` en `functions/` ofrece ejecución transaccional con códigos `HttpsError` semánticos. | Cumple estrictamente el principio *Never Trust the Client* (`RNF-04`) con cero latencia extra en Spark y trazabilidad de errores detallada en Functions. |
| **DP-03** | **Firebase App Check configurable por entorno** | Todas las Cloud Functions v2 configuran `enforceAppCheck: process.env.ENFORCE_APP_CHECK === "true"`, habilitando validación estricta de integridad de app (`Play Integrity` en producción y `Debug Provider` en desarrollo) sin bloquear pruebas automatizadas en Firebase Local Emulator Suite. | Protege los recursos backend frente a tráfico automatizado no autorizado conservando reproducibilidad local. |

---

## 2. Cobertura de Servicios Backend frente a una API REST Tradicional

**AsistenciaQR** adopta **Firebase Backend-as-a-Service (BaaS)** sobre HTTPS/TLS 1.2+ (`RNF-03`). La equivalencia funcional y técnica frente a una arquitectura REST clásica se estructura en tres planos complementarios:

| Capacidad | Servicio Firebase Utilizado | Protocolo / Seguridad | Requisitos Cubiertos |
| :--- | :--- | :--- | :--- |
| **Autenticación y gestión de sesión** | **Firebase Authentication** (`Email/Password`, renovación JWT ID Tokens, restablecimiento por correo, bloqueo `disabled`) | HTTPS REST / JWT firmados por Google | `RF-01`, `RF-02`, `RF-03`, `RF-04`, `RN-02` |
| **Persistencia, consultas en tiempo real y control de acceso** | **Cloud Firestore + Security Rules v2** (operaciones CRUD atómicas, `WriteBatch`, transacciones, `SnapshotListener` en aula) | gRPC sobre TLS + evaluación declarativa por documento en servidor | `RF-04`..`RF-28`, `RN-01`..`RN-18`, `RNF-12`, `RNF-18` |
| **Operaciones privilegiadas y transaccionales del servidor** | **Cloud Functions for Firebase v2 (`onCall`)** con `firebase-admin` | HTTPS POST JSON (`callable` protocol) + `request.auth` + `App Check` | `RF-05`..`RF-19`, `RF-21`, `RF-23`, `RF-24`, `RF-27`, `RF-28` |

---

## 3. Estructura de Colecciones e Índices en Cloud Firestore

### 3.1. Colecciones Implementadas (`8` colecciones raíz)

| Colección | Clave de Documento (PK) | Propósito Principal | Reglas Clave |
| :--- | :--- | :--- | :--- |
| `users` | `{uid}` (UID de Firebase Auth) | Perfil operativo, rol (`ADMINISTRADOR`, `INSTRUCTOR`, `APRENDIZ`), especialidad y estado lógico `activo` | `RN-01`, `RN-02`, `RN-16`, `RN-17`, `RNF-18` |
| `unique_documents` | `{documento}` | Índice determinista transaccional para garantizar unicidad del documento de identidad | `RN-03` (`!exists` al crear) |
| `groups` | `{groupId}` | Grupos o fichas de formación con estado `ACTIVO`/`INACTIVO` y arreglo `instructorUids` | `RN-04`, `RN-06` |
| `group_codes` | `{codigoFicha}` | Índice determinista transaccional para garantizar unicidad de código/ficha en mayúsculas | `RN-03` (`!exists` al crear) |
| `enrollments` | `{groupId}_{aprendizUid}` | Matrícula única del aprendiz en el grupo con estado `ACTIVA` o `INACTIVA` | `RN-05` |
| `sessions` | `{sessionId}` | Sesiones de clase (`PROGRAMADA`, `ACTIVA`, `CERRADA`, `CANCELADA`), `qrToken`, `duracionMinutos` (`1..60`) y `qrExpiresAt` | `RN-04`, `RN-07`, `RN-08`, `RN-09` |
| `attendances` | `{sessionId}_{aprendizUid}` | Registros inmutables de asistencia validada con `registradoEn == request.time` | `RN-08`, `RN-09`, `RN-10`, `RN-12`, `RN-18` |
| `audit_logs` | `{logId}` | Bitácora inmutable de eventos administrativos y de cierre/cancelación de sesiones | `RF-28`, `RN-12` |

### 3.2. Índices Compuestos Configurados (`backend/firestore.indexes.json`)

Se definieron **12 índices compuestos** para soportar todas las consultas filtradas y ordenadas sin degradación de rendimiento:

| # | Colección | Campos Indexados | Caso de Uso / Requisito |
| :---: | :--- | :--- | :--- |
| 1 | `users` | `rol ASC`, `activo ASC` | Selector de instructores/aprendices activos y conteo por rol (`RF-05`, `RF-08`, `RF-27`) |
| 2 | `sessions` | `groupId ASC`, `inicioProgramado DESC` | Cronología de sesiones por grupo (`RF-16`) |
| 3 | `sessions` | `groupId ASC`, `estado ASC`, `inicioProgramado DESC` | Filtro por pestañas Activas/Futuras/Pasadas en un grupo (`RF-16`, `RF-25`) |
| 4 | `sessions` | `instructorUid ASC`, `inicioProgramado DESC` | Carga académica de sesiones asignadas a un instructor (`RF-08`, `RF-16`) |
| 5 | `attendances` | `aprendizUid ASC`, `registradoEn DESC` | Historial personal cronológico del aprendiz (`RF-22`) |
| 6 | `attendances` | `aprendizUid ASC`, `groupId ASC`, `registradoEn DESC` | Historial del aprendiz filtrado por grupo (`RF-22`, `CP-REP-01`) |
| 7 | `attendances` | `groupId ASC`, `registradoEn DESC` | Consolidado histórico y reportes por grupo (`RF-23`, `RF-25`) |
| 8 | `attendances` | `sessionId ASC`, `registradoEn ASC` | Lista nominal en tiempo real de asistentes de una sesión (`RF-18`, `RF-23`) |
| 9 | `enrollments` | `aprendizUid ASC`, `estado ASC` | Grupos activos matriculados por aprendiz (`RF-13`) |
| 10 | `enrollments` | `groupId ASC`, `estado ASC` | Nómina activa de integrantes de un grupo para cálculo de ausencias (`RF-13`, `RF-24`) |
| 11 | `audit_logs` | `entidadTipo ASC`, `creadoEn DESC` | Supervisión de auditoría filtrada por tipo de entidad (`RF-28`) |
| 12 | `audit_logs` | `accion ASC`, `creadoEn DESC` | Supervisión de auditoría filtrada por código de evento (`RF-28`) |

---

## 4. Seguridad en Servidor (`backend/firestore.rules`)

### 4.1. Matriz Real Implementada por Rol

| Colección | `ADMINISTRADOR` (activo) | `INSTRUCTOR` (activo) | `APRENDIZ` (activo) | Borrado Físico (`delete`) |
| :--- | :--- | :--- | :--- | :---: |
| `users/{uid}` | Lectura global, creación y actualización (bloqueado auto-desactivarse o degradarse `RN-16`) | Lectura/búsqueda de perfiles; edición solo de su propio `nombreCompleto` y `especialidad` | Lectura propia (y ficha básica de instructores); edición solo de su propio `nombreCompleto`; prohibido listar terceros (`RNF-18`) | `false` (`RN-17`) |
| `unique_documents/{doc}` | `get`, `create` (`!exists`), `delete` (solo en cambio de documento) | Denegado | Denegado | Solo Admin en reemplazo |
| `group_codes/{code}` | `get`, `create` (`!exists`), `delete` (solo en cambio de ficha) | Denegado | Denegado | Solo Admin en reemplazo |
| `groups/{groupId}` | Lectura, creación y actualización de metadatos/estado | Lectura solo si `auth.uid in instructorUids` (`RN-04`) | Lectura solo con matrícula `ACTIVA` en el grupo (`RN-05`) | `false` (`RN-06`) |
| `enrollments/{g}_{u}` | Lectura, matrícula (`rol == APRENDIZ`) y cambio `ACTIVA`/`INACTIVA` | Lectura en grupos donde es instructor asignado | Lectura exclusivamente de sus propias matrículas (`aprendizUid == auth.uid`) | `false` |
| `sessions/{sessionId}` | Lectura, creación (en grupo `ACTIVO`) y transiciones válidas `RN-07` | Lectura, creación y transiciones solo en sus grupos asignados | Lectura solo en grupos con matrícula `ACTIVA` | `false` |
| `attendances/{s}_{u}` | Lectura global; sin edición ni borrado | Lectura solo en sus grupos asignados | Lectura propia (`aprendizUid == auth.uid`); creación única validando sesión `ACTIVA`, `qrToken`, `request.time <= qrExpiresAt` y matrícula `ACTIVA` | `false` (`RN-12`) |
| `audit_logs/{logId}` | Lectura global y creación validada (`actorUid == auth.uid`, `creadoEn == request.time`) | Creación de eventos de sesión (`actorUid == auth.uid`) | Denegado lectura y escritura | `false` (`RN-12`) |

### 4.2. Verificación del Presupuesto de Lecturas (`RNF-12` / `CP-PERF-03`)

Durante la operación más crítica del sistema (`allow create` en `attendances/{sessionId}_{aprendizUid}`), las funciones auxiliares de `backend/firestore.rules` reutilizan llamadas `get()` sobre rutas idénticas (que Cloud Firestore cachea automáticamente como una única lectura por evaluación):

1. `get(/databases/$(database)/documents/users/$(request.auth.uid))` → verifica `activo == true` y `rol == 'APRENDIZ'`.
2. `!exists(/databases/$(database)/documents/attendances/$(attendanceId))` → impide duplicados (`RN-10`).
3. `get(/databases/$(database)/documents/enrollments/$(groupId + '_' + request.auth.uid))` → verifica `estado == 'ACTIVA'` (`RN-05`).
4. `get(/databases/$(database)/documents/sessions/$(sessionId))` → verifica `estado == 'ACTIVA'`, `groupId`, `qrToken == qrTokenUsado` y `request.time <= qrExpiresAt` (`RN-07`..`RN-09`).

**Total consumido:** **4 lecturas por evaluación** (`<= 4`, muy por debajo del límite máximo de `10` de Cloud Firestore).

---

## 5. Catálogo de Servicios y Endpoints Cloud Functions v2 (`HTTPS Callable`)

Todos los endpoints están implementados en [`backend/functions/src/services.ts`](../../backend/functions/src/services.ts) y expuestos como funciones `onCall` en [`backend/functions/src/index.ts`](../../backend/functions/src/index.ts):

| Endpoint Callable | Roles Autorizados | Parámetros de Entrada (`request.data`) | Respuesta Exitosa | Reglas y Validaciones Aplicadas |
| :--- | :---: | :--- | :--- | :--- |
| `adminCreateUser` | `ADMINISTRADOR` | `{ nombreCompleto, email, documento, passwordTemporal, rol, especialidad? }` | `{ uid, rol, documento }` | Formato RFC email, documento `5..20` único (`unique_documents`), creación Auth + Custom Claim + `users/{uid}` + `audit_logs` con rollback compensatorio (`RF-05`, `RF-06`, `RF-09`, `RN-03`). |
| `adminUpdateUser` | `ADMINISTRADOR` | `{ targetUid, nombreCompleto?, documento?, rol?, especialidad?, activo? }` | `{ uid, rol, activo }` | Bloquea auto-desactivación/degradación (`RN-16`), rota `unique_documents` si cambia documento, sincroniza `disabled` y Custom Claims en Auth y escribe `audit_logs` (`RF-05`, `RF-07`, `RF-10`, `RF-28`). |
| `adminCreateGroup` | `ADMINISTRADOR` | `{ codigoFicha, nombre, descripcion?, instructorUids? }` | `{ groupId, codigoFicha }` | Normaliza `codigoFicha` en mayúsculas, valida unicidad transaccional en `group_codes`, verifica que `instructorUids` sean `INSTRUCTOR` activos y audita `GROUP_CREATED` (`RF-12`, `RN-03`). |
| `adminUpdateGroup` | `ADMINISTRADOR` | `{ groupId, codigoFicha?, nombre?, descripcion?, estado? }` | `{ groupId, codigoFicha, estado }` | Permite inactivación lógica (`ACTIVO` ↔ `INACTIVO`) preservando sesiones históricas (`RN-06`), actualiza `group_codes` si cambia ficha y audita cambio (`RF-14`, `RF-28`). |
| `adminAssignGroupInstructors` | `ADMINISTRADOR` | `{ groupId, instructorUids }` | `{ groupId, instructorUids }` | Comprueba que cada UID exista, esté `activo` y posea rol `INSTRUCTOR`; audita `INSTRUCTOR_ASSIGNED` (`RF-08`, `RN-04`). |
| `adminUpsertEnrollment` | `ADMINISTRADOR` | `{ groupId, aprendizUid, estado }` | `{ enrollmentId, estado }` | Verifica que el usuario sea `APRENDIZ` y el grupo esté `ACTIVO` al activar; crea o actualiza `{groupId}_{aprendizUid}` sin duplicar ni borrar historial (`RF-11`, `RN-05`). |
| `createSession` | `INSTRUCTOR` (del grupo), `ADMINISTRADOR` | `{ groupId, instructorUid?, titulo, descripcion?, inicioProgramadoMillis, finProgramadoMillis, duracionMinutos?, iniciarAhora? }` | `{ sessionId, estado, qrToken, qrExpiresAtMillis, qrPayloadJson }` | Exige grupo `ACTIVO` (`RN-06`), instructor perteneciente a `group.instructorUids` (`RN-04`), `fin > inicio` y `duracionMinutos` en `1..60` (`RN-08`). Si `iniciarAhora = true`, emite UUID v4 y payload JSON v1 (`RF-15`, `RF-18`). |
| `regenerateSessionQr` | `INSTRUCTOR` (del grupo), `ADMINISTRADOR` | `{ sessionId, duracionMinutos? }` | `{ sessionId, qrToken, duracionMinutos, qrExpiresAtMillis, qrPayloadJson }` | Exige sesión `ACTIVA`, rota `qrToken` (UUID v4) y recalcula `qrExpiresAt`, invalidando de inmediato capturas previas (`RF-19`, `RN-09`). |
| `transitionSessionState` | `INSTRUCTOR` (del grupo), `ADMINISTRADOR` | `{ sessionId, nuevoEstado, duracionMinutos? }` | `{ sessionId, estadoAnterior, nuevoEstado, qrToken, qrExpiresAtMillis }` | Aplica `isValidSessionTransition` (`PROGRAMADA → ACTIVA\|CANCELADA`, `ACTIVA → CERRADA\|CANCELADA`), limpia `qrToken`, asigna `cerradaEn` y registra `audit_logs` (`RF-17`, `RN-07`, `RF-28`). |
| `registerAttendance` | `APRENDIZ` | `{ rawQrPayload }` o `{ sessionId, groupId, qrToken }` | `{ attendanceId, sessionId, groupId, status: "PRESENTE" }` | Valida JSON QR v1 (`CP-ATT-07`) y ejecuta transacción verificando cuenta `ACTIVA`, matrícula `ACTIVA`, sesión `ACTIVA`, `qrToken` vigente, `serverNow <= qrExpiresAt` y ausencia de duplicado (`RF-21`, `RN-05`..`RN-10`). |
| `sessionAttendanceReport` | `INSTRUCTOR` (del grupo), `ADMINISTRADOR` | `{ sessionId }` | `SessionAttendanceReport` | Cruza matrículas `ACTIVA` del grupo (cargando perfiles en lotes `whereIn <= 30`, `RNF-22`) contra `attendances` de la sesión, calculando presentes, ausentes nominales y porcentaje sin división por cero (`RF-23`, `RF-24`, `RN-11`). |
| `adminDashboardStats` | `ADMINISTRADOR` | `{}` | `{ usuariosActivosPorRol, gruposActivos, sesionesActivasEnCurso, totalAsistenciasRegistradas }` | Consolida métricas globales en tiempo real para el panel administrativo (`RF-27`). |

### 5.1. Convención Estándar de Códigos de Error (`HttpsError`)

| Código `HttpsError` | Causa de Negocio / Validación | Ejemplo en AsistenciaQR |
| :--- | :--- | :--- |
| `unauthenticated` | Solicitud sin token JWT válido de Firebase Auth | Escaneo o operación administrativa sin sesión iniciada |
| `permission-denied` | Rol no autorizado, cuenta inactiva, aprendiz no inscrito o token QR reemplazado | Aprendiz fuera del grupo (`RN-05`), cuenta `activo = false` (`RN-02`), QR anterior tras regeneración (`RN-09`) |
| `invalid-argument` | Formato de entrada inválido o payload QR corrupto/ajeno | Correo mal formado, `duracionMinutos` fuera de `1..60`, QR externo no JSON v1 (`CP-ATT-07`) |
| `not-found` | Entidad referenciada inexistente | `sessionId`, `groupId` o `targetUid` no existe en Firestore |
| `already-exists` | Violación de unicidad o intento de doble registro | Asistencia duplicada (`RN-10`), `documento` o `codigoFicha` repetido (`RN-03`) |
| `failed-precondition` | Estado actual incompatible con la operación solicitada | Sesión `CERRADA`/`CANCELADA` (`RN-07`), grupo `INACTIVO` (`RN-06`) o intento de auto-bloqueo Admin (`RN-16`) |
| `deadline-exceeded` | Ventana de validez temporal superada | Escaneo recibido cuando `serverNow > session.qrExpiresAt` (`RN-08`) |

---

## 6. Flujo Transaccional de Validación QR en el Servidor

```mermaid
sequenceDiagram
    autonumber
    actor Apr as Aprendiz (Android)
    participant Val as Parser QR v1 / Rules
    participant FS as Cloud Firestore (Servidor)

    Apr->>Val: Presenta payload QR {"v":1, "sessionId", "groupId", "qrToken"}
    Val->>Val: Verifica esquema JSON v1 y formato de token
    Val->>FS: Solicita crear attendances/{sessionId}_{uid} con serverTimestamp()
    FS->>FS: 1. get(users/{uid}) -> activo == true && rol == APRENDIZ
    FS->>FS: 2. !exists(attendances/{sessionId}_{uid}) -> sin duplicado (RN-10)
    FS->>FS: 3. get(enrollments/{groupId}_{uid}) -> estado == ACTIVA (RN-05)
    FS->>FS: 4. get(sessions/{sessionId}) -> ACTIVA, qrToken exacto y request.time <= qrExpiresAt
    alt Todas las condiciones validas
        FS-->>Apr: Persiste PRESENTE con marca temporal oficial del servidor
    else Cualquier condicion falla
        FS-->>Apr: Rechaza operacion (PERMISSION_DENIED / codigo HttpsError especifico)
    end
```
