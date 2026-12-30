# Informe Final de Pruebas, Regresión, Seguridad y Entrega — Semana 4 (`v1.0.0`)

> **Archivo:** `docs/05-pruebas/resultados/resultados-semana-4-entrega.md`  
> **Versión:** `1.0.0` (Semana 4 — Regresión Integral Backend + Android + Auditoría de Seguridad + Manuales)  
> **Fecha de ejecución:** `2026-12-29`  
> **Reportes previos relacionados:** [`resultados-semana-2-backend.md`](resultados-semana-2-backend.md) · [`resultados-semana-3-android.md`](resultados-semana-3-android.md)

---

## 1. Resumen Ejecutivo de Calidad y Cierre MVP (`v1.0.0`)

Durante la Semana 4 se ejecutó la **regresión automatizada completa** sobre el Backend Firebase (`backend/`) y la aplicación Android nativa (`app/`), se incorporó la medición de cobertura **JaCoCo** sobre la capa `Domain` (`com/asistenciaqr/app/domain/**`), se validó análisis estático (**Android Lint**), separación arquitectónica (`RNF-11`), auditoría de credenciales y compilación de artefactos **`debug` y `release`**.

| Categoría de Validación | Alcance / Criterio | Resultado Medido | Estado |
| :--- | :--- | :--- | :---: |
| **Regresión Backend (`npm test`)** | Validadores unitarios (`7`), Security Rules (`12`) e integración Auth/Firestore (`2`) | **`21 / 21`** aprobadas (`0` fallos) | **APROBADO** |
| **Pruebas Unitarias JVM Android** | `ValidatorsAndQrParserTest` (`6`), `UseCasesTest` (`6`), `ViewModelsTest` (`3`) | **`15 / 15`** aprobadas (`0` fallos, `0` omitidas) | **APROBADO** |
| **Cobertura JaCoCo capa `Domain`** | Meta `>= 80%` instrucciones (`plan-pruebas.md`) sobre `com/asistenciaqr/app/domain/**` | **`87.48%` instrucciones (`2,607 / 2,980`)**, **`95.9%` líneas (`351 / 366`)**, `81.63%` clases (`40 / 49`) | **SUPERADO** |
| **Análisis estático Android Lint** | `.\gradlew.bat lintDebug` (`0` errores bloqueantes) | **`0` errores** · `64` advertencias no bloqueantes | **APROBADO** |
| **Pureza arquitectónica `Domain` (`RNF-11`)** | `git grep` sin `android.*`, `androidx.*`, `com.google.firebase.*`, `mlkit`, `zxing` | **`0` importaciones prohibidas** | **APROBADO** |
| **Auditoría de secretos y seguridad** | Escaneo Git (`google-services.json`, `.firebaserc`, keystores, claves API/PEM) + `allowBackup="false"` | **`0` credenciales filtradas** · `allow delete: if false` en `attendances`/`audit_logs` | **APROBADO** |
| **Empaquetado Android (`debug` & `release`)** | `assembleDebug` + `assembleRelease` con variante `AppCheckInstaller` separada | `app-debug.apk` (**`47,437,560` bytes**) · `app-release-unsigned.apk` (**`39,663,355` bytes**) | **BUILD SUCCESSFUL** |
| **Pruebas en dispositivo físico con cámara** | `CP-SCAN-01`, `CP-UI-01`, `CP-COMP-01`, `CP-PERF-01/02` | **No ejecutado por ausencia de hardware (`adb devices` vacío y `0` AVDs locales)** | **CHECKLIST DOCUMENTADO** |

> **Nota de honestidad técnica:** Ninguna prueba dependiente de hardware físico (cámara real en aula, Accessibility Scanner interactivo o perfilado cronometrado en dispositivo API 24/30/35) se reporta como ejecutada sin dispositivo real; todas quedan formalmente documentadas en la Sección 7 como lista de verificación en campo lista para correr tras instalar el APK.

---

## 2. Regresión Automatizada del Backend (`backend/`)

- **Entorno verificado:** OpenJDK `21.0.13.1+2`, `firebase-tools 15.0.0`, Auth Emulator (`:9099`), Firestore Emulator (`:8080`).
- **Comando ejecutado en `backend/tests/`:** `npm test` (salida `0`).

