# Especificación de Requisitos de Software (SRS) — AsistenciaQR

> **Archivo:** `docs/01-analisis/requisitos/SRS.md`  
> **Versión:** `1.1` (Correspondiente al hito `0.1.2` — Semana 1 Auditada y Reconstruida)  
> **Nota metodológica:** Este documento adopta como referencia las buenas prácticas de estructuración de **ISO/IEC/IEEE 29148** para la especificación de requisitos; no constituye ni afirma una certificación formal ni el cumplimiento de una auditoría externa de dicha norma.

---

## 1. Introducción

### 1.1. Propósito
Definir de forma clara, completa, consistente y verificable los requisitos funcionales, no funcionales, interfaces externas, datos, reglas de negocio y trazabilidad del sistema **AsistenciaQR**, sirviendo como contrato técnico de partida para el diseño, implementación en backend/Android, pruebas y mantenimiento.

### 1.2. Alcance
**AsistenciaQR** es una aplicación móvil nativa para **Android (Kotlin + Jetpack Compose)** integrada con **Firebase** (Authentication, Cloud Firestore, Security Rules y evaluación de Cloud Functions / App Check) para administrar usuarios, instructores, aprendices, grupos y sesiones de formación, registrar asistencia mediante escaneo de códigos QR temporales y generar consultas históricas, estadísticas y reportes de asistencia y ausencias.

### 1.3. Definiciones y acrónimos
| Término / Acrónimo | Significado |
| :--- | :--- |
| **ADMINISTRADOR** | Perfil con autoridad global sobre usuarios, roles, instructores, aprendices, grupos, supervisión y reportes. |
| **INSTRUCTOR** | Perfil docente encargado de gestionar las sesiones, códigos QR y asistencias de sus grupos asignados. |
| **APRENDIZ** | Perfil estudiantil habilitado para escanear códigos QR de sus grupos inscritos y consultar su historial. |
| **RBAC** | Control de acceso basado en roles (*Role-Based Access Control*). |
| **qrToken** | Token único aleatorio vigente asociado a una sesión en estado `ACTIVA`. |
| **TTL** | Tiempo de vida (*Time To Live*) o periodo de validez configurado para un código QR. |
| **MVVM** | Patrón arquitectónico *Model-View-ViewModel*. |
| **BaaS** | *Backend as a Service* (Firebase). |

### 1.4. Referencias
- [Visión y Alcance](../vision-alcance.md)
- [Identificación de Actores](../identificacion-actores.md)
- [Reglas de Negocio](../reglas-negocio.md)
- [Historias de Usuario](../historias-usuario.md)
- [Catálogo de Casos de Uso](../../02-modelado/casos-uso/catalogo-casos-uso.md)
- [Modelo de Datos](../../02-modelado/modelo-datos/modelo-datos.md)
- [Diccionario de Datos](../../02-modelado/diccionario-datos.md)
- [Matriz Maestra de Trazabilidad](../../02-modelado/trazabilidad.md)
- [Arquitectura de Software](../../03-arquitectura/arquitectura-software.md)
- [Diseño de Interfaz de Usuario](../../04-diseno/interfaz-usuario.md) y [Guía Visual](../../04-diseno/guia-visual.md)
- [Plan de Pruebas](../../05-pruebas/plan-pruebas.md)

### 1.5. Descripción general del documento
La Sección 2 describe el contexto operativo y los usuarios; la Sección 3 especifica los 28 requisitos funcionales con todos sus flujos y criterios de aceptación; la Sección 4 define los requisitos no funcionales en 10 atributos de calidad; las Secciones 5 a 9 detallan interfaces, datos, reglas de negocio, casos de uso, restricciones y supuestos; y las Secciones 10 a 12 consolidan trazabilidad, glosario y control de cambios.

---

## 2. Descripción General

### 2.1. Perspectiva del producto
Sistema distribuido cliente-BaaS compuesto por una aplicación Android nativa estructurada en tres capas (`Presentation`, `Domain`, `Data`) y servicios administrados de Firebase sobre HTTPS/TLS. No reutiliza código ni bases de datos de proyectos previos.

### 2.2. Funciones principales
1. Gestión de usuarios, autenticación, recuperación de acceso y asignación de roles (`4.1`).
2. Gestión de instructores y su asociación a grupos (`4.2`).
3. Gestión de aprendices, matrícula en grupos e historial (`4.3`).
4. Gestión de grupos de formación y sus integrantes (`4.4`).
5. Gestión de sesiones de formación pasadas, activas y futuras (`4.5`).
6. Generación y renovación controlada de códigos QR temporales (`4.6`).
7. Escaneo QR y registro validado de asistencia en servidor (`4.7`).
8. Consultas, identificación de ausencias, porcentajes y reportes (`4.8`).
9. Administración global, estadísticas y supervisión del sistema (`4.9`).

### 2.3. Tipos y características de los usuarios
- **`ADMINISTRADOR`:** Familiarizado con tareas administrativas; prioriza integridad de roles, control global de grupos/usuarios y reportes consolidados.
- **`INSTRUCTOR`:** Opera desde el aula; prioriza agilidad al iniciar sesión de clase, proyectar QR legible, renovar vigencia y revisar presentes/ausentes.
- **`APRENDIZ`:** Usa su teléfono personal en aula; prioriza rapidez en el escaneo (<= 2 toques), claridad en errores/confirmaciones y consulta de su porcentaje personal.

### 2.4. Entorno operativo
- **Cliente móvil:** Dispositivos Android físicos o emulados desde **Android 7.0 (API 24)** hasta **Android 15 (API 35)** con cámara trasera habilitada.
- **Backend:** Proyecto Firebase (Authentication, Cloud Firestore, Security Rules, y opcionalmente Cloud Functions / App Check).
- **Red:** Conectividad Wi-Fi o datos móviles durante autenticación, operaciones CRUD y validación en vivo de asistencia QR.

### 2.5. Restricciones
- Lenguaje Kotlin, Gradle, Jetpack Compose y arquitectura MVVM por capas (`Presentation`, `Domain`, `Data`).
- Lectura QR mediante Google ML Kit (o ZXing evaluado en `ADR-003`) y generación QR con ZXing Core.
- Prohibición absoluta de incluir credenciales reales, contraseñas o `google-services.json` en Git.
- Ejecución planificada en 4 semanas respetando dependencias entre análisis, backend, frontend y pruebas.

### 2.6. Supuestos y dependencias
- Cada usuario cuenta con un correo electrónico único válido para autenticación y recuperación de acceso vía Firebase Auth.
- Las validaciones temporales dependen del reloj del servidor Firebase (`request.time`), nunca del reloj local del teléfono.
- Las decisiones pendientes sobre provisión de cuentas (`DP-01`), Cloud Functions (`DP-02`) y App Check (`DP-03`) se cerrarán al inicio de la Semana 2 sin alterar el alcance funcional acordado.

---

## 3. Requisitos Funcionales (`RF-01` a `RF-28`)

### Bloque 4.1: Gestión de Usuarios y Control de Acceso

#### RF-01 — Inicio de sesión con credenciales
| Campo | Especificación |
| :--- | :--- |
| **Identificador único** | `RF-01` |
| **Nombre** | Inicio de sesión con correo electrónico y contraseña |
| **Descripción** | El sistema debe permitir a cualquier usuario registrado autenticarse mediante correo electrónico y contraseña contra Firebase Authentication. |
| **Actor relacionado** | Usuario No Autenticado |
| **Prioridad** | Alta (`Must`) |
| **Precondiciones** | El usuario posee cuenta en Firebase Auth y conectividad de red. |
| **Postcondiciones** | Se establece una sesión autenticada válida con ID Token activo y se dispara la carga del perfil (`RF-04`). |
| **Flujo principal** | 1. El usuario ingresa correo y contraseña en Login.<br/>2. La app valida formato local (`EmailValidator`, longitud >= 6).<br/>3. `AuthRepository` invoca `signInWithEmailAndPassword`.<br/>4. El sistema recupera el perfil en `users/{uid}` y navega al panel del rol correspondiente. |
| **Flujos alternativos** | **FA-01:** Si ya existe sesión válida persistida al abrir la app, omite Login y ejecuta verificación de perfil (`RF-04`). |
| **Excepciones** | **EX-01:** Formato inválido → error local en campo sin llamar a red.<br/>**EX-02:** Credenciales incorrectas → mensaje genérico *"Correo o contraseña incorrectos"*.<br/>**EX-03:** Sin conexión → mensaje con opción de reintento. |
| **Criterios de aceptación** | Dado correo y contraseña válidos de usuario activo, cuando inicia sesión, entonces accede al panel de su rol en menos de 3 segundos con red estable. |

