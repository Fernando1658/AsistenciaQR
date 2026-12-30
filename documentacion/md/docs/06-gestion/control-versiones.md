# Política de Control de Versiones y Ramas — AsistenciaQR

> **Archivo:** `docs/06-gestion/control-versiones.md`  
> **Versión:** `1.0.0`

---

## 1. Estrategia de Ramas (`desarrollo → dev → QA → main`)
- **`main`:** Contiene exclusivamente versiones estables, revisadas y verificadas. No recibe desarrollo ni cambios sin validación previa en `QA`.
- **`QA`:** Rama de integración para validación, pruebas de calidad y revisión documental/técnica previa a `main`.
- **`dev`:** Rama principal de desarrollo donde convergen los avances validados localmente de ramas de trabajo (`docs/*`, `feat/*`, `fix/*`).

---

## 2. Convención de Commits (Conventional Commits)
Formato: `<tipo>(<alcance opcional>): <descripción imperativa en español>`
- `docs:` Documentación, SRS, diagramas, manuales.
- `feat:` Nuevas funcionalidades de backend o Android.
- `fix:` Corrección de errores, inconsistencias o fallos de validación.
- `test:` Pruebas unitarias, de integración o reglas.
- `refactor:` Mejora estructural sin cambiar comportamiento externo.
- `chore:` Configuración de repositorio, Gradle, exportaciones o dependencias.
- `release(<version>):` Consolidación en `main` con su etiqueta Git correspondiente.

---

## 3. Versionamiento Semántico (`MAJOR.MINOR.PATCH`) y Versiones Documentales

### 3.1. Versiones del Producto / Hito (Etiquetas Git en `main`)
- **`v0.1.0`** *(Semana 1 inicial)*: Línea base documental completa.
- **`v0.1.1`** *(Histórico `7bb7fe3`)*: Exportación de documentación a `documentacion/` (`md`, `word`, `pdf`).
- **`v0.1.2`** *(Cierre Semana 1 Auditada)*: Auditoría, reconstrucción documental, alineación UML/datos/arquitectura/UI/QA y sincronización de `CHANGELOG.md` y etiquetas.
- **`v0.2.0`** *(Cierre Semana 2)*: Implementación, pruebas automatizadas (`21/21` en Firebase Emulator) y documentación técnica del Backend Firebase (`Auth`, `Cloud Firestore`, `Security Rules`, `12` índices compuestos y `12` servicios `Cloud Functions v2`).
- **`v0.3.0`** *(Cierre Semana 3)*: Implementación completa de la aplicación Android nativa (Kotlin + Jetpack Compose + Hilt + Clean MVVM + CameraX `1.4.2` / ML Kit + ZXing Core + Firebase BoM `34.12.0`), verificada con `13/13` pruebas JVM y compilación Gradle `app-debug.apk`.
- **`v1.0.0`** *(Cierre Semana 4 — Versión Estable MVP)*: Regresión integral backend (`21/21`) + Android JVM (`15/15`), cobertura JaCoCo `Domain` `>= 80%`, `lintDebug` sin errores, corrección `release` (`AppCheckInstaller`), manuales completos (`docs/07-manuales/`) y empaquetado de APKs `debug` y `release-unsigned`.

### 3.2. Versiones Internas de Documentos
Los documentos clave (como `SRS.md`, versión `1.1`) mantienen su propia versión documental interna cuando sufren revisiones mayores de especificación, manteniendo referencia explícita al hito del repositorio (`0.1.2`) en su encabezado y sección de control de cambios.
