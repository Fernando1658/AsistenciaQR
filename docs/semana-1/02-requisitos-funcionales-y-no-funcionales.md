# 2. Requisitos Funcionales, No Funcionales y Reglas de Negocio — AsistenciaQR

> **Documento:** `docs/semana-1/02-requisitos-funcionales-y-no-funcionales.md`  
> **Etapa:** Semana 1 — Análisis y diseño  
> **Trazabilidad:** Base directa para las Historias de Usuario (`03-historias-de-usuario.md`) y el Modelo de Datos (`04-modelo-entidad-relacion.md`).

---

## 2.1. Requisitos Funcionales (RF)

### Módulo A: Autenticación y Autorización
- **RF-01 — Inicio de sesión:** El sistema debe permitir a docentes/administradores y aprendices iniciar sesión mediante correo electrónico y contraseña autenticados con Firebase Authentication.
- **RF-02 — Identificación de perfil y control de acceso:** Tras autenticar, el sistema debe consultar el rol del usuario (`DOCENTE_ADMIN` o `APRENDIZ`) y restringir las pantallas, acciones y consultas permitidas según su perfil.
- **RF-03 — Cierre de sesión:** El usuario autenticado debe poder cerrar su sesión de forma segura, limpiando el estado activo en la aplicación.
- **RF-04 — Bloqueo de usuarios sin permisos:** Tanto en interfaz como en reglas de seguridad del backend, cualquier intento de ejecutar una operación no autorizada para el rol debe ser rechazado con un mensaje claro.

### Módulo B: Gestión de Grupos (CRUD)
- **RF-05 — Crear grupo:** El `DOCENTE_ADMIN` debe poder crear un grupo indicando código/ficha (único), nombre del curso/programa y descripción o jornada opcional.
- **RF-06 — Listar y consultar grupos:** El `DOCENTE_ADMIN` debe visualizar el listado de sus grupos creados con conteo de aprendices; el `APRENDIZ` solo debe visualizar los grupos en los que está inscrito.
- **RF-07 — Actualizar grupo:** El `DOCENTE_ADMIN` debe poder editar los datos de un grupo existente (nombre, código, descripción, estado activo/inactivo).
- **RF-08 — Eliminar o desactivar grupo:** El `DOCENTE_ADMIN` debe poder eliminar un grupo (o desactivarlo si ya tiene historial de sesiones, preservando la integridad referencial).

### Módulo C: Gestión de Aprendices (CRUD) y Matrícula
- **RF-09 — Registrar aprendiz:** El `DOCENTE_ADMIN` debe poder registrar los datos de un aprendiz (nombre completo, documento de identificación, correo electrónico) y asociarlo a su cuenta de usuario.
- **RF-10 — Listar y buscar aprendices:** El `DOCENTE_ADMIN` debe poder listar los aprendices registrados y filtrar por nombre, documento o grupo.
- **RF-11 — Actualizar datos de aprendiz:** El `DOCENTE_ADMIN` debe poder editar la información básica de un aprendiz (nombre, documento, estado).
- **RF-12 — Eliminar o desvincular aprendiz:** El `DOCENTE_ADMIN` debe poder desvincular a un aprendiz de un grupo o eliminar su registro cuando no exista conflicto de auditoría, o marcarlo como inactivo.
- **RF-13 — Asignar aprendiz a grupo:** El `DOCENTE_ADMIN` debe poder inscribir aprendices en uno o varios grupos específicos.

### Módulo D: Gestión de Sesiones de Clase y Generación de QR
- **RF-14 — Crear sesión de clase:** El `DOCENTE_ADMIN` debe poder crear una sesión seleccionando un grupo, título/tema de la clase, fecha/hora y tiempo de vigencia del código QR (en minutos).
- **RF-15 — Generar y mostrar código QR de sesión:** Al crear o abrir una sesión activa, el sistema debe generar un código QR que contenga un identificador de sesión (`sessionId`), identificador de grupo (`groupId`), token único (`qrToken`) y marca de expiración (`expiresAt`), mostrándolo en pantalla con cuenta regresiva.
- **RF-16 — Regenerar código QR:** Mientras la sesión esté en estado `ACTIVA`, el `DOCENTE_ADMIN` debe poder generar un nuevo token QR (invalidando el anterior) para extender o renovar la ventana de registro.
- **RF-17 — Editar y cerrar sesión:** El `DOCENTE_ADMIN` debe poder modificar el título/observaciones de una sesión y cerrarla manualmente (`CERRADA`), invalidando de inmediato cualquier nuevo registro de asistencia.
- **RF-18 — Listar y eliminar sesiones:** El `DOCENTE_ADMIN` debe poder consultar las sesiones por grupo y eliminar sesiones creadas por error (siempre bajo confirmación).

### Módulo E: Escaneo QR y Registro de Asistencia
- **RF-19 — Escanear código QR:** El `APRENDIZ` debe poder abrir el lector de cámara integrado (ML Kit / CameraX) para leer el código QR proyectado por el docente.
- **RF-20 — Validación integral y registro de asistencia:** Al leer el QR, el sistema debe validar secuencialmente y en backend:
  1. Que el usuario esté autenticado con rol `APRENDIZ` activo.
  2. Que el formato del payload QR sea válido y corresponda a una sesión existente.
  3. Que el `qrToken` coincida con el token vigente de la sesión.
  4. Que la sesión esté en estado `ACTIVA` (no `CERRADA`).
  5. Que el código QR no esté vencido (`hora_servidor <= expiresAt`).
  6. Que el aprendiz pertenezca al grupo de la sesión (`Inscripcion` activa).
  7. Que no exista un registro previo de asistencia del mismo aprendiz para esa misma sesión (anti-duplicado).
  Si todas las validaciones pasan, registra la asistencia con estado `PRESENTE` y marca temporal del servidor.