#### RF-02 — Recuperación de acceso (restablecimiento de contraseña)
| Campo | Especificación |
| :--- | :--- |
| **Identificador único** | `RF-02` |
| **Nombre** | Recuperación de contraseña por correo |
| **Descripción** | El sistema debe permitir solicitar un enlace seguro de restablecimiento de contraseña mediante Firebase Authentication. |
| **Actor relacionado** | Usuario No Autenticado |
| **Prioridad** | Media (`Should`) |
| **Precondiciones** | Correo con formato válido ingresado en pantalla de recuperación. |
| **Postcondiciones** | Firebase envía correo de restablecimiento (si existe la cuenta) sin revelar enumeración de usuarios. |
| **Flujo principal** | 1. El usuario selecciona *"¿Olvidaste tu contraseña?"*.<br/>2. Ingresa su correo y confirma.<br/>3. `AuthRepository` ejecuta `sendPasswordResetEmail`.<br/>4. La app muestra confirmación neutra. |
| **Flujos alternativos** | **FA-01:** El usuario cancela y vuelve al Login. |
| **Excepciones** | **EX-01:** Correo mal formado → error de validación local.<br/>**EX-02:** Error de red → notificación de fallo temporal. |
| **Criterios de aceptación** | Dado un correo válido, cuando solicita recuperación, entonces se muestra confirmación neutra sin exponer si el correo existe o no en la base. |

#### RF-03 — Cierre de sesión seguro
| Campo | Especificación |
| :--- | :--- |
| **Identificador único** | `RF-03` |
| **Nombre** | Cierre de sesión y limpieza de estado |
| **Descripción** | El usuario autenticado debe poder cerrar su sesión en cualquier momento, limpiando listeners activos y estado en memoria. |
| **Actor relacionado** | Usuario Autenticado (`ADMINISTRADOR`, `INSTRUCTOR`, `APRENDIZ`) |
| **Prioridad** | Alta (`Must`) |
| **Precondiciones** | Sesión activa iniciada. |
| **Postcondiciones** | Sesión cerrada en Firebase Auth, listeners cancelados y pila de navegación reiniciada en Login. |
| **Flujo principal** | 1. Usuario pulsa *"Cerrar sesión"*.<br/>2. Confirma en diálogo.<br/>3. Se cierran suscripciones Firestore y se ejecuta `signOut()`.<br/>4. Navega a Login limpiando el *back stack*. |
| **Flujos alternativos** | **FA-01:** Cancela en el diálogo y permanece en su pantalla actual. |
| **Excepciones** | **EX-01:** Fallo de limpieza local → fuerza cierre en Auth y redirige a Login. |
| **Criterios de aceptación** | Al confirmar cierre de sesión, presionar el botón "Atrás" de Android no debe regresar a pantallas autenticadas. |

#### RF-04 — Validación de rol, estado activo y gestión de perfil propio
| Campo | Especificación |
| :--- | :--- |
| **Identificador único** | `RF-04` |
| **Nombre** | Autorización por rol, verificación de estado y edición de perfil propio |
| **Descripción** | El sistema debe permitir validar el rol (`ADMINISTRADOR`, `INSTRUCTOR`, `APRENDIZ`) y estado `activo == true` al autenticar y en cada operación, permitiendo al usuario consultar y editar sus datos básicos permitidos (nombre completo) en `P-14 · Mi Perfil`. |
| **Actor relacionado** | Usuario Autenticado |
| **Prioridad** | Alta (`Must`) |
| **Precondiciones** | Usuario autenticado en Firebase Auth con documento `users/{uid}`. |
| **Postcondiciones** | Rutas autorizadas según rol; perfil actualizado sin alterar `rol` ni `activo` por cuenta propia. |
| **Flujo principal** | 1. Se lee `users/{uid}`.<br/>2. Se valida `activo == true` y rol válido.<br/>3. Si entra a *"Mi Perfil"*, puede actualizar su nombre completo y guardarlo en Firestore. |
| **Flujos alternativos** | **FA-01:** Solo consulta su perfil sin editar. |
| **Excepciones** | **EX-01:** `activo == false` o perfil ausente → cierra sesión e informa *"Cuenta deshabilitada o sin perfil asignado"*.<br/>**EX-02:** Intento de auto-escalar `rol` → bloqueado por Firestore Security Rules. |
| **Criterios de aceptación** | Un aprendiz o instructor nunca puede modificar su campo `rol` ni `activo` desde la app ni mediante peticiones manipuladas a Firestore. |

#### RF-05 — Administración de usuarios, roles y permisos
| Campo | Especificación |
| :--- | :--- |
| **Identificador único** | `RF-05` |
| **Nombre** | Registro y administración de usuarios y asignación de roles |
| **Descripción** | El Administrador debe poder registrar nuevos usuarios, listar/filtrar usuarios, cambiar su rol (`ADMINISTRADOR`, `INSTRUCTOR`, `APRENDIZ`) y habilitar o deshabilitar cuentas (`activo`), respetando el mecanismo de provisión Auth definido en `DP-01` (Cloud Function / instancia secundaria Auth o pre-registro controlado). |
| **Actor relacionado** | `ADMINISTRADOR` |
| **Prioridad** | Alta (`Must`) |
| **Precondiciones** | Usuario autenticado con rol `ADMINISTRADOR` activo. |
| **Postcondiciones** | Usuario registrado o actualizado en `users/{uid}` (y en Firebase Auth según `DP-01`) respetando `RN-03` (correo y documento únicos). |
| **Flujo principal** | 1. Admin abre *"Gestión de Usuarios"*.<br/>2. Crea o selecciona un usuario.<br/>3. Define nombre, correo, documento, rol y estado activo.<br/>4. Valida unicidad (`unique_documents/{documento}`) y guarda cambios registrando auditoría si cambia rol o estado. |
| **Flujos alternativos** | **FA-01:** Filtra listado de usuarios por rol, nombre o documento. |
| **Excepciones** | **EX-01:** Documento o correo duplicado → rechaza operación.<br/>**EX-02:** Admin intenta desactivar su propia cuenta activa o degradar su propio rol (`RN-16`) → bloqueado para evitar bloqueo total del sistema. |
| **Criterios de aceptación** | Al desactivar un usuario (`activo = false`), este pierde acceso inmediato y no puede volver a iniciar sesión ni registrar asistencias. |

---

### Bloque 4.2: Gestión de Instructores

#### RF-06 — Registrar instructor
| Campo | Especificación |
| :--- | :--- |
| **Identificador único** | `RF-06` |
| **Nombre** | Registro de instructores |
| **Descripción** | El Administrador debe poder registrar instructores ingresando nombre completo, documento único, correo electrónico y especialidad o área opcional. |
| **Actor relacionado** | `ADMINISTRADOR` |
| **Prioridad** | Alta (`Must`) |
| **Precondiciones** | Rol `ADMINISTRADOR` activo. |
| **Postcondiciones** | Usuario creado en `users` (con provisión Auth según `DP-01`) con `rol = INSTRUCTOR`, `activo = true` y metadatos profesionales registrados. |
| **Flujo principal** | 1. Admin abre *"Instructores → Nuevo"*.<br/>2. Ingresa datos obligatorios y especialidad.<br/>3. Sistema valida formato y unicidad.<br/>4. Guarda perfil de instructor. |
| **Flujos alternativos** | **FA-01:** Promueve un usuario existente asignándole rol `INSTRUCTOR` desde `RF-05`. |
| **Excepciones** | **EX-01:** Campos vacíos o correo/documento duplicado → error de validación específico. |
| **Criterios de aceptación** | El instructor registrado aparece disponible de inmediato en el selector para asignar a grupos de formación. |

