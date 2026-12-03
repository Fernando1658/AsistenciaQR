# Modelo de Datos (ER y Cloud Firestore) — AsistenciaQR

> **Archivo:** `docs/02-modelado/modelo-datos/modelo-datos.md`  
> **Diagrama editable:** [`modelo-er.drawio`](../../../../../docs/02-modelado/modelo-datos/modelo-er.drawio)  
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
├── groups/{groupId}
├── enrollments/{groupId}_{aprendizUid}
├── sessions/{sessionId}
├── attendances/{sessionId}_{aprendizUid}
└── audit_logs/{logId}
```

### Decisiones clave de modelado NoSQL
1. **`instructorUids` como arreglo en `groups/{groupId}`:** Dado que un grupo educativo normalmente tiene entre 1 y 5 instructores, mantener `instructorUids: string[]` permite verificar con `arrayContains(uid)` qué grupos tiene asignados un instructor y validar en Firestore Rules (`request.auth.uid in get(.../groups/$(groupId)).data.instructorUids`) con 1 sola lectura.
2. **Claves deterministas para `enrollments` y `attendances`:**
   - `enrollments/{groupId}_{aprendizUid}` evita matrículas duplicadas y habilita verificación O(1) de pertenencia en Security Rules (`RN-05`).
   - `attendances/{sessionId}_{aprendizUid}` garantiza atomicidad e idempotencia ante registros duplicados (`RN-10`) mediante `!exists(...)`.
3. **Control de cuota de reglas en Firestore:** Cloud Firestore limita a 10 llamadas `get()`/`exists()` por petición individual; al crear una asistencia se requieren como máximo **4** consultas (`users`, `sessions`, `enrollments` y `!exists(attendances)`).
4. **Denormalización controlada en `attendances`:** Incluir `groupId`, `aprendizNombre` y `aprendizDocumento` evita consultas N+1 al listar presentes/ausentes y al calcular reportes por grupo y rango de fechas.
