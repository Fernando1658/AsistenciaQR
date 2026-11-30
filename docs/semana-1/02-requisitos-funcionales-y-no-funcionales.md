# 2. Requisitos Funcionales, No Funcionales y Reglas de Negocio — AsistenciaQR

> **Documento:** `docs/semana-1/02-requisitos-funcionales-y-no-funcionales.md`  
> **Etapa:** Semana 1 — Análisis y diseño  
> **Trazabilidad:** Alineado con [`00-SRS-AsistenciaQR.md`](00-SRS-AsistenciaQR.md), [`03-historias-de-usuario.md`](03-historias-de-usuario.md) (`HU-01`–`HU-23`), [`04-modelo-entidad-relacion.md`](04-modelo-entidad-relacion.md) y [`07-casos-de-uso.md`](07-casos-de-uso.md) (`CU-01`–`CU-22`).

---

## 2.1. Requisitos Funcionales (RF)

### Módulo A (M01): Autenticación y Autorización

| ID | Requisito | Descripción verificable | Actor autorizado | Prioridad | Trazabilidad (HU / CU / RN) |
| :--- | :--- | :--- | :--- | :---: | :--- |
| **RF-01** | **Inicio de sesión** | El sistema debe permitir iniciar sesión mediante correo electrónico y contraseña autenticados contra Firebase Authentication, validando formato local antes del envío. | `DOCENTE_ADMIN`, `APRENDIZ` | Must | `HU-01` · `CU-01` · `RN-07`, `RN-08` |
| **RF-02** | **Identificación de perfil y control de acceso** | Tras autenticar, la aplicación debe consultar `users/{uid}` en Cloud Firestore, verificar `activo == true` y restringir vistas y acciones según `rol` (`DOCENTE_ADMIN` o `APRENDIZ`). | Sistema (`Auth` + `Firestore`) | Must | `HU-02` · `CU-02` · `RN-06` |
| **RF-03** | **Cierre de sesión** | El usuario autenticado debe poder cerrar su sesión desde el menú principal, invalidando la sesión en Firebase Auth y limpiando el estado activo en ViewModels. | `DOCENTE_ADMIN`, `APRENDIZ` | Must | `HU-03` · `CU-03` |
| **RF-04** | **Bloqueo de usuarios sin permisos** | Tanto en la navegación de la UI como en Firestore Security Rules, cualquier operación ejecutada por un rol no autorizado o usuario inactivo debe ser rechazada con mensaje claro. | Sistema (`UI` + `Rules`) | Must | `HU-04`, `HU-21` · `CU-04` · `RN-06` |

### Módulo B (M02): Gestión de Grupos (CRUD)

| ID | Requisito | Descripción verificable | Actor autorizado | Prioridad | Trazabilidad (HU / CU / RN) |
| :--- | :--- | :--- | :--- | :---: | :--- |
| **RF-05** | **Crear grupo** | Debe permitir crear un grupo académico registrando `codigoFicha` (único), `nombre` y `descripcion` opcional, asociando automáticamente el `docenteUid` autenticado. | `DOCENTE_ADMIN` | Must | `HU-05` · `CU-05` · `RN-06`, `RN-07` |
| **RF-06** | **Listar y consultar grupos** | El docente visualiza sus grupos creados junto al conteo de aprendices inscritos; el aprendiz visualiza únicamente los grupos donde tiene inscripción `ACTIVA`. | `DOCENTE_ADMIN`, `APRENDIZ` (solo lectura propia) | Must | `HU-06` · `CU-06` · `RN-06` |
| **RF-07** | **Actualizar grupo** | Debe permitir modificar `codigoFicha`, `nombre`, `descripcion` y estado `activo` de un grupo perteneciente al docente, validando campos obligatorios. | `DOCENTE_ADMIN` | Should | `HU-07` · `CU-07` · `RN-06`, `RN-07` |
| **RF-08** | **Eliminar o desactivar grupo** | Debe permitir eliminar un grupo sin sesiones asociadas o ejecutar desactivación lógica (`activo = false`) cuando ya exista historial de sesiones/asistencias para preservar la integridad referencial. | `DOCENTE_ADMIN` | Should | `HU-08` · `CU-07` · `RN-06` |

### Módulo C (M02): Gestión de Aprendices (CRUD) y Matrícula

