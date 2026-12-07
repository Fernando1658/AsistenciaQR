# Diseño de Interfaz de Usuario y Navegación — AsistenciaQR

> **Archivo:** `docs/04-diseno/interfaz-usuario.md`  
> **Versión:** `0.1.2` (Semana 1 — Diseño UI/UX Auditado y Reconstruido)  
> **Prototipos SVG:** [`prototipos/flujo-administrador.svg`](prototipos/flujo-administrador.svg) · [`prototipos/flujo-instructor.svg`](prototipos/flujo-instructor.svg) · [`prototipos/flujo-aprendiz.svg`](prototipos/flujo-aprendiz.svg) · [`prototipos/flujo-acceso-perfil-formularios.svg`](prototipos/flujo-acceso-perfil-formularios.svg)

---

## 1. Mapa de Navegación por Rol (`ADMINISTRADOR`, `INSTRUCTOR`, `APRENDIZ`)

```mermaid
flowchart TD
    SPLASH["Splash / Check Auth"] -->|Sin sesión| LOGIN["P-01 · Login"]
    LOGIN -->|"¿Olvidaste contraseña?"| RECOVER["P-02 · Recuperar Acceso"]
    LOGIN -->|Autenticado| GUARD{"RoleGuard (users/{uid})"}
    SPLASH -->|Sesión activa| GUARD

    GUARD -->|ADMINISTRADOR| ADM_HOME["P-03 · Panel Admin + Estadísticas"]
    ADM_HOME --> ADM_USR["P-04 · Usuarios, Instructores y Aprendices"]
    ADM_HOME --> ADM_GRP["P-05 · Grupos, Asignación e Inscripciones"]
    ADM_HOME --> ADM_REP["P-06 · Registros Generales, Reportes y Auditoría"]
    ADM_HOME --> PROFILE["P-14 · Mi Perfil y Seguridad"]

    GUARD -->|INSTRUCTOR| INS_HOME["P-07 · Panel Instructor (Grupos y Sesiones)"]
    INS_HOME --> INS_SES["P-08 · Crear / Gestionar Sesiones"]
    INS_SES --> INS_QR["P-09 · QR Activo + Temporizador + Conteo Vivo"]
    INS_HOME --> INS_REP["P-10 · Asistentes, Ausencias y Reportes"]
    INS_HOME --> PROFILE

    GUARD -->|APRENDIZ| APR_HOME["P-11 · Panel Aprendiz (Mis Grupos y Sesiones)"]
    APR_HOME --> APR_SCAN["P-12 · Escáner QR + Confirmación / Rechazo"]
    APR_HOME --> APR_HIST["P-13 · Mi Historial y Porcentaje"]
    APR_HOME --> PROFILE
```

---

## 2. Catálogo Completo de Pantallas (`P-01` a `P-14`)

