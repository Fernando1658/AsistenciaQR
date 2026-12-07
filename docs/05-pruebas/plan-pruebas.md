# Plan de Pruebas — AsistenciaQR

> **Archivo:** `docs/05-pruebas/plan-pruebas.md`  
> **Versión:** `0.1.2` (Semana 1 — Planificación QA Auditada y Reconstruida)  
> **Nota:** En la Semana 1 se define la estrategia, casos y criterios de verificación; la ejecución real y evidencias se registrarán en Semanas 2, 3 y 4 bajo `docs/05-pruebas/resultados/`.

---

## 1. Objetivos
1. Verificar que todas las reglas de negocio críticas (`RN-01`–`RN-18`) y los requisitos funcionales (`RF-01`–`RF-28`) y no funcionales (`RNF-01`–`RNF-24`) se cumplan antes de liberar cada hito semanal.
2. Garantizar que el control de acceso RBAC, la vigencia del QR (`request.time <= qrExpiresAt`), la pertenencia al grupo y la unicidad de asistencia se impongan en **Cloud Firestore Security Rules**, independientemente del cliente Android.
3. Validar la experiencia de escaneo QR en dispositivos Android reales y el comportamiento correcto ante errores de red, cámara o permisos.

## 2. Alcance
- **Incluido:** Capa `Domain` (validadores, parsers, casos de uso), Firestore Security Rules (y Cloud Functions si se adoptan en `DP-01`/`DP-02`), repositorios `Data`, flujo de navegación Compose (`RoleGuard`, `P-01`–`P-14`), lectura/generación QR, compatibilidad API 24–35 y seguridad básica alineada a OWASP MASVS.
- **Excluido:** Pruebas de carga masiva de miles de usuarios simultáneos en producción o funcionalidades fuera de alcance (biometría, geolocalización GPS, integración LMS).

---

## 3. Estrategia y Tipos de Prueba

| Tipo de Prueba | Qué Verifica | Herramientas / Técnica | Etapa de Ejecución |
| :--- | :--- | :--- | :---: |
| **1. Unitarias (JVM)** | Validadores (`FormValidator`, `QrPayloadParser`, `SessionStateMachine`), `CalculateAttendanceStatsUseCase`, lógica de errores (`AppError`) con meta `>= 80%` de cobertura en `Domain` (`RNF-21`). | JUnit 4/5 + `kotlinx-coroutines-test` + Fakes en memoria | Semanas 3 y 4 |
| **2. Integración (Backend y Capas)** | Reglas de Firestore (`RBAC`, `request.time`, `!exists`, `unique_documents`, `group_codes`), flujo `ViewModel → UseCase → Repository → Firebase Emulator` y batching `whereIn <= 30`. | Firebase Local Emulator Suite (`@firebase/rules-unit-testing`) + AndroidJUnit4 + Hilt Testing | Semanas 2, 3 y 4 |
| **3. Funcionales (End-to-End)** | Flujos completos de `ADMINISTRADOR`, `INSTRUCTOR` y `APRENDIZ`: gestión de usuarios/grupos, sesiones, generación/regeneración QR, escaneo, registro único, ausencias y reportes. | Casos de prueba estructurados en emulador + dispositivo físico | Semanas 3 y 4 |
| **4. Seguridad** | Escalación de privilegios, cuentas `activo = false`, acceso a grupos/asistencias ajenas (`RNF-18`), inmutabilidad de `attendances`/`audit_logs`, reuso de QR vencido o reemplazado, ausencia de secretos en Git/APK. | Firebase Rules Test Suite + revisión estática de repositorio y APK | Semanas 2 y 4 |
| **5. Interfaz (UI / UX y Accesibilidad)** | Navegación `RoleGuard`, limpieza de *back stack* al cerrar sesión, estados `Loading/Empty/Error`, contraste `#258d19`/QR `#000000` sobre `#FFFFFF`, áreas táctiles `48dp` y `imePadding`. | Compose UI Test (`createComposeRule`) + inspección visual/TalkBack | Semanas 3 y 4 |
| **6. Compatibilidad** | Compilación y operación entre **Android 7.0 (API 24)** y **Android 15 (API 35)**, tamaños de pantalla compactos/medianos, rotación con `ViewModel`, modo oscuro (QR inalterado) y `fontScale 1.3x`. | Matriz de emuladores Android API 24/30/35 + al menos 1–2 teléfonos físicos con cámara | Semanas 3 y 4 |
| **7. Rendimiento** | Tiempo de decodificación QR (`<= 1.5 s`, `RNF-01`), latencia de registro en red estable (`<= 3.0 s`, `RNF-02`), fluidez de listas `LazyColumn` con `>= 50` ítems y consumo de `<= 4` `get()` en Rules. | Android Studio Profiler / Logs de tiempo + revisión de métricas Emulator | Semana 4 |

