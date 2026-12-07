# Documento de Visión y Alcance — AsistenciaQR

> **Archivo:** `docs/01-analisis/vision-alcance.md`  
> **Versión:** `0.1.2` (Semana 1 — Análisis, Requisitos y Diseño Auditado)  
> **Proyecto:** AsistenciaQR — Control integral de asistencia educativa mediante códigos QR

---

## 1. Planteamiento del Problema

En centros de formación técnica, tecnológica y universitaria, el registro tradicional de asistencia mediante planillas impresas o listados manuales presenta fallos recurrentes:

1. **Consumo excesivo de tiempo lectivo:** Llamar a lista manualmente en grupos de 25 a 40 aprendices reduce el tiempo efectivo de formación en cada sesión.
2. **Errores de transcripción y duplicidad:** El paso posterior de papel a hojas de cálculo introduce omisiones, registros repetidos o errores de lectura.
3. **Baja trazabilidad e imposibilidad de auditoría en tiempo real:** Ni los instructores ni los administradores pueden consultar de inmediato porcentajes de asistencia, ausencias acumuladas o histórico confiable por grupo y sesión.
4. **Control débil de ventana temporal:** Sin un código temporal verificable en servidor, resulta difícil delimitar cuándo se permite registrar asistencia durante una sesión de formación.

---

## 2. Objetivos del Proyecto

### 2.1. Objetivo General
Desarrollar desde cero una aplicación móvil nativa para **Android (Kotlin + Jetpack Compose)** respaldada por **Firebase** que permita administrar usuarios, instructores, aprendices, grupos y sesiones de formación, registrando y auditando la asistencia mediante códigos QR temporales con validación confiable y consulta de historiales y reportes.

### 2.2. Objetivos Específicos
1. Implementar autenticación y control de acceso basado en roles diferenciando **Administrador (`ADMINISTRADOR`)**, **Instructor (`INSTRUCTOR`)** y **Aprendiz (`APRENDIZ`)**.
2. Proveer gestión integral de usuarios, instructores, aprendices, grupos de formación y sesiones (pasadas, activas y futuras).
3. Generar códigos QR asociados a sesiones específicas con periodo de vigencia controlado y rotación de token.
4. Validar en servidor el registro de asistencia impidiendo códigos vencidos, sesiones cerradas/inexistentes, aprendices ajenos al grupo y registros duplicados.
5. Calcular y presentar consultas de historial, ausencias, estadísticas y porcentajes de asistencia por aprendiz, grupo y sesión.
6. Mantener una arquitectura limpia en capas (`Presentation`, `Domain`, `Data`), documentada, segura y verificable mediante pruebas automatizadas.

---

## 3. Alcance Funcional del Sistema (Módulos 4.1 – 4.9)

| Bloque | Módulo / Capacidad | Alcance incluido |
| :---: | :--- | :--- |
| **4.1** | **Gestión de usuarios** | Registro administrado de usuarios, inicio/cierre de sesión, recuperación de contraseña por correo (Firebase Auth), administración de perfil básico, asignación de roles/permisos y validación por rol. |
| **4.2** | **Gestión de instructores** | Registrar instructores, consultar información, actualizar datos, asociar instructores con uno o varios grupos y consultar grupos/sesiones asignados. |
| **4.3** | **Gestión de aprendices** | Registrar aprendices, consultar información, actualizar datos, asociar aprendices a grupos (inscripciones) y consultar historial de asistencia. |
| **4.4** | **Gestión de grupos** | Crear grupos de formación, modificar datos, vincular aprendices, asignar instructores responsables, consultar integrantes y administrar estado (`ACTIVO`/`INACTIVO`). |
| **4.5** | **Gestión de sesiones de formación** | Crear sesiones asociadas a grupo e instructor responsable, registrar fecha y horario (`inicioProgramado`, `finProgramado`), consultar sesiones anteriores/activas/futuras y controlar estado (`PROGRAMADA`, `ACTIVA`, `CERRADA`, `CANCELADA`). |
| **4.6** | **Generación de códigos QR** | Generar QR vinculado a sesión activa con periodo de validez configurable (`1..60` min, por defecto `5` min), renovación manual de token para evitar códigos permanentes y payload JSON versionado (`v1`). |
| **4.7** | **Registro de asistencia** | Escanear QR con cámara (CameraX + ML Kit), validar código, sesión habilitada, vigencia en servidor y pertenencia al grupo; impedir duplicados; informar aceptación/rechazo y manejar errores de red/validación. |
| **4.8** | **Consulta de asistencia y reportes** | Consultar asistencias por aprendiz, grupo y sesión; consultar registros históricos; identificar ausencias (inscritos sin registro en sesión) y calcular porcentajes de asistencia/reportes resumidos. |
| **4.9** | **Administración y supervisión** | Administrar usuarios y roles, gestionar grupos/aprendices de forma global, consultar registros generales, supervisar actividad del sistema y consultar estadísticas consolidadas. |

