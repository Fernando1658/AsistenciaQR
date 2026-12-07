# Índice y Propósito de Diagramas UML — AsistenciaQR

> **Archivo:** `docs/02-modelado/diagramas-uml/README.md`  
> **Versión:** `0.1.2` (Semana 1 — Modelado Auditado)  
> Todos los diagramas editables se entregan en formato estándar **Draw.io (`.drawio`)** con conectores verificados.

---

## 1. Diagramas Modulares de Casos de Uso

| Archivo | Propósito Documentado | Actores / Frontera | Correspondencia RF / CU |
| :--- | :--- | :--- | :--- |
| [`CU_00_Macro_General.drawio`](CU_00_Macro_General.drawio) | Mostrar la frontera completa del sistema, la jerarquía de generalización de actores y la interacción macro con los 7 módulos funcionales. | No Autenticado, `ADMINISTRADOR`, `INSTRUCTOR`, `APRENDIZ`, Firebase BaaS | `RF-01`–`RF-28` / `M01`–`M07` |
| [`CU_01_Usuarios_y_Acceso.drawio`](CU_01_Usuarios_y_Acceso.drawio) | Detallar flujos de autenticación, recuperación de acceso, cierre de sesión, validación de rol/estado (`«include»`/`«extend»`) y administración de usuarios. | No Autenticado, Usuario Autenticado, `ADMINISTRADOR`, Firebase Auth/Firestore | `RF-01`–`RF-05` / `CU-01`–`CU-05`, `CU-04b` |
| [`CU_02_Instructores_y_Aprendices.drawio`](CU_02_Instructores_y_Aprendices.drawio) | Representar altas, consultas, ediciones y vinculaciones de instructores y aprendices con grupos de formación. | `ADMINISTRADOR`, `INSTRUCTOR`, `APRENDIZ`, Cloud Firestore | `RF-06`–`RF-11` / `CU-06`–`CU-11` |
| [`CU_03_Grupos_Formacion.drawio`](CU_03_Grupos_Formacion.drawio) | Modelar creación, consulta segmentada por rol e inactivación lógica de grupos preservando historial. | `ADMINISTRADOR`, `INSTRUCTOR`, `APRENDIZ`, Cloud Firestore | `RF-12`–`RF-14` / `CU-12`–`CU-14` |
| [`CU_04_Sesiones_y_Generacion_QR.drawio`](CU_04_Sesiones_y_Generacion_QR.drawio) | Modelar programación, cambio de estado, generación de QR temporal y regeneración de token con invalidación del previo. | `INSTRUCTOR`, `ADMINISTRADOR`, `APRENDIZ`, Firestore/ZXing | `RF-15`–`RF-19` / `CU-15`–`CU-19` |
| [`CU_05_Registro_Asistencia_QR.drawio`](CU_05_Registro_Asistencia_QR.drawio) | Detallar el flujo crítico de permiso de cámara, escaneo ML Kit, validación en servidor (`«include»`) y rechazos controlados (`«extend»`). | `APRENDIZ`, Cámara/ML Kit, Firestore + Rules | `RF-20`, `RF-21` / `CU-20`–`CU-21b` |
| [`CU_06_Consultas_y_Reportes.drawio`](CU_06_Consultas_y_Reportes.drawio) | Representar consultas por aprendiz/grupo/sesión, cálculo de ausencias/porcentajes y generación de reportes consolidados. | `ADMINISTRADOR`, `INSTRUCTOR`, `APRENDIZ`, Cloud Firestore | `RF-22`–`RF-25` / `CU-22`–`CU-25` |
| [`CU_07_Administracion_y_Auditoria.drawio`](CU_07_Administracion_y_Auditoria.drawio) | Modelar supervisión global, tablero de métricas institucionales y consulta inmutable de auditoría (`audit_logs`). | `ADMINISTRADOR`, Cloud Firestore | `RF-26`–`RF-28` / `CU-26`–`CU-28` |

---

## 2. Diagramas de Comportamiento y Estructura

| Archivo | Propósito Documentado | Elementos Clave | Correspondencia |
| :--- | :--- | :--- | :--- |
| [`act-flujo-asistencia-qr.drawio`](act-flujo-asistencia-qr.drawio) | Visualizar decisiones paso a paso entre dispositivo Aprendiz, reglas del servidor Firebase y actualización en vivo al Instructor. | Permiso cámara, parser v1, validación de rol/sesión/token/tiempo/matrícula/duplicado, bifurcación éxito vs rechazo | `RF-20`, `RF-21`, `RN-05`–`RN-10` |
| [`seq-registro-asistencia-qr.drawio`](seq-registro-asistencia-qr.drawio) | Especificar el orden temporal de mensajes entre Instructor, App Instructor, Firebase, App Aprendiz y Aprendiz durante la toma de asistencia. | Generación `qrToken` + `qrExpiresAt`, escaneo, escritura `attendances/{sessionId}_{uid}`, snapshot en vivo | `RF-18`–`RF-21`, `ADR-003` |
| [`clases-dominio.drawio`](clases-dominio.drawio) | Definir el modelo orientado a objetos de la capa `Domain` en Kotlin puro (entidades, enumeraciones, payload QR y contratos de repositorio). | `Usuario`, `Grupo`, `Inscripcion`, `SesionFormacion`, `Asistencia`, `QrPayload`, `RolUsuario`, `EstadoGrupo`, `EstadoSesion`, `EstadoInscripcion`, `AuthRepository`, `GroupRepository`, `SessionRepository`, `AttendanceRepository` | `SRS §6`, `arquitectura-software.md` |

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
