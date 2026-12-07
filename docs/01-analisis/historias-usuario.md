# Historias de Usuario — AsistenciaQR

> **Archivo:** `docs/01-analisis/historias-usuario.md`  
> **Versión:** `0.1.2` (Semana 1 — Análisis, Requisitos y Diseño Auditado)  
> **Total:** 28 Historias de Usuario (`HU-01` a `HU-28`) trazadas 1:1 con [`requisitos/SRS.md`](requisitos/SRS.md) (`RF-01`–`RF-28`) y pantallas `P-01`–`P-14`.

---

## Épica 1 (4.1): Gestión de Usuarios y Control de Acceso

### HU-01: Inicio de sesión con credenciales (`RF-01` / `CU-01`)
- **Como** usuario registrado (`ADMINISTRADOR`, `INSTRUCTOR` o `APRENDIZ`), **quiero** iniciar sesión con mi correo y contraseña, **para** acceder de forma segura a mi panel.
- **Prioridad:** Must
- **Criterios de aceptación:**
  1. **Dado** un correo inválido o contraseña menor a 6 caracteres, **cuando** pulso "Ingresar", **entonces** se muestra error local sin consumir red.
  2. **Dado** credenciales válidas de cuenta activa, **cuando** Firebase autentica, **entonces** se carga el rol del usuario y se redirige a su pantalla principal.

### HU-02: Recuperación de contraseña por correo (`RF-02` / `CU-02`)
- **Como** usuario que olvidó su contraseña, **quiero** solicitar un enlace de recuperación a mi correo, **para** restablecer el acceso sin depender de soporte manual.
- **Prioridad:** Should
- **Criterios de aceptación:**
  1. **Dado** un correo con formato válido, **cuando** confirmo el envío, **entonces** Firebase Auth envía el enlace y la app muestra confirmación neutra sin revelar si la cuenta existe.

### HU-03: Cierre de sesión seguro (`RF-03` / `CU-03`)
- **Como** usuario autenticado, **quiero** cerrar mi sesión desde el menú superior, **para** proteger mi cuenta en dispositivos compartidos.
- **Prioridad:** Must
- **Criterios de aceptación:**
  1. **Dado** que confirmo "Cerrar sesión", **cuando** se cierra la sesión, **entonces** se cancelan listeners activos, se limpia la pila de navegación y el botón Atrás no regresa al panel.

### HU-04: Detección de rol, bloqueo de cuenta inactiva y edición de perfil propio (`RF-04` / `CU-04` / `P-14`)
- **Como** usuario autenticado, **quiero** que el sistema valide mi rol y estado activo y me permita actualizar mi nombre en perfil (`P-14`), **para** operar solo dentro de mis permisos.
- **Prioridad:** Must
- **Criterios de aceptación:**
  1. **Dado** un usuario con `activo = false`, **cuando** inicia sesión, **entonces** la app cierra su sesión e informa cuenta deshabilitada.
  2. **Dado** un usuario activo en "Mi Perfil", **cuando** edita su nombre válido, **entonces** se guarda sin poder alterar su `rol` ni su campo `activo`.

### HU-05: Administración de usuarios, roles y permisos (`RF-05` / `CU-05` / `P-04`)
- **Como** `ADMINISTRADOR`, **quiero** registrar usuarios, asignarles rol (`ADMINISTRADOR`, `INSTRUCTOR`, `APRENDIZ`) y activar o desactivar cuentas, **para** controlar el acceso global a la plataforma.
- **Prioridad:** Must
- **Criterios de aceptación:**
  1. **Dado** que selecciono un usuario distinto a mi propia cuenta, **cuando** cambio su rol o lo desactivo, **entonces** el cambio persiste en `users/{uid}` y se registra auditoría (`RF-28`).
  2. **Dado** que intento desactivar mi propia cuenta de Administrador o degradar mi rol, **cuando** confirmo, **entonces** el sistema lo impide (`RN-16`) para evitar bloqueo administrativo.

---

## Épica 2 (4.2): Gestión de Instructores

### HU-06: Registro de instructores (`RF-06` / `CU-06`)
- **Como** `ADMINISTRADOR`, **quiero** registrar instructores con nombre completo, documento único, correo y especialidad, **para** habilitarlos como responsables de grupos y sesiones.
- **Prioridad:** Must
- **Criterios de aceptación:**
  1. **Dado** datos válidos y documento/correo no repetidos, **cuando** guardo el formulario, **entonces** el usuario queda registrado con `rol = INSTRUCTOR` y `activo = true`.

