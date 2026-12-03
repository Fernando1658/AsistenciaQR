# Índice de Diagramas UML — AsistenciaQR

> **Ubicación:** `docs/02-modelado/diagramas-uml/`  
> Todos los diagramas editables se entregan en formato estándar **Draw.io (`.drawio`)**.

## 1. Diagramas Modulares de Casos de Uso
- [`CU_00_Macro_General.drawio`](../../../../../docs/02-modelado/diagramas-uml/CU_00_Macro_General.drawio) — Vista general de los 7 módulos y jerarquía de actores.
- [`CU_01_Usuarios_y_Acceso.drawio`](../../../../../docs/02-modelado/diagramas-uml/CU_01_Usuarios_y_Acceso.drawio) — Módulo 1: Autenticación, recuperación, perfil y roles (`CU-01`–`CU-05`).
- [`CU_02_Instructores_y_Aprendices.drawio`](../../../../../docs/02-modelado/diagramas-uml/CU_02_Instructores_y_Aprendices.drawio) — Módulo 2: Instructores, aprendices e inscripciones (`CU-06`–`CU-11`).
- [`CU_03_Grupos_Formacion.drawio`](../../../../../docs/02-modelado/diagramas-uml/CU_03_Grupos_Formacion.drawio) — Módulo 3: Creación, consulta y estado de grupos (`CU-12`–`CU-14`).
- [`CU_04_Sesiones_y_Generacion_QR.drawio`](../../../../../docs/02-modelado/diagramas-uml/CU_04_Sesiones_y_Generacion_QR.drawio) — Módulo 4: Sesiones y generación/regeneración de QR (`CU-15`–`CU-19`).
- [`CU_05_Registro_Asistencia_QR.drawio`](../../../../../docs/02-modelado/diagramas-uml/CU_05_Registro_Asistencia_QR.drawio) — Módulo 5: Escaneo, validación en servidor y rechazo controlado (`CU-20`–`CU-21b`).
- [`CU_06_Consultas_y_Reportes.drawio`](../../../../../docs/02-modelado/diagramas-uml/CU_06_Consultas_y_Reportes.drawio) — Módulo 6: Historial, ausencias, porcentajes y reportes (`CU-22`–`CU-25`).
- [`CU_07_Administracion_y_Auditoria.drawio`](../../../../../docs/02-modelado/diagramas-uml/CU_07_Administracion_y_Auditoria.drawio) — Módulo 7: Registros globales, estadísticas y auditoría (`CU-26`–`CU-28`).

## 2. Diagramas de Comportamiento y Estructura
- [`act-flujo-asistencia-qr.drawio`](../../../../../docs/02-modelado/diagramas-uml/act-flujo-asistencia-qr.drawio) — Diagrama de Actividades del flujo completo de sesión y registro QR.
- [`seq-registro-asistencia-qr.drawio`](../../../../../docs/02-modelado/diagramas-uml/seq-registro-asistencia-qr.drawio) — Diagrama de Secuencia entre Instructor, Aprendiz, Domain y Firebase.
- [`clases-dominio.drawio`](../../../../../docs/02-modelado/diagramas-uml/clases-dominio.drawio) — Diagrama de Clases de la capa `Domain` (entidades, enumeraciones y contratos de repositorio).

### Vista de Secuencia (Referencia rápida Mermaid)
```mermaid
sequenceDiagram
    actor I as Instructor
    participant AppI as App Instructor (Compose/VM)
    participant FB as Firebase (Firestore + Rules)
    participant AppA as App Aprendiz (ML Kit/Domain)
    actor A as Aprendiz

    I->>AppI: Inicia sesión de formación (vigencia 5 min)
    AppI->>FB: Crea/activa sessions/{sessionId} (qrToken, qrExpiresAt)
    AppI->>AppI: QRCodeWriter genera Bitmap QR v1
    A->>AppA: Escanea QR (CameraX + ML Kit)
    AppA->>AppA: QrPayloadParser valida esquema v1
    AppA->>FB: Crea attendances/{sessionId}_{uid} (registradoEn=serverTimestamp)
    FB->>FB: Rules validan rol=APRENDIZ, activo, sesion=ACTIVA, qrToken, request.time<=qrExpiresAt, inscripcion=ACTIVA, !exists
    alt Validación aprobada
        FB-->>AppA: 200 OK
        AppA-->>A: Confirmación verde (#258d19)
        FB-->>AppI: Snapshot actualiza contador e historial en vivo
    else Validación rechazada
        FB-->>AppA: PERMISSION_DENIED / Error
        AppA-->>A: Mensaje específico (vencido, duplicado, cerrada o sin grupo)
    end
```