#### RF-07 — Consultar y actualizar información de instructores
| Campo | Especificación |
| :--- | :--- |
| **Identificador único** | `RF-07` |
| **Nombre** | Consulta y actualización de instructores |
| **Descripción** | El Administrador debe poder consultar el listado y detalle de instructores (incluyendo sus grupos asignados) y actualizar sus datos; el Instructor puede consultar su propia ficha. |
| **Actor relacionado** | `ADMINISTRADOR`, `INSTRUCTOR` (solo lectura propia) |
| **Prioridad** | Media (`Should`) |
| **Precondiciones** | Existencia de registros con `rol = INSTRUCTOR`. |
| **Postcondiciones** | Datos actualizados en `users/{uid}` reflejados en sus grupos y sesiones futuras. |
| **Flujo principal** | 1. Se selecciona un instructor.<br/>2. Se visualizan sus datos y grupos asignados.<br/>3. Admin edita nombre, documento o especialidad y guarda. |
| **Flujos alternativos** | **FA-01:** Búsqueda por nombre o documento en tiempo real. |
| **Excepciones** | **EX-01:** Documento duplicado contra otro usuario → edición rechazada. |
| **Criterios de aceptación** | El listado filtra coincidencias por nombre/documento y persiste cambios validados en Firestore. |

#### RF-08 — Asociar instructores a grupos y consultar su carga asignada
| Campo | Especificación |
| :--- | :--- |
| **Identificador único** | `RF-08` |
| **Nombre** | Asignación de instructores a grupos y consulta de sesiones asignadas |
| **Descripción** | El Administrador debe poder asociar o desasociar instructores responsables a un grupo de formación; el Instructor debe poder consultar todos los grupos y sesiones que tiene asignados. |
| **Actor relacionado** | `ADMINISTRADOR`, `INSTRUCTOR` |
| **Prioridad** | Alta (`Must`) |
| **Precondiciones** | Grupo e instructor en estado activo. |
| **Postcondiciones** | `instructorUids` actualizado en el grupo, habilitando al instructor para gestionar sesiones de ese grupo (`RN-04`). |
| **Flujo principal** | 1. Admin abre detalle del grupo → *"Instructores"*.<br/>2. Selecciona uno o más instructores activos.<br/>3. Guarda asignación.<br/>4. El Instructor ve el grupo y sus sesiones en su panel. |
| **Flujos alternativos** | **FA-01:** Admin desvincula un instructor del grupo (conservando sesiones pasadas creadas por él). |
| **Excepciones** | **EX-01:** Instructor inactivo → no elegible para nueva asignación. |
| **Criterios de aceptación** | Solo los instructores asociados al grupo pueden crear sesiones o proyectar QR para ese grupo. |

---

### Bloque 4.3: Gestión de Aprendices

#### RF-09 — Registrar aprendiz
| Campo | Especificación |
| :--- | :--- |
| **Identificador único** | `RF-09` |
| **Nombre** | Registro de aprendices |
| **Descripción** | El Administrador debe poder registrar aprendices con nombre completo, tipo/número de documento único y correo electrónico válido, con opción de asignarlo a un grupo en el mismo flujo. |
| **Actor relacionado** | `ADMINISTRADOR` |
| **Prioridad** | Alta (`Must`) |
| **Precondiciones** | Rol `ADMINISTRADOR` activo. |
| **Postcondiciones** | Usuario registrado en `users` (con provisión Auth según `DP-01`) con `rol = APRENDIZ` y `activo = true`. |
| **Flujo principal** | 1. Admin abre *"Aprendices → Nuevo"*.<br/>2. Diligencia nombre, documento y correo.<br/>3. Sistema valida campos y unicidad.<br/>4. Guarda en Firestore (y opcionalmente matricula en un grupo). |
| **Flujos alternativos** | **FA-01:** Registro directo desde la vista de integrantes de un grupo. |
| **Excepciones** | **EX-01:** Documento duplicado o correo inválido → error claro en formulario. |
| **Criterios de aceptación** | Un aprendiz recién registrado queda habilitado para ser inscrito en uno o varios grupos. |

#### RF-10 — Consultar y actualizar información de aprendices
| Campo | Especificación |
| :--- | :--- |
| **Identificador único** | `RF-10` |
| **Nombre** | Consulta, búsqueda y actualización de aprendices |
| **Descripción** | El Administrador y el Instructor (sobre sus grupos) deben poder consultar datos de aprendices; el Administrador puede actualizar nombre, documento y estado del aprendiz. |
| **Actor relacionado** | `ADMINISTRADOR`, `INSTRUCTOR` (lectura de sus grupos), `APRENDIZ` (lectura propia) |
| **Prioridad** | Media (`Should`) |
| **Precondiciones** | Aprendices registrados en el sistema. |
| **Postcondiciones** | Información del aprendiz actualizada sin perder su historial de asistencias. |
| **Flujo principal** | 1. Actor busca aprendiz por nombre, documento o grupo.<br/>2. Abre detalle.<br/>3. Admin edita datos permitidos y guarda. |
| **Flujos alternativos** | **FA-01:** Aprendiz consulta únicamente su propia ficha de datos. |
| **Excepciones** | **EX-01:** Instructor intenta editar datos personales de un aprendiz → acción deshabilitada/rechazada por reglas. |
| **Criterios de aceptación** | La búsqueda responde filtrando por nombre/documento y las actualizaciones válidas persisten en Firestore. |

#### RF-11 — Asociar y desvincular aprendices a grupos
| Campo | Especificación |
| :--- | :--- |
| **Identificador único** | `RF-11` |
| **Nombre** | Matrícula (inscripción) y desvinculación de aprendices en grupos |
| **Descripción** | El Administrador debe poder asociar aprendices activos a uno o varios grupos mediante inscripciones únicas (`{groupId}_{aprendizUid}`) y desvincularlos cambiando su inscripción a `INACTIVA`. |
| **Actor relacionado** | `ADMINISTRADOR` |
| **Prioridad** | Alta (`Must`) |
| **Precondiciones** | Grupo activo y aprendiz activo existentes. |
| **Postcondiciones** | Inscripción creada/reactivada (`ACTIVA`) o desactivada (`INACTIVA`). |
| **Flujo principal** | 1. Admin selecciona grupo → *"Agregar Aprendices"*.<br/>2. Marca uno o varios aprendices.<br/>3. Sistema crea `enrollments/{groupId}_{uid}` con `estado = ACTIVA`. |
| **Flujos alternativos** | **FA-01:** Si ya existió una inscripción `INACTIVA`, se reactiva sin duplicar documento. |
| **Excepciones** | **EX-01:** Aprendiz ya activo en ese grupo → omitido/notificado sin duplicar. |
| **Criterios de aceptación** | Un aprendiz desvinculado (`INACTIVA`) conserva sus asistencias pasadas pero queda bloqueado en nuevas sesiones del grupo. |

---

### Bloque 4.4: Gestión de Grupos de Formación

#### RF-12 — Crear grupo de formación
| Campo | Especificación |
| :--- | :--- |
| **Identificador único** | `RF-12` |
| **Nombre** | Creación de grupo de formación |
| **Descripción** | El Administrador debe poder crear un grupo indicando código/ficha único, nombre del programa/curso, jornada/descripción opcional e instructor(es) inicial(es). |
| **Actor relacionado** | `ADMINISTRADOR` |
| **Prioridad** | Alta (`Must`) |
| **Precondiciones** | Rol `ADMINISTRADOR` activo. |
| **Postcondiciones** | Documento creado en `groups/{groupId}` con `estado = ACTIVO`. |
| **Flujo principal** | 1. Admin abre *"Grupos → Crear"*.<br/>2. Ingresa código/ficha, nombre y descripción.<br/>3. Valida unicidad de `codigoFicha`.<br/>4. Guarda en Firestore. |
| **Flujos alternativos** | **FA-01:** Asigna instructores y aprendices inmediatamente después de guardar. |
| **Excepciones** | **EX-01:** `codigoFicha` duplicado o campos vacíos → formulario bloquea guardado con mensaje claro. |
| **Criterios de aceptación** | El grupo se crea en estado `ACTIVO` y aparece en el listado general del Administrador y de los instructores asignados. |

