# 3. Historias de Usuario — AsistenciaQR

> **Documento:** `docs/semana-1/03-historias-de-usuario.md`  
> **Etapa:** Semana 1 — Análisis y diseño  
> **Trazabilidad:** Alineado con `02-requisitos-funcionales-y-no-funcionales.md` (`RF-01` a `RF-22`, `RN-01` a `RN-08`).

---

## Convenciones
- **Prioridad MoSCoW:** `Must` (indispensable para el MVP), `Should` (importante), `Could` (deseable si sobra tiempo).
- **Criterios de aceptación:** Redactados en formato **Dado / Cuando / Entonces**, incluyendo escenarios exitosos y de error/validación.

---

## Épica 1: Autenticación y Control de Acceso

### HU-01: Inicio de sesión según perfil
- **Como** usuario registrado (`DOCENTE_ADMIN` o `APRENDIZ`),  
- **Quiero** iniciar sesión con mi correo electrónico y contraseña,  
- **Para** acceder únicamente a las funcionalidades correspondientes a mi rol.
- **Prioridad:** Must | **RF asociados:** RF-01, RF-02, RF-04 | **RN:** RN-06, RN-07
- **Criterios de aceptación:**
  1. **Dado** que estoy en la pantalla de Login e ingreso un correo con formato inválido o contraseña vacía, **cuando** presiono "Ingresar", **entonces** la app muestra un error de validación local sin enviar la petición a Firebase.
  2. **Dado** que ingreso credenciales válidas de un usuario con rol `DOCENTE_ADMIN`, **cuando** Firebase Authentication valida el acceso, **entonces** la app consulta su perfil en Firestore y redirige al Panel Principal del Docente.
  3. **Dado** que ingreso credenciales válidas de un usuario con rol `APRENDIZ`, **cuando** inicia sesión, **entonces** la app redirige al Panel Principal del Aprendiz y oculta funciones administrativas.
  4. **Dado** que un usuario está marcado como `activo = false`, **cuando** intenta autenticarse, **entonces** la app deniega el ingreso y cierra la sesión activa informando que la cuenta está deshabilitada.

### HU-02: Cierre de sesión seguro
- **Como** usuario autenticado,  
- **Quiero** cerrar sesión desde el menú principal,  
- **Para** proteger mi cuenta si comparto el dispositivo.
- **Prioridad:** Must | **RF asociados:** RF-03
- **Criterios de aceptación:**
  1. **Dado** que estoy autenticado en cualquier pantalla principal, **cuando** selecciono "Cerrar sesión" y confirmo, **entonces** se cierra la sesión en Firebase Auth, se limpia el estado en memoria y se regresa a la pantalla de Login.

---

## Épica 2: Gestión de Grupos (CRUD)

### HU-03: Crear y consultar grupos
- **Como** `DOCENTE_ADMIN`,  
- **Quiero** crear grupos académicos (código/ficha, nombre y jornada) y listarlos,  
- **Para** organizar a los aprendices y asociarles sesiones de clase.
- **Prioridad:** Must | **RF asociados:** RF-05, RF-06 | **RN:** RN-06, RN-07
- **Criterios de aceptación:**
  1. **Dado** que soy `DOCENTE_ADMIN` y completo código y nombre del grupo sin campos vacíos, **cuando** guardo el formulario, **entonces** el grupo se crea en Firestore y aparece inmediatamente en mi listado.
  2. **Dado** que intento crear un grupo con un código ya existente o campos vacíos, **cuando** envío el formulario, **entonces** el sistema muestra un mensaje de error claro y no duplica el grupo.
  3. **Dado** que soy `APRENDIZ`, **cuando** consulto mis grupos, **entonces** solo veo los grupos donde tengo una inscripción activa y no dispongo de botones de creación/edición.

### HU-04: Editar y eliminar/desactivar grupos
- **Como** `DOCENTE_ADMIN`,  
- **Quiero** editar los datos de un grupo o desactivarlo/eliminarlo,  
- **Para** mantener actualizada la información académica.
- **Prioridad:** Should | **RF asociados:** RF-07, RF-08 | **RN:** RN-06, RN-07
- **Criterios de aceptación:**
  1. **Dado** un grupo existente creado por mí, **cuando** modifico su nombre o descripción y guardo, **entonces** los cambios se reflejan en el listado y en sus sesiones futuras.
  2. **Dado** un grupo con sesiones o asistencias registradas, **cuando** solicito eliminarlo/desactivarlo y confirmo, **entonces** el grupo pasa a estado `INACTIVO` (borrado lógico) para no corromper el historial de asistencias.
  3. **Dado** un grupo sin sesiones asociadas, **cuando** confirmo su eliminación, **entonces** el sistema permite eliminarlo de forma segura.