| Archivo de Suite | Pruebas Ejecutadas | Aprobadas | Fallidas | Tiempo Medido |
| :--- | :---: | :---: | :---: | :---: |
| `validators.unit.test.mjs` | `7` | `7` | `0` | `1,395.89 ms` |
| `firestore.rules.test.mjs` + `backend.services.test.mjs` (`--test-concurrency=1`) | `14` | `14` | `0` | `29,844.55 ms` |
| **Total Backend Semana 4** | **`21`** | **`21`** | **`0`** | — |

---

## 3. Pruebas Unitarias Android JVM y Cobertura JaCoCo (`app/`)

- **Entorno verificado:** OpenJDK `17.0.21.1+2`, Gradle Wrapper `8.11.1`, AGP `8.8.2`, Kotlin `2.1.0`, JaCoCo `0.8.12`.
- **Comando ejecutado en raíz:** `.\gradlew.bat testDebugUnitTest jacocoDomainReport lintDebug assembleDebug assembleRelease`.

### 3.1. Resultados Exactos JUnit (`15 / 15` aprobados)

1. **`com.asistenciaqr.app.domain.ValidatorsAndQrParserTest`** (`6 / 6` aprobadas — `0.016 s`):
   - `validarEmail acepta correos validos y rechaza formatos erroneos` (`0.002 s`)
   - `validarPassword, validarNombre, validarDocumento, validarCodigoGrupo y textos opcionales` (`0.008 s`)
   - `validarSesion verifica fin posterior a inicio y TTL entre 1 y 60 minutos` (`0.0 s`)
   - `SessionStateMachine impide reabrir sesiones cerradas o canceladas` (`0.0 s`)
   - `QrPayloadParser decodifica QR v1 valido y rechaza QR ajenos o corruptos` (`0.005 s`)
   - `modelos de dominio evaluan vigencia QR, pertenencia e inactivacion correctamente` (`0.001 s`)
2. **`com.asistenciaqr.app.domain.UseCasesTest`** (`6 / 6` aprobadas — `4.35 s`):
   - `CP-REP-03 CalculateAttendanceStatsUseCase calcula presentes, ausentes y evita division por cero` (`0.094 s`)
   - `calculateForGroup y calculateForLearner calculan resumen consolidado con filtro de fechas y grupos` (`1.31 s`)
   - `AuthUseCases validan entradas, normalizan correo, actualizan perfil y cierran sesion` (`0.05 s`)
   - `UserAndGroupUseCases validan formularios, RN-16, normalizacion y matriculas` (`2.577 s`)
   - `SessionAndQrUseCases validan transiciones, grupo activo, permisos y regeneracion QR` (`0.151 s`)
   - `RegisterAttendanceUseCase rechaza QR invalido antes de invocar repositorio y delega payload valido` (`0.158 s`)
3. **`com.asistenciaqr.app.presentation.ViewModelsTest`** (`3 / 3` aprobadas — `0.39 s`):
   - `AuthViewModel valida campos localmente, autentica usuario y limpia estado al cerrar sesion` (`0.163 s`)
   - `LearnerViewModel observa grupos y sesiones registra asistencia QR y calcula porcentaje personal` (`0.079 s`)
   - `InstructorViewModel y AdminViewModel gestionan sesiones, reportes, usuarios y grupos` (`0.147 s`)

### 3.2. Cobertura JaCoCo de la Capa `Domain` (`jacocoDomainReport`)

| Métrica JaCoCo (`com/asistenciaqr/app/domain/**`) | Cubierto | Total | Porcentaje | Meta (`plan-pruebas.md`) |
| :--- | :---: | :---: | :---: | :---: |
| **Instrucciones (`INSTRUCTION`)** | `2,607` | `2,980` | **`87.48%`** | `>= 80%` (**Cumplido**) |
| **Líneas (`LINE`)** | `351` | `366` | **`95.90%`** | Referencia |
| **Clases (`CLASS`)** | `40` | `49` | **`81.63%`** | Referencia |
| **Ramas (`BRANCH`)** | `208` | `269` | **`77.32%`** | Referencia |
| **Métodos (`METHOD`)** | `121` | `174` | **`69.54%`** | Referencia |
| **Complejidad (`COMPLEXITY`)** | `198` | `309` | **`64.08%`** | Referencia |

---

## 4. Defectos Detectados y Corregidos en Semana 4