#### RF-13 — Consultar grupos e integrantes
| Campo | Especificación |
| :--- | :--- |
| **Identificador único** | `RF-13` |
| **Nombre** | Consulta de grupos y lista de integrantes |
| **Descripción** | El sistema debe mostrar los grupos permitidos según el rol (`ADMINISTRADOR`: todos; `INSTRUCTOR`: asignados; `APRENDIZ`: inscritos) junto al listado de instructores y aprendices activos del grupo. |
| **Actor relacionado** | `ADMINISTRADOR`, `INSTRUCTOR`, `APRENDIZ` |
| **Prioridad** | Alta (`Must`) |
| **Precondiciones** | Usuario autenticado activo. |
| **Postcondiciones** | Listado filtrado mostrado con conteos reales de integrantes. |
| **Flujo principal** | 1. Usuario abre módulo *"Grupos"*.<br/>2. Sistema consulta según rol.<br/>3. Al tocar un grupo, muestra sus instructores y aprendices inscritos. |
| **Flujos alternativos** | **FA-01:** Filtro por estado (`ACTIVO`/`INACTIVO`) para el Administrador. |
| **Excepciones** | **EX-01:** Aprendiz intenta consultar un grupo en el que no está inscrito → acceso denegado por Security Rules. |
| **Criterios de aceptación** | Cada perfil visualiza exclusivamente los grupos autorizados por `RN-01`, `RN-04` y `RN-05`. |

#### RF-14 — Modificar grupo y administrar su estado
| Campo | Especificación |
| :--- | :--- |
| **Identificador único** | `RF-14` |
| **Nombre** | Edición y cambio de estado de grupos |
| **Descripción** | El Administrador debe poder actualizar nombre, código/ficha, descripción y cambiar el estado del grupo entre `ACTIVO` e `INACTIVO` (preservando el historial de sesiones y asistencias). |
| **Actor relacionado** | `ADMINISTRADOR` |
| **Prioridad** | Media (`Should`) |
| **Precondiciones** | Grupo existente. |
| **Postcondiciones** | Datos actualizados en `groups/{groupId}` con `actualizadoEn = serverTimestamp()`; si pasa a `INACTIVO`, no permite crear nuevas sesiones (`RN-06`). |
| **Flujo principal** | 1. Admin selecciona *"Editar"* o *"Cambiar estado"* en un grupo.<br/>2. Modifica campos o confirma desactivación.<br/>3. Sistema guarda cambios en `groups/{groupId}`. |
| **Flujos alternativos** | **FA-01:** Reactivar un grupo previamente `INACTIVO`. |
| **Excepciones** | **EX-01:** Nuevo `codigoFicha` ya asignado a otro grupo → rechazo de validación. |
| **Criterios de aceptación** | Al inactivar un grupo con asistencias históricas, los reportes históricos siguen íntegros pero no se pueden iniciar nuevas sesiones en él. |

---

### Bloque 4.5: Gestión de Sesiones de Formación

#### RF-15 — Crear y programar sesión de formación
| Campo | Especificación |
| :--- | :--- |
| **Identificador único** | `RF-15` |
| **Nombre** | Creación y programación de sesiones |
| **Descripción** | El Instructor (en grupos asignados) o Administrador debe poder crear una sesión asociándola a un grupo `ACTIVO`, registrando título/tema, fecha, hora de inicio/fin programada, identificador del instructor responsable y vigencia inicial del QR (`1..60` min). |
| **Actor relacionado** | `INSTRUCTOR`, `ADMINISTRADOR` |
| **Prioridad** | Alta (`Must`) |
| **Precondiciones** | Grupo en estado `ACTIVO` y actor asignado como instructor del grupo (o `ADMINISTRADOR`). |
| **Postcondiciones** | Sesión guardada en `sessions/{sessionId}` en estado `PROGRAMADA` o `ACTIVA` (si inicia de inmediato). |
| **Flujo principal** | 1. Actor selecciona grupo.<br/>2. Ingresa tema, fecha, horario y duración QR.<br/>3. Elige *"Programar"* o *"Iniciar ahora"*.<br/>4. Sistema valida horario (`fin > inicio`) y guarda sesión. |
| **Flujos alternativos** | **FA-01:** Creación rápida *"Iniciar sesión ahora"* que deja la sesión inmediatamente `ACTIVA` y genera el QR (`RF-18`). |
| **Excepciones** | **EX-01:** Grupo `INACTIVO` o instructor no asignado al grupo → creación bloqueada. |
| **Criterios de aceptación** | Toda sesión registra `groupId`, `instructorUid`, fecha/horario y estado inicial válido. |

#### RF-16 — Consultar sesiones anteriores, activas y futuras
| Campo | Especificación |
| :--- | :--- |
| **Identificador único** | `RF-16` |
| **Nombre** | Consulta cronológica de sesiones por estado y grupo |
| **Descripción** | Los actores autorizados deben poder consultar sesiones clasificadas en **Activas**, **Futuras (`PROGRAMADA`)** y **Anteriores (`CERRADA` / `CANCELADA`)** por grupo o instructor. |
| **Actor relacionado** | `ADMINISTRADOR`, `INSTRUCTOR`, `APRENDIZ` |
| **Prioridad** | Alta (`Must`) |
| **Precondiciones** | Usuario autenticado con acceso a uno o más grupos. |
| **Postcondiciones** | Sesiones listadas ordenadas por fecha/hora con su estado e instructor responsable. |
| **Flujo principal** | 1. Usuario abre *"Sesiones"* o selecciona un grupo.<br/>2. Filtra por pestaña (*Activas*, *Próximas*, *Pasadas*).<br/>3. Visualiza detalle de horario, tema y estado. |
| **Flujos alternativos** | **FA-01:** Filtro por rango de fechas en vista de Instructor/Admin. |
| **Excepciones** | **EX-01:** Sin sesiones registradas → estado vacío informativo. |
| **Criterios de aceptación** | El Aprendiz solo visualiza sesiones pertenecientes a grupos con inscripción `ACTIVA`. |

#### RF-17 — Controlar el estado y edición de sesiones
| Campo | Especificación |
| :--- | :--- |
| **Identificador único** | `RF-17` |
| **Nombre** | Transiciones de estado y edición de sesiones |
| **Descripción** | El Instructor responsable o Administrador debe poder iniciar una sesión `PROGRAMADA` → `ACTIVA`, editar metadatos antes del cierre, cerrarla (`ACTIVA` → `CERRADA`) o cancelarla (`PROGRAMADA/ACTIVA` → `CANCELADA`). |
| **Actor relacionado** | `INSTRUCTOR`, `ADMINISTRADOR` |
| **Prioridad** | Alta (`Must`) |
| **Precondiciones** | Sesión existente perteneciente al grupo del instructor (o Administrador). |
| **Postcondiciones** | Estado actualizado en Firestore (`actualizadoEn = serverTimestamp()`) cumpliendo `RN-07`; si pasa a `CERRADA` o `CANCELADA`, guarda `cerradaEn` y se bloquea todo nuevo escaneo. |
| **Flujo principal** | 1. Actor selecciona sesión.<br/>2. Pulsa *"Iniciar"*, *"Editar"*, *"Cerrar sesión"* o *"Cancelar"*.<br/>3. Confirma acción crítica.<br/>4. Sistema actualiza estado y marca temporal (`cerradaEn`). |
| **Flujos alternativos** | **FA-01:** Al cerrar sesión, habilita el enlace directo al resumen de presentes y ausentes. |
| **Excepciones** | **EX-01:** Intento de reabrir sesión `CERRADA` o `CANCELADA` → rechazado por `Domain` y Security Rules. |
| **Criterios de aceptación** | Ninguna sesión en estado `CERRADA` o `CANCELADA` acepta registros de asistencia posteriores. |

---

### Bloque 4.6: Generación de Códigos QR

#### RF-18 — Generar código QR temporal asociado a sesión
| Campo | Especificación |
| :--- | :--- |
| **Identificador único** | `RF-18` |
| **Nombre** | Generación y visualización de código QR con TTL |
| **Descripción** | Al activar una sesión, el sistema debe generar un token aleatorio único (`qrToken`), calcular su expiración (`qrExpiresAt = ahora + duracionMinutos`) y renderizar el código QR v1 de alto contraste junto a su cuenta regresiva y conteo en vivo de asistentes. |
| **Actor relacionado** | `INSTRUCTOR`, `ADMINISTRADOR` |
| **Prioridad** | Alta (`Must`) |
| **Precondiciones** | Sesión en estado `ACTIVA` con `duracionMinutos` en `[1..60]`. |
| **Postcondiciones** | Bitmap QR visible en pantalla sobre fondo `#FFFFFF` con payload JSON v1 (`v`, `sessionId`, `groupId`, `qrToken`). |
| **Flujo principal** | 1. Sesión entra en `ACTIVA`.<br/>2. Se genera `qrToken` (UUID) y `qrExpiresAt`.<br/>3. `QRCodeWriter` (ZXing) genera el Bitmap.<br/>4. Se muestra temporizador regresivo y listener de asistentes. |
| **Flujos alternativos** | **FA-01:** Si el tiempo expira sin cerrar sesión, la pantalla muestra *"Código QR expirado"* e invita a regenerar o cerrar. |
| **Excepciones** | **EX-01:** Fallo de red al guardar token → no muestra QR inválido sin confirmar persistencia en Firestore. |
| **Criterios de aceptación** | El código QR nunca permanece válido indefinidamente: al superar `qrExpiresAt`, cualquier escaneo es rechazado en servidor. |

