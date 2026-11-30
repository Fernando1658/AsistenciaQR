# 3. Historias de Usuario — AsistenciaQR

> **Documento:** `docs/semana-1/03-historias-de-usuario.md`  
> **Etapa:** Semana 1 — Análisis y diseño  
> **Total de Historias:** 23 (`HU-01` a `HU-23`)  
> **Trazabilidad:** Alineado con [`00-SRS-AsistenciaQR.md`](00-SRS-AsistenciaQR.md), [`02-requisitos-funcionales-y-no-funcionales.md`](02-requisitos-funcionales-y-no-funcionales.md) (`RF-01`–`RF-22`, `RN-01`–`RN-08`) y [`07-casos-de-uso.md`](07-casos-de-uso.md) (`CU-01`–`CU-22`).

---

## Convenciones
- **Prioridad MoSCoW:** `Must` (indispensable para el MVP), `Should` (importante), `Could` (deseable).
- **Criterios de aceptación:** Redactados en formato **Dado / Cuando / Entonces**, contemplando escenarios exitosos y validaciones negativas.

---

## Épica 1: Autenticación y Control de Acceso (M01)

### HU-01: Inicio de sesión con correo y contraseña
- **Como** usuario registrado (`DOCENTE_ADMIN` o `APRENDIZ`),  
- **Quiero** iniciar sesión ingresando mi correo electrónico y contraseña,  
- **Para** autenticar mi identidad de forma segura en la aplicación.
- **Prioridad:** Must | **RF:** RF-01 | **CU:** CU-01 | **RN:** RN-07, RN-08
- **Criterios de aceptación:**
  1. **Dado** que ingreso un correo con formato inválido o una contraseña menor a 6 caracteres, **cuando** presiono "Ingresar", **entonces** la app muestra un error de validación local sin enviar la petición a Firebase.
  2. **Dado** que ingreso credenciales válidas registradas en Firebase Authentication, **cuando** presiono "Ingresar", **entonces** se deshabilita el botón durante la carga y se autentica la sesión exitosamente.
  3. **Dado** que ingreso credenciales incorrectas, **cuando** Firebase responde con error de autenticación, **entonces** la app muestra un mensaje claro en español sin exponer detalles técnicos internos.

### HU-02: Identificación de perfil y verificación de cuenta activa
- **Como** usuario autenticado,  
- **Quiero** que la aplicación consulte mi rol y estado de cuenta al iniciar,  
- **Para** acceder automáticamente al panel que corresponde a mi perfil.
- **Prioridad:** Must | **RF:** RF-02 | **CU:** CU-02 | **RN:** RN-06
- **Criterios de aceptación:**
  1. **Dado** un usuario autenticado cuyo perfil en `users/{uid}` tiene `rol = DOCENTE_ADMIN` y `activo = true`, **cuando** inicia la app o termina el Login, **entonces** es redirigido al Panel Principal del Docente.
  2. **Dado** un usuario autenticado cuyo perfil tiene `rol = APRENDIZ` y `activo = true`, **cuando** accede, **entonces** es redirigido al Panel Principal del Aprendiz.
  3. **Dado** un usuario marcado con `activo = false` o sin perfil válido en Firestore, **cuando** intenta ingresar, **entonces** la app cierra su sesión inmediatamente y muestra que su cuenta está deshabilitada.

### HU-03: Cierre de sesión seguro
- **Como** usuario autenticado,  
- **Quiero** cerrar mi sesión desde el menú superior,  
- **Para** proteger mi cuenta en caso de compartir el dispositivo.
- **Prioridad:** Must | **RF:** RF-03 | **CU:** CU-03
- **Criterios de aceptación:**
  1. **Dado** que estoy en el Panel Docente o en el Panel Aprendiz, **cuando** selecciono "Cerrar sesión" y confirmo, **entonces** Firebase Auth cierra la sesión, se limpia el estado de los ViewModels y se regresa a la pantalla de Login.