| ID | Severidad | Descripción del Defecto Detectado | Causa Raíz | Solución Aplicada y Validación |
| :---: | :---: | :--- | :--- | :--- |
| **`DEF-S4-01`** | **Alta** *(Bloqueaba `assembleRelease`)* | `:app:compileReleaseKotlin` fallaba con `Unresolved reference 'DebugAppCheckProviderFactory'`. | [`AsistenciaQrApp.kt`](../../../app/src/main/java/com/asistenciaqr/app/AsistenciaQrApp.kt) importaba directamente `DebugAppCheckProviderFactory`, cuya dependencia (`firebase-appcheck-debug`) está declarada como `debugImplementation` en [`app/build.gradle.kts`](../../../app/build.gradle.kts). | Se extrajo `AppCheckInstaller` en variantes de compilación separadas: [`src/debug/.../AppCheckInstaller.kt`](../../../app/src/debug/java/com/asistenciaqr/app/AppCheckInstaller.kt) (`DebugAppCheckProviderFactory`) y [`src/release/.../AppCheckInstaller.kt`](../../../app/src/release/java/com/asistenciaqr/app/AppCheckInstaller.kt) (`PlayIntegrityAppCheckProviderFactory`), verificando compilación limpia de `assembleDebug` y `assembleRelease`. |

---

## 5. Verificación de Seguridad, Privacidad y Compilación (`OWASP MASVS`)

1. **Control estático de secretos en Git:** `git ls-files` confirmó únicamente la plantilla [`backend/.firebaserc.example`](../../../backend/.firebaserc.example); `0` archivos `google-services.json`, `.firebaserc`, `local.properties`, `.jks`/`.keystore`, `.apk` o `.env` rastreados. Escaneo `git grep` sobre claves Google (`AIza...`), claves privadas (`BEGIN PRIVATE KEY`), tokens GitHub (`ghp_...`) y AWS (`AKIA...`) arrojó **`0` coincidencias**.
2. **Manifiesto y superficie Android (`AndroidManifest.xml`):** `android:allowBackup="false"`, permiso `android.hardware.camera` (`required="false"`) y `android.permission.CAMERA` solicitado *just-in-time* en `P-12`.
3. **Reglas del servidor (`backend/firestore.rules`):** `allow delete: if false` en `users`, `groups`, `enrollments`, `sessions`, `attendances` y `audit_logs`; validación estricta de ID determinista `{sessionId}_{uid}`, vigencia `request.time <= session.qrExpiresAt`, estado `ACTIVA`, rol activo y protección anti-autobloqueo `RN-16`.
4. **Lint (`lint-results-debug.xml`):** **`0` errores** (`64` advertencias de versión/íconos no bloqueantes).

---

## 6. Artefactos Generados (`v1.0.0`, `versionCode = 1`, `versionName = "1.0.0"`)

| Artefacto | Ruta Local (`app/build/outputs/apk/...`) | Tamaño Verificado | Notas |
| :--- | :--- | :---: | :--- |
| **APK Debug (pruebas QA)** | `app/build/outputs/apk/debug/app-debug.apk` | `47,437,560` bytes | Firmado con debug keystore; usa `DebugAppCheckProviderFactory`. |
| **APK Release (base entrega)** | `app/build/outputs/apk/release/app-release-unsigned.apk` | `39,663,355` bytes | Usa `PlayIntegrityAppCheckProviderFactory`; requiere firma con keystore institucional/Google Play antes de distribución masiva. |

---

## 7. Checklist de Verificación en Dispositivo Físico (Pendiente de Hardware Real)

Al momento del cierre no hubo dispositivos físicos ni AVDs conectados (`adb.exe devices` vacío). Antes de liberar a producción en un aula real se debe ejecutar con un dispositivo Android `API 24+` e IDE/Firebase real conectado:

- [ ] Instalar `app-debug.apk` (`adb install app/build/outputs/apk/debug/app-debug.apk`) con `app/google-services.json` real configurado.
- [ ] **`CP-SCAN-01` / `CP-SCAN-02`:** Conceder y denegar permiso `CAMERA`, verificar botón *Abrir Ajustes*, linterna en aula con baja luz y lectura de QR proyectado (`<= 1.5 s` para `CP-PERF-01`).
- [ ] **`CP-ATT-01`..`CP-ATT-07` E2E en vivo:** Confirmar registro real en Firebase, bloqueo visual/servidor de QR expirado, regenerado y duplicado (`CP-PERF-02` `<= 3.0 s` en red estable).
- [ ] **`CP-COMP-01` / `CP-COMP-02` / `CP-UI-01`:** Comprobar rotación, `fontScale = 1.3x` con teclado abierto y revisión con Google Accessibility Scanner en `P-01`–`P-14`.
