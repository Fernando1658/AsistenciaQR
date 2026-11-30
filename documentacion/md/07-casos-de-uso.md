# 7. Especificación y Diagramas de Casos de Uso — AsistenciaQR

> **Documento:** `docs/semana-1/07-casos-de-uso.md`  
> **Documento raíz:** [`00-SRS-AsistenciaQR.md`](00-SRS-AsistenciaQR.md)  
> **Historias asociadas:** [`03-historias-de-usuario.md`](03-historias-de-usuario.md) (`HU-01`–`HU-23`)  
> **Diagramas Draw.io modulares:** [`diagramas/casos-de-uso/`](../../docs/semana-1/diagramas/casos-de-uso/)

---

## 7.1. Organización modular de los Casos de Uso

Para facilitar la lectura, validación y sustentación del proyecto, los casos de uso se dividen en **5 módulos fundamentales** más un **macrodiagrama general**:

| Módulo | Frontera del Sistema | Casos de Uso | Historias de Usuario | Archivo Draw.io |
| :---: | :--- | :---: | :---: | :--- |
| **Macro** | Vista general AsistenciaQR | `M01` – `M05` | `HU-01` – `HU-23` | [`CU_00_Macro_General_AsistenciaQR.drawio`](../../docs/semana-1/diagramas/casos-de-uso/CU_00_Macro_General_AsistenciaQR.drawio) |
| **M01** | Autenticación y Control de Acceso | `CU-01` – `CU-04` | `HU-01` – `HU-04` | [`CU_01_Autenticacion_y_Acceso.drawio`](../../docs/semana-1/diagramas/casos-de-uso/CU_01_Autenticacion_y_Acceso.drawio) |
| **M02** | Gestión de Grupos y Aprendices | `CU-05` – `CU-11` | `HU-05` – `HU-13` | [`CU_02_Gestion_Grupos_y_Aprendices.drawio`](../../docs/semana-1/diagramas/casos-de-uso/CU_02_Gestion_Grupos_y_Aprendices.drawio) |
| **M03** | Sesiones de Clase y Generación QR | `CU-12` – `CU-16` | `HU-14` – `HU-17` | [`CU_03_Sesiones_y_Generacion_QR.drawio`](../../docs/semana-1/diagramas/casos-de-uso/CU_03_Sesiones_y_Generacion_QR.drawio) |
| **M04** | Escaneo QR y Registro de Asistencia | `CU-17` – `CU-20b` | `HU-18` – `HU-21` | [`CU_04_Escaneo_QR_y_Registro_Asistencia.drawio`](../../docs/semana-1/diagramas/casos-de-uso/CU_04_Escaneo_QR_y_Registro_Asistencia.drawio) |
| **M05** | Consulta de Historial de Asistencia | `CU-21` – `CU-22` | `HU-22` – `HU-23` | [`CU_05_Consulta_Historial_Asistencia.drawio`](../../docs/semana-1/diagramas/casos-de-uso/CU_05_Consulta_Historial_Asistencia.drawio) |

---

## 7.2. Jerarquía de actores UML

```text
               +-----------------------------------+
               |      Usuario No Autenticado       |
               +-----------------------------------+
                                 ^
                                 | «generalization»
               +-----------------------------------+
               |        Usuario Autenticado        |
               +-----------------------------------+
                        ^                 ^
         «generalization»|                 |«generalization»
      +-----------------------+     +-----------------------+
      | Docente / Administrador|     |       Aprendiz        |
      |    (DOCENTE_ADMIN)    |     |      (APRENDIZ)       |
      +-----------------------+     +-----------------------+

      +-----------------------------------------------------+
      | Sistema Externo: Firebase (Auth + Cloud Firestore)  |
      +-----------------------------------------------------+
```

---

## 7.3. Especificación detallada por módulo

### M01 — Autenticación y Control de Acceso

#### CU-01: Iniciar Sesión
- **Actor principal:** Usuario No Autenticado | **Sistema externo:** Firebase Auth | **RF/HU:** `RF-01`, `HU-01`
- **Precondiciones:** Cuenta registrada en Firebase Auth y documento asociado en `users/{uid}`.
- **Flujo principal:**
  1. El usuario ingresa correo electrónico y contraseña.
  2. La app valida formato local (`FormValidator`, `RN-07`).
  3. Firebase Auth verifica credenciales y emite token de sesión.
  4. Se ejecuta `«include»` **CU-02 (Verificar Rol y Estado Activo)**.
- **Flujos alternos:** Si las credenciales son inválidas, muestra mensaje amigable sin exponer detalles internos.