| ID | Pantalla | Rol Autorizado | RF / CU | Validaciones, Estados y Confirmaciones |
| :---: | :--- | :--- | :--- | :--- |
| **P-01** | **Inicio de Sesión** | No Autenticado | `RF-01`, `CU-01`, `CU-04b` | Validación local de email y contraseña `>= 6` chars; estado `Loading`; mensaje genérico ante credenciales inválidas; alerta si `activo == false`. |
| **P-02** | **Recuperar Acceso** | No Autenticado | `RF-02`, `CU-02` | Validación de formato email antes de enviar; confirmación neutra sin revelar existencia de cuenta; botón volver a `P-01`. |
| **P-03** | **Panel Administrador** | `ADMINISTRADOR` | `RF-27`, `CU-27` | Tarjetas métricas globales, alertas de sesiones abiertas, *pull-to-refresh*, estados `Loading/Error` recuperable y acceso directo a `P-04`, `P-05`, `P-06`, `P-14`. |
| **P-04** | **Usuarios, Instructores y Aprendices** | `ADMINISTRADOR` | `RF-05`–`RF-07`, `RF-09`–`RF-10` | Pestañas (*Todos*, *Instructores*, *Aprendices*), búsqueda por nombre/documento, modal crear/editar con `SupportingText`, confirmación al desactivar o cambiar rol (`RN-16`). |
| **P-05** | **Grupos, Asignación e Inscripciones** | `ADMINISTRADOR` | `RF-08`, `RF-11`–`RF-14` | CRUD de grupo (`codigoFicha` único), asignación de `instructorUids`, matrícula/desvinculación de aprendices y confirmación al cambiar `ACTIVO`/`INACTIVO`. |
| **P-06** | **Registros Generales, Reportes y Auditoría** | `ADMINISTRADOR` | `RF-25`, `RF-26`, `RF-28` | Filtros por grupo/instructor/rango de fechas, pestaña de reportes consolidados (opción CSV `DP-04`) y bitácora inmutable `audit_logs` con estado vacío/paginación. |
| **P-07** | **Panel Instructor** | `INSTRUCTOR` | `RF-08`, `RF-13`, `RF-16` | Lista de grupos donde está asignado, acceso directo a sesiones activas, "+ Nueva Sesión" (`P-08`), reportes (`P-10`) y perfil (`P-14`); estados `Loading/Empty/Error`. |
| **P-08** | **Crear y Gestionar Sesiones** | `INSTRUCTOR`, `ADMINISTRADOR` | `RF-15`–`RF-17` | Pestañas (*Activas*, *Próximas*, *Pasadas*); formulario con validación `fin > inicio` y duración QR `1..60` min; botones *"Iniciar ahora"*, *"Guardar programada"* y diálogo para cancelar. |
| **P-09** | **QR Activo de Sesión** | `INSTRUCTOR`, `ADMINISTRADOR` | `RF-17`–`RF-19`, `RF-23` | QR `#000000` sobre `#FFFFFF`, badge `SESIÓN ACTIVA` / `QR EXPIRADO`, cuenta regresiva, contador y lista en vivo; botones **Regenerar QR** y **Cerrar Sesión** (con diálogo). |
| **P-10** | **Asistentes, Ausencias y Reportes** | `INSTRUCTOR`, `ADMINISTRADOR` | `RF-22`–`RF-25` | Resumen `Presentes / Ausentes / %`, listado nominal de asistentes con hora servidor y lista de ausentes en sesiones cerradas; filtro de rango de fechas con validación `hasta >= desde`. |
| **P-11** | **Panel Aprendiz** | `APRENDIZ` | `RF-13`, `RF-16`, `RF-24` | Identidad verde `#258d19`; botón principal **"Escanear Código QR"** (1 toque hacia `P-12`), resumen de porcentaje personal, grupos inscritos activos y próximas sesiones. |
| **P-12** | **Escáner QR y Resultado** | `APRENDIZ` | `RF-20`, `RF-21` | Solicitud just-in-time de permiso `CAMERA` (explicación + enlace a Ajustes si se deniega), visor CameraX+ML Kit con linterna, tarjeta de éxito `#258d19` o motivo exacto de rechazo. |
| **P-13** | **Mi Historial y Porcentaje** | `APRENDIZ` | `RF-22`, `RF-24` | Filtro por grupo inscrito, porcentaje personal calculado, lista cronológica con badges `PRESENTE` / `AUSENTE` y estado vacío informativo. |
| **P-14** | **Mi Perfil y Seguridad** | Todos autenticados | `RF-03`, `RF-04`, `CU-03`, `CU-04` | Muestra rol (`solo lectura`), documento y correo; permite editar `nombreCompleto` validado; botón **Cerrar Sesión** con diálogo de confirmación y limpieza de *back stack*. |

---

## 3. Prototipos Visuales por Flujo

### 3.1. Flujo Acceso y Administrador (`P-01`, `P-03` – `P-06`)
![Flujo Administrador](prototipos/flujo-administrador.svg)

### 3.2. Flujo Instructor (`P-07` – `P-10`)
![Flujo Instructor](prototipos/flujo-instructor.svg)

### 3.3. Flujo Aprendiz (`P-11` – `P-13`)
![Flujo Aprendiz](prototipos/flujo-aprendiz.svg)

### 3.4. Pantallas Complementarias y Estados Transversales (`P-02`, `P-08 Formulario`, `P-14`, Estados UI)
![Pantallas Complementarias y Estados UI](prototipos/flujo-acceso-perfil-formularios.svg)

---

## 4. Reglas de Validación en Formularios y Estados UI
- Todo formulario valida campos antes de invocar la capa `Domain`/`Data` mostrando mensajes debajo de cada campo (`SupportingText`).
- Toda pantalla implementa explícitamente los 4 estados de `UiState`: **Cargando**, **Contenido**, **Vacío** y **Error recuperable (con reintento)**.
- Ninguna acción destructiva o crítica (cerrar sesión de clase, cancelar sesión, cambiar rol, desactivar cuenta/grupo o cerrar sesión de usuario) se ejecuta sin confirmación previa en `ConfirmActionDialog`.
