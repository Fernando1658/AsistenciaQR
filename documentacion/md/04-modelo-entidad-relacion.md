# 4. Modelo Entidad-Relación (MER) y Diseño de Datos — AsistenciaQR

> **Documento:** `docs/semana-1/04-modelo-entidad-relacion.md`  
> **Diagrama editable asociado:** [`diagramas/modelo-er.drawio`](../../docs/semana-1/diagramas/modelo-er.drawio)  
> **Etapa:** Semana 1 — Análisis y diseño

---

## 4.1. Descripción conceptual de entidades y relaciones

El modelo soporta todas las operaciones CRUD de **grupos**, **aprendices** y **sesiones de clase**, además del **registro validado de asistencia** y la consulta de **historial**:

1. **`USUARIO`**: Almacena tanto a docentes/administradores (`DOCENTE_ADMIN`) como a aprendices (`APRENDIZ`), vinculados 1:1 con el `uid` generado por Firebase Authentication.
2. **`GRUPO`**: Representa un curso, ficha o cohorte académica administrada por un usuario con rol `DOCENTE_ADMIN`.
3. **`INSCRIPCION`**: Entidad asociativa que resuelve la relación muchos a muchos (**N:M**) entre `GRUPO` y `USUARIO` (aprendiz), permitiendo validar en O(1) si un aprendiz pertenece al grupo de una sesión.
4. **`SESION_CLASE`**: Representa una clase específica perteneciente a un `GRUPO`, creada por un docente, e incluye los atributos de control del QR (`qrToken`, `qrExpiresAt`, `status`).
5. **`ASISTENCIA`**: Registra la presencia confirmada de un `USUARIO` (aprendiz) en una `SESION_CLASE`. Incorpora restricción de unicidad `(sesionId, aprendizUid)` para impedir registros duplicados.

---

## 4.2. Diagrama Entidad-Relación (Mermaid)

```mermaid
erDiagram
    USUARIO {
        string uid PK "UID de Firebase Auth"
        string nombreCompleto
        string email UK
        string documento UK
        string rol "DOCENTE_ADMIN | APRENDIZ"
        boolean activo
        timestamp creadoEn
    }

    GRUPO {
        string groupId PK
        string codigoFicha UK "Ej: ADSO-3407799"
        string nombre
        string descripcion
        string docenteUid FK "Ref -> USUARIO.uid"
        boolean activo
        timestamp creadoEn
    }

    INSCRIPCION {
        string enrollmentId PK "Formato: {groupId}_{aprendizUid}"
        string groupId FK "Ref -> GRUPO.groupId"
        string aprendizUid FK "Ref -> USUARIO.uid"
        string estado "ACTIVA | INACTIVA"
        timestamp fechaInscripcion
    }

    SESION_CLASE {
        string sessionId PK
        string groupId FK "Ref -> GRUPO.groupId"
        string docenteUid FK "Ref -> USUARIO.uid"
        string titulo
        string descripcion
        string status "ACTIVA | CERRADA"
        string qrToken "Token unico vigente"
        int duracionMinutos
        timestamp qrExpiresAt
        timestamp creadoEn
        timestamp cerradaEn
    }

    ASISTENCIA {
        string attendanceId PK "Formato: {sessionId}_{aprendizUid}"
        string sessionId FK "Ref -> SESION_CLASE.sessionId"
        string groupId FK "Ref -> GRUPO.groupId"
        string aprendizUid FK "Ref -> USUARIO.uid"
        string aprendizNombre "Denormalizado para consulta rapida"
        string aprendizDocumento "Denormalizado para consulta rapida"
        string qrTokenUsado
        string estado "PRESENTE"
        timestamp registradoEn "ServerTimestamp"
    }

    USUARIO ||--o{ GRUPO : "administra (1:N)"
    USUARIO ||--o{ INSCRIPCION : "tiene (1:N)"
    GRUPO ||--o{ INSCRIPCION : "contiene (1:N)"
    GRUPO ||--o{ SESION_CLASE : "programa (1:N)"
    USUARIO ||--o{ SESION_CLASE : "inicia (1:N)"
    SESION_CLASE ||--o{ ASISTENCIA : "registra (1:N)"
    USUARIO ||--o{ ASISTENCIA : "marca (1:N)"
```

---

## 4.3. Diccionario de datos y restricciones de integridad

### Tabla / Entidad: `USUARIO`
| Atributo | Tipo | Restricción | Descripción |
| :--- | :--- | :--- | :--- |
| `uid` | String | PK, Not Null | Identificador único provisto por Firebase Auth |
| `nombreCompleto` | String | Not Null | Nombre y apellidos del docente o aprendiz |
| `email` | String | Unique, Not Null | Correo electrónico de acceso |
| `documento` | String | Unique, Not Null | Número de identificación (cédula / TI) |
| `rol` | Enum | Not Null | `DOCENTE_ADMIN` o `APRENDIZ` |
| `activo` | Boolean | Not Null, Default `true` | Control de habilitación de cuenta |
| `creadoEn` | Timestamp | Not Null | Fecha/hora de creación en servidor |