### Exclusiones explícitas (fuera de alcance)
- Reconocimiento facial, huella biométrica remota o validación obligatoria por geolocalización GPS.
- Integración automática con sistemas académicos externos (LMS / plataformas institucionales).
- Registro de asistencia completamente *offline* mediante escaneo QR sin verificación en tiempo real (los códigos QR temporales requieren validación contra la hora y estado vigentes del servidor).
- Emisión de notificaciones *push* masivas o chat interno entre usuarios.

---

## 4. Limitaciones del Código QR y Mitigaciones (Seguridad Realista)

Un código QR, por sí solo, es un medio de transporte de datos legible por cualquier cámara y **no garantiza por sí mismo la identidad física ni la presencia presencial absoluta**: un aprendiz presente podría fotografiar y reenviar el QR a un compañero ausente dentro de la ventana de vigencia.

Para reducir el riesgo sin exceder el alcance del proyecto, **AsistenciaQR** documenta y aplica controles combinados:
1. **Ventana temporal breve y rotación rápida:** QR con vigencia por defecto de 5 minutos (configurable desde 1 minuto) y botón de regeneración inmediata en aula.
2. **Vinculación estricta a cuenta autenticada:** Solo la cuenta autenticada (`request.auth.uid`) perteneciente al grupo puede registrar su propia asistencia única (`{sessionId}_{uid}`).
3. **Validación en servidor (`request.time`):** El cliente nunca decide la validez temporal ni los permisos.
4. **Supervisión en vivo del instructor:** El instructor visualiza el conteo y listado en tiempo real frente al número real de aprendices presentes en el salón.
5. **Evaluación de Firebase App Check:** Para asegurar que las peticiones provengan de la app legítima en Android (ver `DP-03` y `ADR-002`).

---

## 5. Decisiones Pendientes y Alternativas Documentadas

De acuerdo con las directrices del proyecto, no se asumen definiciones no aprobadas sin documentar sus alternativas:

| ID | Tema pendiente | Alternativas evaluadas | Recomendación técnica | Impacto |
| :---: | :--- | :--- | :--- | :--- |
| **DP-01** | **Provisión de cuentas Auth para otros usuarios (Admin crea Instructor/Aprendiz)** | **A)** Cloud Function con Firebase Admin SDK (`createUser`) para crear cuentas sin cerrar la sesión del Admin.<br/>**B)** Crear perfil en Firestore + flujo de auto-registro/activación por correo sin Admin SDK (compatible con plan gratuito Spark). | **Alternativa A** si se dispone de plan Blaze; **Alternativa B** (pre-registro + invitación/auto-registro controlado) si se mantiene el proyecto 100% en plan gratuito Spark. | Semana 2 (Backend) |
| **DP-02** | **Motor de validación crítica al registrar asistencia** | **A)** Cloud Function `registrarAsistencia` transaccional.<br/>**B)** Firestore Security Rules declarativas con claves deterministas (`{sessionId}_{uid}`) y `request.time`. | **Alternativa B** como base obligatoria (0 latencia adicional, sin requerir plan Blaze) y **Alternativa A** opcional si se habilitan Cloud Functions. | Semana 2 (Backend) |
| **DP-03** | **Activación de Firebase App Check (Play Integrity)** | **A)** Activar App Check desde Semana 2 con Debug Provider en desarrollo.<br/>**B)** Diferir App Check hasta despliegue productivo en Play Store. | **Alternativa A** con Debug Token en entorno de pruebas para proteger Firestore desde el MVP sin bloquear pruebas en emulador/APK debug. | Semana 2 y 4 |
| **DP-04** | **Exportación de reportes de asistencia** | **A)** Solo visualización estadística y listados en pantalla.<br/>**B)** Visualización en pantalla + exportación a archivo CSV compartible desde Android (`ShareSheet`). | **Alternativa B** como mejora acotada en Semana 3–4 si los flujos centrales están validados al 100%. | Semana 3 y 4 |
| **DP-05** | **Alcance del cronograma (4 semanas)** | **A)** Mantener los 9 bloques funcionales priorizando MVP operable en 4 semanas.<br/>**B)** Extender a 5–6 semanas si se exige Cloud Functions complejas + reportes avanzados. | **Alternativa A** acotando reportes a métricas clave (porcentaje, presentes, ausentes y listado por filtro) y validando al cierre de cada semana. | Gestión del proyecto |