| ID | Requisito | Descripción verificable | Actor autorizado | Prioridad | Trazabilidad (HU / CU / RN) |
| :--- | :--- | :--- | :--- | :---: | :--- |
| **RF-09** | **Registrar aprendiz** | Debe permitir dar de alta a un aprendiz con `nombreCompleto`, `documento` (único), `email` válido y rol `APRENDIZ` en estado `activo = true`. | `DOCENTE_ADMIN` | Must | `HU-09` · `CU-08` · `RN-06`, `RN-07` |
| **RF-10** | **Listar y buscar aprendices** | Debe listar los aprendices registrados permitiendo búsqueda en tiempo real por nombre, número de documento o grupo asignado. | `DOCENTE_ADMIN` | Must | `HU-10` · `CU-09` · `RN-06` |
| **RF-11** | **Actualizar datos de aprendiz** | Debe permitir editar el nombre completo, documento de identidad o estado de habilitación (`activo`) de un aprendiz existente. | `DOCENTE_ADMIN` | Should | `HU-11` · `CU-09` · `RN-06`, `RN-07` |
| **RF-12** | **Eliminar o desvincular aprendiz** | Debe permitir cambiar la inscripción de un aprendiz en un grupo a estado `INACTIVA` (conservando asistencias previas) o desvincularlo bajo confirmación. | `DOCENTE_ADMIN` | Should | `HU-13` · `CU-11` · `RN-04`, `RN-06` |
| **RF-13** | **Asignar aprendiz a grupo** | Debe permitir inscribir un aprendiz en uno o varios grupos mediante documento determinista `enrollments/{groupId}_{aprendizUid}` sin permitir duplicados activos. | `DOCENTE_ADMIN` | Must | `HU-12` · `CU-10` · `RN-04`, `RN-06` |

### Módulo D (M03): Gestión de Sesiones de Clase y Generación de QR

| ID | Requisito | Descripción verificable | Actor autorizado | Prioridad | Trazabilidad (HU / CU / RN) |
| :--- | :--- | :--- | :--- | :---: | :--- |
| **RF-14** | **Crear sesión de clase** | Debe permitir crear una sesión seleccionando un grupo activo, `titulo` del tema, `descripcion` opcional y `duracionMinutos` (`1..60`, defecto `5`), iniciando en estado `ACTIVA`. | `DOCENTE_ADMIN` | Must | `HU-14` · `CU-12` · `RN-02`, `RN-03`, `RN-07` |
| **RF-15** | **Generar y mostrar código QR** | Debe generar un código QR (ZXing Core) con payload JSON v1 (`v`, `sessionId`, `groupId`, `qrToken`) sobre fondo blanco de alto contraste, acompañado de temporizador regresivo y conteo de asistentes en vivo. | `DOCENTE_ADMIN` | Must | `HU-15` · `CU-13`, `CU-14` · `RN-02`, `RN-05` |
| **RF-16** | **Regenerar código QR** | Mientras la sesión permanezca `ACTIVA`, debe permitir generar un nuevo `qrToken` y recalcular `qrExpiresAt`, invalidando de inmediato cualquier copia del QR anterior. | `DOCENTE_ADMIN` | Must | `HU-16` · `CU-15` · `RN-02`, `RN-05` |
| **RF-17** | **Editar y cerrar sesión** | Debe permitir actualizar título/descripción de una sesión y cerrarla manualmente (`status = CERRADA`, guardando `cerradaEn`), bloqueando nuevos registros de asistencia. | `DOCENTE_ADMIN` | Must | `HU-17` · `CU-16` · `RN-03`, `RN-06` |
| **RF-18** | **Listar y eliminar sesiones** | Debe listar las sesiones de cada grupo ordenadas cronológicamente y permitir eliminar bajo confirmación únicamente sesiones sin asistencias registradas. | `DOCENTE_ADMIN` | Should | `HU-17` · `CU-16` · `RN-06` |

### Módulo E (M04): Escaneo QR y Registro de Asistencia