### HU-07: Consulta y actualización de instructores (`RF-07` / `CU-07`)
- **Como** `ADMINISTRADOR`, **quiero** consultar la ficha de instructores y actualizar sus datos, **para** mantener vigente su información institucional.
- **Prioridad:** Should
- **Criterios de aceptación:**
  1. **Dado** un instructor existente, **cuando** busco por nombre o documento y edito su nombre o especialidad válida, **entonces** se actualiza en Firestore sin duplicar documento.

### HU-08: Asociación de instructores a grupos y consulta de carga asignada (`RF-08` / `CU-08`)
- **Como** `ADMINISTRADOR` (y `INSTRUCTOR` en consulta), **quiero** asignar instructores a grupos y permitir que el instructor vea sus grupos y sesiones asignadas, **para** delimitar quién imparte y toma asistencia en cada grupo.
- **Prioridad:** Must
- **Criterios de aceptación:**
  1. **Dado** un grupo activo y un instructor activo, **cuando** los asocio, **entonces** el instructor visualiza el grupo en su panel y queda autorizado para crear sesiones en él (`RN-04`).

---

## Épica 3 (4.3): Gestión de Aprendices

### HU-09: Registro de aprendices (`RF-09` / `CU-09`)
- **Como** `ADMINISTRADOR`, **quiero** registrar aprendices con nombre completo, documento único y correo válido, **para** incorporarlos al control de asistencia.
- **Prioridad:** Must
- **Criterios de aceptación:**
  1. **Dado** campos obligatorios válidos y documento único, **cuando** guardo el aprendiz, **entonces** se crea su perfil con `rol = APRENDIZ` y `activo = true`.

### HU-10: Consulta, búsqueda y actualización de aprendices (`RF-10` / `CU-10`)
- **Como** `ADMINISTRADOR` (e `INSTRUCTOR` en lectura de sus grupos), **quiero** buscar aprendices por nombre/documento y editar sus datos como Administrador, **para** localizar estudiantes y corregir errores de registro.
- **Prioridad:** Should
- **Criterios de aceptación:**
  1. **Dado** un filtro de texto, **cuando** busco aprendices, **entonces** se muestran coincidencias por nombre o documento.
  2. **Dado** que soy `INSTRUCTOR`, **cuando** consulto aprendices de mi grupo, **entonces** solo puedo ver sus datos sin editar ni eliminar cuentas.

### HU-11: Asociación y desvinculación de aprendices en grupos (`RF-11` / `CU-11`)
- **Como** `ADMINISTRADOR`, **quiero** inscribir aprendices en grupos y desvincularlos cuando corresponda, **para** asegurar que solo estudiantes matriculados marquen asistencia en cada grupo.
- **Prioridad:** Must
- **Criterios de aceptación:**
  1. **Dado** un aprendiz y grupo activos, **cuando** lo inscribo, **entonces** se crea `enrollments/{groupId}_{uid}` en estado `ACTIVA` sin duplicados.
  2. **Dado** una inscripción activa, **cuando** la desvinculo, **entonces** pasa a `INACTIVA` preservando asistencias anteriores y bloqueando registros futuros.

---

## Épica 4 (4.4): Gestión de Grupos de Formación

### HU-12: Creación de grupo de formación (`RF-12` / `CU-12`)
- **Como** `ADMINISTRADOR`, **quiero** crear grupos con código/ficha único, nombre, descripción e instructores iniciales, **para** estructurar la oferta académica.
- **Prioridad:** Must
- **Criterios de aceptación:**
  1. **Dado** un `codigoFicha` único y nombre válido, **cuando** guardo el grupo, **entonces** se crea en estado `ACTIVO`.
  2. **Dado** un código ya existente, **cuando** intento guardarlo, **entonces** se rechaza con mensaje de duplicidad.

### HU-13: Consulta de grupos e integrantes según perfil (`RF-13` / `CU-13`)
- **Como** usuario autenticado (`ADMINISTRADOR`, `INSTRUCTOR` o `APRENDIZ`), **quiero** consultar mis grupos permitidos y sus integrantes, **para** revisar la conformación del curso.
- **Prioridad:** Must
- **Criterios de aceptación:**
  1. **Dado** un `INSTRUCTOR`, **cuando** abre "Grupos", **entonces** solo visualiza los grupos donde está asignado y la lista de aprendices e instructores del grupo.
  2. **Dado** un `APRENDIZ`, **cuando** abre "Mis Grupos", **entonces** solo visualiza grupos con inscripción `ACTIVA`.

### HU-14: Modificación de grupo y administración de estado (`RF-14` / `CU-14`)
- **Como** `ADMINISTRADOR`, **quiero** editar datos del grupo y cambiar su estado entre `ACTIVO` e `INACTIVO`, **para** gestionar grupos terminados sin destruir el historial.
- **Prioridad:** Should
- **Criterios de aceptación:**
  1. **Dado** un grupo con sesiones previas, **cuando** lo cambio a `INACTIVO`, **entonces** no permite crear nuevas sesiones pero conserva visibles sus reportes históricos (`RN-06`).