### HU-04: Bloqueo de acciones y rutas sin permisos
- **Como** administrador del sistema,  
- **Quiero** impedir que un perfil ejecute operaciones no autorizadas tanto en la interfaz como en Firestore,  
- **Para** proteger la integridad académica y los datos de asistencia.
- **Prioridad:** Must | **RF:** RF-04 | **CU:** CU-04 | **RN:** RN-06
- **Criterios de aceptación:**
  1. **Dado** un usuario con rol `APRENDIZ`, **cuando** navega por la app, **entonces** no visualiza opciones de creación/edición de grupos, aprendices ni sesiones.
  2. **Dado** un intento directo de escritura no autorizada hacia Firestore desde un perfil `APRENDIZ` (por ejemplo crear un grupo o alterar una sesión), **cuando** se ejecuta la petición, **entonces** las Firestore Security Rules la rechazan con permiso denegado.

---

## Épica 2: Gestión de Grupos, Aprendices e Inscripciones (M02)

### HU-05: Creación de grupo académico
- **Como** `DOCENTE_ADMIN`,  
- **Quiero** crear un grupo indicando código/ficha, nombre del curso y descripción opcional,  
- **Para** organizar mis clases y matricular aprendices.
- **Prioridad:** Must | **RF:** RF-05 | **CU:** CU-05 | **RN:** RN-06, RN-07
- **Criterios de aceptación:**
  1. **Dado** que completo un código/ficha no vacío y un nombre de grupo válido, **cuando** presiono "Guardar", **entonces** se crea el documento en `groups` con `activo = true` y aparece en el listado.
  2. **Dado** que intento crear un grupo con código duplicado o campos obligatorios vacíos, **cuando** envío el formulario, **entonces** la app bloquea el guardado y muestra el error específico.

### HU-06: Consulta de grupos según el perfil del usuario
- **Como** usuario autenticado (`DOCENTE_ADMIN` o `APRENDIZ`),  
- **Quiero** visualizar el listado de los grupos asociados a mi cuenta,  
- **Para** identificar rápidamente las clases activas y acceder a sus acciones.
- **Prioridad:** Must | **RF:** RF-06 | **CU:** CU-06 | **RN:** RN-06
- **Criterios de aceptación:**
  1. **Dado** que soy `DOCENTE_ADMIN`, **cuando** abro mi panel principal, **entonces** veo mis grupos activos junto al total de aprendices inscritos.
  2. **Dado** que soy `APRENDIZ`, **cuando** abro mi panel principal, **entonces** visualizo únicamente los grupos donde tengo una inscripción `ACTIVA`.

### HU-07: Edición de datos de un grupo existente
- **Como** `DOCENTE_ADMIN`,  
- **Quiero** modificar el nombre, código o descripción de un grupo creado por mí,  
- **Para** corregir errores de registro o actualizar información de la asignatura.
- **Prioridad:** Should | **RF:** RF-07 | **CU:** CU-07 | **RN:** RN-06, RN-07
- **Criterios de aceptación:**
  1. **Dado** un grupo existente de mi propiedad, **cuando** edito su nombre o descripción con datos válidos y guardo, **entonces** el cambio se refleja de inmediato en Firestore y en la lista.
  2. **Dado** que dejo el nombre o el código vacío al editar, **cuando** intento guardar, **entonces** el formulario impide actualizar y señala el campo inválido.

### HU-08: Desactivación o eliminación segura de un grupo
- **Como** `DOCENTE_ADMIN`,  
- **Quiero** desactivar un grupo con historial o eliminar uno vacío bajo confirmación,  
- **Para** mantener depurado mi catálogo sin perder registros históricos de asistencia.
- **Prioridad:** Should | **RF:** RF-08 | **CU:** CU-07 | **RN:** RN-06
- **Criterios de aceptación:**
  1. **Dado** un grupo que ya tiene sesiones de clase asociadas, **cuando** confirmo su desactivación/eliminación, **entonces** el grupo pasa a `activo = false` preservando todas sus sesiones y asistencias previas.
  2. **Dado** un grupo sin sesiones registradas, **cuando** confirmo su eliminación definitiva, **entonces** el sistema elimina el grupo tras confirmación explícita.

