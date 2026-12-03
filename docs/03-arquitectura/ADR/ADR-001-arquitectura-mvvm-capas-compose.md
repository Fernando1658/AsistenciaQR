# ADR-001: Kotlin + Jetpack Compose + Clean MVVM por Capas

- **Estado:** Aceptada
- **Fecha:** 2026-12-03
- **Contexto:** Se requiere construir desde cero una app Android nativa mantenible, escalable y comprobable en 4 semanas.
- **Decisión:** Adoptar **Kotlin**, **Jetpack Compose (Material 3)**, **Navigation Compose** y **MVVM** estructurado en tres capas: `Presentation`, `Domain` (Kotlin puro sin dependencias de Android/Firebase) y `Data`.
- **Alternativas descartadas:** XML + Fragments (mayor código repetitivo y menor agilidad para estados reactivos); MVVM sin capa `Domain` (acopla ViewModels directamente a Firebase SDK dificultando pruebas unitarias puras).
- **Consecuencias:** Permite probar validadores, cálculos de ausencias y casos de uso directamente en JVM sin emulador, manteniendo una UI declarativa moderna.