---

## Épica 5 (4.5): Gestión de Sesiones de Formación

### HU-15: Creación y programación de sesión de formación (`RF-15` / `CU-15`)
- **Como** `INSTRUCTOR` (en mis grupos) o `ADMINISTRADOR`, **quiero** crear sesiones indicando grupo, tema, fecha, horario y duración QR, **para** planificar o iniciar clases inmediatamente.
- **Prioridad:** Must
- **Criterios de aceptación:**
  1. **Dado** un grupo `ACTIVO` asignado al instructor, tema válido y horario coherente (`fin > inicio`), **cuando** guardo, **entonces** la sesión se crea como `PROGRAMADA` o `ACTIVA` según la opción elegida.

### HU-16: Consulta de sesiones pasadas, activas y futuras (`RF-16` / `CU-16`)
- **Como** usuario autenticado autorizado en un grupo, **quiero** ver las sesiones clasificadas en Activas, Futuras y Anteriores, **para** dar seguimiento al calendario y al historial de clases.
- **Prioridad:** Must
- **Criterios de aceptación:**
  1. **Dado** que abro "Sesiones", **cuando** cambio entre pestañas (*Activas*, *Próximas*, *Pasadas*), **entonces** veo fecha, horario, tema, instructor responsable y estado de cada sesión permitida.

### HU-17: Control de estado y edición de sesiones (`RF-17` / `CU-17`)
- **Como** `INSTRUCTOR` responsable o `ADMINISTRADOR`, **quiero** iniciar una sesión programada, editar sus datos o cerrarla/cancelarla, **para** controlar exactamente cuándo está habilitada la asistencia.
- **Prioridad:** Must
- **Criterios de aceptación:**
  1. **Dado** una sesión `ACTIVA`, **cuando** confirmo "Cerrar sesión", **entonces** cambia a `CERRADA`, guarda `cerradaEn` y rechaza todo escaneo futuro (`RN-07`).

---

## Épica 6 (4.6): Generación de Códigos QR

### HU-18: Generación y proyección de QR temporal de sesión (`RF-18` / `CU-18`)
- **Como** `INSTRUCTOR` o `ADMINISTRADOR`, **quiero** generar y proyectar el código QR de una sesión activa con su cuenta regresiva y asistentes en vivo, **para** facilitar el registro controlado en el aula.
- **Prioridad:** Must
- **Criterios de aceptación:**
  1. **Dado** una sesión `ACTIVA` con vigencia `1..60` min, **cuando** abro la vista QR, **entonces** se muestra el código QR v1 sobre fondo `#FFFFFF`, temporizador regresivo y contador en vivo.
  2. **Dado** que expira el tiempo, **cuando** llega a `00:00`, **entonces** muestra "Código QR expirado" impidiendo usos indefinidos (`RN-08`).

### HU-19: Regeneración de token QR durante sesión activa (`RF-19` / `CU-19`)
- **Como** `INSTRUCTOR` o `ADMINISTRADOR`, **quiero** regenerar el código QR mientras la sesión siga activa, **para** habilitar un nuevo periodo corto e invalidar capturas previas del código.
- **Prioridad:** Must
- **Criterios de aceptación:**
  1. **Dado** una sesión `ACTIVA`, **cuando** pulso "Regenerar QR", **entonces** se actualiza `qrToken` y `qrExpiresAt` en Firestore y cualquier escaneo del QR previo es rechazado (`RN-09`).

---

## Épica 7 (4.7): Registro de Asistencia

### HU-20: Permiso de cámara y escaneo QR (`RF-20` / `CU-20`)
- **Como** `APRENDIZ`, **quiero** abrir el lector de cámara con soporte de linterna tras conceder el permiso `CAMERA`, **para** capturar el QR de la clase sin pasos complejos.
- **Prioridad:** Must
- **Criterios de aceptación:**
  1. **Dado** que concedo permiso de cámara, **cuando** apunto al QR, **entonces** ML Kit lo decodifica en <= 1.5 s y pausa lecturas repetidas mientras procesa el registro.
  2. **Dado** que deniego el permiso, **cuando** intento escanear, **entonces** veo explicación clara y botón directo a Ajustes.

### HU-21: Validación en servidor y registro sin duplicados (`RF-21` / `CU-21`)
- **Como** `APRENDIZ`, **quiero** que el sistema valide el QR, la sesión, mi pertenencia al grupo y la unicidad en servidor, **para** obtener confirmación confiable o un mensaje exacto si fue rechazado.
- **Prioridad:** Must
- **Criterios de aceptación:**
  1. **Dado** QR vigente, sesión `ACTIVA`, inscripción `ACTIVA` y sin asistencia previa, **cuando** escaneo, **entonces** se crea `attendances/{sessionId}_{uid}` con `serverTimestamp()` y veo pantalla verde `#258d19`.
  2. **Dado** QR vencido/reemplazado, sesión cerrada/cancelada, aprendiz no inscrito, intento duplicado o fallo de conexión, **cuando** escaneo, **entonces** no se guarda registro y veo el motivo exacto del rechazo (`RN-05`, `RN-08`, `RN-09`, `RN-10`, `RN-14`).

