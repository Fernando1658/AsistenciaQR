# Modelo de Datos (ER y Cloud Firestore) — AsistenciaQR

> **Archivo:** `docs/02-modelado/modelo-datos/modelo-datos.md`  
> **Versión:** `0.1.2` (Semana 1 — Modelado Auditado y Reconstruido)  
> **Diagrama editable:** [`modelo-er.drawio`](modelo-er.drawio)  
> **Diccionario completo:** [`../diccionario-datos.md`](../diccionario-datos.md)

---

## 1. Modelo Entidad-Relación Lógico

```mermaid
erDiagram
    USUARIO {
        string uid PK
        string nombreCompleto
        string email UK
        string documento UK
        string rol "ADMINISTRADOR | INSTRUCTOR | APRENDIZ"
        string especialidad "Opcional para INSTRUCTOR"
        boolean activo
        timestamp creadoEn
        timestamp actualizadoEn
    }

    GRUPO {
        string groupId PK
        string codigoFicha UK
        string nombre
        string descripcion
        string estado "ACTIVO | INACTIVO"
        string[] instructorUids FK
        timestamp creadoEn
        timestamp actualizadoEn
    }

    INSCRIPCION {
        string enrollmentId PK "{groupId}_{aprendizUid}"
        string groupId FK
        string aprendizUid FK
        string estado "ACTIVA | INACTIVA"
        timestamp fechaInscripcion
        timestamp actualizadoEn
    }

    SESION_FORMACION {
        string sessionId PK
        string groupId FK
        string instructorUid FK
        string titulo
        string descripcion
        timestamp inicioProgramado
        timestamp finProgramado
        string estado "PROGRAMADA | ACTIVA | CERRADA | CANCELADA"
        string qrToken
        int duracionMinutos
        timestamp qrExpiresAt
        timestamp creadaEn
        timestamp actualizadoEn
        timestamp cerradaEn
    }

    ASISTENCIA {
        string attendanceId PK "{sessionId}_{aprendizUid}"
        string sessionId FK
        string groupId FK
        string aprendizUid FK
        string aprendizNombre
        string aprendizDocumento
        string qrTokenUsado
        string estado "PRESENTE"
        timestamp registradoEn
    }

    AUDITORIA {
        string logId PK
        string actorUid FK
        string accion
        string entidadTipo
        string entidadId
        string detalle
        timestamp creadoEn
    }

    USUARIO ||--o{ GRUPO : "es_responsable (N:M via instructorUids)"
    USUARIO ||--o{ INSCRIPCION : "se_matricula (1:N)"
    GRUPO ||--o{ INSCRIPCION : "contiene (1:N)"
    GRUPO ||--o{ SESION_FORMACION : "programa (1:N)"
    USUARIO ||--o{ SESION_FORMACION : "imparte (1:N)"
    SESION_FORMACION ||--o{ ASISTENCIA : "registra (1:N)"
    USUARIO ||--o{ ASISTENCIA : "marca (1:N)"
    USUARIO ||--o{ AUDITORIA : "ejecuta (1:N)"
```

---

## 2. Diseño Físico en Cloud Firestore

```text
firestore-root/
├── users/{uid}
├── unique_documents/{documento}           # Índice determinista para garantizar unicidad de documento (RN-03)
├── groups/{groupId}
├── group_codes/{codigoFicha}              # Índice determinista para garantizar unicidad de codigoFicha (RN-03)
├── enrollments/{groupId}_{aprendizUid}
├── sessions/{sessionId}
├── attendances/{sessionId}_{aprendizUid}
└── audit_logs/{logId}
```

---

## 3. Justificación del Diseño Documental (Por qué NoSQL y no Relacional Directo)

Cloud Firestore es una base de datos orientada a documentos donde el rendimiento depende del tamaño de la respuesta y del número de lecturas, no de `JOIN` en servidor (inexistentes en Firestore). Por ello se rechaza modelar subcolecciones profundamente anidadas (`groups/{g}/sessions/{s}/attendances/{a}`) y se adopta una **topología plana de colecciones raíz** con claves deterministas y desnormalización controlada:

1. **Consultas transversales sin `CollectionGroup` complejo:**
   - Un aprendiz necesita consultar su historial global de asistencias (`attendances` filtrando `aprendizUid == uid`) y sus grupos (`enrollments` filtrando `aprendizUid == uid` y `estado == "ACTIVA"`). Con colecciones raíz e índices simples/compuestos, ambas consultas son directas.
2. **`instructorUids` como arreglo en `groups/{groupId}`:**
   - Un grupo tiene habitualmente entre `1` y `5` instructores. Almacenar `instructorUids: string[]` permite consultar en una sola lectura los grupos del instructor (`whereArrayContains("instructorUids", uid)`) y validar permisos en Security Rules con **1 sola lectura `get()`** (`request.auth.uid in get(...).data.instructorUids`).
