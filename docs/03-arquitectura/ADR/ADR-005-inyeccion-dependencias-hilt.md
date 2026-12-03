# ADR-005: Inyección de Dependencias con Hilt

- **Estado:** Aceptada
- **Fecha:** 2026-12-03
- **Contexto:** Se requiere desacoplar `Presentation`, `Domain` y `Data` y facilitar el reemplazo de repositorios Firebase por implementaciones *fake* durante pruebas unitarias y de integración.
- **Decisión:** Utilizar **Dagger Hilt** (`hilt-android`, `hilt-navigation-compose`) con módulos separados para Firebase, repositorios y casos de uso.
- **Alternativas descartadas:** Service Locator manual (propenso a acoplamiento global y más difícil de aislar en pruebas de UI Compose).
- **Consecuencias:** Curva inicial controlada, compatibilidad estándar con Android Studio/Gradle y pruebas instrumentadas reproducibles.
