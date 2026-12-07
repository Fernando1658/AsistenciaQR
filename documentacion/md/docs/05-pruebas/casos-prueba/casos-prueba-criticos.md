# Catálogo de Casos de Prueba Planificados — AsistenciaQR

> **Archivo:** `docs/05-pruebas/casos-prueba/casos-prueba-criticos.md`  
> **Versión:** `0.1.2` (Semana 1 — Diseño QA Auditado)  
> **Estado de ejecución:** Planificado (sin resultados inventados; la ejecución iniciará en Semanas 2–4).

---

## 1. Autenticación, Perfil y Usuarios (`RF-01` a `RF-05`)

| ID | Escenario | Precondición / Entrada | Resultado Esperado | Regla / RF |
| :--- | :--- | :--- | :--- | :---: |
| `CP-AUTH-01` | Inicio de sesión válido por rol | Usuario activo (`ADMINISTRADOR`/`INSTRUCTOR`/`APRENDIZ`) | Autentica en Firebase Auth, carga `users/{uid}` y navega al panel de su rol en `<= 3 s` | `RF-01`, `RN-01` |
| `CP-AUTH-02` | Validación local y credenciales incorrectas | Correo mal formado o contraseña incorrecta | Formato inválido muestra error local sin red; contraseña errónea muestra mensaje genérico | `RF-01`, `RN-14` |
| `CP-AUTH-03` | Recuperación de contraseña neutra | Correo válido registrado y correo no registrado | En ambos casos muestra confirmación neutra sin enumerar cuentas | `RF-02` |
| `CP-AUTH-04` | Cierre de sesión y limpieza de navegación | Usuario autenticado pulsa *"Cerrar sesión"* y confirma | Cancela listeners, ejecuta `signOut()`, regresa a `P-01` y botón Atrás no vuelve al panel | `RF-03` |
| `CP-AUTH-05` | Edición segura de perfil propio (`P-14`) | Usuario activo modifica `nombreCompleto` válido | Persiste nuevo nombre; campos `rol`, `activo` y `documento` permanecen protegidos | `RF-04`, `RN-01` |
| `CP-USR-01` | Cambio de rol y estado por Administrador | Admin selecciona otro usuario y cambia `rol` o `activo` | Actualiza `users/{uid}` y registra entrada inmutable en `audit_logs` | `RF-05`, `RF-28` |
| `CP-USR-02` | Bloqueo de auto-desactivación Admin | Admin intenta desactivar su propia cuenta o quitarse rol | Operación bloqueada en `Domain` y Security Rules | `RF-05`, `RN-16` |

---

## 2. Instructores, Aprendices, Inscripciones y Grupos (`RF-06` a `RF-14`)

| ID | Escenario | Precondición / Entrada | Resultado Esperado | Regla / RF |
| :--- | :--- | :--- | :--- | :---: |
| `CP-INS-01` | Registro de instructor con documento único | Admin crea instructor válido; luego intenta repetir `documento` | Primer registro exitoso (`unique_documents`); segundo rechazado por duplicidad | `RF-06`, `RN-03` |
| `CP-INS-02` | Consulta y actualización de instructor | Instructor existente buscado por nombre/documento | Filtra coincidencias y actualiza especialidad/nombre sin duplicar usuario | `RF-07` |
| `CP-APR-01` | Registro de aprendiz con validación | Admin ingresa datos válidos o correo inválido | Validación local bloquea correo inválido; datos válidos guardan `rol = APRENDIZ` | `RF-09`, `RN-03` |
| `CP-APR-02` | Búsqueda y edición restringida de aprendiz | Admin vs Instructor consultando integrantes de su grupo | Admin puede editar; Instructor solo visualiza sin botones de edición ni borrado | `RF-10`, `RN-01` |
| `CP-ENR-01` | Matrícula única y reactivación en grupo | Admin matricula aprendiz en grupo (`enrollments/{g}_{u}`) | Crea documento en estado `ACTIVA`; re-matricular no duplica | `RF-11`, `RN-05` |
| `CP-ENR-02` | Desvinculación preservando historial | Aprendiz con asistencias previas pasa a `INACTIVA` | Conserva historial pasado, pero nuevos escaneos en el grupo son rechazados | `RF-11`, `RN-05` |
| `CP-GRP-01` | Creación de grupo con `codigoFicha` único | Admin crea `ADSO-3407799`; luego intenta duplicar código | Crea grupo `ACTIVO` y reserva `group_codes`; segundo intento rechazado | `RF-12`, `RN-03` |
| `CP-GRP-02` | Asignación de instructor y carga asignada | Admin agrega UID a `instructorUids` | Instructor visualiza grupo en `P-07` y queda habilitado para crear sesiones | `RF-08`, `RN-04` |
| `CP-GRP-03` | Consulta segmentada de grupos (>30 lotes) | Aprendiz con inscripciones activas (incl. prueba de particionamiento `>30`) | Solo lista grupos autorizados; particionamiento `whereIn <= 30` sin error Firestore | `RF-13`, `RNF-22` |
| `CP-GRP-04` | Inactivación lógica de grupo con historial | Grupo con sesiones pasa a `INACTIVO` | Impide crear nuevas sesiones (`RF-15`), conserva reportes y registra `audit_logs` | `RF-14`, `RN-06` |