### HU-09: Registro de nuevo aprendiz
- **Como** `DOCENTE_ADMIN`,  
- **Quiero** registrar aprendices ingresando nombre completo, documento de identidad y correo electrónico,  
- **Para** habilitar su perfil dentro del sistema de asistencia.
- **Prioridad:** Must | **RF:** RF-09 | **CU:** CU-08 | **RN:** RN-06, RN-07
- **Criterios de aceptación:**
  1. **Dado** que ingreso nombre completo, documento único y correo válido, **cuando** guardo el formulario, **entonces** queda registrado el perfil del aprendiz con rol `APRENDIZ` y `activo = true`.
  2. **Dado** un correo mal formado o documento repetido/vacío, **cuando** intento guardar, **entonces** el sistema muestra el error de validación y no crea registros duplicados.

### HU-10: Listado y búsqueda de aprendices
- **Como** `DOCENTE_ADMIN`,  
- **Quiero** listar los aprendices y filtrarlos por nombre, documento o grupo,  
- **Para** localizar rápidamente a un estudiante y revisar su estado.
- **Prioridad:** Must | **RF:** RF-10 | **CU:** CU-09 | **RN:** RN-06
- **Criterios de aceptación:**
  1. **Dado** un grupo o listado general con aprendices registrados, **cuando** escribo parte del nombre o del número de documento en el buscador, **entonces** la lista se filtra en tiempo real mostrando solo las coincidencias.

### HU-11: Actualización de datos de un aprendiz
- **Como** `DOCENTE_ADMIN`,  
- **Quiero** editar el nombre completo, documento o estado de un aprendiz,  
- **Para** mantener correcta la información de matrícula.
- **Prioridad:** Should | **RF:** RF-11 | **CU:** CU-09 | **RN:** RN-06, RN-07
- **Criterios de aceptación:**
  1. **Dado** un aprendiz existente, **cuando** modifico su nombre o documento válido y guardo, **entonces** los cambios se actualizan en `users/{uid}` y en la lista visible.

### HU-12: Asignación de aprendiz a un grupo (Inscripción)
- **Como** `DOCENTE_ADMIN`,  
- **Quiero** inscribir a un aprendiz existente o recién creado en uno o varios grupos,  
- **Para** autorizarlo a registrar asistencia únicamente en las clases que le corresponden.
- **Prioridad:** Must | **RF:** RF-13 | **CU:** CU-10 | **RN:** RN-04, RN-06
- **Criterios de aceptación:**
  1. **Dado** un grupo y un aprendiz válido que no estaba inscrito en él, **cuando** confirmo la asignación, **entonces** se crea `enrollments/{groupId}_{aprendizUid}` con `estado = ACTIVA`.
  2. **Dado** que el aprendiz ya tiene una inscripción `ACTIVA` en ese grupo, **cuando** intento asignarlo nuevamente, **entonces** el sistema evita duplicados e informa que ya pertenece al grupo.

### HU-13: Desvinculación de aprendiz de un grupo
- **Como** `DOCENTE_ADMIN`,  
- **Quiero** desvincular a un aprendiz de un grupo específico,  
- **Para** impedir que siga marcando asistencia en ese grupo si se retira o cambia de ficha.
- **Prioridad:** Should | **RF:** RF-12 | **CU:** CU-11 | **RN:** RN-04, RN-06
- **Criterios de aceptación:**
  1. **Dado** un aprendiz con inscripción `ACTIVA` en un grupo, **cuando** selecciono desvincular y confirmo, **entonces** su inscripción pasa a `INACTIVA`, conservando sus asistencias pasadas y bloqueando registros futuros en ese grupo.

---

## Épica 3: Sesiones de Clase y Generación de QR (M03)

### HU-14: Creación de sesión de clase con tiempo de vigencia
- **Como** `DOCENTE_ADMIN`,  
- **Quiero** crear una sesión seleccionando el grupo, título de clase, descripción opcional y duración del QR (`1..60` min),  
- **Para** habilitar el registro de asistencia correspondiente a la clase del día.
- **Prioridad:** Must | **RF:** RF-14 | **CU:** CU-12 | **RN:** RN-02, RN-03, RN-07
- **Criterios de aceptación:**
  1. **Dado** un grupo activo, un título de sesión no vacío y una duración entre 1 y 60 minutos (5 por defecto), **cuando** presiono "Iniciar Sesión", **entonces** se crea el documento en `sessions` con `status = ACTIVA`, `qrToken` único y `qrExpiresAt` calculado.
  2. **Dado** que omito el grupo, el título o indico una duración fuera del rango `1..60`, **cuando** envío el formulario, **entonces** se muestran los errores de validación correspondientes.

