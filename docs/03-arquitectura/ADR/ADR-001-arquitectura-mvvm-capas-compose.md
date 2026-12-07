# ADR-001: Kotlin + Jetpack Compose + Clean MVVM por Capas

- **Estado:** Aceptada
- **Fecha:** `2026-12-03` *(Revisado `2026-12-07`)*
- **Alcance:** Arquitectura cliente Android (`Presentation`, `Domain`, `Data`)

## 1. Contexto
Se requiere construir desde cero una aplicación móvil Android nativa para control de asistencia educativa mediante QR con 3 roles diferenciados (`ADMINISTRADOR`, `INSTRUCTOR`, `APRENDIZ`), operable como MVP en 4 semanas, con alta verificabilidad de reglas de negocio (cálculo de ausencias, máquina de estados de sesión, parser QR y validadores) y mínima deuda técnica.

## 2. Opciones Evaluadas

| Opción | Ventajas | Desventajas |
| :--- | :--- | :--- |
| **A) Clean Architecture (3 capas) + MVVM + Jetpack Compose** | Separa UI, lógica pura Kotlin (testeable en JVM sin emulador) y Firebase; UI declarativa reactiva con `StateFlow`; facilita trabajo modular por capas. | Mayor número inicial de archivos/interfaces (mappers y contratos de repositorio). |
| **B) MVVM directo sin capa `Domain` + Compose** | Menor boilerplate inicial en CRUD simples. | Acopla los `ViewModel` directamente al SDK de Firebase, impidiendo pruebas unitarias rápidas en JVM sin mocks complejos. |
| **C) Vistas XML tradicionales + Fragments** | Amplio historial legado. | Código repetitivo (`Adapters`, `ViewBinding`), manejo más frágil de estados reactivos y mayor costo de mantenimiento frente a Compose. |

## 3. Decisión
Adoptar la **Opción A**: **Kotlin**, **Jetpack Compose (Material Design 3)**, **Navigation Compose** y **MVVM** estructurado en tres capas estrictas:
1. **`Presentation`:** Pantallas Compose, `NavGraph` con `RoleGuard` y `ViewModels` con `StateFlow<UiState>`.
2. **`Domain`:** Kotlin puro (sin `android.*` ni `com.google.firebase.*`) con entidades, validadores, máquina de estados, casos de uso e interfaces de repositorio.
3. **`Data`:** Implementaciones Firebase, mappers DTO ↔ Dominio y motores QR.

## 4. Consecuencias e Impacto
- **Positivas:** Permite alcanzar `>= 80%` de cobertura unitaria JVM en reglas críticas (`RNF-21`), facilita intercambiar Firebase por *fakes* en tests y alinea responsabilidades bajo principios SOLID (`SRP`, `DIP`).
- **Riesgos y mitigación:** Disciplina para no filtrar tipos de Firebase hacia `Domain` o `Presentation`, verificable mediante revisión de código y pruebas en cada PR hacia `QA`.
