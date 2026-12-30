# Manual de Instalación, Configuración y Despliegue — AsistenciaQR (`v1.0.0`)

> **Archivo:** `docs/07-manuales/instalacion-despliegue.md`  
> **Versión:** `1.0.0` · **Seguridad Git (`RN-15`):** Ningún secreto real ni `google-services.json` se versiona en el repositorio.

---

## 1. Requisitos del Entorno de Desarrollo

| Herramienta | Versión Recomendada / Verificada | Uso |
| :--- | :--- | :--- |
| **Java JDK (Android Gradle)** | OpenJDK `17` (verificado `17.0.21.1+2`) | Compilación Android (`Gradle 8.11.1`, `AGP 8.8.2`, `Kotlin 2.1.0`). |
| **Java JDK (Firebase Emulator)** | OpenJDK `21+` (verificado `21.0.13.1+2-LTS`) | Requerido por `firebase-tools 15.0.0` para Firestore Emulator. |
| **Android SDK** | Platform `35`, Build-Tools `35.0.0`, `minSdk 24` | Compilación de APK e instalación ADB. |
| **Node.js / npm** | Node.js `v20+` (verificado `v24.21.0`) | Cloud Functions v2 (TypeScript) y suites de pruebas Firebase. |

---

## 2. Configuración Local del Proyecto Backend (Firebase)

1. Clonar el repositorio y acceder a la carpeta del backend:
   ```powershell
   git clone https://github.com/Fernando1658/AsistenciaQR.git
   Set-Location AsistenciaQR\backend
   Copy-Item .firebaserc.example .firebaserc
   ```
2. Instalar dependencias y compilar funciones TypeScript:
   ```powershell
   Set-Location functions
   npm install
   npm run build
   Set-Location ..\tests
   npm install
   ```
3. Ejecutar las `21` pruebas automatizadas sobre Firebase Local Emulator Suite (`JAVA_HOME` apuntando a JDK 21+):
   ```powershell
   npm test
   ```
4. *(Opcional — demostración interactiva local):* Iniciar emuladores Auth/Firestore y poblar datos semilla (Admin, Instructor, Aprendices, Grupo y Sesión QR):
   ```powershell
   Set-Location ..\tests
   npx firebase emulators:start --project asistenciaqr-mvp-ejemplo --config ..\firebase.json
   # En otra terminal dentro de backend/:
   node scripts\seed-emulator.mjs
   ```

### 2.1. Despliegue a Firebase en la Nube
Tras autenticarse con `firebase login` y configurar el ID real del proyecto en `backend/.firebaserc` (archivo excluido de Git):

- **Plan Spark (gratuito — núcleo funcional completo del MVP):**
  ```powershell
  Set-Location backend
  firebase deploy --only firestore:rules,firestore:indexes
  ```
  - En Firebase Console → **Authentication → Sign-in method**: habilitar proveedor **Email/Password**.
  - Crear el primer usuario Administrador en **Authentication** y su documento espejo en **`users/{uid}`** (con `rol: "ADMINISTRADOR"`, `activo: true`) más **`unique_documents/{documento}`**.
- **Plan Blaze (opcional — con Cloud Functions v2 y App Check en servidor):**
  ```powershell
  firebase deploy --only firestore:rules,firestore:indexes,functions
  ```

---

## 3. Configuración y Compilación de la Aplicación Android

1. Crear `local.properties` en la raíz (ignorado por `.gitignore`) indicando la ruta del SDK Android:
   ```properties
   sdk.dir=C\:\\Users\\<Usuario>\\AppData\\Local\\Android\\Sdk
   ```
2. Para conectar la app a un proyecto Firebase real, descargue `google-services.json` desde Firebase Console (package `com.asistenciaqr.app`, plantilla base en [`config/google-services.example.json`](../../config/google-services.example.json)) y colóquelo en `app/google-services.json` (ignorado automáticamente por `.gitignore`).
   - *Nota:* El módulo [`app/build.gradle.kts`](../../app/build.gradle.kts) aplica el plugin `com.google.gms.google-services` condicionalmente si `app/google-services.json` existe, permitiendo compilar y ejecutar pruebas unitarias en CI/CD sin credenciales comprometidas.
3. Compilar y validar pruebas unitarias, cobertura JaCoCo, Lint y APKs con Gradle Wrapper:
   ```powershell
   .\gradlew.bat testDebugUnitTest jacocoDomainReport lintDebug assembleDebug assembleRelease
   ```
4. Ubicación de artefactos generados:
   - **APK Debug (listo para instalación directa en pruebas):** `app\build\outputs\apk\debug\app-debug.apk`
   - **APK Release sin firmar:** `app\build\outputs\apk\release\app-release-unsigned.apk`
   - **Reporte JaCoCo `Domain`:** `app\build\reports\jacoco\jacocoDomainReport\html\index.html`
   - **Reporte Lint:** `app\build\reports\lint-results-debug.html`

---

## 4. Instalación en Dispositivo Android y Firma de Producción

### 4.1. Instalación de Prueba por USB (ADB) o Descarga Directa
- Active **Opciones de desarrollador → Depuración USB** en un teléfono Android `7.0+` (`API 24+`) o permita instalar aplicaciones desde orígenes desconocidos para instalar `app-debug.apk`:
  ```powershell
  adb install -r app\build\outputs\apk\debug\app-debug.apk
  ```

### 4.2. Recomendaciones Previas a Distribución Productiva (`Play Store`)
1. Generar un keystore privado **fuera del repositorio** (`keytool -genkey -v ...`), firmar la variante `release` mediante variables de entorno (`signingConfigs`), y registrar la huella **SHA-256** en Firebase Console para habilitar **Play Integrity** en Firebase App Check (`DP-03`).
2. Configurar `isMinifyEnabled = true` y `isShrinkResources = true` si se distribuye vía Google Play (`AAB`) después de validar reglas ProGuard/R8 en dispositivo físico.
