# Manual de Usuario — AsistenciaQR (`v1.0.0`)

> **Archivo:** `docs/07-manuales/manual-usuario.md`  
> **Versión del Producto:** `1.0.0` · **Plataforma:** Android `7.0` (`API 24`) a Android `15` (`API 35`)

---

## 1. Introducción y Perfiles de Acceso

**AsistenciaQR** permite controlar la asistencia académica a sesiones de formación mediante códigos QR temporales generados en el aula y validados contra servidor. Cada usuario inicia sesión con el correo y contraseña asignados por la institución; el sistema detecta automáticamente su rol y aplica su identidad visual:

| Perfil | Color Distintivo | Funciones Principales |
| :--- | :---: | :--- |
| **Administrador (`ADMINISTRADOR`)** | Azul Índigo (`#1E3A8A`) | Gestiona usuarios y roles, instructores, aprendices, grupos, inscripciones, registros globales, reportes CSV y auditoría. |
| **Instructor (`INSTRUCTOR`)** | Azul Institucional (`#1D4ED8`) | Consulta grupos asignados, crea e inicia sesiones, proyecta y regenera códigos QR, supervisa asistentes en vivo y genera reportes de ausencias. |
| **Aprendiz (`APRENDIZ`)** | Verde Institucional (`#258d19`) | Accede en 1 toque al escáner QR, registra su asistencia en sesiones vigentes y consulta su historial y porcentaje personal. |

---

## 2. Acceso, Recuperación y Perfil (`P-01`, `P-02`, `P-14`)

### 2.1. Iniciar Sesión (`P-01`)
1. Abra **AsistenciaQR** en su teléfono Android.
2. Ingrese su **Correo electrónico** y **Contraseña** (mínimo `6` caracteres).
3. Pulse **Ingresar**.
   - *Nota:* Si su cuenta está deshabilitada (`activo = false`), la app impedirá el acceso e informará *"Tu cuenta está deshabilitada o no tiene perfil asignado"*.

### 2.2. Recuperar Contraseña (`P-02`)
1. En la pantalla de ingreso, toque **¿Olvidaste tu contraseña?**.
2. Escriba su correo electrónico institucional y pulse **Enviar enlace de recuperación**.
3. Revise su bandeja de entrada o carpeta de spam para definir una nueva contraseña.

### 2.3. Consultar o Editar Mi Perfil y Cerrar Sesión (`P-14`)
1. Pulse el ícono de perfil en la barra superior de su panel principal.
2. Podrá editar su **Nombre completo** (y **Especialidad** si es Instructor) y pulsar **Guardar Cambios**. Su documento, correo y rol permanecen protegidos de solo lectura.
3. Para salir de la cuenta, pulse **Cerrar Sesión** (en Perfil o en el ícono de salida superior) y confirme en el diálogo.

---

## 3. Guía para el Administrador (`P-03` a `P-06`)

### 3.1. Panel Principal (`P-03`)
Al ingresar verá las métricas activas de la institución (usuarios activos, instructores, aprendices, grupos y alerta de sesiones abiertas en curso). Deslice hacia abajo (*pull-to-refresh*) para refrescar datos.

### 3.2. Gestión de Usuarios, Instructores y Aprendices (`P-04`)
1. Toque **Usuarios, Instructores y Aprendices**.
2. Use el buscador (por nombre, documento o correo) o los filtros **Todos / Instructores / Aprendices**.
3. Para crear una cuenta nueva, toque el botón flotante **+**: diligencie nombre, correo, contraseña temporal, documento único, rol (`ADMINISTRADOR`, `INSTRUCTOR`, `APRENDIZ`) y especialidad (opcional para instructores) y pulse **Guardar**.
4. Toque cualquier usuario existente para editar sus datos, cambiar su rol o activar/desactivar su cuenta (`RN-16`: el sistema impide desactivarse a sí mismo).

### 3.3. Gestión de Grupos e Inscripciones (`P-05`)
1. Toque **Grupos, Asignación e Inscripciones**.
2. Pulse **+** para crear un grupo indicando código/ficha único (ej. `ADSO-3407799`), nombre del programa, descripción y marque los instructores responsables.
3. En cada tarjeta de grupo dispone de dos acciones:
   - **Editar / Instructores:** actualiza datos, reasigna instructores o cambia el estado entre `ACTIVO` e `INACTIVO` (preservando todo el historial pasado).
   - **Aprendices:** marque o desmarque aprendices activos para matricularlos o desvincularlos sin perder asistencias históricas.