### Tabla / Entidad: `GRUPO`
| Atributo | Tipo | Restricción | Descripción |
| :--- | :--- | :--- | :--- |
| `groupId` | String | PK, Not Null | ID autogenerado del grupo |
| `codigoFicha` | String | Unique, Not Null | Código identificador único del grupo |
| `nombre` | String | Not Null | Nombre del grupo o asignatura |
| `descripcion` | String | Nullable | Detalle o jornada |
| `docenteUid` | String | FK (`USUARIO.uid`), Not Null | Docente propietario/administrador |
| `activo` | Boolean | Not Null, Default `true` | Permite borrado lógico sin perder historial |
| `creadoEn` | Timestamp | Not Null | Fecha/hora de creación |

### Tabla / Entidad: `INSCRIPCION`
| Atributo | Tipo | Restricción | Descripción |
| :--- | :--- | :--- | :--- |
| `enrollmentId` | String | PK (`{groupId}_{aprendizUid}`) | Clave compuesta determinista anti-duplicado |
| `groupId` | String | FK (`GRUPO.groupId`), Not Null | Grupo al que pertenece |
| `aprendizUid` | String | FK (`USUARIO.uid`), Not Null | Aprendiz inscrito |
| `estado` | Enum | Not Null | `ACTIVA` o `INACTIVA` |
| `fechaInscripcion` | Timestamp | Not Null | Fecha de matrícula al grupo |

### Tabla / Entidad: `SESION_CLASE`
| Atributo | Tipo | Restricción | Descripción |
| :--- | :--- | :--- | :--- |
| `sessionId` | String | PK, Not Null | ID único de la sesión |
| `groupId` | String | FK (`GRUPO.groupId`), Not Null | Grupo de la clase |
| `docenteUid` | String | FK (`USUARIO.uid`), Not Null | Docente que abrió la sesión |
| `titulo` | String | Not Null | Tema o nombre de la sesión |
| `descripcion` | String | Nullable | Observaciones o detalle opcional de la clase |
| `status` | Enum | Not Null | `ACTIVA` o `CERRADA` |
| `qrToken` | String | Not Null | UUID/token aleatorio vigente del QR |
| `duracionMinutos` | Int | Not Null (1..60) | Minutos de vigencia asignados |
| `qrExpiresAt` | Timestamp | Not Null | Instante límite para validar el QR |
| `creadoEn` | Timestamp | Not Null | Inicio de la sesión |
| `cerradaEn` | Timestamp | Nullable | Instante de cierre manual |

### Tabla / Entidad: `ASISTENCIA`
| Atributo | Tipo | Restricción | Descripción |
| :--- | :--- | :--- | :--- |
| `attendanceId` | String | PK (`{sessionId}_{aprendizUid}`) | Clave compuesta determinista (garantiza unicidad RN-01) |
| `sessionId` | String | FK (`SESION_CLASE.sessionId`), Not Null | Sesión asistida |
| `groupId` | String | FK (`GRUPO.groupId`), Not Null | Grupo asociado (facilita consultas por grupo) |
| `aprendizUid` | String | FK (`USUARIO.uid`), Not Null | Aprendiz asistente |
| `aprendizNombre` | String | Not Null | Copia controlada para mostrar historial sin N+1 lecturas |
| `aprendizDocumento` | String | Not Null | Copia controlada para listados del docente |
| `qrTokenUsado` | String | Not Null | Token escaneado y validado contra la sesión |
| `estado` | Enum | Not Null | `PRESENTE` |
| `registradoEn` | Timestamp | Not Null | `serverTimestamp()` validado por Firestore |

---

## 4.4. Proyección del MER a Cloud Firestore (NoSQL)

Dado que el backend utiliza **Cloud Firestore** (base de datos documental NoSQL), el diseño adopta colecciones de primer nivel con **IDs deterministas** en las entidades críticas de validación:

```text
firestore-root/
├── users/{uid}
├── groups/{groupId}
├── enrollments/{groupId}_{aprendizUid}
├── sessions/{sessionId}
└── attendances/{sessionId}_{aprendizUid}
```

### Justificación técnica del mapeo
1. **Anti-duplicado atómico sin transacciones complejas en reglas (`RN-01`):** Usar `{sessionId}_{aprendizUid}` como ID del documento en `attendances` permite que una regla de seguridad de Firestore valide `allow create: if !exists(/databases/$(database)/documents/attendances/$(sessionId + '_' + request.auth.uid))` de forma atómica e imposible de evadir desde el cliente.
2. **Validación directa de pertenencia al grupo (`RN-04`):** Usar `{groupId}_{aprendizUid}` en `enrollments` permite validar `get(/databases/$(database)/documents/enrollments/$(groupId + '_' + request.auth.uid)).data.estado == 'ACTIVA'` en **1 sola lectura de regla** (dentro del límite de Firestore Rules).
3. **Consultas de historial eficientes (`RF-21`, `RF-22`):**
   - Docente consulta asistencias por sesión: `attendances.whereEqualTo("sessionId", id)` o por grupo: `attendances.whereEqualTo("groupId", id)`.
   - Aprendiz consulta su historial: `attendances.whereEqualTo("aprendizUid", uid).orderBy("registradoEn", DESC)`.
4. **Denormalización controlada:** Guardar `aprendizNombre` y `aprendizDocumento` en `attendances` evita hacer decenas de consultas adicionales a `users` al renderizar la lista en tiempo real de asistentes de una sesión.
