# Especificación de Requisitos de Software (SRS) — AsistenciaQR

> **Documento Maestro:** `docs/semana-1/00-SRS-AsistenciaQR.md`  
> **Estándar de referencia:** IEEE 830 / ISO/IEC/IEEE 29148 (adaptado a MVP ágil de 4 semanas)  
> **Versión:** 1.0 (Semana 1 — Análisis y diseño)  
> **Proyecto:** AsistenciaQR — Aplicación Android nativa para control de asistencia mediante códigos QR

---

## 1. Introducción

### 1.1. Propósito
Establecer la especificación formal, completa y verificable de requisitos funcionales, no funcionales, reglas de negocio, estados del sistema e interfaces para el MVP **AsistenciaQR**, sirviendo como documento raíz para el diseño de casos de uso, arquitectura, desarrollo en Firebase/Android y pruebas de calidad.

### 1.2. Alcance del sistema
**AsistenciaQR** es una aplicación móvil nativa para **Android (Kotlin)** conectada a **Firebase** (Authentication y Cloud Firestore) orientada al control de asistencia en sesiones de clase educativas.

El MVP comprende cinco módulos fundamentales:
1. **M01 — Autenticación y Control de Acceso** (`DOCENTE_ADMIN` y `APRENDIZ`).
2. **M02 — Gestión de Grupos y Aprendices (CRUD)** e inscripciones grupo-aprendiz.
3. **M03 — Gestión de Sesiones de Clase y Generación de QR** temporal.
4. **M04 — Escaneo QR y Registro Validado de Asistencia**.
5. **M05 — Consulta de Historial de Asistencia**.

Quedan fuera del alcance del MVP: geolocalización GPS, biometría, exportación avanzada BI/PDF, mensajería/push y sincronización offline diferida.

### 1.3. Definiciones y acrónimos
- **MVP:** Producto Mínimo Viable (*Minimum Viable Product*).
- **DOCENTE_ADMIN:** Perfil con permisos administrativos sobre grupos, aprendices, sesiones, generación de QR y auditoría de asistencias.
- **APRENDIZ:** Perfil de estudiante habilitado para escanear códigos QR de sus grupos inscritos y consultar su historial personal.
- **qrToken:** Identificador único aleatorio vigente asociado a una sesión de clase activa.
- **BaaS:** *Backend as a Service* (Firebase Authentication + Cloud Firestore + Security Rules).

### 1.4. Documentos derivados del SRS
- [`01-problema-y-usuarios.md`](01-problema-y-usuarios.md) — Contexto, perfiles y supuestos.
- [`02-requisitos-funcionales-y-no-funcionales.md`](02-requisitos-funcionales-y-no-funcionales.md) — Detalle de `RF-01..RF-22`, `RN-01..RN-08` y `RNF-01..RNF-08`.
- [`03-historias-de-usuario.md`](03-historias-de-usuario.md) — Historias `HU-01..HU-23` con criterios de aceptación.
- [`04-modelo-entidad-relacion.md`](04-modelo-entidad-relacion.md) — MER y proyección Cloud Firestore.
- [`05-arquitectura-sistema.md`](05-arquitectura-sistema.md) — Arquitectura MVVM + Firebase + contrato QR.
- [`06-prototipos-interfaces.md`](06-prototipos-interfaces.md) — Prototipos UI (`P-01..P-08`) con paleta `#1D4ED8` (Docente) y `#258d19` (Aprendiz).
- [`07-casos-de-uso.md`](07-casos-de-uso.md) — Catálogo de casos de uso (`CU-01..CU-22`) y diagramas UML modulares en [`diagramas/casos-de-uso/`](../../docs/semana-1/diagramas/casos-de-uso/).

---

## 2. Descripción General

### 2.1. Perspectiva del producto
Sistema cliente-BaaS compuesto por una app móvil Android (Kotlin + Jetpack Compose + MVVM) y servicios administrados de Google Firebase sobre HTTPS/TLS. No depende de servidores intermedios propios para el MVP.

### 2.2. Actores y perfiles de usuario
| Actor | Tipo | Responsabilidades principales |
| :--- | :--- | :--- |
| **Usuario No Autenticado** | Principal (previo) | Ingresar credenciales válidas en pantalla de Login (`RF-01`). |
| **Docente / Administrador (`DOCENTE_ADMIN`)** | Principal | Administrar grupos, aprendices e inscripciones; crear/cerrar sesiones; generar/regenerar QR; consultar historial completo. |
| **Aprendiz (`APRENDIZ`)** | Principal | Visualizar grupos inscritos; escanear QR vigente con cámara; registrar asistencia personal; consultar historial propio. |
| **Firebase (Auth & Firestore)** | Sistema externo | Emitir tokens de sesión, proveer hora oficial (`request.time`), ejecutar reglas de seguridad y almacenar datos en tiempo real. |

### 2.3. Restricciones generales
- Plataforma objetivo: Android nativo en Kotlin (API 24+ a API 35).
- Lector QR mediante CameraX + Google ML Kit Barcode Scanning (`FORMAT_QR_CODE`); generador QR con `com.google.zxing:core`.
- Cero almacenamiento de contraseñas o credenciales privadas (`google-services.json`, keystores) en el repositorio Git.
- Ejecución estricta en 4 semanas priorizando flujos centrales.

### 2.4. Supuestos y dependencias
1. Un único rol `DOCENTE_ADMIN` concentra funciones de administración y docencia durante el MVP.
2. El tiempo de vigencia del QR es configurable entre **1 y 60 minutos** (por defecto **5 minutos**, con accesos rápidos en UI de 3, 5, 10 y 15 min) y es regenerable mientras la sesión siga `ACTIVA`.
3. La relación entre `GRUPO` y `APRENDIZ` es N:M a través de `INSCRIPCION` (`{groupId}_{aprendizUid}`).
4. La validez temporal del QR y la hora de registro se evalúan exclusivamente contra la hora del servidor de Firebase.
5. Se requiere conectividad a internet durante autenticación, creación de sesión y escaneo/registro de asistencia.