### HU-15: Generación y visualización en vivo del código QR de sesión
- **Como** `DOCENTE_ADMIN`,  
- **Quiero** visualizar el código QR generado para la sesión activa junto a su cuenta regresiva y contador de asistentes,  
- **Para** proyectarlo o mostrarlo a los aprendices en el aula y monitorear el avance en tiempo real.
- **Prioridad:** Must | **RF:** RF-15 | **CU:** CU-13, CU-14 | **RN:** RN-02, RN-05
- **Criterios de aceptación:**
  1. **Dado** una sesión `ACTIVA`, **cuando** se abre la pantalla del QR, **entonces** se renderiza un código QR de alto contraste sobre fondo blanco con el payload JSON v1 (`v`, `sessionId`, `groupId`, `qrToken`), temporizador regresivo y contador en vivo de asistentes.
  2. **Dado** que el temporizador llega a `00:00`, **cuando** se cumple `qrExpiresAt`, **entonces** la pantalla indica visualmente "Código QR expirado" y habilita la opción de regenerar.

### HU-16: Regeneración de código QR en sesión activa
- **Como** `DOCENTE_ADMIN`,  
- **Quiero** generar un nuevo código QR para una sesión que sigue abierta,  
- **Para** permitir el registro de aprendices que llegaron dentro del margen permitido tras vencer el QR inicial.
- **Prioridad:** Must | **RF:** RF-16 | **CU:** CU-15 | **RN:** RN-02, RN-05
- **Criterios de aceptación:**
  1. **Dado** una sesión en estado `ACTIVA`, **cuando** presiono "Regenerar Código QR", **entonces** se actualiza `qrToken` con un nuevo token y se reinicia `qrExpiresAt`, invalidando automáticamente cualquier captura del QR anterior.

### HU-17: Edición, cierre manual o eliminación de sesión de clase
- **Como** `DOCENTE_ADMIN`,  
- **Quiero** editar el título/descripción de una sesión, cerrarla manualmente o eliminar una sesión creada por error sin asistencias,  
- **Para** controlar con exactitud cuándo termina la toma de asistencia y mantener ordenado el historial.
- **Prioridad:** Must | **RF:** RF-17, RF-18 | **CU:** CU-16 | **RN:** RN-03, RN-06
- **Criterios de aceptación:**
  1. **Dado** una sesión `ACTIVA`, **cuando** presiono "Cerrar Sesión" y confirmo, **entonces** su estado cambia a `CERRADA`, se registra `cerradaEn` y ningún aprendiz puede registrar asistencia en ella.
  2. **Dado** una sesión sin asistencias registradas, **cuando** solicito eliminarla y confirmo, **entonces** la sesión se elimina; si ya posee asistencias, solo permite editar título/descripción o cerrarla.

---

## Épica 4: Escaneo QR y Validaciones de Asistencia (M04)

### HU-18: Gestión de permiso de cámara y apertura del escáner QR
- **Como** `APRENDIZ`,  
- **Quiero** que la aplicación solicite el permiso de cámara de forma clara al abrir el escáner,  
- **Para** poder leer el código QR proyectado sin bloqueos inesperados.
- **Prioridad:** Must | **RF:** RF-19 | **CU:** CU-17, CU-18 | **RNF:** RNF-07
- **Criterios de aceptación:**
  1. **Dado** que otorgo el permiso `CAMERA`, **cuando** entro a "Escanear Código QR", **entonces** se inicia la vista previa de CameraX con el detector ML Kit configurado para códigos QR y botón de linterna.
  2. **Dado** que deniego el permiso `CAMERA`, **cuando** intento escanear, **entonces** la pantalla muestra una explicación clara y un acceso para reintentar o abrir los ajustes de la app.

