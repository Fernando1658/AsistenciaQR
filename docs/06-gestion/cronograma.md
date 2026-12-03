# Cronograma Detallado de Desarrollo (4 Semanas) — AsistenciaQR

> **Archivo:** `docs/06-gestion/cronograma.md`  
> **Versión:** `0.1.0` (Semana 1 — Planificación)

---

## 1. Planificación por Semanas

| Semana | Etapa | Actividades Principales | Hito / Versión |
| :---: | :--- | :--- | :---: |
| **1** | **Análisis, Requisitos y Diseño** | Visión, actores (3 roles), reglas de negocio, SRS (12 secciones), 28 HU, casos de uso, diagramas UML, modelo/diccionario de datos, arquitectura por capas, ADRs, prototipos SVG, plan de pruebas, riesgos, repositorio y ramas (`main`, `dev`, `QA`). | `v0.1.0` *(Completada)* |
| **2** | **Backend (Firebase)** | Proyecto Firebase, Firebase Auth, Cloud Firestore (6 colecciones + índices), Security Rules RBAC y validación QR, evaluación/implementación de Cloud Functions (`DP-01`/`DP-02`) y App Check (`DP-03`), pruebas en Firebase Emulator, documentación técnica de servicios. | `v0.2.0` *(Pendiente autorización)* |
| **3** | **Aplicación Android (Kotlin)** | Proyecto Gradle/Compose + Hilt (`Presentation`/`Domain`/`Data`), navegación con `RoleGuard`, flujos Auth/Perfil, Admin (usuarios/instructores/aprendices/grupos/auditoría), Instructor (sesiones/QR ZXing/reportes), Aprendiz (CameraX+ML Kit/registro/historial), pruebas unitarias e integración. | `v0.3.0` *(Pendiente autorización)* |
| **4** | **Pruebas, Validación y Entrega** | Pruebas unitarias, integración, funcionales, seguridad (OWASP MASVS), rendimiento y compatibilidad; corrección de defectos y regresión; actualización de trazabilidad y manuales (`docs/07-manuales/`); APK de entrega, `CHANGELOG` y tag estable. | `v1.0.0` *(Pendiente autorización)* |

---

## 2. Evaluación de Viabilidad de Alcance en 4 Semanas

Dado que el alcance ampliado contempla **3 perfiles completos** (`ADMINISTRADOR`, `INSTRUCTOR`, `APRENDIZ`), 28 requisitos funcionales, gestión de sesiones programadas/activas/pasadas, auditoría y reportes estadísticos:
- **Advertencia técnica:** El desarrollo de las pantallas administrativas completas más las pruebas de Firebase Emulator y UI en las Semanas 2–4 es **exigente para 4 semanas** si se pretende además construir Cloud Functions complejas, App Check en producción y exportación avanzada.
- **Ajuste recomendado (sin sacrificar calidad):**
  1. Priorizar en Semana 2 y 3 los **flujos críticos** (Auth + RBAC + CRUD esencial + Sesiones + Generación/Escaneo/Validación QR + Historial/Porcentajes).
  2. Mantener **Auditoría (`RF-28`)** y **Exportación CSV (`DP-04`)** como incrementos acotados tras validar el núcleo.
  3. Cerrar `DP-01`, `DP-02` y `DP-03` al inicio de la Semana 2 antes de escribir código backend.
