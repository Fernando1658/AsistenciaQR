# Plan de Pruebas — AsistenciaQR

> **Archivo:** `docs/05-pruebas/plan-pruebas.md`  
> **Versión:** `0.1.0` (Semana 1 — Planificación QA)

---

## 1. Estrategia y Niveles de Prueba

| Nivel | Alcance | Herramientas planificadas | Etapa de ejecución |
| :--- | :--- | :--- | :---: |
| **Pruebas Unitarias (JVM)** | Validadores de formularios, `QrPayloadParser`, casos de uso de `Domain`, cálculo de ausencias y porcentajes. | JUnit 4/5 + `kotlinx-coroutines-test` + Fakes en memoria | Semanas 3 y 4 |
| **Pruebas de Reglas y Backend** | Validación de Firestore Security Rules (`ADMINISTRADOR`, `INSTRUCTOR`, `APRENDIZ`), `request.time`, `!exists` y operaciones CRUD. | Firebase Local Emulator Suite (`@firebase/rules-unit-testing`) | Semanas 2 y 4 |
| **Pruebas de Integración** | Flujo completo ViewModel → UseCase → Repository → Firebase (Auth / Firestore / CameraX-ML Kit). | AndroidJUnit4 + Hilt Testing + Emulator | Semanas 3 y 4 |
| **Pruebas Funcionales y UI** | Navegación por rol (`RoleGuard`), flujos críticos de crear sesión, proyectar QR, escanear, registrar y consultar historial. | Compose UI Test / Espresso + Dispositivo físico | Semanas 3 y 4 |
| **Pruebas de Seguridad y Usabilidad** | Intento de acceso cruzado entre roles, reuso de QR vencido/reemplazado, verificación de ausencia de secretos y usabilidad en aula. | Revisión OWASP MASVS + Lista de chequeo en dispositivo real | Semana 4 |

---

## 2. Criterios de Entrada y Salida (QA → `main`)
- **Entrada a `QA`:** Código/documentación completa sin errores de compilación, pruebas unitarias locales en verde y sin credenciales sensibles en el diff.
- **Salida de `QA` hacia `main`:** 100% de los casos críticos (`CP-ATT-01`..`CP-ATT-07` y `CP-SEC-01`..`CP-SEC-06`) ejecutados y aprobados sin defectos bloqueantes o críticos abiertos.