---

## 3. Requisitos Específicos

### 3.1. Resumen de Requisitos Funcionales por Módulo
| Módulo | Requisitos cubiertos | Descripción resumida |
| :--- | :--- | :--- |
| **M01 · Autenticación y Acceso** | `RF-01`, `RF-02`, `RF-03`, `RF-04` | Login con correo/contraseña, verificación de rol y estado `activo`, cierre de sesión, bloqueo de accesos no autorizados. |
| **M02 · Grupos y Aprendices (CRUD)** | `RF-05`..`RF-13` | CRUD de grupos, CRUD de aprendices, búsqueda/filtro y matrícula (`INSCRIPCION`) en uno o varios grupos. |
| **M03 · Sesiones y Generación QR** | `RF-14`..`RF-18` | Crear sesión con vigencia QR, generar QR v1, regenerar token QR, editar/cerrar sesión manualmente, listar/eliminar sesiones. |
| **M04 · Escaneo QR y Asistencia** | `RF-19`, `RF-20` | Lectura CameraX/ML Kit y validación secuencial (rol, formato QR, token vigente, sesión `ACTIVA`, `request.time <= qrExpiresAt`, inscripción `ACTIVA`, anti-duplicado). |
| **M05 · Historial de Asistencia** | `RF-21`, `RF-22` | Conteo en vivo y filtros por grupo/sesión/aprendiz para `DOCENTE_ADMIN`; historial personal cronológico para `APRENDIZ`. |

*(El detalle completo de cada requisito, regla de negocio `RN-01..RN-08` y `RNF-01..RNF-08` reside en [`02-requisitos-funcionales-y-no-funcionales.md`](02-requisitos-funcionales-y-no-funcionales.md)).*

### 3.2. Interfaces Externas
1. **Interfaz de Usuario (UI):** Material Design 3 con Jetpack Compose. Paleta diferenciada: `#1D4ED8` (Docente/Admin) y `#258d19` (Aprendiz).
2. **Interfaz de Hardware:** Cámara trasera del dispositivo Android mediante CameraX con manejo explícito de permiso `android.permission.CAMERA` y soporte de flash/linterna.
3. **Interfaz de Software / BaaS:** Firebase Android SDK (`firebase-bom:35.2.0` con `firebase-auth` y `firebase-firestore`) sobre HTTPS/TLS con reglas declarativas en servidor.

---

## 4. Estados y Transiciones de Entidades Críticas

### 4.1. Estados de `SESION_CLASE`
| Estado | Descripción | Transiciones permitidas | Regla asociada |
| :--- | :--- | :--- | :--- |
| `ACTIVA` | Sesión abierta al crearla; admite escaneo mientras `qrToken` coincida y `request.time <= qrExpiresAt`. | `ACTIVA → ACTIVA` (regenerar `qrToken` y `qrExpiresAt`)<br/>`ACTIVA → CERRADA` (cierre manual del docente) | `RN-02`, `RN-03`, `RN-05` |
| `CERRADA` | Sesión finalizada (`cerradaEn` registrado). Rechaza todo nuevo intento de asistencia. | Estado terminal en MVP | `RN-03` |

### 4.2. Estados de `GRUPO`, `USUARIO` e `INSCRIPCION`
- **`USUARIO.activo`:** `true` (habilitado) ↔ `false` (deshabilitado; impide login y registros).
- **`GRUPO.activo`:** `true` (operativo para nuevas sesiones) ↔ `false` (desactivado lógicamente si posee historial).
- **`INSCRIPCION.estado`:** `ACTIVA` (habilitado para registrar asistencia en sesiones del grupo) ↔ `INACTIVA` (desvinculado; bloquea futuros registros sin borrar historial previo).
- **`ASISTENCIA.estado`:** `PRESENTE` (registro único e inmutable por aprendiz autenticado).

---

## 5. Matriz Maestra de Trazabilidad (Módulo ↔ RF ↔ HU ↔ CU ↔ RN)

| Módulo | RF SRS | Historias de Usuario | Casos de Uso | Reglas de Negocio | Diagrama UML |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **M01 · Autenticación y Acceso** | `RF-01`..`RF-04` | `HU-01`..`HU-04` | `CU-01`..`CU-04` | `RN-06`, `RN-07`, `RN-08` | `CU_01_Autenticacion_y_Acceso.drawio` |
| **M02 · Grupos y Aprendices** | `RF-05`..`RF-13` | `HU-05`..`HU-13` | `CU-05`..`CU-11` | `RN-04`, `RN-06`, `RN-07` | `CU_02_Gestion_Grupos_y_Aprendices.drawio` |
| **M03 · Sesiones y QR** | `RF-14`..`RF-18` | `HU-14`..`HU-17` | `CU-12`..`CU-16` | `RN-02`, `RN-03`, `RN-05`, `RN-07` | `CU_03_Sesiones_y_Generacion_QR.drawio` |
| **M04 · Escaneo y Asistencia** | `RF-19`, `RF-20` | `HU-18`..`HU-21` | `CU-17`..`CU-20` | `RN-01`..`RN-06` | `CU_04_Escaneo_QR_y_Registro_Asistencia.drawio` |
| **M05 · Historial de Asistencia** | `RF-21`, `RF-22` | `HU-22`, `HU-23` | `CU-21`, `CU-22` | `RN-06` | `CU_05_Consulta_Historial_Asistencia.drawio` |
