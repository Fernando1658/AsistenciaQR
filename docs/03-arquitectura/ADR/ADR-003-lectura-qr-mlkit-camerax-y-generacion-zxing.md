# ADR-003: Lectura QR con CameraX + ML Kit y Generación con ZXing Core

- **Estado:** Aceptada
- **Fecha:** 2026-12-03
- **Contexto:** La aplicación requiere leer códigos QR en aula (perfil Aprendiz) y generarlos en alta resolución (perfil Instructor/Admin) sin introducir librerías pesadas o abandonadas.
- **Decisión:**
  - **Lectura:** **AndroidX CameraX (`1.4.1`)** con `LifecycleCameraController` y `MlKitAnalyzer` conectado a **Google ML Kit Barcode Scanning (`17.3.0`)** restringido a `Barcode.FORMAT_QR_CODE`.
  - **Generación:** **ZXing Core (`3.5.3`)** usando `QRCodeWriter` (`ErrorCorrectionLevel.M`, `CHARACTER_SET = UTF-8`, `MARGIN = 2`) sin `zxing-android-embedded`.
- **Alternativas descartadas:** `zxing-android-embedded` para escaneo (dependencia heredada basada en Camera1/Activities antiguas); ML Kit unbundled sin garantía en dispositivos sin Play Services actualizado (se evalúa bundled por fiabilidad en aula).
- **Consecuencias:** Escaneo rápido (< 1.5 s), ciclo de vida automático de cámara y mínimo tamaño de dependencias.
