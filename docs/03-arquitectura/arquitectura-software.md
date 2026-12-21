# Documento de Arquitectura de Software — AsistenciaQR

> **Archivo:** `docs/03-arquitectura/arquitectura-software.md`  
> **Versión:** `0.3.0` (Semana 3 — Implementación Android Clean MVVM + Compose + Firebase Integrados)  
> **Diagramas editables:** [`diagramas/arquitectura-componentes.drawio`](diagramas/arquitectura-componentes.drawio) · [`diagramas/diagrama-despliegue.drawio`](diagramas/diagrama-despliegue.drawio) · **Detalle Backend:** [`servicios-backend.md`](servicios-backend.md)

---

## 1. Visión Arquitectónica General

**AsistenciaQR** sigue una arquitectura móvil **Clean Architecture + MVVM** dividida en tres capas desacopladas (`Presentation`, `Domain`, `Data`) conectadas a **Firebase BaaS**. El objetivo es aislar la lógica de negocio del framework Android y de los detalles de Firebase para facilitar pruebas unitarias puras, mantenibilidad y evolución ordenada en 4 semanas.

```mermaid
flowchart TB
    subgraph PRES["Capa Presentation (Kotlin + Jetpack Compose + Material 3)"]
        UI["Screens & Components<br/>(Admin / Instructor / Aprendiz / Perfil)"]
        NAV["Navigation Compose + RoleGuard"]
        VM["ViewModels + StateFlow&lt;UiState&gt;"]
        UI --> VM
        UI --> NAV
    end

    subgraph DOM["Capa Domain (Kotlin puro - Sin android.* ni firebase.*)"]
        UC["UseCases<br/>(Auth, Grupos, Sesiones, QR, Asistencia, Reportes)"]
        VAL["Validators & Parsers<br/>(FormValidator, SessionStateMachine, QrPayloadParser)"]
        ENT["Entidades & DomainResult / AppError"]
        IF["Contratos de Repositorios (Interfaces)"]
        UC --> VAL
        UC --> ENT
        UC --> IF
    end

    subgraph DATA["Capa Data (Implementación Firebase & QR)"]
        REPO["Repositories Impl"]
        DS["Remote DataSources (Firebase Auth / Firestore)"]
        MAP["Mappers (DocumentSnapshot ↔ Domain)"]
        QR["QR Engine (CameraX + ML Kit / ZXing Core)"]
        REPO --> DS
        REPO --> MAP
    end

    subgraph FB["Firebase BaaS (Google Cloud)"]
        AUTH["Firebase Authentication"]
        FS["Cloud Firestore + Security Rules"]
        CF["Cloud Functions v2 (12 Callable Services - DP-01/DP-02)"]
        AC["App Check Configurable (Play Integrity / Debug - DP-03)"]
    end

    VM --> UC
    REPO -.->|"implements"| IF
    DS <-->|"HTTPS / TLS"| AUTH
    DS <-->|"HTTPS / gRPC"| FS
    DS -.-> CF
    AC -.-> FS
```

---

## 2. Responsabilidades y Comunicación entre Capas

### 2.1. Capa de Presentación (`presentation/`)
- Contiene pantallas Jetpack Compose organizadas por módulo (`auth`, `profile`, `admin`, `instructor`, `learner`), componentes reutilizables (`components/`), `NavGraph` tipado con `RoleGuard` y `ViewModels`.
- Expone estados inmutables mediante `StateFlow<UiState>` (`Loading`, `Success`, `Empty`, `Error`) y `SharedFlow` para eventos únicos (navegación, Snackbar).
- **`RoleGuard` y cierre de sesión:** Al autenticar o reabrir la app, consulta el perfil `users/{uid}` antes de habilitar rutas protegidas. Al cerrar sesión (`RF-03`), cancela todos los `Flow`/listeners activos de Firestore, llama a `FirebaseAuth.signOut()` y limpia completamente el *back stack* (`popUpTo(0) { inclusive = true }`).
- **Restricción estricta:** No importa `com.google.firebase.*` ni implementa reglas de negocio.