### 3.4. Registros Generales, CSV y Auditoría (`P-06`)
1. En la pestaña **Sesiones** consulte todas las sesiones del sistema y pulse **Exportar Sesiones CSV (`DP-04`)** para compartir o guardar el resumen tabular.
2. En la pestaña **Auditoría** revise la bitácora inmutable de eventos sensibles (altas de usuarios, cambios de rol/estado, creación/cierre/cancelación de sesiones).

---

## 4. Guía para el Instructor (`P-07` a `P-10`)

### 4.1. Panel del Instructor (`P-07`)
Muestra únicamente los grupos asignados al docente. Si existe alguna sesión **ACTIVA**, aparece un acceso directo en verde en la parte superior para abrir inmediatamente la proyección QR.

### 4.2. Crear y Gestionar Sesiones (`P-08`)
1. Toque **Sesiones** en un grupo (o el botón **+**).
2. Navegue entre las pestañas **Activas**, **Próximas** (`PROGRAMADA`) y **Pasadas** (`CERRADA` / `CANCELADA`).
3. Para crear una sesión, elija el grupo, escriba el **Tema / Título**, observaciones opcionales y seleccione la **Vigencia del QR** (`1` a `60` minutos; por defecto `5` min):
   - **Iniciar Ahora y Generar QR:** abre la sesión en estado `ACTIVA` y pasa al visor QR.
   - **Guardar Programada:** la registra como `PROGRAMADA` para iniciarla después con el botón **Iniciar y QR**.

### 4.3. Proyectar y Regenerar el Código QR (`P-09`)
1. En pantalla se muestra el código QR de alto contraste sobre fondo blanco (`#000000` / `#FFFFFF`), la cuenta regresiva (`MM:SS`) y la lista de aprendices que registran asistencia en tiempo real.
2. Si el temporizador llega a `00:00` (*Código QR expirado*) o desea invalidar capturas previas, pulse **Regenerar Código QR**; el token anterior queda bloqueado al instante.
3. Al finalizar el llamado a lista o la clase, pulse **Cerrar Sesión** y confirme. Una sesión cerrada no puede reabrirse.

### 4.4. Asistentes, Ausencias y Reportes (`P-10`)
1. Pulse **Reportes** desde su panel o **Ver Asistentes / Ausentes** en sesiones pasadas.
2. Visualice el total de sesiones cerradas evaluadas, presentes, ausentes nominales (aprendices matriculados activos que no registraron asistencia) y porcentaje global.
3. Use **Exportar Asistencia CSV (`DP-04`)** para descargar o compartir el listado detallado.

---

## 5. Guía para el Aprendiz (`P-11` a `P-13`)

### 5.1. Panel del Aprendiz (`P-11`)
Identificado en **verde `#258d19`**, presenta:
- Botón principal **Escanear Código QR** (acceso directo en 1 toque al lector).
- Tarjeta de **Asistencia Personal (%)** con total de presentes y ausencias.
- Lista de **Sesiones Activas Ahora**, **Mis Grupos Inscritos** y **Próximas Sesiones**.

### 5.2. Escanear Código QR y Confirmación (`P-12`)
1. Pulse **Escanear Código QR**. La primera vez, conceda el permiso de **Cámara** (si lo denegó previamente, use el botón **Abrir Ajustes del Sistema**).
2. Enfoque el código QR proyectado por su instructor. Si hay poca luz, toque **Linterna**.
3. Espere la validación en servidor (requiere conexión activa a internet):
   - **Éxito (tarjeta verde `#258d19`):** confirma grupo, sesión y hora oficial del servidor.
   - **Rechazo (tarjeta roja):** informa el motivo exacto (*"Ya registraste tu asistencia en esta sesión"*, *"El código QR ha expirado o fue reemplazado"*, *"La sesión no se encuentra habilitada"*, *"No perteneces al grupo"* o *"Código QR no reconocido"*). Pulse **Escanear Nuevamente** si desea reintentar.

### 5.3. Mi Historial y Porcentaje (`P-13`)
1. Toque la tarjeta de porcentaje o el botón **Mi Historial**.
2. Use los chips superiores (**Todos** o cada código de grupo) para filtrar sus registros.
3. Consulte su porcentaje y cada sesión marcada como `PRESENTE` (verde) o `AUSENTE` (rojo en sesiones cerradas).