#### RF-19 — Renovar/regenerar código QR e invalidar tokens previos
| Campo | Especificación |
| :--- | :--- |
| **Identificador único** | `RF-19` |
| **Nombre** | Regeneración de token QR durante sesión activa |
| **Descripción** | Mientras la sesión siga `ACTIVA`, el Instructor o Administrador debe poder regenerar el código QR reemplazando `qrToken` y recalculando `qrExpiresAt`, invalidando de forma inmediata cualquier código anterior. |
| **Actor relacionado** | `INSTRUCTOR`, `ADMINISTRADOR` |
| **Prioridad** | Alta (`Must`) |
| **Precondiciones** | Sesión en estado `ACTIVA`. |
| **Postcondiciones** | Nuevo `qrToken` persistido en Firestore y nuevo Bitmap renderizado; el token previo queda obsoleto (`RN-09`). |
| **Flujo principal** | 1. Actor pulsa *"Regenerar QR"* (opcionalmente ajustando minutos).<br/>2. Sistema actualiza `qrToken` y `qrExpiresAt` en `sessions/{sessionId}`.<br/>3. Renderiza el nuevo QR y reinicia el contador visual. |
| **Flujos alternativos** | **FA-01:** El instructor decide cerrar la sesión en lugar de regenerar. |
| **Excepciones** | **EX-01:** Sesión ya cerrada → opción deshabilitada. |
| **Criterios de aceptación** | Un escaneo realizado con una captura del QR anterior falla inmediatamente con mensaje de token reemplazado/inválido. |

---

### Bloque 4.7: Registro de Asistencia (Escaneo y Validaciones)

#### RF-20 — Solicitar permiso de cámara y escanear código QR
| Campo | Especificación |
| :--- | :--- |
| **Identificador único** | `RF-20` |
| **Nombre** | Lector QR integrado con CameraX y ML Kit |
| **Descripción** | El Aprendiz debe poder abrir el escáner de cámara tras conceder el permiso `CAMERA`, decodificar el código QR proyectado (con soporte de linterna) y extraer el payload JSON v1. |
| **Actor relacionado** | `APRENDIZ` |
| **Prioridad** | Alta (`Must`) |
| **Precondiciones** | Aprendiz autenticado activo y dispositivo con cámara disponible. |
| **Postcondiciones** | Payload JSON v1 decodificado y enviado al caso de uso de validación de asistencia (`RF-21`). |
| **Flujo principal** | 1. Aprendiz toca *"Escanear Código QR"*.<br/>2. App verifica permiso `CAMERA`.<br/>3. CameraX + ML Kit (`FORMAT_QR_CODE`) detectan el QR.<br/>4. Pausa lecturas adicionales para evitar doble disparo y valida payload. |
| **Flujos alternativos** | **FA-01:** Activar/desactivar linterna en ambientes con poca luz. |
| **Excepciones** | **EX-01:** Permiso `CAMERA` denegado → muestra explicación clara y botón para abrir Ajustes.<br/>**EX-02:** QR ajeno o JSON inválido → informa *"Código QR no reconocido por AsistenciaQR"* y permite reintentar. |
| **Criterios de aceptación** | La decodificación de un QR legible ocurre en menos de 1.5 s y bloquea múltiples envíos simultáneos por el mismo cuadro de cámara. |

#### RF-21 — Validar integridad, vigencia, pertenencia y registrar asistencia sin duplicados
| Campo | Especificación |
| :--- | :--- |
| **Identificador único** | `RF-21` |
| **Nombre** | Validación integral y registro de asistencia |
| **Descripción** | Al recibir un payload QR válido, el sistema debe verificar secuencialmente en app y obligatoriamente en servidor: rol `APRENDIZ` activo, sesión existente y `ACTIVA`, coincidencia exacta de `qrToken`, vigencia (`request.time <= qrExpiresAt`), pertenencia del aprendiz al grupo (`INSCRIPCION` activa) y ausencia de registro previo, guardando `attendances/{sessionId}_{uid}` como `PRESENTE` con marca temporal del servidor. |
| **Actor relacionado** | `APRENDIZ` + Backend Firebase (`Firestore Rules` / `Cloud Functions`) |
| **Prioridad** | Alta (`Must`) |
| **Precondiciones** | Payload JSON v1 válido, aprendiz autenticado activo y conexión a internet. |
| **Postcondiciones** | Documento único `attendances/{sessionId}_{uid}` creado con `registradoEn = serverTimestamp()` y confirmación visual mostrada al aprendiz. |
| **Flujo principal** | 1. `RegisterAttendanceUseCase` verifica sesión, inscripción y existencia previa.<br/>2. Envía creación de `attendances/{sessionId}_{uid}`.<br/>3. Firestore Rules validan en servidor `auth.uid`, rol, `ACTIVA`, `qrToken`, `request.time <= qrExpiresAt`, inscripción `ACTIVA` y `!exists`.<br/>4. Devuelve éxito y muestra pantalla verde (`#258d19`) con grupo, sesión y hora. |
| **Flujos alternativos** | **FA-01:** El aprendiz vuelve al inicio o consulta su historial tras confirmar. |
| **Excepciones** | **EX-01 (Duplicado):** Ya existe asistencia → *"Ya registraste tu asistencia en esta sesión"*.<br/>**EX-02 (Vencido/Token):** QR expirado o regenerado → *"El código QR ha expirado o ya no es válido"*.<br/>**EX-03 (Sesión cerrada/cancelada):** → *"La sesión no se encuentra habilitada"*.<br/>**EX-04 (No inscrito):** → *"No perteneces al grupo de esta sesión"*.<br/>**EX-05 (Red):** Sin conexión o timeout → mensaje de error de conectividad sin marcar asistencia falsa. |
| **Criterios de aceptación** | Ninguna petición manipulada o repetida logra crear dos documentos de asistencia para el mismo aprendiz y sesión, ni registrar fuera de vigencia o grupo. |

---

### Bloque 4.8: Consulta de Asistencia, Ausencias y Reportes

#### RF-22 — Consultar asistencias por aprendiz
| Campo | Especificación |
| :--- | :--- |
| **Identificador único** | `RF-22` |
| **Nombre** | Consulta de historial de asistencia por aprendiz |
| **Descripción** | El Aprendiz debe poder consultar su historial personal de asistencias; el Instructor (para sus grupos) y el Administrador deben poder consultar las asistencias filtradas de cualquier aprendiz. |
| **Actor relacionado** | `APRENDIZ`, `INSTRUCTOR`, `ADMINISTRADOR` |
| **Prioridad** | Alta (`Must`) |
| **Precondiciones** | Usuario autenticado con permisos sobre el aprendiz o su propia cuenta. |
| **Postcondiciones** | Listado cronológico de sesiones asistidas (y ausencias en sesiones cerradas del grupo). |
| **Flujo principal** | 1. Actor selecciona *"Mi Historial"* o busca un aprendiz.<br/>2. Aplica filtro opcional por grupo o rango de fechas.<br/>3. Visualiza sesiones, estado (`PRESENTE` / `AUSENTE`) y fecha/hora. |
| **Flujos alternativos** | **FA-01:** Sin registros previos → mensaje vacío claro. |
| **Excepciones** | **EX-01:** Un aprendiz intenta consultar el historial de otro aprendiz → bloqueado por Firestore Rules. |
| **Criterios de aceptación** | El Aprendiz solo ve sus propios registros (`aprendizUid == auth.uid`) y el Instructor solo los de sus grupos asignados. |