---

## 3. Sesiones, Generación QR y Escaneo Cámara (`RF-15` a `RF-20`)

| ID | Escenario | Precondición / Entrada | Resultado Esperado | Regla / RF |
| :--- | :--- | :--- | :--- | :---: |
| `CP-SES-01` | Creación de sesión y validación horaria | Grupo `ACTIVO`; `fin <= inicio` vs `fin > inicio`, TTL `1..60` | Rechaza horario incoherente o TTL fuera de `[1..60]`; válido guarda en `sessions` | `RF-15`, `RN-08` |
| `CP-SES-02` | Consulta de sesiones Activas/Futuras/Pasadas | Sesiones en estados `ACTIVA`, `PROGRAMADA`, `CERRADA`, `CANCELADA` | Clasificación correcta en pestañas; Aprendiz solo ve grupos inscritos | `RF-16` |
| `CP-SES-03` | Cierre de sesión e inmutabilidad terminal | Sesión `ACTIVA` pasa a `CERRADA`; intento posterior de reabrir | Guarda `cerradaEn` + auditoría; intento de reapertura rechazado | `RF-17`, `RN-07` |
| `CP-SES-04` | Cancelación de sesión programada o activa | Instructor cancela sesión con confirmación | Pasa a `CANCELADA`, registra auditoría y bloquea cualquier QR previo | `RF-17`, `RN-07` |
| `CP-QR-01` | Generación QR v1 y contraste fijo | Sesión `ACTIVA` en dispositivo con Modo Oscuro activo | Renderiza JSON v1 con módulos `#000000` sobre `#FFFFFF` y cuenta regresiva | `RF-18`, `RNF-16` |
| `CP-QR-02` | Expiración visual del temporizador QR | Temporizador llega a `00:00` | Cambia estado visual a *"Código QR expirado"* mostrando botón **Regenerar QR** | `RF-18`, `RN-08` |
| `CP-QR-03` | Regeneración e invalidación de token previo | Instructor pulsa *"Regenerar QR"* en sesión `ACTIVA` | Actualiza `qrToken` y `qrExpiresAt` en Firestore; redibuja nuevo Bitmap | `RF-19`, `RN-09` |
| `CP-SCAN-01` | Solicitud de cámara just-in-time y lectura | Aprendiz concede `CAMERA` y apunta al QR en aula | CameraX+ML Kit decodifican en `<= 1.5 s` y pausan lecturas repetidas; linterna operativa | `RF-20`, `RNF-01`, `RNF-17` |
| `CP-SCAN-02` | Permiso `CAMERA` denegado | Aprendiz rechaza permiso de cámara | Muestra explicación clara y botón directo a Ajustes del sistema sin crashear | `RF-20`, `RNF-17` |

---

## 4. Validación de Registro de Asistencia (`RF-21`)

| ID | Escenario | Precondición | Resultado Esperado | Regla |
| :--- | :--- | :--- | :--- | :---: |
| `CP-ATT-01` | Registro válido exitoso | Aprendiz activo inscrito, sesión `ACTIVA`, QR v1 vigente, sin asistencia previa | Crea `attendances/{sessionId}_{uid}` con `serverTimestamp()` y muestra confirmación `#258d19` | `RN-05`, `RN-08`, `RN-10` |
| `CP-ATT-02` | Bloqueo de registro duplicado | Aprendiz ya registró asistencia en la sesión | Rechaza escritura (`!exists`) y muestra *"Ya registraste tu asistencia en esta sesión"* | `RN-10` |
| `CP-ATT-03` | Código QR vencido | `request.time > session.qrExpiresAt` | Rechaza escritura y muestra *"El código QR ha expirado"* | `RN-08` |
| `CP-ATT-04` | Código QR regenerado/reemplazado | Instructor regeneró QR; aprendiz escanea captura del token previo | Rechaza escritura (`qrTokenUsado != session.qrToken`) | `RN-09` |
| `CP-ATT-05` | Sesión cerrada o cancelada | Sesión en estado `CERRADA` o `CANCELADA` | Rechaza escritura (`estado != ACTIVA`) | `RN-07` |
| `CP-ATT-06` | Aprendiz no inscrito en el grupo | Aprendiz sin `INSCRIPCION` o con estado `INACTIVA` | Rechaza escritura (`RN-05`) | `RN-05` |
| `CP-ATT-07` | QR ajeno o formato inválido / Sin red | QR externo, JSON corrupto o dispositivo sin conexión | Parser rechaza localmente sin red; sin internet informa error sin confirmar asistencia falsa | `RN-14`, `RN-18` |

---

## 5. Consultas, Reportes, Administración y Seguridad (`RF-22` a `RF-28`, `RNF-*`)

