# 6. Prototipos de Interfaces y Flujo de Navegación — AsistenciaQR

> **Documento:** `docs/semana-1/06-prototipos-interfaces.md`  
> **Etapa:** Semana 1 — Análisis y diseño  
> **Mockups visuales:** [`mockups/flujo-docente.svg`](../../docs/semana-1/mockups/flujo-docente.svg) · [`mockups/flujo-aprendiz.svg`](../../docs/semana-1/mockups/flujo-aprendiz.svg)

---

## 6.1. Mapa de navegación por perfil

```mermaid
flowchart TD
    SPLASH["Splash / Verificación Auth"] -->|Sin sesión| LOGIN["Pantalla Login"]
    LOGIN -->|Autenticado| ROLE{"¿Rol en Firestore?"}
    SPLASH -->|Sesión activa| ROLE

    ROLE -->|DOCENTE_ADMIN| T_HOME["Panel Docente<br/>(Grupos y Sesiones activas)"]
    T_HOME --> T_GROUPS["CRUD Grupos"]
    T_GROUPS --> T_LEARNERS["CRUD Aprendices e Inscripciones"]
    T_HOME --> T_NEW_SES["Crear Sesión de Clase"]
    T_NEW_SES --> T_QR["Pantalla QR Activo<br/>(Temporizador + Asistentes en vivo)"]
    T_HOME --> T_HIST["Historial Asistencias<br/>(Filtro Grupo / Sesión)"]
    T_QR --> T_HIST

    ROLE -->|APRENDIZ| L_HOME["Panel Aprendiz<br/>(Mis Grupos + Acción Escanear)"]
    L_HOME --> L_SCAN["Escáner QR (CameraX + ML Kit)"]
    L_SCAN --> L_RES["Resultado Registro<br/>(Éxito / Error específico)"]
    L_HOME --> L_HIST["Mi Historial de Asistencia"]
```

---

## 6.2. Prototipo Flujo Docente / Administrador

![Prototipos flujo docente](../../docs/semana-1/mockups/flujo-docente.svg)

### Pantallas incluidas en el flujo Docente
1. **P-01 — Inicio de Sesión (Login):**
   - **Elementos:** Logo AsistenciaQR, campo Correo electrónico, campo Contraseña (con botón mostrar/ocultar), botón "Ingresar", indicador de carga y banner de error.
   - **Validaciones UI:** Correo con formato válido, contraseña mínimo 6 caracteres, bloqueo de doble envío mientras autentica.
2. **P-02 — Panel Docente y Gestión de Grupos/Aprendices:**
   - **Elementos:** Barra superior con nombre del docente y botón "Cerrar sesión"; tarjetas resumen (grupos activos, sesiones abiertas); listado de grupos con código/ficha, nombre y cantidad de aprendices; botón flotante `+ Nuevo Grupo`; acciones por tarjeta: *Ver Aprendices*, *Nueva Sesión*, *Historial*, *Editar/Desactivar*.
   - **Subvista Aprendices:** Buscador por nombre/documento, listado de aprendices inscritos, diálogo/pantalla para registrar aprendiz y asociarlo al grupo.
3. **P-03 — Crear Sesión y Proyectar QR Activo:**
   - **Elementos (Creación):** Selector de grupo, campo título de sesión, selector rápido de vigencia QR (`3`, `5`, `10`, `15` min).
   - **Elementos (QR Activo):** Título de sesión y grupo, código QR de alto contraste sobre fondo blanco, cuenta regresiva visible (`04:42`), indicador de estado (`ACTIVA` / `QR EXPIRADO`), contador en vivo (`18 / 28 asistentes`), botones **Regenerar QR** y **Cerrar Sesión**.
4. **P-04 — Historial de Asistencias (Docente):**
   - **Elementos:** Filtros por grupo y sesión; resumen numérico (asistentes vs inscritos); listado de aprendices presentes con nombre, documento y hora exacta de registro.

---

## 6.3. Prototipo Flujo Aprendiz

![Prototipos flujo aprendiz](../../docs/semana-1/mockups/flujo-aprendiz.svg)

### Pantallas incluidas en el flujo Aprendiz
1. **P-05 — Panel Principal Aprendiz:**
   - **Elementos:** Saludo con nombre y documento del aprendiz, botón primario destacado **"Escanear Código QR"**, listado de grupos en los que está inscrito y acceso directo a **"Mi Historial"**.
2. **P-06 — Escáner QR (CameraX + ML Kit):**
   - **Elementos:** Vista previa de cámara a pantalla completa con marco guía centrado, botón de linterna (flash), mensaje de instrucción *"Apunta al código QR proyectado por tu docente"*, manejo amigable si el permiso `CAMERA` fue denegado.
3. **P-07 — Resultado de Validación de Asistencia:**
   - **Estado Éxito (Verde):** Ícono de verificación, mensaje *"¡Asistencia registrada!"*, nombre del grupo, sesión y hora del servidor; botón *"Volver al inicio"*.
   - **Estado Rechazo (Ámbar/Rojo):** Ícono de alerta y motivo exacto según regla violada:
     - *Ya registraste tu asistencia en esta sesión* (`RN-01`)
     - *El código QR ha expirado o fue reemplazado* (`RN-02` / `RN-05`)
     - *La sesión fue cerrada por el docente* (`RN-03`)
     - *No perteneces al grupo de esta sesión* (`RN-04`)
     - *Código QR no válido para AsistenciaQR*
4. **P-08 — Mi Historial de Asistencia:**
   - **Elementos:** Filtro opcional por grupo; tarjetas cronológicas mostrando fecha, hora, grupo, título de la sesión y chip `PRESENTE`.

---

## 6.4. Lineamientos de usabilidad e identidad visual (Material Design 3)
- **Paleta diferenciada por rol:**
  - **Docente / Administrador:** Azul institucional (`#1D4ED8`).
  - **Aprendiz:** Verde institucional (`#258d19`) como color primario en barras, botones de acción, contornos activos e indicadores de asistencia (`PRESENTE`).
- **Contraste del QR:** El código QR siempre se renderiza con módulos negros sobre fondo `#FFFFFF` con margen silencioso (*quiet zone*), incluso si el teléfono usa tema oscuro.
- **Retroalimentación inmediata:** Toda operación de red muestra estado `Loading` y deshabilita botones repetidos para prevenir duplicidad accidental.
- **Accesibilidad:** Tamaños táctiles mínimos de `48dp`, etiquetas descriptivas (`contentDescription`) y mensajes claros en español sin códigos técnicos crudos.