### 2.2. Capa de Dominio (`domain/`)
- Contiene entidades puras (`Usuario`, `Grupo`, `Inscripcion`, `SesionFormacion`, `Asistencia`, `QrPayload`, `ReporteAsistencia`), enumeraciones (`RolUsuario`, `EstadoGrupo`, `EstadoInscripcion`, `EstadoSesion`), contratos de repositorios, validadores (`FormValidator`, `SessionStateMachine`, `QrPayloadParser`) y casos de uso (`RegisterAttendanceUseCase`, `CalculateAttendanceStatsUseCase`, etc.).
- **Restricción estricta:** Sin dependencias de `android.*` ni de Firebase SDK (`RNF-11`), permitiendo pruebas unitarias JVM puras con cobertura >= 80% (`RNF-21`).

### 2.3. Capa de Datos (`data/`)
- Implementa las interfaces de `Domain` conectándose a Firebase Authentication y Cloud Firestore (`RemoteDataSource`), mapeando documentos hacia modelos de dominio y traduciendo excepciones técnicas (`FirebaseFirestoreException`, `FirebaseAuthException`, `IOException`) hacia `AppError` tipado:
  - `AppError.NetworkUnavailable`
  - `AppError.AccountDisabled`
  - `AppError.PermissionDenied`
  - `AppError.InvalidQrPayload`
  - `AppError.QrExpiredOrReplaced`
  - `AppError.SessionNotActive`
  - `AppError.NotEnrolled`
  - `AppError.DuplicateAttendance`
  - `AppError.ConflictUniqueField` (`documento` o `codigoFicha` duplicado)

### 2.4. Flujo Extremo a Extremo (Ejemplo: Registro de Asistencia QR)
1. **UI (`QrScannerScreen`):** CameraX + `MlKitAnalyzer` (`FORMAT_QR_CODE`) captura el texto QR y pausa lecturas adicionales.
2. **ViewModel (`QrScannerViewModel`):** Pasa el texto crudo a `RegisterAttendanceUseCase` y emite `UiState.Loading`.
3. **Domain (`QrPayloadParser` + `RegisterAttendanceUseCase`):** Valida el esquema JSON v1 localmente; si falla, retorna `AppError.InvalidQrPayload` sin consumir red. Si es válido, invoca `AttendanceRepository.registerAttendance(payload)`.
4. **Data (`AttendanceRepositoryImpl`):** Verifica sesión/estado actual y ejecuta escritura directa contra servidor (`attendances/{sessionId}_{uid}` con `FieldValue.serverTimestamp()`), sin confiar en caché offline (`RNF-24`).
5. **Firebase Security Rules:** Evalúa `auth.uid`, `activo == true`, `rol == "APRENDIZ"`, `session.estado == "ACTIVA"`, `qrTokenUsado == session.qrToken`, `request.time <= session.qrExpiresAt`, `enrollment.estado == "ACTIVA"` y `!exists(...)`.
6. **Retorno a UI:** Traduce éxito a pantalla verde `#258d19` o `PERMISSION_DENIED`/código específico a mensaje comprensible en español.

---

## 3. Estructura de Paquetes Planificada (`com.asistenciaqr.app`)

