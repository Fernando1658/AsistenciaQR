# Identificación de Actores y Matriz de Permisos — AsistenciaQR

> **Archivo:** `docs/01-analisis/identificacion-actores.md`  
> **Versión:** `0.1.2` (Semana 1 — Análisis, Requisitos y Diseño Auditado)

---

## 1. Jerarquía de Actores del Sistema

```text
                  +--------------------------------------+
                  |       Usuario No Autenticado         |
                  +--------------------------------------+
                                      ^
                                      | «generalization»
                  +--------------------------------------+
                  |         Usuario Autenticado          |
                  +--------------------------------------+
                   ^                  ^                 ^
    «generalization»|   «generalization»|  «generalization»|
+-------------------+   +-------------------+   +-------------------+
|   ADMINISTRADOR   |   |    INSTRUCTOR     |   |     APRENDIZ      |
+-------------------+   +-------------------+   +-------------------+

+-----------------------------------------------------------------------+
| Sistemas Externos:                                                    |
| - Firebase Authentication (identidad y tokens JWT)                    |
| - Cloud Firestore + Security Rules (persistencia, hora y RBAC)        |
| - Cloud Functions (operaciones privilegiadas opcionales)              |
| - Cámara Android + ML Kit (lectura física de códigos QR)              |
+-----------------------------------------------------------------------+
```

---

## 2. Descripción Detallada de Actores

### 2.1. Usuario No Autenticado
- **Descripción:** Persona que abre la aplicación sin sesión iniciada.
- **Capacidades:** Acceder únicamente a la pantalla de inicio de sesión (`Login`) y solicitar recuperación de contraseña vía correo electrónico.

### 2.2. Administrador (`ADMINISTRADOR`)
- **Descripción:** Responsable institucional de administrar usuarios, roles, instructores, aprendices, grupos y supervisar globalmente la operación y métricas de asistencia.
- **Nivel técnico estimado:** Medio; maneja operaciones CRUD, asignación de relaciones entre instructores/aprendices/grupos y lectura de reportes estadísticos.
- **Responsabilidades principales:**
  - Crear, consultar, editar y activar/desactivar usuarios y asignar su rol.
  - Registrar y actualizar instructores y aprendices.
  - Crear y administrar grupos de formación, asignando instructores responsables e inscribiendo aprendices.
  - Supervisar sesiones, registros generales de asistencia y estadísticas globales del sistema.

### 2.3. Instructor (`INSTRUCTOR`)
- **Descripción:** Docente o formador encargado de impartir las sesiones de los grupos asignados, proyectar códigos QR temporales y hacer seguimiento de asistencia de sus aprendices.
- **Nivel técnico estimado:** Básico-medio; requiere iniciar sesiones rápidamente desde el aula y monitorear asistentes en vivo.
- **Responsabilidades principales:**
  - Consultar los grupos de formación donde figura como instructor asignado y su listado de integrantes.
  - Crear, programar, iniciar, editar, cerrar o cancelar sesiones de formación de sus grupos.
  - Generar, mostrar y regenerar códigos QR con tiempo de validez definido.
  - Consultar historial de asistencias, ausencias y porcentajes por sesión, grupo o aprendiz de sus grupos asignados.

### 2.4. Aprendiz (`APRENDIZ`)
- **Descripción:** Estudiante matriculado en uno o varios grupos de formación que utiliza su teléfono Android para registrar asistencia y consultar su propio desempeño de asistencia.
- **Nivel técnico estimado:** Básico; espera escanear el código QR en pocos toques y recibir retroalimentación inmediata y clara.
- **Responsabilidades principales:**
  - Consultar sus grupos inscritos y sesiones próximas/activas/pasadas de dichos grupos.
  - Conceder permiso de cámara y escanear el código QR proyectado por el instructor.
  - Consultar su historial personal de asistencias, ausencias y porcentaje por grupo.

### 2.5. Sistemas Externos
- **Firebase Authentication:** Emite y valida credenciales/ID Tokens.
- **Cloud Firestore & Security Rules:** Base de datos en tiempo real y barrera de autorización en servidor (`request.auth`, `request.time`).
- **Cloud Functions (según `DP-01`/`DP-02`):** Ejecución confiable en servidor cuando una operación requiera privilegios administrativos (como provisión de cuentas Auth) o agregaciones complejas.

---

## 3. Matriz RBAC de Permisos por Módulo

| Módulo / Operación | No Autenticado | Aprendiz | Instructor | Administrador |
| :--- | :---: | :---: | :---: | :---: |
| Iniciar sesión y recuperar contraseña | Sí | — | — | — |
| Editar su propio perfil básico (nombre/contraseña) y cerrar sesión | No | Sí | Sí | Sí |
| Administrar usuarios, activar/desactivar cuentas y asignar roles | No | No | No | Sí |
| Registrar y actualizar instructores | No | No | Solo consulta propia | Sí |
| Registrar y actualizar aprendices | No | Solo consulta propia | Consulta sus grupos | Sí |
| Crear, editar y cambiar estado de grupos | No | No | No (solo lectura asignados) | Sí |
| Asociar instructores y aprendices a grupos | No | No | No (solo lectura de integrantes en sus grupos) | Sí |
| Consultar grupos e integrantes | No | Solo grupos inscritos | Solo grupos asignados | Todos |
| Crear, editar, iniciar, cerrar y cancelar sesiones de formación | No | No | Sí (en grupos asignados) | Sí (supervisión global) |
| Consultar sesiones anteriores, activas y futuras | No | Solo de sus grupos | Solo de sus grupos | Todas |
| Generar y regenerar códigos QR de sesión | No | No | Sí (en sus sesiones activas) | Sí |
| Escanear QR y registrar asistencia personal | No | Sí | No | No |
| Consultar historial, ausencias y porcentajes | No | Solo registros propios | Grupos y sesiones asignados | Global (todos los grupos) |
| Consultar auditoría de eventos críticos (`audit_logs`) y estadísticas generales | No | No | No | Sí |