#### CU-02: Verificar Rol y Estado Activo
- **Actor principal:** Usuario Autenticado | **Sistema externo:** Cloud Firestore | **RF/HU:** `RF-02`, `HU-02`
- **Flujo principal:**
  1. La app consulta `users/{uid}` en Firestore.
  2. Verifica `activo == true` y lee `rol` (`DOCENTE_ADMIN` o `APRENDIZ`).
  3. Enruta al Panel Docente o al Panel Aprendiz según corresponda.
- **Extensión (`«extend»`):** Si `activo == false` o falta perfil, activa **CU-04 (Rechazar Acceso Sin Permisos)** y cierra sesión.

#### CU-03: Cerrar Sesión
- **Actor principal:** Usuario Autenticado | **RF/HU:** `RF-03`, `HU-03`
- **Flujo principal:** El usuario selecciona "Cerrar sesión", confirma la acción, Firebase Auth invalida la sesión local, se limpia el estado de ViewModels y vuelve al Login.

#### CU-04: Rechazar Acceso Sin Permisos
- **Actor principal:** Usuario Autenticado / Sistema | **RF/HU:** `RF-04`, `HU-04`
- **Flujo principal:** Bloquea la acción o ruta solicitada por rol insuficiente, usuario inactivo o rechazo en Firestore Rules, informando el motivo al usuario.

---

### M02 — Gestión de Grupos y Aprendices (CRUD)

#### CU-05: Crear Grupo
- **Actor:** `DOCENTE_ADMIN` | **RF/HU:** `RF-05`, `HU-05`
- **Flujo principal:** Ingresa `codigoFicha` (único), `nombre` y `descripcion`; valida campos (`RN-07`); verifica unicidad de `codigoFicha` y guarda en `groups/{groupId}`.

#### CU-06: Listar y Consultar Grupos
- **Actores:** `DOCENTE_ADMIN` (sus grupos) y `APRENDIZ` (solo grupos donde tiene `INSCRIPCION` activa) | **RF/HU:** `RF-06`, `HU-06`
- **Precondiciones:** Usuario autenticado con rol validado (`CU-02`).
- **Flujo principal:** Si es `DOCENTE_ADMIN`, consulta `groups` creados bajo su `docenteUid` mostrando conteo de inscritos. Si es `APRENDIZ`, consulta únicamente sus inscripciones `ACTIVA` y los metadatos de esos grupos.
- **Postcondición:** Se renderiza la lista filtrada por perfil o estado vacío amigable si no tiene grupos.

#### CU-07: Editar, Desactivar o Eliminar Grupo
- **Actor:** `DOCENTE_ADMIN` | **RF/HU:** `RF-07`, `RF-08`, `HU-07`, `HU-08`
- **Flujo principal:** Edita metadatos del grupo o ejecuta borrado lógico (`activo = false`) si existen sesiones previas; elimina físicamente solo si no tiene sesiones asociadas.

#### CU-08: Registrar Aprendiz
- **Actor:** `DOCENTE_ADMIN` | **RF/HU:** `RF-09`, `HU-09`
- **Flujo principal:** Registra nombre completo, documento único, correo y datos de usuario con rol `APRENDIZ`.

#### CU-09: Buscar y Editar Datos de Aprendiz
- **Actor:** `DOCENTE_ADMIN` | **RF/HU:** `RF-10`, `RF-11`, `HU-10`, `HU-11`
- **Flujo principal:** Filtra por nombre/documento/grupo y actualiza campos editables validando formato (`RN-07`).

#### CU-10: Asignar Aprendiz a Grupo
- **Actor:** `DOCENTE_ADMIN` | **RF/HU:** `RF-13`, `HU-12`
- **Flujo principal:** Selecciona grupo y aprendiz; crea o reactiva el documento determinista `enrollments/{groupId}_{aprendizUid}` con `estado = ACTIVA`, evitando duplicados.

#### CU-11: Desvincular Aprendiz de Grupo
- **Actor:** `DOCENTE_ADMIN` | **RF/HU:** `RF-12`, `HU-13`
- **Flujo principal:** Cambia `enrollments/{groupId}_{aprendizUid}.estado` a `INACTIVA` (preservando asistencias históricas) o elimina la matrícula si no hay registros previos.

---

### M03 — Sesiones de Clase y Generación de QR

#### CU-12: Crear Sesión de Clase
- **Actor:** `DOCENTE_ADMIN` | **RF/HU:** `RF-14`, `HU-14`
- **Flujo principal:** Selecciona grupo activo, título/tema, descripción opcional y `duracionMinutos` (1..60, por defecto 5). Guarda `sessions/{sessionId}` con `status = ACTIVA`, `qrToken` único y `qrExpiresAt`. Ejecuta `«include»` **CU-13**.