```text
com.asistenciaqr.app/
├── AsistenciaQrApp.kt               # @HiltAndroidApp
├── MainActivity.kt                  # Host Compose + Navigation
├── di/                              # Módulos Hilt (Firebase, Repositories, Dispatchers)
├── presentation/
│   ├── theme/                       # Material 3 (Admin #1E3A8A, Instructor #1D4ED8, Aprendiz #258d19)
│   ├── navigation/                  # Rutas tipadas y RoleGuard
│   ├── components/                  # TopBars, StatusBadges, Empty/Error/LoadingStates, ConfirmDialogs
│   ├── auth/                        # LoginScreen, ForgotPasswordScreen, AuthViewModel
│   ├── profile/                     # ProfileScreen (P-14), ProfileViewModel
│   ├── admin/                       # Dashboard, Users, Instructors, Learners, Groups, Records & Audit
│   ├── instructor/                  # InstructorHome, Sessions, QrDisplayScreen, Reports
│   └── learner/                     # LearnerHome, QrScannerScreen, AttendanceResult, History
├── domain/
│   ├── model/                       # Entidades de dominio puras
│   ├── repository/                  # Interfaces de repositorio
│   ├── usecase/                     # Casos de uso por módulo
│   ├── validator/                   # Validadores de formularios, SessionStateMachine y QrPayloadParser
│   └── result/                      # DomainResult<T> y AppError
└── data/
    ├── remote/                      # FirebaseAuthDataSource, FirestoreDataSource
    ├── mapper/                      # Conversores DocumentSnapshot <-> Domain
    ├── repository/                  # Implementaciones concretas (con batching whereIn <= 30)
    └── qr/                          # QrGenerator (ZXing Core) y QrAnalyzer (CameraX + ML Kit)
```

---

## 4. Seguridad de la Arquitectura y Reglas Conceptuales en Firestore

### 4.1. Matriz Conceptual de Seguridad por Colección (Implementación Semana 2)

| Colección | Lectura (`read`) | Creación (`create`) | Actualización (`update`) | Eliminación (`delete`) |
| :--- | :--- | :--- | :--- | :--- |
| `users/{uid}` | Propia (`auth.uid == uid`), `ADMINISTRADOR`, o `INSTRUCTOR` sobre aprendices de sus grupos | `ADMINISTRADOR` activo (o flujo controlado `DP-01`) | `ADMINISTRADOR` (sin auto-desactivarse `RN-16`) o dueño solo de `nombreCompleto` (nunca `rol` ni `activo`) | `false` (`RN-17` desactivación lógica) |
| `unique_documents/{doc}` | Autenticados (existencia) / Admin | `ADMINISTRADOR` cuando `!exists(...)` | `false` (o solo Admin al cambiar documento en batch) | Solo Admin al liberar documento en batch |
| `groups/{groupId}` | `ADMINISTRADOR`; `INSTRUCTOR` si `uid in instructorUids`; `APRENDIZ` si inscrito activo | `ADMINISTRADOR` activo | `ADMINISTRADOR` activo | `false` (`RN-06` inactivación lógica) |
| `group_codes/{codigo}` | Autenticados / Admin | `ADMINISTRADOR` cuando `!exists(...)` | `false` | Solo Admin al renombrar código en batch |
| `enrollments/{g}_{u}` | `ADMINISTRADOR`, `INSTRUCTOR` del grupo `g`, o `APRENDIZ` si `aprendizUid == auth.uid` | `ADMINISTRADOR` activo | `ADMINISTRADOR` activo (`ACTIVA` ↔ `INACTIVA`) | `false` |
| `sessions/{sessionId}` | `ADMINISTRADOR`, `INSTRUCTOR` del grupo, o `APRENDIZ` inscrito activo | `ADMINISTRADOR` o `INSTRUCTOR` en `group.instructorUids` con grupo `ACTIVO` | `ADMINISTRADOR` o `INSTRUCTOR` del grupo respetando transiciones `RN-07` | `false` |
| `attendances/{s}_{u}` | `ADMINISTRADOR`, `INSTRUCTOR` del grupo `groupId`, o `APRENDIZ` solo si `aprendizUid == auth.uid` (`RNF-18`) | `APRENDIZ` activo si `aprendizUid == auth.uid`, sesión `ACTIVA`, token exacto, `request.time <= qrExpiresAt`, inscripción `ACTIVA` y `!exists` | `false` (`RN-12` inmutable para aprendices) | `false` |
| `audit_logs/{logId}` | Solo `ADMINISTRADOR` activo | `ADMINISTRADOR` o `INSTRUCTOR` activo con `actorUid == auth.uid` y `creadoEn == request.time` | `false` (`RN-12`) | `false` (`RN-12`) |