---

## Épica 8 (4.8): Consulta de Asistencia, Ausencias y Reportes

### HU-22: Consulta de asistencias por aprendiz (`RF-22` / `CU-22`)
- **Como** `APRENDIZ` (sobre mí) o `INSTRUCTOR`/`ADMINISTRADOR` (sobre aprendices autorizados), **quiero** consultar el historial individual de asistencias, **para** verificar cumplimiento clase a clase.
- **Prioridad:** Must
- **Criterios de aceptación:**
  1. **Dado** que soy `APRENDIZ`, **cuando** abro "Mi Historial", **entonces** solo veo mis propios registros filtrables por grupo (`RNF-18`).

### HU-23: Consulta de asistencias por grupo y por sesión (`RF-23` / `CU-23`)
- **Como** `INSTRUCTOR` o `ADMINISTRADOR`, **quiero** consultar la lista de asistentes de cualquier sesión en vivo o pasada y el historial por grupo, **para** auditar la participación en tiempo real e histórica.
- **Prioridad:** Must
- **Criterios de aceptación:**
  1. **Dado** un grupo y una sesión seleccionados, **cuando** consulto asistentes, **entonces** observo nombre, documento y hora exacta de registro provista por servidor.

### HU-24: Identificación de ausencias y porcentajes de asistencia (`RF-24` / `CU-24`)
- **Como** `ADMINISTRADOR`, `INSTRUCTOR` o `APRENDIZ`, **quiero** visualizar las ausencias en sesiones cerradas y el porcentaje de asistencia, **para** detectar oportunamente inasistencias reiteradas.
- **Prioridad:** Must
- **Criterios de aceptación:**
  1. **Dado** un grupo con 10 aprendices activos y 8 asistencias válidas en una sesión `CERRADA`, **cuando** consulto el detalle, **entonces** muestra 8 presentes, la lista nominal de 2 ausentes y `80.0%` de asistencia (`RN-11`).

### HU-25: Generación de reportes de asistencia (`RF-25` / `CU-25`)
- **Como** `INSTRUCTOR` o `ADMINISTRADOR`, **quiero** generar reportes consolidados por grupo y rango de fechas, **para** consolidar seguimiento académico del periodo.
- **Prioridad:** Should
- **Criterios de aceptación:**
  1. **Dado** un rango válido (`hasta >= desde`), **cuando** genero el reporte de un grupo, **entonces** obtengo totales de sesiones, presentes, ausentes y porcentaje por aprendiz consistente con los registros de Firestore.

---

## Épica 9 (4.9): Administración, Supervisión y Estadísticas

### HU-26: Consulta de registros generales del sistema (`RF-26` / `CU-26`)
- **Como** `ADMINISTRADOR`, **quiero** consultar globalmente todos los grupos, sesiones y registros de asistencia filtrables, **para** tener visibilidad institucional completa.
- **Prioridad:** Must
- **Criterios de aceptación:**
  1. **Dado** mi rol `ADMINISTRADOR`, **cuando** filtro por grupo, instructor o fecha en Registros Generales, **entonces** visualizo los resultados globales sin restricción a un solo instructor.

### HU-27: Tablero de estadísticas globales y supervisión (`RF-27` / `CU-27`)
- **Como** `ADMINISTRADOR`, **quiero** visualizar métricas globales del sistema (usuarios activos por rol, grupos, sesiones abiertas y asistencia promedio), **para** supervisar el funcionamiento diario.
- **Prioridad:** Should
- **Criterios de aceptación:**
  1. **Dado** el Panel Administrador, **cuando** se cargan los datos, **entonces** muestra tarjetas de resumen concordantes con las colecciones activas en Firestore y señala sesiones abiertas en curso.

### HU-28: Consulta de auditoría de eventos críticos (`RF-28` / `CU-28`)
- **Como** `ADMINISTRADOR`, **quiero** consultar el historial de eventos críticos (cambios de rol, desactivación de cuentas, cierres/cancelaciones), **para** auditar modificaciones sensibles en el sistema.
- **Prioridad:** Could
- **Criterios de aceptación:**
  1. **Dado** un cambio de rol o desactivación de usuario, **cuando** consulto "Auditoría", **entonces** figura el registro inmutable con actor, fecha/hora del servidor y entidad afectada.
