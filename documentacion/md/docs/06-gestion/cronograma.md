# Cronograma Detallado de Desarrollo (4 Semanas) — AsistenciaQR

> **Archivo:** `docs/06-gestion/cronograma.md`  
> **Versión:** `1.0.0` (Semana 4 — MVP Validado, Documentado y Empaquetado para Entrega)

---

## 1. Planificación por Semanas

| Semana | Etapa | Actividades Principales | Hito / Versión |
| :---: | :--- | :--- | :---: |
| **1** | **Análisis, Requisitos y Diseño** | Visión, actores (3 roles), reglas de negocio (`RN-01`–`RN-18`), SRS (12 secciones, `28 RF`, `24 RNF`), `28 HU`, catálogo detallado de casos de uso, diagramas UML, modelo/diccionario de datos completo, arquitectura por capas, 5 ADRs detallados, 4 prototipos SVG (`P-01`–`P-14`), plan/matriz/casos de prueba, riesgos (`R-01`–`R-10`), trazabilidad integral, repositorio y ramas (`main`, `dev`, `QA`). | `v0.1.2` *(Semana 1 reconstruida)* |
| **2** | **Backend (Firebase)** | Proyecto Firebase (`backend/firebase.json`), Firebase Auth + Custom Claims, Cloud Firestore (`8` colecciones + `12` índices compuestos), Security Rules RBAC (`<= 4` lecturas cacheadas), `12` servicios Cloud Functions v2 (`DP-01`/`DP-02`/`DP-03` cerrados), `21` pruebas automatizadas en Firebase Emulator y documentación de servicios. | `v0.2.0` *(Completada y verificada)* |
| **3** | **Aplicación Android (Kotlin)** | Proyecto Gradle `8.11.1`/Compose + Hilt (`Presentation`/`Domain`/`Data`), navegación con `RoleGuard`, Auth/Perfil (`P-01`, `P-02`, `P-14`), Admin (`P-03`–`P-06`), Instructor (`P-07`–`P-10`), Aprendiz `#258d19` (`P-11`–`P-13`), CameraX `1.4.2` + ML Kit y ZXing Core, `13` pruebas unitarias JVM y compilación `app-debug.apk`. | `v0.3.0` *(Completada y compilada)* |
| **4** | **Pruebas, Validación y Entrega** | Pruebas unitarias (`>= 80%` Domain: `87.48%` instr. / `95.9%` líneas), regresión backend (`21/21`) + Android JVM (`15/15`), seguridad estática/rules, `lintDebug` (`0` errores), corrección `AppCheckInstaller` para `release`, actualización de trazabilidad y manuales (`docs/07-manuales/`), checklist en dispositivo físico, APK `debug`/`release`, `CHANGELOG` y tag `v1.0.0`. | **`v1.0.0` *(Completada y entregada)*** |

---

## 2. Evaluación de Viabilidad de Alcance en 4 Semanas

Dado que el alcance contempla **3 perfiles completos** (`ADMINISTRADOR`, `INSTRUCTOR`, `APRENDIZ`), 28 requisitos funcionales, gestión de sesiones programadas/activas/pasadas, auditoría y reportes estadísticos:
- **Advertencia técnica:** El desarrollo de las pantallas administrativas completas más las pruebas de Firebase Emulator y UI en las Semanas 2–4 es **exigente para 4 semanas** si se pretende además construir Cloud Functions complejas, App Check en producción y exportación avanzada.
- **Ajuste recomendado (sin sacrificar calidad):**
  1. Priorizar en Semana 2 y 3 los **flujos críticos `Must`** (Auth + RBAC + CRUD esencial + Sesiones + Generación/Escaneo/Validación QR + Historial/Porcentajes).
  2. Mantener **Auditoría (`RF-28`)** y **Exportación CSV (`DP-04`)** como incrementos acotados tras validar el núcleo.
  3. Cerrar `DP-01`, `DP-02` y `DP-03` al inicio de la Semana 2 antes de escribir código backend.