| ID | Requisito | Descripción verificable | Actor autorizado | Prioridad | Trazabilidad (HU / CU / RN) |
| :--- | :--- | :--- | :--- | :---: | :--- |
| **RF-19** | **Escanear código QR** | Debe solicitar el permiso `CAMERA` en tiempo de ejecución y abrir el lector CameraX + Google ML Kit (`FORMAT_QR_CODE`) para decodificar el QR proyectado por el docente. | `APRENDIZ` | Must | `HU-18`, `HU-19` · `CU-17`, `CU-18` · `RNF-07` |
| **RF-20** | **Validación integral y registro** | Al decodificar el QR, debe validar en cliente y en Firestore Security Rules todas las condiciones de autenticidad, vigencia, pertenencia y unicidad antes de guardar `attendances/{sessionId}_{uid}` como `PRESENTE` con `serverTimestamp()`. | `APRENDIZ` + `Firestore Rules` | Must | `HU-19`, `HU-20`, `HU-21` · `CU-19`, `CU-20`, `CU-20b` · `RN-01`..`RN-06` |

#### Secuencia de validaciones obligatorias de `RF-20`

| Paso | Validación ejecutada | Capa que garantiza el control | Respuesta esperada ante fallo | Regla |
| :---: | :--- | :--- | :--- | :---: |
| **1** | Usuario autenticado con rol `APRENDIZ` y `activo == true` | Firebase Auth + Firestore Rules | *"Usuario sin permisos para registrar asistencia"* | `RN-06` |
| **2** | Payload JSON v1 válido (`v == 1`, `sessionId`, `groupId`, `qrToken`) | `QrPayloadParser` (Android) | *"Código QR no reconocido por AsistenciaQR"* | `RN-07` |
| **3** | Sesión existente y en estado `ACTIVA` | App + Firestore Rules | *"La sesión ya fue cerrada por el docente"* | `RN-03` |
| **4** | Coincidencia exacta `qrToken == session.qrToken` | App + Firestore Rules | *"El código QR fue reemplazado o no es válido"* | `RN-05` |
| **5** | Vigencia contra hora del servidor (`request.time <= qrExpiresAt`) | App + Firestore Rules (`request.time`) | *"El código QR ha expirado"* | `RN-02` |
| **6** | Inscripción `ACTIVA` en `enrollments/{groupId}_{uid}` | App + Firestore Rules (`get()`) | *"No perteneces al grupo de esta sesión"* | `RN-04` |
| **7** | Inexistencia previa de `attendances/{sessionId}_{uid}` | App + Firestore Rules (`!exists()`) | *"Ya registraste tu asistencia en esta sesión"* | `RN-01` |

### Módulo F (M05): Consulta de Historial de Asistencia

| ID | Requisito | Descripción verificable | Actor autorizado | Prioridad | Trazabilidad (HU / CU / RN) |
| :--- | :--- | :--- | :--- | :---: | :--- |
| **RF-21** | **Historial para Docente/Admin** | Debe mostrar el listado de asistentes en vivo durante la sesión y permitir consultar el historial filtrado por grupo, sesión o aprendiz con porcentaje frente a inscritos activos. | `DOCENTE_ADMIN` | Must | `HU-22` · `CU-21` · `RN-06` |
| **RF-22** | **Historial personal para Aprendiz** | Debe permitir al aprendiz consultar exclusivamente sus propios registros (`aprendizUid == auth.uid`) ordenados del más reciente al más antiguo, con filtro opcional por grupo. | `APRENDIZ` | Must | `HU-23` · `CU-22` · `RN-06` |

---

## 2.2. Reglas de Negocio y Validación (RN)

| ID | Regla de Negocio | Mecanismo técnico de cumplimiento |
| :--- | :--- | :--- |
| **RN-01** | **Unicidad de asistencia:** Un aprendiz solo puede registrar **una** asistencia por sesión. | Clave determinista del documento en Firestore: `attendances/{sessionId}_{aprendizUid}`, validada con `!exists(...)` en Security Rules. |
| **RN-02** | **Vigencia del QR:** Ningún registro es válido si `request.time > session.qrExpiresAt`. | Validación en cliente para feedback inmediato y en Firestore Security Rules mediante `request.time` del servidor. |
| **RN-03** | **Sesión activa obligatoria:** No se admiten asistencias en sesiones `CERRADA` o inexistentes. | Verificación de `session.status == "ACTIVA"` en Firestore Rules y en el repositorio. |
| **RN-04** | **Pertenencia al grupo:** Solo aprendices con inscripción `ACTIVA` en el `groupId` de la sesión pueden registrar asistencia. | Consulta O(1) al documento determinista `enrollments/{groupId}_{aprendizUid}` dentro de la regla de seguridad. |
| **RN-05** | **Token QR vigente:** Si el docente regenera el QR, el token anterior queda inmediatamente invalidado. | Comparación exacta `request.resource.data.qrTokenUsado == session.data.qrToken` en Firestore Rules. |
| **RN-06** | **Aislamiento de roles (OWASP MASVS-AUTH-1):** Ningún `APRENDIZ` puede crear/modificar grupos, sesiones ni registrar asistencia por otro usuario (`request.auth.uid == aprendizUid`). | Reglas de seguridad declarativas en servidor; nunca se confía únicamente en ocultamiento visual en la app. |
| **RN-07** | **Integridad de formularios:** Campos obligatorios (nombre, correo válido, documento, código de grupo, duración QR `1..60`) deben validarse antes de enviar a Firebase. | Validadores puros en la capa `domain/validator/` verificables mediante pruebas unitarias. |
| **RN-08** | **Protección de credenciales:** Ningún secreto administrativo ni `google-services.json` real se almacena en código fuente ni en el repositorio Git. | Exclusión estricta vía `.gitignore` y uso exclusivo de credenciales de cliente Firebase Auth + Security Rules. |