### HU-19: Escaneo de QR válido y registro de asistencia
- **Como** `APRENDIZ`,  
- **Quiero** escanear el código QR vigente de una sesión activa de mi grupo,  
- **Para** registrar mi asistencia y recibir confirmación visual inmediata.
- **Prioridad:** Must | **RF:** RF-19, RF-20 | **CU:** CU-18, CU-19, CU-20 | **RN:** RN-01..RN-06
- **Criterios de aceptación:**
  1. **Dado** que soy `APRENDIZ` activo, inscrito en el grupo de la sesión, y escaneo un QR v1 con `qrToken` vigente de una sesión `ACTIVA` dentro del tiempo permitido, **cuando** se procesa la lectura, **entonces** se crea `attendances/{sessionId}_{uid}` con `registradoEn = serverTimestamp()` y se muestra la pantalla de confirmación verde (`#258d19`) con grupo, sesión y hora.

### HU-20: Bloqueo de registro duplicado o código QR vencido/reemplazado/ajeno
- **Como** sistema de control académico,  
- **Quiero** rechazar escaneos duplicados, códigos QR vencidos, tokens regenerados o códigos ajenos a AsistenciaQR,  
- **Para** evitar fraudes, reintentos repetidos o errores de lectura.
- **Prioridad:** Must | **RF:** RF-20 | **CU:** CU-19, CU-20b | **RN:** RN-01, RN-02, RN-05
- **Criterios de aceptación:**
  1. **Dado** que ya tengo asistencia registrada en esa sesión, **cuando** escaneo nuevamente el QR, **entonces** se rechaza e informa: *"Ya registraste tu asistencia en esta sesión"*.
  2. **Dado** que `hora_servidor > qrExpiresAt` o el `qrToken` escaneado ya fue reemplazado por una regeneración, **cuando** escaneo, **entonces** se rechaza e informa: *"El código QR ha expirado o ya no es válido"*.
  3. **Dado** un QR de otra aplicación o texto sin el formato JSON v1 esperado, **cuando** se lee, **entonces** la app informa *"Código QR no reconocido por AsistenciaQR"* sin fallar.

### HU-21: Bloqueo de registro por sesión cerrada o falta de pertenencia al grupo
- **Como** sistema de control académico,  
- **Quiero** impedir registros en sesiones cerradas o realizados por aprendices que no pertenecen al grupo de la sesión,  
- **Para** asegurar que solo asistan los estudiantes matriculados mientras la clase está abierta.
- **Prioridad:** Must | **RF:** RF-04, RF-20 | **CU:** CU-19, CU-20b | **RN:** RN-03, RN-04, RN-06
- **Criterios de aceptación:**
  1. **Dado** una sesión en estado `CERRADA`, **cuando** un aprendiz escanea su QR, **entonces** la validación y las Firestore Rules rechazan el registro informando: *"La sesión ya fue cerrada por el docente"*.
  2. **Dado** un aprendiz que no tiene inscripción `ACTIVA` en el `groupId` de la sesión, **cuando** intenta registrar asistencia con el QR de esa sesión, **entonces** se rechaza e informa: *"No perteneces al grupo de esta sesión"*.

---

## Épica 5: Consulta de Historial de Asistencia (M05)

### HU-22: Consulta de historial de asistencia para Docente/Admin
- **Como** `DOCENTE_ADMIN`,  
- **Quiero** consultar las asistencias filtrando por grupo, sesión o aprendiz con resumen numérico,  
- **Para** controlar el cumplimiento de asistencia de mis grupos.
- **Prioridad:** Must | **RF:** RF-21 | **CU:** CU-21 | **RN:** RN-06
- **Criterios de aceptación:**
  1. **Dado** que selecciono un grupo y una sesión, **cuando** abro el historial, **entonces** visualizo la lista de asistentes con nombre completo, documento, hora exacta de registro y el comparativo de presentes frente al total de inscritos activos.

### HU-23: Consulta de historial personal de asistencia para Aprendiz
- **Como** `APRENDIZ`,  
- **Quiero** consultar mis registros personales de asistencia filtrables por grupo,  
- **Para** confirmar qué clases tengo registradas como presente.
- **Prioridad:** Must | **RF:** RF-22 | **CU:** CU-22 | **RN:** RN-06
- **Criterios de aceptación:**
  1. **Dado** que soy `APRENDIZ`, **cuando** accedo a "Mi Historial", **entonces** visualizo únicamente mis propios registros ordenados del más reciente al más antiguo, mostrando grupo, tema de la sesión, fecha/hora y estado `PRESENTE`.
