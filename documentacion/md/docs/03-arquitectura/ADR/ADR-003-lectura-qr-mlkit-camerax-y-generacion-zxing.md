# ADR-003: Lectura QR con CameraX + ML Kit y Generación con ZXing Core

- **Estado:** Aceptada e Implementada *(Semana 3 — `v0.3.0`)*
- **Fecha:** `2026-12-03` *(Revisado `2026-12-07`; Implementado `2026-12-21`)*
- **Alcance:** Subsistema de captura y generación de códigos QR en Android

## 1. Contexto
El perfil `APRENDIZ` requiere leer códigos QR en el aula de forma rápida (`<= 1.5 s`), con enfoque automático, control de linterna y manejo limpio de ciclo de vida de cámara. El perfil `INSTRUCTOR` / `ADMINISTRADOR` requiere generar códigos QR de alto contraste desde un payload JSON v1 sin dependencias pesadas o abandonadas.

## 2. Opciones Evaluadas

| Opción | Ventajas | Desventajas |
| :--- | :--- | :--- |
| **A) CameraX (`1.4.2`) + ML Kit Barcode Scanning (`17.3.0`) para lectura; ZXing Core (`3.5.3`) para generación** | CameraX gestiona automáticamente `Lifecycle` y linterna; ML Kit restringido a `FORMAT_QR_CODE` ofrece decodificación rápida y estable; ZXing Core es puro Java liviano para generar `Bitmap`. | `CameraX 1.4.2` es compatible con `compileSdk = 35` y `AGP 8.8.2` (ajustado desde `1.7.0`, que exige `compileSdk 36` y `AGP 8.9.1+`); `ML Kit 17.3.0` requiere `minSdk >= 23` (cumplido con `minSdk = 24`). |
| **B) `zxing-android-embedded` para lectura y generación** | Implementación rápida todo-en-uno. | Librería heredada acoplada a `Activity`/Camera1 antigua, menos flexible dentro de Jetpack Compose y con menor rendimiento en condiciones de baja luz. |
| **C) ML Kit modelo *unbundled* (descarga dinámica vía Play Services)** | APK ligeramente más pequeño. | Puede fallar en primer uso en aulas sin conexión estable o en dispositivos sin Play Services actualizado. |

## 3. Decisión
1. **Lectura (Aprendiz):** Utilizar **AndroidX CameraX (`1.4.2`)** (`camera-core`, `camera-camera2`, `camera-lifecycle`, `camera-view`, `camera-mlkit-vision`, junto con `guava:33.3.1-android` para `ListenableFuture`) y **Google ML Kit Barcode Scanning (`17.3.0`)** *bundled* restringido exclusivamente a `Barcode.FORMAT_QR_CODE`.
2. **Generación (Instructor/Admin):** Utilizar **ZXing Core (`3.5.3`)** mediante `QRCodeWriter` (`ErrorCorrectionLevel.M`, `CHARACTER_SET = UTF-8`, `MARGIN = 2`) dibujando módulos `#000000` sobre `#FFFFFF`.
3. **Resiliencia:** Cerrar siempre `ImageProxy` tras procesar (`imageProxy.close()`) y pausar el analizador mientras `RegisterAttendanceUseCase` procesa una lectura para evitar disparos duplicados.

## 4. Consecuencias e Impacto
- **Positivas:** Lectura confiable en Compose sin Activities externas, funcionamiento inmediato del modelo de visión sin descargas tardías y compatibilidad verificada con `minSdk = 24` y `jvmTarget = 11`.
- **Riesgos residuales:** Requiere pruebas en dispositivo físico real (`CP-SCAN-01`) ya que los emuladores tienen cámaras virtuales limitadas.
