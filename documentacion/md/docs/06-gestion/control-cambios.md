# Control de Cambios — AsistenciaQR

> **Archivo:** `docs/06-gestion/control-cambios.md`  
> **Versión:** `1.0.0`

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
| **CC-002** | `2026-12-07` | Auditoría y reconstrucción Semana 1 | Auditoría integral de Semana 1: corrección de paleta Admin en SRS (`#1E3A8A`), adición de `P-14 · Mi Perfil`, nuevo wireframe SVG de pantallas complementarias y estados UI, reconstrucción de `catalogo-casos-uso.md`, `diccionario-datos.md`, `modelo-datos.md`, `trazabilidad.md`, `ADR-001`–`ADR-005`, `plan-pruebas.md`, `casos-prueba-criticos.md`, `matriz-pruebas.md` y `matriz-riesgos.md`; alineación de `RN-16`–`RN-18`, `RNF-21`–`RNF-24` y `modelo-er.drawio`/`clases-dominio.drawio`. | `docs/01`–`docs/06`, `documentacion/`, `README.md`, `CHANGELOG.md`. | Aprobado y aplicado (`v0.1.2`) |
| **CC-003** | `2026-12-14` | Implementación Semana 2 (Backend) | Cierre e implementación dual Spark/Blaze de `DP-01`, `DP-02` y `DP-03`; creación de `backend/` (`firebase.json`, `firestore.rules` con `<= 4` lecturas cacheadas, `firestore.indexes.json` con `12` índices compuestos, `12` endpoints Cloud Functions v2 en TypeScript, `seed-emulator.mjs` y `21` pruebas automatizadas ejecutadas en Firebase Emulator Suite); ampliación de eventos `audit_logs` y documentación técnica `servicios-backend.md` + `resultados-semana-2-backend.md`. | `backend/`, `docs/02`–`docs/06`, `documentacion/`, `README.md`, `CHANGELOG.md`. | Aprobado y aplicado (`v0.2.0`) |
| **CC-004** | `2026-12-21` | Implementación Semana 3 (Android) y ajuste de compatibilidad | Construcción completa de la app Android Kotlin + Jetpack Compose + Hilt (`Presentation`, `Domain`, `Data`), módulos `P-01`–`P-14` (`#258d19` Aprendiz), CameraX + ML Kit, ZXing Core, `13` pruebas unitarias JVM y compilación `app-debug.apk`. Ajuste justificado de versiones tras verificación real en Gradle: CameraX `1.7.0 → 1.4.2` (`compileSdk 35` / `AGP 8.8.2`), Firebase BoM `35.2.0 → 34.12.0` (Kotlin `2.1.0` + KSP), adición de `guava:33.3.1-android` y espejos Maven oficiales en `settings.gradle.kts`. | `app/`, `gradle/`, `settings.gradle.kts`, `ADR-002`, `ADR-003`, `arquitectura-software.md`, `docs/05-pruebas/`, `docs/06-gestion/`, `README.md`, `CHANGELOG.md`. | Aprobado y aplicado (`v0.3.0`) |
| **CC-005** | `2026-12-29` | Pruebas finales, corrección `release`, manuales y entrega (`v1.0.0`) | Ampliación de pruebas Android JVM (`15/15`), incorporación de JaCoCo en `Domain` (`87.48%` instrucciones, `95.9%` líneas), re-ejecución íntegra de backend (`21/21` en Emulator Suite), auditoría de seguridad/`lintDebug` (`0` errores), corrección de compilación `release` aislando `AppCheckInstaller` por variante (`debug`/`release`), generación de manuales (`docs/07-manuales/`), actualización de trazabilidad/matrices y promoción a `main` (`v1.0.0`). | `app/build.gradle.kts`, `app/src/{main,debug,release,test}/`, `docs/02-modelado/`, `docs/05-pruebas/`, `docs/06-gestion/`, `docs/07-manuales/`, `documentacion/`, `README.md`, `CHANGELOG.md`. | Aprobado y aplicado (`v1.0.0`) |