#### CU-13: Generar Código QR Temporal
- **Actor:** `DOCENTE_ADMIN` (invocado desde `CU-12` o `CU-15`) | **RF/HU:** `RF-15`, `HU-15`
- **Flujo principal:** Construye el JSON v1 (`{v, sessionId, groupId, qrToken}`) y genera el Bitmap de alto contraste mediante ZXing Core.

#### CU-14: Visualizar QR y Conteo de Asistentes en Vivo
- **Actor:** `DOCENTE_ADMIN` | **RF/HU:** `RF-15`, `RF-21`, `HU-15`
- **Flujo principal:** Muestra el QR, la cuenta regresiva hacia `qrExpiresAt` y escucha en tiempo real `attendances` para actualizar el contador de asistentes.

#### CU-15: Regenerar Código QR
- **Actor:** `DOCENTE_ADMIN` | **RF/HU:** `RF-16`, `HU-16` | **Relación:** `«extend»` de `CU-14`
- **Flujo principal:** Mientras la sesión siga `ACTIVA`, genera un nuevo `qrToken` y recalcula `qrExpiresAt`, invalidando inmediatamente el QR anterior (`RN-05`) e invocando `«include»` **CU-13**.

#### CU-16: Editar o Cerrar Sesión Manualmente
- **Actor:** `DOCENTE_ADMIN` | **RF/HU:** `RF-17`, `RF-18`, `HU-17`
- **Flujo principal:** Permite actualizar título/descripción, cerrar la sesión (`status = CERRADA`, registrando `cerradaEn`) o eliminar una sesión sin asistencias bajo confirmación.

---

### M04 — Escaneo QR y Registro de Asistencia

#### CU-17: Solicitar Permiso de Cámara
- **Actor:** `APRENDIZ` | **RF/HU:** `RF-19`, `HU-18` | **Relación:** `«include»` de `CU-18`
- **Flujo principal:** Verifica `CAMERA`; si no está concedido, muestra justificación y diálogo del sistema. Si es denegado, ofrece acceso a ajustes de Android.

#### CU-18: Escanear Código QR
- **Actor:** `APRENDIZ` | **RF/HU:** `RF-19`, `HU-18`, `HU-19`
- **Flujo principal:** Abre vista CameraX + ML Kit (`FORMAT_QR_CODE`), decodifica el texto y valida que cumpla el esquema JSON v1 de AsistenciaQR. Invoca `«include»` **CU-19**.

#### CU-19: Validar Reglas de Asistencia
- **Actor:** `APRENDIZ` + **Sistema externo:** Cloud Firestore & Rules | **RF/HU:** `RF-20`, `HU-19`, `HU-20`, `HU-21`
- **Flujo principal:** Valida en app y en servidor (`request.time`):
  1. Usuario autenticado con rol `APRENDIZ` activo (`RN-06`).
  2. Sesión existe y `status == ACTIVA` (`RN-03`).
  3. `qrToken` coincide con `session.qrToken` (`RN-05`).
  4. `request.time <= session.qrExpiresAt` (`RN-02`).
  5. Existe `enrollments/{groupId}_{uid}` en estado `ACTIVA` (`RN-04`).
  6. No existe `attendances/{sessionId}_{uid}` (`RN-01`).
- **Extensión (`«extend»`):** Si alguna validación falla, dispara **CU-20b (Rechazo Controlado)** con el mensaje exacto.

#### CU-20: Registrar Asistencia y Mostrar Resultado (`CU-20` / `CU-20b`)
- **Actor:** `APRENDIZ` | **RF/HU:** `RF-20`, `RF-04`, `HU-19`, `HU-20`, `HU-21`
- **Flujo principal (`CU-20`):** Crea `attendances/{sessionId}_{uid}` con `registradoEn = serverTimestamp()` y muestra pantalla de confirmación verde (`#258d19`).
- **Flujo de rechazo (`CU-20b` — `«extend»` de `CU-19`):** Si cualquiera de las validaciones de `CU-19` falla, no se escribe en Firestore y se notifica el motivo específico (QR vencido, token reemplazado, sesión cerrada, duplicado o sin pertenencia al grupo).

---

### M05 — Consulta de Historial de Asistencia

#### CU-21: Consultar Historial de Asistencia (Docente)
- **Actor:** `DOCENTE_ADMIN` | **RF/HU:** `RF-21`, `HU-22`
- **Flujo principal:** Selecciona grupo, sesión o aprendiz; visualiza asistentes con nombre, documento, hora exacta y porcentaje de asistencia respecto a inscritos activos.

#### CU-22: Consultar Mi Historial de Asistencia (Aprendiz)
- **Actor:** `APRENDIZ` | **RF/HU:** `RF-22`, `HU-23`
- **Flujo principal:** Consulta sus propios documentos en `attendances` ordenados por `registradoEn` descendente, con filtro opcional por grupo.