#### RF-23 — Consultar asistencias por grupo y por sesión
| Campo | Especificación |
| :--- | :--- |
| **Identificador único** | `RF-23` |
| **Nombre** | Consulta de asistencia por grupo y sesión |
| **Descripción** | El Instructor (en grupos asignados) y el Administrador deben poder consultar el detalle de asistentes de cualquier sesión en vivo o histórica, así como el consolidado por grupo. |
| **Actor relacionado** | `INSTRUCTOR`, `ADMINISTRADOR` |
| **Prioridad** | Alta (`Must`) |
| **Precondiciones** | Grupo y sesión existentes. |
| **Postcondiciones** | Lista de asistentes con nombre, documento y hora exacta de registro en servidor. |
| **Flujo principal** | 1. Actor selecciona grupo y sesión.<br/>2. Sistema consulta `attendances` e inscripciones activas.<br/>3. Muestra tabla/listado de asistentes en orden cronológico o alfabético. |
| **Flujos alternativos** | **FA-01:** Durante una sesión `ACTIVA`, la lista se actualiza en tiempo real vía snapshot listener. |
| **Excepciones** | **EX-01:** Instructor consulta grupo no asignado → rechazado por Security Rules. |
| **Criterios de aceptación** | El listado coincide exactamente con los documentos válidos persistidos en `attendances` para esa sesión. |

#### RF-24 — Identificar ausencias y calcular porcentajes de asistencia
| Campo | Especificación |
| :--- | :--- |
| **Identificador único** | `RF-24` |
| **Nombre** | Cálculo de ausencias y porcentajes de asistencia |
| **Descripción** | Para sesiones finalizadas (`CERRADA`) y consolidados de grupo o aprendiz, el sistema debe identificar automáticamente qué aprendices inscritos no registraron asistencia (`AUSENTE`) y calcular el porcentaje de asistencia. |
| **Actor relacionado** | `ADMINISTRADOR`, `INSTRUCTOR`, `APRENDIZ` (porcentaje propio) |
| **Prioridad** | Alta (`Must`) |
| **Precondiciones** | Grupo con aprendices inscritos activos y al menos una sesión cerrada/evaluada. |
| **Postcondiciones** | Métricas exactas calculadas en `Domain` (`presentes`, `ausentes`, `porcentajeAsistencia`). |
| **Flujo principal** | 1. Actor abre detalle de sesión cerrada, resumen de grupo o estadísticas propias.<br/>2. `CalculateAttendanceStatsUseCase` cruza inscripciones activas contra registros de asistencia.<br/>3. Muestra conteo de presentes, lista de ausentes y porcentaje (`0%`–`100%`). |
| **Flujos alternativos** | **FA-01:** Si no hay sesiones cerradas aún, muestra `N/A` o `0 sesiones evaluadas` evitando división por cero. |
| **Excepciones** | **EX-01:** División por cero controlada en `Domain` cuando `totalEsperado == 0`. |
| **Criterios de aceptación** | Dado un grupo con 10 inscritos y 7 registros válidos en una sesión cerrada, el reporte muestra exactamente 7 presentes, 3 ausentes y `70.0%` de asistencia. |

#### RF-25 — Generación de reportes resumidos de asistencia
| Campo | Especificación |
| :--- | :--- |
| **Identificador único** | `RF-25` |
| **Nombre** | Reportes de asistencia por grupo, sesión o periodo |
| **Descripción** | El Instructor (para sus grupos) y el Administrador deben poder generar una vista de reporte consolidado por grupo y rango de fechas mostrando totales de sesiones, presentes, ausentes y aprendices con baja asistencia, con opción de exportación estructurada (CSV según `DP-04`). |
| **Actor relacionado** | `INSTRUCTOR`, `ADMINISTRADOR` |
| **Prioridad** | Media (`Should`) |
| **Precondiciones** | Datos históricos de sesiones y asistencias disponibles. |
| **Postcondiciones** | Reporte visualizable en pantalla (y opcionalmente exportado sin alterar datos originales). |
| **Flujo principal** | 1. Actor abre *"Reportes"*.<br/>2. Selecciona grupo y rango de fechas.<br/>3. Sistema agrega estadísticas y renderiza resumen por aprendiz y por sesión. |
| **Flujos alternativos** | **FA-01:** Compartir resumen en formato CSV mediante hoja de compartir nativa de Android (`DP-04`). |
| **Excepciones** | **EX-01:** Rango de fechas inválido (`hasta < desde`) → validación bloquea consulta. |
| **Criterios de aceptación** | El reporte suma de forma consistente los presentes y ausentes respecto al detalle individual de cada sesión incluida. |

---

### Bloque 4.9: Administración, Estadísticas y Supervisión

#### RF-26 — Consulta de registros generales del sistema
| Campo | Especificación |
| :--- | :--- |
| **Identificador único** | `RF-26` |
| **Nombre** | Consulta global de registros de grupos, sesiones y asistencias |
| **Descripción** | El Administrador debe poder consultar de manera centralizada todos los grupos, sesiones y registros de asistencia de la institución, aplicando filtros por grupo, instructor, estado o fecha. |
| **Actor relacionado** | `ADMINISTRADOR` |
| **Prioridad** | Alta (`Must`) |
| **Precondiciones** | Usuario autenticado con rol `ADMINISTRADOR` activo. |
| **Postcondiciones** | Vista global filtrada sin restricciones por un solo instructor. |
| **Flujo principal** | 1. Admin abre *"Administración → Registros Generales"*.<br/>2. Selecciona filtros deseados.<br/>3. Consulta resultados consolidados. |
| **Flujos alternativos** | **FA-01:** Navegar desde un registro general al detalle de la sesión o usuario. |
| **Excepciones** | **EX-01:** Rol distinto a `ADMINISTRADOR` → acceso denegado en UI y Firestore Rules. |
| **Criterios de aceptación** | Solo el perfil `ADMINISTRADOR` puede listar la totalidad de grupos, sesiones y asistencias de la plataforma. |

#### RF-27 — Panel de estadísticas globales y supervisión
| Campo | Especificación |
| :--- | :--- |
| **Identificador único** | `RF-27` |
| **Nombre** | Estadísticas consolidadas y supervisión operativa |
| **Descripción** | El Administrador debe visualizar un tablero con métricas clave del sistema: total de usuarios activos por rol, grupos activos, sesiones abiertas en curso, asistencias registradas hoy y porcentaje promedio global de asistencia. |
| **Actor relacionado** | `ADMINISTRADOR` |
| **Prioridad** | Media (`Should`) |
| **Precondiciones** | Rol `ADMINISTRADOR` activo. |
| **Postcondiciones** | Indicadores calculados y actualizados al ingresar o refrescar el panel. |
| **Flujo principal** | 1. Admin ingresa a su panel principal.<br/>2. Sistema obtiene conteos e indicadores agregados.<br/>3. Muestra tarjetas de supervisión y alertas (ej. sesiones activas abiertas prolongadamente). |
| **Flujos alternativos** | **FA-01:** Actualización manual (*pull-to-refresh*). |
| **Excepciones** | **EX-01:** Sin conectividad → muestra último error recuperable sin colapsar la vista. |
| **Criterios de aceptación** | Las métricas del panel coinciden con las colecciones reales consultadas en Firestore. |

#### RF-28 — Trazabilidad de acciones críticas (auditoría básica)
| Campo | Especificación |
| :--- | :--- |
| **Identificador único** | `RF-28` |
| **Nombre** | Registro de auditoría de eventos administrativos y de sesión |
| **Descripción** | El sistema debe registrar en una colección de auditoría (`audit_logs`) eventos sensibles como cambios de rol, desactivación de usuarios, cierre/cancelación de sesiones y creación/desactivación de grupos, consultable por el Administrador para supervisión. |
| **Actor relacionado** | Sistema + `ADMINISTRADOR` (consulta) |
| **Prioridad** | Baja (`Could` / Deseable MVP) |
| **Precondiciones** | Ejecución de una operación administrativa o de cierre/cancelación de sesión. |
| **Postcondiciones** | Evento inmutable almacenado con `actorUid`, `accion`, `entidadId`, `detalle` y `serverTimestamp()`. |
| **Flujo principal** | 1. Se completa acción crítica.<br/>2. Repositorio registra entrada en `audit_logs`.<br/>3. Admin puede consultar los eventos recientes en *"Supervisión"*. |
| **Flujos alternativos** | **FA-01:** Filtrar eventos por tipo de acción o fecha. |
| **Excepciones** | **EX-01:** Ningún rol (incluyendo `APRENDIZ` o `INSTRUCTOR`) puede editar o eliminar entradas de `audit_logs`. |
| **Criterios de aceptación** | Toda modificación de rol o estado de cuenta queda trazada con actor y marca temporal de servidor. |

