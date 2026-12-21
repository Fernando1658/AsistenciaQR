# Informe de Resultados de Pruebas — Semana 3 (Aplicación Android Kotlin + Compose)

> **Archivo:** `docs/05-pruebas/resultados/resultados-semana-3-android.md`  
> **Versión:** `0.3.0` (Semana 3 — Compilación Gradle y Pruebas Unitarias JVM Verificadas)  
> **Fecha de ejecución:** `2026-12-21`  
> **Suites ejecutadas:** [`ValidatorsAndQrParserTest.kt`](../../../app/src/test/java/com/asistenciaqr/app/domain/ValidatorsAndQrParserTest.kt) · [`UseCasesTest.kt`](../../../app/src/test/java/com/asistenciaqr/app/domain/UseCasesTest.kt) · [`ViewModelsTest.kt`](../../../app/src/test/java/com/asistenciaqr/app/presentation/ViewModelsTest.kt)

---

## 1. Entorno Real de Compilación y Pruebas

| Componente | Versión / Configuración Verificada |
| :--- | :--- |
| **Sistema Operativo / Java** | Windows x64 · OpenJDK Temurin `17.0.21.1+2` |
| **Gradle / Android Gradle Plugin** | Gradle Wrapper `8.11.1` · AGP `8.8.2` · Kotlin `2.1.0` · KSP `2.1.0-1.0.29` |
| **Android SDK** | `compileSdk = 35` (`android-35`), `targetSdk = 35`, `minSdk = 24`, `build-tools 35.0.0` |
| **Firebase / CameraX / QR** | Firebase BoM `34.12.0` (`firebase-auth 24.0.1`, `firebase-firestore 26.2.0`), CameraX `1.4.2`, ML Kit `17.3.0`, ZXing Core `3.5.3` |
| **Comando ejecutado** | `.\gradlew.bat testDebugUnitTest assembleDebug` |

---

## 2. Resumen Ejecutivo de Ejecución

| Suite / Verificación | Alcance | Total | Aprobadas | Fallidas | Tiempo Real | Resultado |
| :--- | :--- | :---: | :---: | :---: | :---: | :---: |
| `ValidatorsAndQrParserTest` | `FormValidator`, `SessionStateMachine`, `QrPayloadParser` (`RN-07`, `RN-14`, `CP-ATT-07`) | `5` | `5` | `0` | `0.01 s` | **APROBADO (100%)** |
| `UseCasesTest` | `CalculateAttendanceStatsUseCase` (`CP-REP-03`), `CreateSessionUseCase`, `UpdateUserByAdminUseCase` (`RN-16`), `RegisterAttendanceUseCase`, `SignInUseCase` | `6` | `6` | `0` | `0.348 s` | **APROBADO (100%)** |
| `ViewModelsTest` | `AuthViewModel` y `LearnerViewModel` (validación local, flujo QR, cálculo personal y limpieza al cerrar sesión) | `2` | `2` | `0` | `0.05 s` | **APROBADO (100%)** |
| Verificación de capa `Domain` (`RNF-11`) | Análisis estático de imports en `domain/` (`android.*`, `com.google.firebase.*`) | `1` | `1` | `0` | `< 1 s` | **`0` violaciones** |
| Compilación APK (`assembleDebug`) | Compilación Kotlin, Hilt KSP, recursos, dexing y empaquetado (`app-debug.apk`, `47,400,691` bytes) | `1` | `1` | `0` | `48 s` | **BUILD SUCCESSFUL** |
| **Total Semana 3** | **Suites JVM Android + Verificación Arquitectónica + Build APK** | **`13` tests + build** | **`100%`** | **`0`** | — | **APROBADO** |

---

## 3. Detalle de Casos Verificados