---

## 2.3. Requisitos No Funcionales (RNF)

| ID | Categoría | Criterio medible y especificación |
| :--- | :--- | :--- |
| **RNF-01** | **Seguridad (OWASP MASVS)** | Toda comunicación usa HTTPS/TLS mediante Firebase Android SDK. Las Firestore Security Rules aplican control de acceso en servidor (*Never Trust the Client*) manteniéndose dentro de la cuota de máximo 10 llamadas `get()`/`exists()` por petición (el flujo crítico usa <= 4 lecturas). |
| **RNF-02** | **Rendimiento** | La detección del QR con ML Kit (`FORMAT_QR_CODE`) debe completarse en < 1.5 s bajo iluminación normal; el registro en Firestore debe confirmar en < 3 s con red estable. |
| **RNF-03** | **Usabilidad (Material 3)** | Flujo principal de escaneo accesible en máximo 2 toques desde el Panel Aprendiz; identidad visual diferenciada (`#1D4ED8` Docente / `#258d19` Aprendiz) y mensajes claros en español. |
| **RNF-04** | **Compatibilidad** | Aplicación nativa Kotlin compatible con **Android 7.0 (API 24)** hasta **Android 15 (API 35)**. |
| **RNF-05** | **Mantenibilidad** | Arquitectura **MVVM + Repository** con separación en capas (`ui`, `viewmodel`, `domain`, `data`, `util`) y manejo de estado reactivo mediante `StateFlow`. |
| **RNF-06** | **Confiabilidad e Idempotencia** | Uso de claves compuestas deterministas (`{sessionId}_{uid}`) para impedir condiciones de carrera ante doble lectura rápida de cámara. |
| **RNF-07** | **Privacidad y Permisos** | Solicitud en tiempo de ejecución de `android.permission.CAMERA` únicamente al abrir el escáner, con manejo explícito ante denegación. |
| **RNF-08** | **Verificabilidad** | Validadores de QR, reglas de negocio y repositorios deben contar con pruebas unitarias e instrumentadas/integración automatizadas. |

---

## 2.4. Matriz Maestra de Trazabilidad (Módulos ↔ RF ↔ HU ↔ CU ↔ RN)

| Módulo | Requisitos Funcionales | Historias de Usuario | Casos de Uso | Reglas de Negocio |
| :--- | :--- | :--- | :--- | :--- |
| **M01 · Autenticación y Roles** | `RF-01` – `RF-04` | `HU-01` – `HU-04` | `CU-01` – `CU-04` | `RN-06`, `RN-07`, `RN-08` |
| **M02 · Grupos y Aprendices** | `RF-05` – `RF-13` | `HU-05` – `HU-13` | `CU-05` – `CU-11` | `RN-04`, `RN-06`, `RN-07` |
| **M03 · Sesiones y Generación QR** | `RF-14` – `RF-18` | `HU-14` – `HU-17` | `CU-12` – `CU-16` | `RN-02`, `RN-03`, `RN-05`, `RN-07` |
| **M04 · Escaneo y Registro Asistencia** | `RF-19`, `RF-20` | `HU-18` – `HU-21` | `CU-17` – `CU-20b` | `RN-01` – `RN-06` |
| **M05 · Historial de Asistencia** | `RF-21`, `RF-22` | `HU-22`, `HU-23` | `CU-21`, `CU-22` | `RN-06` |