---

## 4. Requisitos No Funcionales (`RNF-01` a `RNF-24`)

| Categoría | ID | Requisito medible / verificable |
| :--- | :--- | :--- |
| **Rendimiento** | `RNF-01` | La lectura y decodificación de un código QR legible con CameraX + ML Kit debe completarse en **<= 1.5 segundos** en condiciones normales de iluminación. |
| **Rendimiento** | `RNF-02` | El registro de asistencia validado en Firestore debe responder en **<= 3.0 segundos** bajo conexión estable de red; las listas de más de 50 ítems deben usar composición perezosa (`LazyColumn`) manteniendo fluidez >= 60 fps. |
| **Seguridad** | `RNF-03` | Todas las comunicaciones entre Android y Firebase deben cursar sobre **HTTPS/TLS** provisto por los SDK oficiales. |
| **Seguridad** | `RNF-04` | El control de acceso RBAC, la vigencia temporal del QR (`request.time <= qrExpiresAt`), la pertenencia al grupo y la unicidad deben imponerse obligatoriamente en **Firestore Security Rules** (principio *Never Trust the Client*, alineado a OWASP MASVS-AUTH-1). |
| **Seguridad** | `RNF-05` | Ningún secreto administrativo, clave privada ni `google-services.json` real debe almacenarse en el código fuente, APK compilado público ni repositorio Git. |
| **Usabilidad** | `RNF-06` | La interfaz seguirá **Material Design 3** con mensajes de validación y error comprensibles en español, sin códigos crudos de excepción. |
| **Usabilidad** | `RNF-07` | El flujo principal del Aprendiz para abrir el escáner QR desde la pantalla de inicio debe requerir como máximo **2 toques**. |
| **Compatibilidad** | `RNF-08` | La aplicación debe compilar y operar desde **Android 7.0 (API 24)** hasta **Android 15 (API 35)** en pantallas de teléfono estándar. |
| **Disponibilidad** | `RNF-09` | Al depender de servicios administrados de Firebase Cloud Firestore y Firebase Auth, el backend hereda la disponibilidad SLA de la infraestructura de Google Cloud, degradando elegantemente ante falta de red en el cliente. |
| **Mantenibilidad** | `RNF-10` | El código Android debe respetar estrictamente la separación `Presentation` (UI/ViewModels), `Domain` (UseCases/Models/Validators/Repo Interfaces) y `Data` (Implementaciones Firebase/Mappers) con principios SOLID. |
| **Mantenibilidad** | `RNF-11` | La capa `Domain` no debe importar clases de Android (`android.*`) ni SDKs de Firebase (`com.google.firebase.*`), permitiendo pruebas unitarias puras en JVM. |
| **Escalabilidad** | `RNF-12` | El modelo de datos en Cloud Firestore evitará colecciones anidadas profundas innecesarias y consultas N+1, manteniendo el presupuesto de lecturas en Security Rules en **<= 5 llamadas `get()`/`exists()`** por operación (límite oficial: 10). |
| **Confiabilidad** | `RNF-13` | El uso de claves deterministas (`{sessionId}_{aprendizUid}` y `{groupId}_{aprendizUid}`) debe garantizar idempotencia y evitar condiciones de carrera ante doble lectura rápida de cámara. |
| **Confiabilidad** | `RNF-14` | Toda operación de escritura crítica debe bloquear múltiples envíos simultáneos desde UI (`isLoading = true`) y recuperar estado consistente tras error de red. |
| **Accesibilidad** | `RNF-15` | Los controles interactivos deben respetar un área táctil mínima de **48dp × 48dp**, contraste legible WCAG AA en textos/botones y `contentDescription` en íconos y botones de acción. |
| **Accesibilidad** | `RNF-16` | El código QR proyectado siempre se renderizará con módulos negros `#000000` sobre fondo blanco `#FFFFFF` y margen silencioso (*quiet zone*), independientemente del modo oscuro del dispositivo. |
| **Privacidad** | `RNF-17` | El permiso `android.permission.CAMERA` se solicitará únicamente en el momento en que el aprendiz acceda al escáner, con explicación previa y sin almacenar ni subir imágenes o fotogramas de la cámara. |
| **Privacidad** | `RNF-18` | Un aprendiz únicamente puede consultar sus propios datos personales y sus propios registros de asistencia; nunca tendrá acceso de lectura a documentos o listados de asistencia de otros aprendices. |
| **Verificabilidad** | `RNF-19` | Todos los validadores, casos de uso críticos de asistencia y reglas de seguridad deben contar con pruebas automatizadas ejecutables antes de promover código a `QA` y `main`. |
| **Portabilidad** | `RNF-20` | La configuración del proyecto Android debe aislar `google-services.json` y usar Gradle Version Catalogs (`libs.versions.toml`) para facilitar compilación reproducible en distintos equipos. |
| **Verificabilidad** | `RNF-21` | Los validadores, máquinas de estado y casos de uso críticos de la capa `Domain` deben alcanzar una cobertura de pruebas unitarias JVM **>= 80%** antes de cerrar la Semana 4. |
| **Escalabilidad** | `RNF-22` | Las consultas a Firestore que utilicen operadores `whereIn` deben particionarse automáticamente en lotes de **<= 30 elementos** (límite oficial de Firestore) y las listas extensas emplearán carga controlada o paginación. |
| **Compatibilidad** | `RNF-23` | Todas las pantallas Compose deberán adaptarse sin solapamiento ni recorte de texto a tamaños compactos y medianos, soportando desplazamiento vertical en formularios con teclado visible (`imePadding`) y escalado de fuente del sistema hasta `1.3x`. |
| **Confiabilidad** | `RNF-24` | El registro y validación de asistencia QR requerirá confirmación directa contra el servidor Firestore (`RN-18`), deshabilitando confirmaciones optimistas o encolamientos offline que pudieran validar códigos ya expirados. |

---

## 5. Interfaces Externas

### 5.1. Interfaces de Usuario (UI)
Aplicación Android nativa con Jetpack Compose y Material 3. Paleta primaria diferenciada por rol: Administrador (`#1E3A8A`, con texto neutro oscuro `#0F172A`), Instructor (`#1D4ED8`) y Aprendiz (`#258d19`), detallada en [docs/04-diseno/guia-visual.md](../../04-diseno/guia-visual.md).

### 5.2. Interfaces de Hardware
- **Cámara trasera del dispositivo Android:** Accedida mediante `CameraX` (`camera-camera2`, `camera-lifecycle`, `camera-view`) con control de enfoque automático y linterna/flash para lectura QR.
- **Pantalla del dispositivo del Instructor (o proyector conectado):** Presenta el código QR en alta resolución y contraste.

### 5.3. Interfaces de Software
- **Firebase Android BoM:** `firebase-auth` y `firebase-firestore` para identidad y base de datos en tiempo real.
- **Google ML Kit Barcode Scanning:** Configurado en `Barcode.FORMAT_QR_CODE` integrado con `MlKitAnalyzer`.
- **ZXing Core (`QRCodeWriter`):** Generación del `Bitmap` QR en el módulo del Instructor.
- **Opcional según `DP-01`/`DP-03`:** Firebase Cloud Functions (Node.js/TypeScript) y Firebase App Check (`playintegrity`).

### 5.4. Interfaces de Comunicación
Todas las interacciones cliente–servidor operan sobre **HTTPS / TLS 1.2+** mediante los canales gRPC/REST internos del SDK de Firebase, con autenticación basada en **JWT (Firebase ID Tokens)** renovados automáticamente por el SDK.

---

## 6. Requisitos de Datos

### 6.1. Información almacenada y entidades principales
`USUARIO` (`users`), `GRUPO` (`groups`), `INSCRIPCION` (`enrollments`), `SESION_FORMACION` (`sessions`), `ASISTENCIA` (`attendances`), `AUDITORIA` (`audit_logs`) y colecciones auxiliares de unicidad (`unique_documents`, `group_codes`).