### 3.1. `ValidatorsAndQrParserTest.kt` (`5/5` aprobados)
1. `validarEmail acepta correos validos y rechaza formatos erroneos` (`0.001 s`) — `CP-AUTH-02`.
2. `validarNombre y validarDocumento cumplen reglas de longitud y formato` (`0.001 s`) — `RN-03`, `RN-14`.
3. `validarSesion verifica fin posterior a inicio y TTL entre 1 y 60 minutos` (`0.0 s`) — `CP-SES-01`, `RN-08`.
4. `SessionStateMachine impide reabrir sesiones cerradas o canceladas` (`0.006 s`) — `CP-SES-03`, `CP-SES-04`, `RN-07`.
5. `QrPayloadParser decodifica QR v1 valido y rechaza QR ajenos o corruptos` (`0.001 s`) — `CP-ATT-07`, `RF-20`.

### 3.2. `UseCasesTest.kt` (`6/6` aprobados)
1. `CP-REP-03 CalculateAttendanceStatsUseCase calcula presentes, ausentes y evita division por cero` (`0.044 s`) — verifica `10` inscritos, `7` presentes, `3` ausentes y `70.0%`, más caso borde `0` inscritos (`porcentaje = null`).
2. `calculateForGroup y calculateForLearner calculan resumen consolidado con filtro de fechas` (`0.007 s`) — `RF-24`, `RF-25`.
3. `RegisterAttendanceUseCase rechaza QR invalido antes de invocar repositorio y delega payload valido` (`0.279 s`) — `RF-21`, `CP-ATT-07`.
4. `CreateSessionUseCase rechaza grupo inactivo e instructor ajeno` (`0.006 s`) — `RN-04`, `RN-06`, `RF-15`.
5. `SignInUseCase normaliza correo antes de autenticar` (`0.005 s`) — `RF-01`.
6. `UpdateUserByAdminUseCase bloquea auto-desactivacion y degradacion de rol Admin (RN-16)` (`0.005 s`) — `CP-USR-02`, `RN-16`.

### 3.3. `ViewModelsTest.kt` (`2/2` aprobados)
1. `AuthViewModel valida campos localmente, autentica usuario y limpia estado al cerrar sesion` (`0.029 s`) — `RF-01`..`RF-03`.
2. `LearnerViewModel observa grupos y sesiones registra asistencia QR y calcula porcentaje personal` (`0.02 s`) — `RF-13`, `RF-21`, `RF-22`, `RF-24`.

---

## 4. Hallazgos de Compatibilidad Detectados y Resueltos

1. **Ajuste de CameraX (`1.7.0 → 1.4.2`):** `:app:checkDebugAarMetadata` detectó que `androidx.camera:*:1.7.0` exige `compileSdk 36` y `AGP 8.9.1+`, incompatibles con el entorno `compileSdk = 35` / `AGP 8.8.2`. Se fijó `camerax = "1.4.2"` en `gradle/libs.versions.toml` y se documentó la desviación técnica en `ADR-003` y `arquitectura-software.md`.
2. **Ajuste de Firebase BoM (`35.2.0 → 34.12.0`):** `firebase-bom:35.2.0` resuelve `firebase-auth:25.0.0` compilado con metadatos Kotlin `2.4.0`, incompatibles con `Kotlin 2.1.0` + `KSP`. Se ajustó a `firebase-bom:34.12.0` (`firebase-auth 24.0.1` / `firebase-firestore 26.2.0`, manteniendo la arquitectura BoM >= 34 sin artefactos `-ktx`).
3. **Resolución explícita de `guava-android` y espejos Maven oficiales:** Se agregó `guava:33.3.1-android` para `ListenableFuture` de `ProcessCameraProvider` y se configuraron en `settings.gradle.kts` los espejos oficiales `maven-central.storage-download.googleapis.com` y `repo1.maven.org` ante respuestas `HTTP 403` de `repo.maven.apache.org` sobre la IP local.

---

## 5. Pendientes para Semana 4

- Pruebas instrumentadas UI Compose y ejecución E2E conectando APK con proyecto Firebase real / emulador en dispositivo o emulador Android (`CP-SCAN-01`/`02`, `CP-QR-01`/`02`, `CP-UI-01`..`03`, `CP-COMP-01`/`02`, `CP-PERF-01`/`02`).
- Cobertura formal JaCoCo `>= 80%` en `Domain`, auditoría de seguridad OWASP/APK, corrección de defectos, manuales finales (`docs/07-manuales/`) y entrega estable `v1.0.0`.