### 4.2. Limitación inherente del QR ante suplantación
Un código QR proyectado puede ser fotografiado y enviado a distancia dentro de la ventana de vigencia. **AsistenciaQR** no afirma que el QR pruebe presencia física por sí solo; mitiga el riesgo mediante: TTL corto (defecto `5` min, mínimo `1` min), rotación manual instantánea de `qrToken`, clave única `{sessionId}_{aprendizUid}` vinculada a `request.auth.uid`, conteo nominal en vivo para el instructor en aula y evaluación de Firebase App Check (`DP-03`, `ADR-004`).

---

## 5. Compatibilidad Técnica de Dependencias (Verificada para Semanas 2–3)

| Componente | Versión de Referencia | Requisitos de Compatibilidad Verificados |
| :--- | :--- | :--- |
| **Android SDK / Gradle** | `minSdk = 24`, `targetSdk = 35`, `compileSdk = 35`, `jvmTarget = 11` | Compilado y verificado con Gradle Wrapper `8.11.1`, AGP `8.8.2` y Kotlin `2.1.0`. |
| **Firebase Android BoM** | `34.12.0` (`firebase-auth 24.0.1`, `firebase-firestore 26.2.0`, `appcheck`) | Ajustado desde `35.2.0` por compatibilidad de metadatos Kotlin (`2.1.0` + KSP); sin artefactos `-ktx`. |
| **AndroidX CameraX** | `1.4.2` (`camera-core`, `camera2`, `lifecycle`, `view`, `mlkit-vision`) | Ajustado desde `1.7.0` al verificar que `1.7.0` exige `compileSdk 36` y `AGP 8.9.1+`; requiere `guava:33.3.1-android` para `ListenableFuture`. |
| **Google ML Kit Barcode** | `17.3.0` (`com.google.mlkit:barcode-scanning`) | Modelo *bundled* para funcionamiento inmediato en aula sin descarga tardía; restringido a `FORMAT_QR_CODE`. |
| **ZXing Core** | `3.5.3` (`com.google.zxing:core`) | Motor Java puro liviano para generación determinista de QR sin depender de `zxing-android-embedded`. |
| **Dagger Hilt** | Hilt Android + `hilt-navigation-compose` | Compatible con Jetpack Compose Navigation y reemplazo por *fakes* en pruebas instrumentadas (`ADR-005`). |

---

## 6. Registros de Decisiones Arquitectónicas (ADR)

| ADR | Decisión | Estado |
| :---: | :--- | :---: |
| [`ADR-001`](ADR/ADR-001-arquitectura-mvvm-capas-compose.md) | Kotlin + Jetpack Compose + Clean MVVM (`Presentation / Domain / Data`) | Aceptada |
| [`ADR-002`](ADR/ADR-002-firebase-auth-firestore-functions-appcheck.md) | Firebase Auth + Cloud Firestore + Rules + cierre dual Spark/Blaze de Functions y App Check | Aceptada e Implementada |
| [`ADR-003`](ADR/ADR-003-lectura-qr-mlkit-camerax-y-generacion-zxing.md) | CameraX + ML Kit (`FORMAT_QR_CODE`) para lectura y ZXing Core para generación | Aceptada |
| [`ADR-004`](ADR/ADR-004-modelo-tres-roles-y-limites-anti-suplantacion-qr.md) | Modelo RBAC de 3 roles y mitigaciones anti-suplantación QR | Aceptada |
| [`ADR-005`](ADR/ADR-005-inyeccion-dependencias-hilt.md) | Inyección de dependencias con Hilt | Aceptada |