### Módulo F: Consulta de Historial de Asistencia
- **RF-21 — Historial de asistencia para Docente/Admin:** El `DOCENTE_ADMIN` debe poder consultar el listado de asistentes en tiempo real durante una sesión y revisar el historial filtrado por grupo, sesión o aprendiz.
- **RF-22 — Historial de asistencia para Aprendiz:** El `APRENDIZ` debe poder consultar su historial personal de asistencias agrupado o filtrado por grupo y fecha.

---

## 2.2. Reglas de Negocio y Validación (RN)

| ID | Regla de Negocio | Mecanismo de cumplimiento |
| :--- | :--- | :--- |
| **RN-01** | **Unicidad de asistencia:** Un aprendiz solo puede registrar **una** asistencia por sesión. | Clave determinista del documento de asistencia en Firestore: `{sessionId}_{learnerUid}`, verificada en reglas de seguridad (`!exists(...)`). |
| **RN-02** | **Vigencia del QR:** Ningún registro es válido si `request.time > session.qrExpiresAt`. | Validación tanto en cliente (feedback rápido) como en Firestore Security Rules usando `request.time`. |
| **RN-03** | **Sesión activa obligatoria:** No se admiten asistencias en sesiones `CERRADA` o inexistentes. | Verificación de `session.status == "ACTIVA"` en Firestore Rules y en el repositorio. |
| **RN-04** | **Pertenencia al grupo:** Solo aprendices inscritos en el `groupId` de la sesión pueden registrar asistencia. | Verificación contra colección/documento de inscripción `{groupId}_{learnerUid}` o lista/subcolección autorizada. |
| **RN-05** | **Token QR vigente:** Si el docente regenera el QR, el token anterior queda inmediatamente invalidado. | Comparación exacta `incoming.qrToken == session.qrToken` en validación y reglas. |
| **RN-06** | **Aislamiento de roles:** Un `APRENDIZ` nunca puede crear/modificar grupos, sesiones ni registrar asistencia en nombre de otro aprendiz (`request.auth.uid == incoming.learnerUid`). | Firestore Security Rules basadas en `auth.uid` y rol almacenado en colección `users`. |
| **RN-07** | **Integridad de formularios:** Campos obligatorios (nombre, correo válido, documento numérico/alfanumérico, código de grupo, duración QR > 0) deben validarse antes de enviar a Firebase. | Validadores dedicados en ViewModel / capa Domain con mensajes descriptivos en UI. |
| **RN-08** | **Sin credenciales expuestas:** Los tokens o secretos de Firebase Admin no residen en la app móvil ni en el repositorio Git. | Uso exclusivo de Firebase Auth + Security Rules en cliente; `google-services.json` excluido vía `.gitignore`. |

---

## 2.3. Requisitos No Funcionales (RNF)

| ID | Categoría | Descripción del requisito |
| :--- | :--- | :--- |
| **RNF-01** | **Seguridad** | Todas las comunicaciones deben realizarse sobre HTTPS/TLS provisto por Firebase SDK. Las reglas de Cloud Firestore deben impedir lecturas/escrituras no autorizadas incluso si se manipula la app cliente. |
| **RNF-02** | **Rendimiento** | La detección y decodificación de un código QR legible debe tomar menos de 1.5 segundos en condiciones normales de iluminación; la confirmación del registro en Firestore debe responder en menos de 3 segundos con conexión estable. |
| **RNF-03** | **Usabilidad** | La interfaz debe seguir guías de Material Design 3, con flujo principal de escaneo accesible en máximo 2 toques desde el inicio del aprendiz y mensajes de error comprensibles en español. |
| **RNF-04** | **Compatibilidad** | Aplicación nativa en Kotlin compatible desde **Android 7.0 (API 24)** hasta **Android 15 (API 35)**, orientada a pantallas móviles estándar. |
| **RNF-05** | **Mantenibilidad** | Código estructurado bajo arquitectura **MVVM** con separación clara en capas (`ui`, `viewmodel`, `data`, `domain`, `util`) y nomenclatura consistente en Kotlin. |
| **RNF-06** | **Confiabilidad / Integridad** | El modelo de datos y las reglas deben garantizar atomicidad e idempotencia al registrar asistencia, evitando condiciones de carrera por doble escaneo rápido. |
| **RNF-07** | **Privacidad** | Manejo explícito de permisos en tiempo de ejecución (`CAMERA`) solicitándolo únicamente cuando el aprendiz ingresa al escáner, con explicación clara si es denegado. |
| **RNF-08** | **Verificabilidad** | Las reglas críticas de validación de QR, expiración, permisos y duplicidad deben contar con pruebas unitarias y de integración automatizadas. |

---

## 2.4. Matriz de Trazabilidad Inicial (Módulos ↔ RF ↔ RN)

| Módulo | Requisitos Funcionales | Reglas de Negocio Aplicables |
| :--- | :--- | :--- |
| Autenticación y Roles | RF-01, RF-02, RF-03, RF-04 | RN-06, RN-08 |
| Gestión de Grupos | RF-05, RF-06, RF-07, RF-08 | RN-06, RN-07 |
| Gestión de Aprendices | RF-09, RF-10, RF-11, RF-12, RF-13 | RN-04, RN-06, RN-07 |
| Sesiones y Generación QR | RF-14, RF-15, RF-16, RF-17, RF-18 | RN-02, RN-03, RN-05, RN-07 |
| Escaneo y Registro Asistencia | RF-19, RF-20 | RN-01, RN-02, RN-03, RN-04, RN-05, RN-06 |
| Historial de Asistencia | RF-21, RF-22 | RN-06 |