### 6.2. Relaciones, restricciones y validaciones
- Un `GRUPO` tiene 1 o más `INSTRUCTOR` responsables (`instructorUids`) y 0..N `APRENDIZ` inscritos mediante `INSCRIPCION` (`{groupId}_{aprendizUid}`).
- Un `GRUPO` programa 0..N `SESION_FORMACION`.
- Cada `SESION_FORMACION` registra 0..N `ASISTENCIA`, con unicidad estricta `(sessionId, aprendizUid)` implementada mediante ID determinista `{sessionId}_{aprendizUid}`.
- `GRUPO` y `SESION_FORMACION` mantienen marca temporal `actualizadoEn` ante ediciones o cambios de estado.
- Validaciones previas en `Domain` (correos RFC, documentos no vacíos, `duracionMinutos` en `[1..60]`, fechas coherentes) y en Security Rules de servidor.

*(Detalle completo en [Modelo de Datos](../../02-modelado/modelo-datos/modelo-datos.md) y [Diccionario de Datos](../../02-modelado/diccionario-datos.md)).*

### 6.3. Políticas de conservación
- **Usuarios y grupos con historial:** Se aplica desactivación lógica (`activo = false` en `users` / `estado = INACTIVO` en `groups`) cuando existan sesiones o asistencias asociadas (`RN-06`, `RN-17`), conservando integridad referencial para auditoría y reportes históricos.
- **Asistencias y auditoría:** Registros históricos inmutables durante el ciclo formativo (`RN-12`); solo el Administrador puede gestionar políticas de depuración o archivo al finalizar periodos académicos.

---

## 7. Reglas de Negocio
Las 18 reglas de negocio (`RN-01` a `RN-18`) que rigen permisos, estados, unicidad, tiempos de QR, cálculo de ausencias, prevención de duplicados y limitaciones anti-suplantación se detallan en [reglas-negocio.md](../reglas-negocio.md).

---

## 8. Casos de Uso
Los 28 casos de uso (`CU-01` a `CU-28`) organizados en 7 módulos funcionales (`M01` a `M07`) y sus diagramas UML modulares residen en [catalogo-casos-uso.md](../../02-modelado/casos-uso/catalogo-casos-uso.md) y [diagramas-uml/](../../02-modelado/diagramas-uml/README.md).

---

## 9. Restricciones y Supuestos
Consolidados en las secciones `2.5` y `2.6` de este SRS y en las decisiones pendientes (`DP-01` a `DP-05`) de [vision-alcance.md](../vision-alcance.md). Se reitera que un código QR no sustituye la verificación presencial humana y requiere los controles combinados descritos en `RN-13`.

---

## 10. Matriz de Trazabilidad (Resumen por Bloque)

| Bloque Alcance | Requisitos Funcionales | Historias de Usuario | Casos de Uso | Reglas de Negocio |
| :---: | :--- | :--- | :--- | :--- |
| **4.1 Usuarios y Acceso** | `RF-01` – `RF-05` | `HU-01` – `HU-05` | `CU-01` – `CU-05` | `RN-01`, `RN-02`, `RN-03`, `RN-14`, `RN-15` |
| **4.2 Instructores** | `RF-06` – `RF-08` | `HU-06` – `HU-08` | `CU-06` – `CU-08` | `RN-01`, `RN-03`, `RN-04` |
| **4.3 Aprendices** | `RF-09` – `RF-11` | `HU-09` – `HU-11` | `CU-09` – `CU-11` | `RN-01`, `RN-03`, `RN-05` |
| **4.4 Grupos** | `RF-12` – `RF-14` | `HU-12` – `HU-14` | `CU-12` – `CU-14` | `RN-01`, `RN-04`, `RN-05`, `RN-06` |
| **4.5 Sesiones** | `RF-15` – `RF-17` | `HU-15` – `HU-17` | `CU-15` – `CU-17` | `RN-04`, `RN-06`, `RN-07` |
| **4.6 Generación QR** | `RF-18`, `RF-19` | `HU-18`, `HU-19` | `CU-18`, `CU-19` | `RN-07`, `RN-08`, `RN-09`, `RN-13` |
| **4.7 Registro Asistencia** | `RF-20`, `RF-21` | `HU-20`, `HU-21` | `CU-20`, `CU-21` | `RN-02`, `RN-05`, `RN-07`–`RN-10`, `RN-12`–`RN-14` |
| **4.8 Consulta y Reportes** | `RF-22` – `RF-25` | `HU-22` – `HU-25` | `CU-22` – `CU-25` | `RN-01`, `RN-11` |
| **4.9 Administración** | `RF-26` – `RF-28` | `HU-26` – `HU-28` | `CU-26` – `CU-28` | `RN-01`, `RN-12`, `RN-15` |

*(La matriz bidireccional completa ítem por ítem reside en [trazabilidad.md](../../02-modelado/trazabilidad.md)).*

---

## 11. Glosario
- **Administrador (`ADMINISTRADOR`):** Rol con autoridad global sobre usuarios, roles, instructores, aprendices, grupos, supervisión y auditoría.
- **Aprendiz (`APRENDIZ`):** Rol estudiantil autorizado para escanear códigos QR de sus grupos con inscripción activa y consultar su propio historial.
- **Asistencia válida:** Registro creado en `attendances/{sessionId}_{aprendizUid}` cumpliendo autenticación, rol `APRENDIZ` activo, inscripción activa, sesión `ACTIVA`, token vigente y tiempo límite en servidor (`request.time <= qrExpiresAt`).
- **Ausencia:** Inasistencia detectada al finalizar una sesión (`CERRADA`) para todo aprendiz con inscripción `ACTIVA` en el grupo que no figure en `attendances` de dicha sesión.
- **Clave determinista:** Identificador de documento en Firestore construido concatenando claves primarias (ej. `{sessionId}_{aprendizUid}`) para garantizar unicidad e idempotencia sin condiciones de carrera.
- **Código QR v1:** Código QR cuyo contenido es un objeto JSON versionado (`v: 1`, `sessionId`, `groupId`, `qrToken`) generado por ZXing Core y decodificado por ML Kit.
- **Firebase App Check:** Servicio de seguridad que valida que las solicitudes a Firebase provienen de la aplicación legítima instalada (Play Integrity / Debug Provider).
- **Grupo de formación:** Cohorte, ficha o curso académico que agrupa instructores responsables, aprendices matriculados y sesiones de clase.
- **Inscripción (`INSCRIPCION`):** Relación de matrícula entre un aprendiz y un grupo (`ACTIVA` o `INACTIVA`).
- **Instructor (`INSTRUCTOR`):** Rol docente asignado a uno o más grupos para programar/activar sesiones, proyectar QR y consultar reportes de sus grupos.
- **RBAC (*Role-Based Access Control*):** Control de acceso que restringe lectura y escritura según el rol verificado en servidor.
- **Security Rules:** Reglas declarativas ejecutadas en los servidores de Cloud Firestore para autorizar o denegar peticiones independientemente del cliente Android.
- **Sesión de formación:** Encuentro académico asociado a un grupo e instructor responsable, con ciclo de vida controlado (`PROGRAMADA`, `ACTIVA`, `CERRADA`, `CANCELADA`).
- **Token QR (`qrToken`):** Cadena aleatoria única por emisión (UUID) que vincula un código QR impreso en pantalla con el estado vigente en Firestore.
- **TTL (*Time To Live*):** Periodo de validez temporal del QR (`1..60` minutos, por defecto `5` min) contado hasta `qrExpiresAt`.

---

## 12. Control de Versiones y Cambios del Documento

| Versión | Fecha | Autor | Descripción del cambio |
| :---: | :---: | :--- | :--- |
| `1.0` | `2026-12-03` | Equipo AsistenciaQR | Redacción inicial completa del SRS desde cero para el proyecto reconstruido (3 roles, 28 RF, 20 RNF, trazabilidad y 12 secciones). |
| `1.1` | `2026-12-07` | Equipo AsistenciaQR (Auditoría) | Alineación de paleta Admin (`#1E3A8A`), detalle de provisión Auth (`DP-01`), unicidad en Firestore (`RN-03`), `actualizadoEn` en grupos/sesiones, incorporación de `RNF-21`–`RNF-24`, `RN-16`–`RN-18`, referencias completas y ampliación del glosario. |
