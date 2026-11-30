# 1. Identificación del Problema, Objetivos y Usuarios — AsistenciaQR

> **Documento:** `docs/semana-1/01-problema-y-usuarios.md`  
> **Etapa:** Semana 1 — Análisis y diseño  
> **Proyecto:** AsistenciaQR (MVP Android nativo en Kotlin + Firebase)

---

## 1.1. Planteamiento del problema

En entornos educativos presenciales o híbridos (como programas técnicos, tecnológicos o universitarios con múltiples grupos o fichas), el registro manual de asistencia mediante listas impresas o planillas en hojas de cálculo presenta problemas operativos recurrentes:

1. **Pérdida de tiempo lectivo:** El llamado a lista consume entre 5 y 15 minutos por sesión en grupos numerosos.
2. **Errores de transcripción y duplicidad:** Pasar registros de papel a digital introduce omisiones, nombres mal marcados o registros duplicados.
3. **Suplantación o registros fuera de tiempo:** Sin un mecanismo de verificación temporal, es difícil garantizar que el aprendiz registró su asistencia durante el desarrollo real de la clase.
4. **Falta de trazabilidad inmediata:** Los docentes y aprendices no cuentan con una consulta rápida, centralizada y en tiempo real del historial de asistencias por grupo y sesión.

### Solución propuesta (MVP)
Desarrollar **AsistenciaQR**, una aplicación móvil Android nativa en **Kotlin** respaldada por **Firebase**, que permita al **Docente/Administrador** gestionar grupos, aprendices y sesiones de clase, proyectando un **código QR temporal único por sesión** para que los **Aprendices** escaneen desde su dispositivo y registren su asistencia con validación automática de identidad, vigencia, pertenencia al grupo y unicidad.

---

## 1.2. Objetivos del MVP

### Objetivo general
Construir un MVP funcional en 4 semanas para automatizar y validar el control de asistencia en sesiones de clase mediante códigos QR temporales, usando Kotlin en Android y Firebase como backend.

### Objetivos específicos
1. Autenticar usuarios y autorizar operaciones diferenciando estrictamente los perfiles **Docente/Administrador** y **Aprendiz**.
2. Proveer operaciones CRUD completas para **grupos**, **aprendices** y **sesiones de clase**.
3. Generar códigos QR únicos por sesión con tiempo de expiración configurable y token de verificación.
4. Validar el escaneo QR impidiendo registros duplicados, códigos vencidos, sesiones cerradas o usuarios no pertenecientes al grupo o sin permisos.
5. Permitir la consulta organizada del historial de asistencia por sesión, grupo y aprendiz.

---

## 1.3. Alcance del MVP y exclusiones

| Incluido en el MVP (4 semanas) | Fuera de alcance del MVP |
| :--- | :--- |
| Autenticación con correo/contraseña y perfil de rol (`DOCENTE_ADMIN`, `APRENDIZ`) | Reconocimiento facial, biometría o geolocalización GPS |
| CRUD de grupos y asignación/gestión de aprendices | Integración con plataformas académicas externas (LMS/SENA Sofía) |
| CRUD de sesiones de clase y generación de QR con expiración | Exportación avanzada a PDF/Excel o tableros analíticos BI |
| Escaneo QR con cámara (ML Kit) y registro validado de asistencia | Notificaciones push masivas o mensajería interna |
| Historial de asistencia por sesión/grupo (Docente) y personal (Aprendiz) | Modo offline completo con sincronización diferida |

---

## 1.4. Perfiles de usuarios y matriz de permisos

Se definen dos perfiles principales de usuario en el sistema:

### Perfil 1: Docente / Administrador (`DOCENTE_ADMIN`)
- **Descripción:** Instructor, profesor o coordinador académico encargado de administrar los grupos académicos, matricular o registrar aprendices en sus grupos, iniciar sesiones de clase, proyectar el código QR y auditar la asistencia.
- **Necesidades clave:** Crear una sesión en segundos, mostrar un QR claro en pantalla o proyector, controlar cuándo vence el código, cerrar la sesión y revisar quién asistió.

### Perfil 2: Aprendiz (`APRENDIZ`)
- **Descripción:** Estudiante inscrito en uno o más grupos de formación que utiliza su teléfono Android para escanear el código QR de la sesión actual y consultar su historial de asistencias.
- **Necesidades clave:** Escanear el QR rápidamente sin pasos complejos, recibir confirmación clara de asistencia registrada (o motivo exacto si falló) y verificar su historial.

### Matriz de autorización por módulo

| Módulo / Acción | Docente / Administrador | Aprendiz |
| :--- | :---: | :---: |
| Iniciar / cerrar sesión en la app | Sí | Sí |
| Crear, editar, listar y eliminar **Grupos** | Sí (propios/gestionados) | Solo lectura de grupos donde está inscrito |
| Crear, editar, listar y eliminar **Aprendices** y asignarlos a grupos | Sí | Solo lectura de su propio perfil |
| Crear, editar, cerrar, listar y eliminar **Sesiones de clase** | Sí | Solo lectura de sesiones activas/pasadas de sus grupos |
| Generar / regenerar **Código QR** de sesión | Sí | No |
| Escanear QR y registrar **Asistencia** | No (no aplica como aprendiz) | Sí (solo para sí mismo y en sesiones de su grupo) |
| Consultar **Historial de asistencia** | Todos los registros de sus grupos y sesiones | Únicamente sus propios registros |

---

## 1.5. Supuestos explícitos de análisis

Por ausencia de definiciones institucionales previas, se establecen los siguientes supuestos documentados para mantener coherencia durante todo el proyecto:

1. **Unificación inicial de Docente y Administrador:** Para mantener el alcance del MVP en 4 semanas, el rol `DOCENTE_ADMIN` agrupa las funciones administrativas (CRUD de grupos y aprendices) y docentes (sesiones, QR, historial). En futuras versiones podría dividirse en `ADMIN` y `DOCENTE`.
2. **Creación de cuentas de aprendices:** En el MVP, los aprendices se registran o son dados de alta con su correo institucional/personal y documento de identidad; el docente vincula al aprendiz al grupo mediante su correo o identificador único. *(El mecanismo exacto de provisión de credenciales en Firebase Auth se detallará en la Semana 2 sin exponer contraseñas en texto plano).*
3. **Ventana de validez del código QR:** Cada sesión define una duración de vigencia del QR (por defecto **5 minutos**, configurable entre **1 y 60 minutos** con accesos rápidos de 3, 5, 10 y 15 min, o regenerable manualmente por el docente mientras la sesión esté `ACTIVA`).
4. **Relación Grupos–Aprendices:** Un aprendiz puede estar inscrito en uno o varios grupos, y un grupo tiene múltiples aprendices (relación N:M).
5. **Reloj oficial del servidor:** La validación de expiración del QR y la marca temporal (`timestamp`) de asistencia se basan en la hora del servidor de Firebase (`FieldValue.serverTimestamp()` / reglas de seguridad `request.time`) para evitar manipulación del reloj local del dispositivo.
6. **Conectividad durante la sesión:** Se asume conexión a internet (Wi-Fi o datos móviles) al momento de generar el QR y al registrar la asistencia en Cloud Firestore.
