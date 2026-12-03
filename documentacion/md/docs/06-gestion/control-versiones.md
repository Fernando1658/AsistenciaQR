# Política de Control de Versiones y Ramas — AsistenciaQR

> **Archivo:** `docs/06-gestion/control-versiones.md`  
> **Versión:** `0.1.0`

---

## 1. Estrategia de Ramas (`dev` → `QA` → `main`)
- **`main`:** Contiene exclusivamente versiones estables, revisadas y verificadas. No recibe desarrollo directo ni experimental.
- **`QA`:** Rama de integración para validación, pruebas de calidad y revisión documental/técnica previa a `main`.
- **`dev`:** Rama principal de desarrollo donde convergen los avances validados localmente de cada actividad o rama auxiliar (`feat/*`, `docs/*`, `fix/*`).

---

## 2. Convención de Commits (Conventional Commits)
Formato: `<tipo>(<alcance opcional>): <descripción imperativa en español>`
- `docs:` Documentación, SRS, diagramas, manuales.
- `feat:` Nuevas funcionalidades de backend o Android.
- `fix:` Corrección de errores o fallos de validación.
- `test:` Pruebas unitarias, de integración o reglas.
- `refactor:` Mejora estructural sin cambiar comportamiento externo.
- `chore:` Configuración de repositorio, Gradle o dependencias.

---

## 3. Versionamiento Semántico (`MAJOR.MINOR.PATCH`)
- **`0.1.0`** *(Semana 1)*: Línea base documental completa (Análisis, SRS, Modelado, Arquitectura, Diseño UI/UX, Plan de Pruebas y Gestión).
- **`0.2.0`** *(Semana 2)*: Implementación y validación del Backend Firebase + Security Rules.
- **`0.3.0`** *(Semana 3)*: Implementación de la aplicación Android nativa integrada con Firebase y lector/generador QR.
- **`0.3.x`** *(Semana 4)*: Parches y correcciones durante ciclo de pruebas y regresión.
- **`1.0.0`** *(Cierre Semana 4)*: Versión estable MVP validada, documentada y empaquetada para entrega.
