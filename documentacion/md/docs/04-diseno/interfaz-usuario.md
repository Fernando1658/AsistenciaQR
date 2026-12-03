# Diseño de Interfaz de Usuario y Navegación — AsistenciaQR

> **Archivo:** `docs/04-diseno/interfaz-usuario.md`  
> **Versión:** `0.1.0` (Semana 1 — Diseño UI/UX)  
> **Prototipos SVG:** [`prototipos/flujo-administrador.svg`](../../../../docs/04-diseno/prototipos/flujo-administrador.svg) · [`prototipos/flujo-instructor.svg`](../../../../docs/04-diseno/prototipos/flujo-instructor.svg) · [`prototipos/flujo-aprendiz.svg`](../../../../docs/04-diseno/prototipos/flujo-aprendiz.svg)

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
    ADM_HOME --> PROFILE["Mi Perfil"]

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

## 2. Prototipos Visuales por Flujo

### 2.1. Flujo Acceso y Administrador (`P-01` – `P-06`)
![Flujo Administrador](../../../../docs/04-diseno/prototipos/flujo-administrador.svg)

- **P-01 · Login:** Correo, contraseña (toggle visibilidad), botón *"Ingresar"*, enlace *"¿Olvidaste tu contraseña?"*, validación local y estado de carga.
- **P-02 · Recuperar Acceso:** Campo correo y confirmación neutra.
- **P-03 · Panel Administrador:** Tarjetas de estadísticas globales (usuarios activos, grupos activos, sesiones abiertas, % asistencia global) y accesos directos a Usuarios/Instructores/Aprendices, Grupos, Reportes y Auditoría.
- **P-04 · Gestión de Usuarios, Instructores y Aprendices:** Pestañas por rol, buscador por nombre/documento, alta/edición y cambio de estado `activo`.
- **P-05 · Gestión de Grupos e Integrantes:** CRUD grupos (`codigoFicha`, nombre, estado), asignación de instructores y matrícula/desvinculación de aprendices.
- **P-06 · Registros Generales, Reportes y Auditoría:** Filtros por grupo/instructor/fecha, métricas de ausencias y log de eventos críticos.

### 2.2. Flujo Instructor (`P-07` – `P-10`)
![Flujo Instructor](../../../../docs/04-diseno/prototipos/flujo-instructor.svg)

- **P-07 · Panel Instructor:** Listado de grupos asignados, sesiones activas destacadas y acceso rápido a *"Nueva Sesión"*.
- **P-08 · Gestión de Sesiones:** Pestañas (*Activas*, *Próximas*, *Pasadas*), formulario con fecha, horario y duración QR (`1..60` min).
- **P-09 · Proyección QR Activo:** Código QR de alto contraste sobre `#FFFFFF`, estado (`ACTIVA` / `QR EXPIRADO`), temporizador regresivo, contador de asistentes en vivo, botones **Regenerar QR** y **Cerrar Sesión**.
- **P-10 · Asistentes, Ausencias y Reportes:** Lista en vivo/histórica de presentes, lista de ausentes en sesiones cerradas y porcentaje del grupo.

### 2.3. Flujo Aprendiz (`P-11` – `P-13`)
![Flujo Aprendiz](../../../../docs/04-diseno/prototipos/flujo-aprendiz.svg)

- **P-11 · Panel Aprendiz (identidad verde `#258d19`):** Botón principal **"Escanear Código QR"** (accesible en 1 toque), resumen de porcentaje personal, grupos inscritos y próximas sesiones.
- **P-12 · Escáner QR + Resultado:** Vista CameraX + ML Kit con marco guía y botón de linterna; manejo de permiso `CAMERA`; tarjeta de éxito verde (`#258d19`) o motivo exacto de rechazo (duplicado, QR vencido/reemplazado, sesión cerrada, sin grupo o fallo de red).
- **P-13 · Mi Historial y Porcentaje:** Filtro por grupo, lista cronológica con estado `PRESENTE` / `AUSENTE` y porcentaje personal.

---

## 3. Reglas de Validación en Formularios y Estados UI
- Todo formulario valida campos antes de invocar la capa `Domain`/`Data` mostrando mensajes debajo de cada campo (`SupportingText`).
- Toda pantalla implementa explícitamente los 4 estados de `UiState`: **Cargando**, **Contenido**, **Vacío** y **Error recuperable (con reintento)**.