---

## Épica 3: Gestión de Aprendices (CRUD) y Matrícula

### HU-05: Registrar y asignar aprendices a un grupo
- **Como** `DOCENTE_ADMIN`,  
- **Quiero** registrar aprendices (nombre, documento, correo) y asignarlos a uno o varios grupos,  
- **Para** habilitarles el registro de asistencia en las clases correspondientes.
- **Prioridad:** Must | **RF asociados:** RF-09, RF-10, RF-13 | **RN:** RN-04, RN-06, RN-07
- **Criterios de aceptación:**
  1. **Dado** que soy `DOCENTE_ADMIN` y selecciono un grupo, **cuando** registro un aprendiz con nombre completo, documento y correo válido, **entonces** el aprendiz queda vinculado al grupo mediante una inscripción activa.
  2. **Dado** que ingreso un correo o documento inválido o ya inscrito en ese mismo grupo, **cuando** intento guardar, **entonces** el sistema impide duplicar la inscripción y notifica al docente.
  3. **Dado** que busco por nombre o documento en el módulo de aprendices, **cuando** escribo el filtro, **entonces** la lista muestra únicamente los registros coincidentes.

### HU-06: Editar y desvincular aprendices
- **Como** `DOCENTE_ADMIN`,  
- **Quiero** actualizar datos de un aprendiz o desvincularlo de un grupo,  
- **Para** corregir errores de matrícula o gestionar retiros.
- **Prioridad:** Should | **RF asociados:** RF-11, RF-12 | **RN:** RN-06, RN-07
- **Criterios de aceptación:**
  1. **Dado** un aprendiz existente, **cuando** actualizo su nombre o documento válido y guardo, **entonces** la información queda actualizada en su perfil.
  2. **Dado** un aprendiz inscrito en un grupo, **cuando** lo desvinculo del grupo, **entonces** su inscripción cambia a `INACTIVA` (o se elimina) y ya no podrá registrar asistencia en nuevas sesiones de ese grupo.

---

## Épica 4: Sesiones de Clase y Generación de QR

### HU-07: Crear sesión de clase y generar código QR temporal
- **Como** `DOCENTE_ADMIN`,  
- **Quiero** crear una sesión de clase asociada a un grupo con duración de QR configurable y mostrar el QR en pantalla,  
- **Para** que los aprendices presentes escaneen el código durante la clase.
- **Prioridad:** Must | **RF asociados:** RF-14, RF-15 | **RN:** RN-02, RN-03, RN-05, RN-07
- **Criterios de aceptación:**
  1. **Dado** que selecciono un grupo activo, ingreso el tema de la clase y una vigencia (ej. 5 minutos), **cuando** presiono "Iniciar Sesión y Generar QR", **entonces** la sesión se guarda como `ACTIVA` con un `qrToken` único y `qrExpiresAt` calculado, y se renderiza el QR en pantalla junto al temporizador regresivo.
  2. **Dado** que el temporizador llega a 00:00, **cuando** el QR expira, **entonces** la pantalla indica visualmente "Código QR expirado" sin cerrar necesariamente la sesión hasta que el docente decida regenerar o cerrar.
  3. **Dado** que intento crear una sesión sin grupo o con duración <= 0 o > 60 minutos, **cuando** envío el formulario, **entonces** se muestra un error de validación.

### HU-08: Regenerar QR y cerrar sesión de clase
- **Como** `DOCENTE_ADMIN`,  
- **Quiero** regenerar un nuevo QR si el anterior expiró, o cerrar manualmente la sesión,  
- **Para** controlar con precisión la ventana de registro de asistencia.
- **Prioridad:** Must | **RF asociados:** RF-16, RF-17, RF-18 | **RN:** RN-02, RN-03, RN-05
- **Criterios de aceptación:**
  1. **Dado** una sesión `ACTIVA`, **cuando** presiono "Regenerar QR", **entonces** se genera un nuevo `qrToken` y una nueva fecha `qrExpiresAt`, invalidando inmediatamente el QR anterior.
  2. **Dado** una sesión `ACTIVA`, **cuando** presiono "Cerrar Sesión" y confirmo, **entonces** el estado cambia a `CERRADA` y ningún aprendiz puede registrar más asistencias en esa sesión.
  3. **Dado** una sesión con asistentes en curso, **cuando** visualizo la pantalla del QR, **entonces** observo el contador actualizado en tiempo real de aprendices que han registrado su asistencia.