3. **Claves deterministas para integridad e idempotencia (`O(1)`):**
   - `enrollments/{groupId}_{aprendizUid}` evita inscripciones duplicadas y permite validar pertenencia en Security Rules mediante `get(/databases/$(database)/documents/enrollments/$(groupId + '_' + request.auth.uid)).data.estado == 'ACTIVA'`.
   - `attendances/{sessionId}_{aprendizUid}` impide asistencias duplicadas (`RN-10`) mediante `!exists(...)` en Security Rules y hace idempotente cualquier reintento rápido.
4. **Unicidad atómica sin `UNIQUE` nativo (`RN-03`):**
   - Firestore no posee restricciones `UNIQUE` declarativas sobre campos arbitrarios. Para garantizar unicidad estricta de `documento` y `codigoFicha` frente a escrituras concurrentes, se emplean documentos índice deterministas `unique_documents/{documento}` y `group_codes/{codigoFicha}` escritos en la misma transacción/`WriteBatch` que `users` o `groups` (exigiendo `!exists(...)` en Rules).
5. **Denormalización controlada en `attendances`:**
   - Guardar `groupId`, `aprendizNombre` y `aprendizDocumento` evita ejecutar `N` lecturas adicionales sobre `users/{uid}` al mostrar listas en vivo de presentes o reportes por grupo.
   - *Compromiso asumido:* Si el nombre o documento de un aprendiz se corrige posteriormente en `users`, los registros históricos conservan el snapshot del momento de asistencia (o pueden sincronizarse mediante proceso batch administrativo si se requiere en fases futuras).
6. **Presupuesto de lecturas en Security Rules:**
   - Cloud Firestore limita a **10 llamadas `get()`/`exists()`** por petición. El registro de asistencia consume como máximo **4 llamadas** (`users/{uid}`, `sessions/{sessionId}`, `enrollments/{groupId}_{uid}`, `!exists(attendances/{sessionId}_{uid})`), dejando amplio margen operativo.

---

## 4. Estrategia de Consultas por Pantalla / Caso de Uso

| Consulta / Flujo | Colección(es) | Filtro / Ordenamiento | Mitigación de límites Firestore |
| :--- | :--- | :--- | :--- |
| **Grupos del Instructor (`P-07`)** | `groups` | `whereArrayContains("instructorUids", uid)` | 1 consulta directa; sin N+1. |
| **Grupos del Aprendiz (`P-11`)** | `enrollments` → `groups` | `aprendizUid == uid && estado == "ACTIVA"` → obtener `groupIds` | Si `groupIds.size > 30`, particionar `whereIn(FieldPath.documentId(), chunk)` en lotes de máximo `30` (`RNF-22`). |
| **Sesiones por Grupo (`P-08`)** | `sessions` | `groupId == id` ordenado `inicioProgramado DESC` | Clasificación en `Domain` (`ACTIVA`, `PROGRAMADA`, `CERRADA`/`CANCELADA`). |
| **Asistentes en vivo (`P-09`)** | `attendances` | `sessionId == id` (`SnapshotListener`) | Lee `aprendizNombre` y `aprendizDocumento` ya denormalizados; 0 lecturas extra a `users`. |
| **Ausentes en sesión cerrada (`P-10`)** | `enrollments` + `attendances` | `enrollments(groupId, ACTIVA)` vs `attendances(sessionId)` | Diferencia de conjuntos calculada en `Domain` (`CalculateAttendanceStatsUseCase`). |
| **Historial del Aprendiz (`P-13`)** | `attendances` | `aprendizUid == uid` ordenado `registradoEn DESC` | Índice compuesto `(aprendizUid ASC, registradoEn DESC)`. |
| **Auditoría (`P-06`)** | `audit_logs` | `orderBy("creadoEn", DESC).limit(50)` | Paginación por cursor (`startAfter`) si supera 50 eventos. |

---

## 5. Contrato del Payload QR (`v1`)

El código QR generado por `ZXing Core` (`P-09`) y decodificado por `ML Kit` (`P-12`) contiene una cadena JSON compacta UTF-8 con la siguiente estructura versionada:

```json
{
  "v": 1,
  "sessionId": "ses_20261207_ab12cd",
  "groupId": "grp_adso_3407799",
  "qrToken": "9f8c2a1b-4d3e-4a7f-9b12-0c5e8a7d6f10"
}
```

- **`v` (`Int`):** Versión de esquema (`1`), permite evolución futura sin romper lectores antiguos.
- **`sessionId` (`String`):** Identificador del documento en `sessions/{sessionId}`.
- **`groupId` (`String`):** Identificador del grupo esperado; se verifica coincidencia con `session.groupId`.
- **`qrToken` (`String`):** Token UUID aleatorio vigente emitido al activar o regenerar el QR. No incluye datos personales ni contraseñas.
