# ADR-005: Inyección de Dependencias con Dagger Hilt

- **Estado:** Aceptada
- **Fecha:** `2026-12-03` *(Revisado `2026-12-07`)*
- **Alcance:** Cableado de dependencias entre `Data`, `Domain` y `Presentation`

## 1. Contexto
Con Clean Architecture (`Presentation / Domain / Data`), los `ViewModels` reciben múltiples casos de uso y los casos de uso reciben interfaces de repositorio cuyas implementaciones dependen de Firebase Auth, Cloud Firestore y dispatchers de corrutinas. Además, en las Semanas 3 y 4 se ejecutarán pruebas instrumentadas de UI sustituyendo Firebase real por repositorios *fake*.

## 2. Opciones Evaluadas

| Opción | Ventajas | Desventajas |
| :--- | :--- | :--- |
| **A) Dagger Hilt (`hilt-android` + `hilt-navigation-compose`)** | Estándar oficial de Google para Android/Compose; verificación en tiempo de compilación; soporte nativo para `@HiltViewModel` y `@TestInstallIn` en pruebas. | Requiere plugin KSP/KAPT en Gradle y anotación `@HiltAndroidApp`. |
| **B) Koin** | Sin generación de código en compilación. | Fallos de resolución se detectan en tiempo de ejecución en lugar de compilación. |
| **C) Service Locator / Fábrica manual** | Cero dependencias externas. | Alto acoplamiento global, difícil ciclo de vida por pantalla/NavGraph y reemplazo más frágil en tests UI. |

## 3. Decisión
Adoptar **Dagger Hilt** con tres módulos de enlace en `di/`:
- `FirebaseModule`: provee `FirebaseAuth` y `FirebaseFirestore`.
- `RepositoryModule`: vincula (`@Binds`) interfaces de `Domain` con implementaciones de `Data`.
- `DispatcherModule`: inyecta `CoroutineDispatcher` (`IO`, `Default`, `Main`) para garantizar determinismo en pruebas unitarias.

## 4. Consecuencias e Impacto
- **Positivas:** Desacoplamiento total entre `Presentation` y `Data`, pruebas de integración reproducibles con `@UninstallModules` y código limpio en `ViewModels`.
- **Riesgos y mitigación:** Mantener la capa `Domain` libre de anotaciones pesadas o dependencias Android (solo `@Inject` estándar de `javax.inject`/`jakarta.inject` si aplica, o instanciación vía `@Provides` en `di/`).