---

## 4. Entorno de Pruebas Planificado
- **Entorno JVM Local:** JDK 11/17, Gradle sin conexión a servicios productivos.
- **Entorno Backend Local:** Node.js + Firebase CLI + **Firebase Local Emulator Suite** (Auth Emulator + Firestore Emulator) para pruebas deterministas de `request.time` y Security Rules sin contaminar datos reales.
- **Entorno Android:** Emuladores con Google Play Services (API 24, API 30, API 35) y dispositivos físicos Android con cámara trasera funcional para validar CameraX + ML Kit en iluminación normal y baja.

---

## 5. Criterios de Entrada y Salida

| Transición | Criterios de Entrada | Criterios de Salida |
| :--- | :--- | :--- |
| **Semana 2 (`dev` → `QA`)** | Colecciones definidas, reglas de seguridad escritas y proyecto Firebase de pruebas configurado. | 100% de pruebas de Security Rules (`CP-SEC-*`, `CP-ATT-*`) aprobadas en Firebase Emulator Suite. |
| **Semana 3 (`dev` → `QA`)** | Módulos `Presentation/Domain/Data` compilando sin errores y sin secretos en Git. | Pruebas unitarias JVM en verde (`>= 80%` en `Domain`) y flujos críticos de los 3 roles ejecutables. |
| **Semana 4 (`QA` → `main` · `v1.0.0`)** | Build candidata completa + manuales en `docs/07-manuales/`. | 100% de casos críticos (`CP-ATT-01`..`07`, `CP-SEC-01`..`06`) aprobados, 0 defectos críticos/bloqueantes abiertos y evidencias archivadas en `resultados/`. |

---

## 6. Responsabilidades
- **Desarrollador Backend / Android:** Escribir pruebas unitarias de `Domain`, pruebas de Security Rules en Emulator y pruebas de integración `Repository/ViewModel`.
- **Ingeniero QA:** Ejecutar la matriz completa en dispositivo físico/emulador, verificar trazabilidad contra `SRS.md`, reportar defectos y validar criterios de paso de `QA` a `main`.

---

## 7. Riesgos Propios de las Pruebas y Mitigaciones
- **Cámara limitada en emulador:** Los emuladores Android no prueban enfoque real ni baja luz; *mitigación:* ejecutar `CP-SCAN-*` y `CP-PERF-01` obligatoriamente en dispositivo físico.
- **Desfase de reloj local:** Pruebas de expiración QR dependen de `request.time`; *mitigación:* usar `Firebase Emulator` / reloj de servidor real evitando confiar en reloj del PC/emulador.

---

## 8. Evidencias Esperadas (`docs/05-pruebas/resultados/`)
1. Reportes HTML/XML de JUnit (`Domain` y `Data`).
2. Salida de ejecución de `@firebase/rules-unit-testing` (Security Rules).
3. Capturas de pantalla o video breve de flujo QR en dispositivo físico (`P-09` proyectando → `P-12` escaneando y confirmando).
4. Acta resumen de ejecución de Semana 4 con conteo real de casos aprobados/fallidos antes del tag `v1.0.0`.