---

## Épica 5: Escaneo de QR y Registro de Asistencia

### HU-09: Escanear QR y registrar asistencia válida
- **Como** `APRENDIZ`,  
- **Quiero** escanear el código QR mostrado por mi docente desde mi app Android,  
- **Para** registrar mi asistencia de manera rápida y recibir confirmación inmediata.
- **Prioridad:** Must | **RF asociados:** RF-19, RF-20 | **RN:** RN-01..RN-06
- **Criterios de aceptación:**
  1. **Dado** que soy `APRENDIZ` autenticado, inscrito en el grupo de la sesión, y concedo permiso de cámara, **cuando** escaneo un QR vigente de una sesión `ACTIVA` sin haber registrado asistencia previa, **entonces** el sistema crea el documento de asistencia `{sessionId}_{learnerUid}` con marca temporal del servidor y muestra confirmación visual de éxito ("Asistencia registrada").
  2. **Dado** que deniego el permiso de cámara, **cuando** intento abrir el escáner, **entonces** la app muestra un mensaje explicativo y un botón para abrir los ajustes o volver a solicitar el permiso.

### HU-10: Bloqueo de registros inválidos (duplicados, vencidos, sesión cerrada o sin permiso)
- **Como** sistema de control académico,  
- **Quiero** rechazar cualquier escaneo que incumpla las reglas de vigencia, unicidad, pertenencia o rol,  
- **Para** garantizar la confiabilidad de la asistencia registrada.
- **Prioridad:** Must | **RF asociados:** RF-04, RF-20 | **RN:** RN-01..RN-06
- **Criterios de aceptación:**
  1. **Dado** que ya registré asistencia en la sesión actual, **cuando** vuelvo a escanear el QR, **entonces** el sistema rechaza el registro e informa: *"Ya registraste tu asistencia en esta sesión"*.
  2. **Dado** que el código QR superó su hora de expiración (`hora_servidor > qrExpiresAt`) o fue reemplazado por uno regenerado (`qrToken` distinto), **cuando** lo escaneo, **entonces** el sistema rechaza el registro e informa: *"El código QR ha expirado o ya no es válido"*.
  3. **Dado** que la sesión fue cerrada (`status == CERRADA`), **cuando** escaneo su QR, **entonces** el sistema rechaza el registro e informa: *"La sesión ya fue cerrada por el docente"*.
  4. **Dado** que no estoy inscrito en el grupo de esa sesión, **cuando** escaneo el QR, **entonces** el sistema bloquea el registro e informa: *"No perteneces al grupo de esta sesión"*.
  5. **Dado** que escaneo un código QR externo o con formato inválido ajeno a AsistenciaQR, **cuando** se decodifica, **entonces** la app informa *"Código QR no reconocido por AsistenciaQR"* sin lanzar excepciones.

---

## Épica 6: Consulta de Historial de Asistencia

### HU-11: Consultar historial de asistencia como Docente/Admin
- **Como** `DOCENTE_ADMIN`,  
- **Quiero** consultar las asistencias registradas por grupo, sesión y aprendiz,  
- **Para** hacer seguimiento oportuno del cumplimiento académico.
- **Prioridad:** Must | **RF asociados:** RF-21 | **RN:** RN-06
- **Criterios de aceptación:**
  1. **Dado** que selecciono un grupo y una sesión, **cuando** abro su detalle de asistencia, **entonces** visualizo la lista de aprendices asistentes con nombre, documento y hora exacta de registro, además del total de asistentes vs inscritos.

### HU-12: Consultar mi historial de asistencia como Aprendiz
- **Como** `APRENDIZ`,  
- **Quiero** consultar mi historial personal de asistencias,  
- **Para** verificar que mis registros quedaron guardados correctamente.
- **Prioridad:** Must | **RF asociados:** RF-22 | **RN:** RN-06
- **Criterios de aceptación:**
  1. **Dado** que soy `APRENDIZ`, **cuando** ingreso a "Mi Historial", **entonces** visualizo únicamente mis propios registros de asistencia ordenados del más reciente al más antiguo, mostrando grupo, tema de sesión y fecha/hora.