| ID | Escenario | Operación / Condición | Resultado Esperado | Regla / RF |
| :--- | :--- | :--- | :--- | :---: |
| `CP-REP-01` | Historial personal del Aprendiz | Aprendiz consulta `P-13` filtrando por grupo | Lista solo registros propios en orden descendente con fecha/hora de servidor | `RF-22`, `RNF-18` |
| `CP-REP-02` | Asistentes en vivo y por sesión | Instructor abre `P-09`/`P-10` mientras aprendices escanean | Snapshot actualiza contador y nombres en tiempo real | `RF-23` |
| `CP-REP-03` | Cálculo unitario de ausencias y `%` | 10 inscritos activos, 7 presentes, 0 sesiones cerradas (borde) | `7` presentes, `3` ausentes nominales, `70.0%`; con `0` sesiones muestra `N/A` sin `/0` | `RF-24`, `RN-11` |
| `CP-REP-04` | Reporte consolidado y validación de fechas | Rango `hasta < desde` vs rango válido | Rango inválido bloqueado; rango válido suma presentes/ausentes consistente | `RF-25` |
| `CP-ADM-01` | Consulta global Administrador | Admin filtra grupos/sesiones/asistencias de múltiples instructores | Visualiza registros globales sin restricción | `RF-26` |
| `CP-ADM-02` | Tablero de estadísticas globales | Admin ingresa a `P-03` y ejecuta *pull-to-refresh* | Tarjetas reflejan conteos reales y destacan sesiones abiertas | `RF-27` |
| `CP-ADM-03` | Consulta de auditoría inmutable | Admin consulta `audit_logs` tras cambio de rol/cierre | Muestra evento con `actorUid`, acción, entidad y `serverTimestamp()` | `RF-28`, `RN-12` |
| `CP-SEC-01` | Usuario deshabilitado (`activo = false`) | Login o petición directa a Firestore con cuenta deshabilitada | Sesión cerrada / `PERMISSION_DENIED` en Firestore Rules | `RN-02` |
| `CP-SEC-02` | Escalación de privilegios | Aprendiz o Instructor intenta editar su `rol` a `ADMINISTRADOR` | Denegado (`PERMISSION_DENIED`) en Firestore Rules | `RN-01` |
| `CP-SEC-03` | Instructor ajeno al grupo | Instructor intenta crear/cerrar sesión o leer asistentes de grupo no asignado | Denegado por `RN-04` en Firestore Rules | `RN-04` |
| `CP-SEC-04` | Aprendiz consulta grupo ajeno | Lectura directa de `groups/{id}` o `enrollments` sin matrícula activa | Denegado en Firestore Rules | `RN-05` |
| `CP-SEC-05` | Aprendiz lee asistencias de terceros | Consulta a `attendances` con `aprendizUid != auth.uid` | Denegado (`RNF-18`) | `RN-01` |
| `CP-SEC-06` | Modificación/borrado de asistencia o auditoría | Aprendiz intenta editar/borrar asistencia; usuario intenta editar `audit_logs` | Denegado (`RN-12`) | `RN-12` |
| `CP-UI-01` | Accesibilidad: contraste, `48dp` y `contentDescription` | Revisión de `P-01`–`P-14` en Compose UI Test / Accessibility Scanner | Todos los botones `>= 48dp`, íconos con `contentDescription` y textos legibles | `RNF-15` |
| `CP-UI-02` | Navegación rápida Aprendiz (`<= 2` toques) | Desde inicio autenticado (`P-11`) abrir escáner (`P-12`) | Requiere 1 toque en botón principal **"Escanear Código QR"** | `RNF-07` |
| `CP-UI-03` | Bloqueo de doble envío en formularios | Pulsación repetida rápida en "Guardar" o "Ingresar" | Estado `isLoading = true` deshabilita botón hasta completar operación | `RNF-14` |
| `CP-COMP-01` | Compatibilidad Android API 24, 30 y 35 | Instalación y ejecución de flujos base en API 24, 30 y 35 | Sin cierres forzados ni APIs incompatibles | `RNF-08` |
| `CP-COMP-02` | Pantallas pequeñas, rotación y `fontScale 1.3x` | Formularios (`P-01`, `P-08`) con teclado abierto, rotación y fuente `1.3x` | Scroll operativo (`imePadding`), estado preservado por `ViewModel` y sin recortes | `RNF-23` |
| `CP-PERF-01` | Latencia decodificación QR en aula | Escaneo de QR proyectado en dispositivo físico | Decodificación completada en `<= 1.5 s` | `RNF-01` |
| `CP-PERF-02` | Latencia de registro y fluidez de listas `>= 50` | Registro con red estable + scroll `LazyColumn` con 50+ ítems | Registro `<= 3.0 s`; scroll fluido sin saltos ni lecturas N+1 | `RNF-02` |
| `CP-PERF-03` | Presupuesto de lecturas Security Rules | Creación de asistencia en Firebase Emulator | Consume `<= 4` llamadas `get()`/`exists()` (límite 10) | `RNF-12` |
