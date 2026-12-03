# Control de Cambios — AsistenciaQR

> **Archivo:** `docs/06-gestion/control-cambios.md`  
> **Versión:** `0.1.0`

---

## 1. Procedimiento de Gestión de Cambios
1. Identificar el requisito (`RF`/`RNF`), regla de negocio o decisión arquitectónica afectada.
2. Evaluar impacto en modelo de datos, seguridad, UI, pruebas y cronograma de 4 semanas.
3. Actualizar `SRS.md`, `historias-usuario.md`, `trazabilidad.md` y casos de prueba afectados.
4. Registrar el cambio en este documento y en `CHANGELOG.md` antes de implementarlo.

## 2. Registro de Cambios

| ID | Fecha | Tipo | Descripción | Impacto / Documentos actualizados | Estado |
| :---: | :---: | :--- | :--- | :--- | :---: |
| **CC-001** | `2026-12-03` | Reconstrucción base | Reconstrucción integral desde cero del proyecto en `AsistenciaQR` sobre rama `dev` adoptando 3 roles (`ADMINISTRADOR`, `INSTRUCTOR`, `APRENDIZ`), estructura de 7 carpetas en `docs/` y Clean MVVM. | Toda la documentación de Semana 1 (`docs/01` a `docs/07`), `README.md`, `CHANGELOG.md`. | Aprobado y aplicado (`v0.1.0`) |
