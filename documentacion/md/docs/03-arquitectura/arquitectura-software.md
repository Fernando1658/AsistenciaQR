# Documento de Arquitectura de Software — AsistenciaQR

> **Archivo:** `docs/03-arquitectura/arquitectura-software.md`  
> **Versión:** `0.1.0` (Semana 1 — Arquitectura)  
> **Diagramas editables:** [`diagramas/arquitectura-componentes.drawio`](../../../../docs/03-arquitectura/diagramas/arquitectura-componentes.drawio) · [`diagramas/diagrama-despliegue.drawio`](../../../../docs/03-arquitectura/diagramas/diagrama-despliegue.drawio)

---

## 1. Visión Arquitectónica General

**AsistenciaQR** sigue una arquitectura móvil **Clean Architecture + MVVM** dividida en tres capas desacopladas (`Presentation`, `Domain`, `Data`) conectadas a **Firebase BaaS**. El objetivo es aislar la lógica de negocio del framework Android y de los detalles de Firebase para facilitar pruebas unitarias puras, mantenibilidad y evolución ordenada.

```mermaid
flowchart TB
    subgraph PRES["Capa Presentation (Kotlin + Jetpack Compose + Material 3)"]
        UI["Screens & Components<br/>(Admin / Instructor / Aprendiz)"]
        NAV["Navigation Compose + Role Guard"]
        VM["ViewModels + StateFlow&lt;UiState&gt;"]
        UI --> VM
        UI --> NAV
    end

    subgraph DOM["Capa Domain (Kotlin puro - Sin android.* ni firebase.*)"]
        UC["UseCases<br/>(Auth, Grupos, Sesiones, QR, Asistencia, Reportes)"]
        VAL["Validators & Parsers<br/>(FormValidator, QrPayloadParser)"]
        ENT["Entidades & DomainResult / AppError"]
        IF["Contratos de Repositorios (Interfaces)"]
        UC --> VAL
        UC --> ENT
        UC --> IF
    end

    subgraph DATA["Capa Data (Implementación Firebase & QR)"]
        REPO["Repositories Impl"]
        DS["Remote DataSources (Firebase Auth / Firestore)"]
        MAP["Mappers (DTO ↔ Domain)"]
        QR["QR Util (CameraX + ML Kit / ZXing Core)"]
        REPO --> DS
        REPO --> MAP
    end

    subgraph FB["Firebase BaaS (Google Cloud)"]
        AUTH["Firebase Authentication"]
        FS["Cloud Firestore + Security Rules"]
        CF["Cloud Functions (Evaluada en ADR-002)"]
        AC["App Check (Evaluado en ADR-002)"]
    end

    VM --> UC
    REPO -.->|"implements"| IF
    DS <-->|"HTTPS / TLS"| AUTH
    DS <-->|"HTTPS / gRPC"| FS
    DS -.-> CF
    AC -.-> FS
```

---

## 2. Responsabilidades por Capa

### 2.1. Capa de Presentación (`presentation/`)
- Contiene pantallas Jetpack Compose organizadas por rol (`auth`, `admin`, `instructor`, `learner`), componentes reutilizables, `NavGraph` tipado con guardia de rol y `ViewModels`.
- Expone estados inmutables mediante `StateFlow<UiState>` (`Loading`, `Success`, `Error`, `Empty`) y eventos únicos de navegación/mensajes.
- **Restricción estricta:** No importa `FirebaseAuth` ni `FirebaseFirestore` ni implementa reglas de negocio.

### 2.2. Capa de Dominio (`domain/`)
- Contiene entidades puras (`Usuario`, `Grupo`, `Inscripcion`, `SesionFormacion`, `Asistencia`, `QrPayload`, `ReporteAsistencia`), enumeraciones (`RolUsuario`, `EstadoSesion`, `EstadoGrupo`), contratos de repositorios, validadores (`FormValidator`, `QrPayloadParser`) y casos de uso (`RegisterAttendanceUseCase`, `CalculateAttendanceStatsUseCase`, etc.).
- **Restricción estricta:** Módulo o paquete Kotlin puro sin dependencias de Android ni Firebase SDK; 100% verificable en pruebas unitarias JVM.

### 2.3. Capa de Datos (`data/`)
- Implementa las interfaces de `Domain` conectándose a Firebase Authentication y Cloud Firestore (`RemoteDataSource`), mapeando documentos hacia modelos de dominio y traduciendo excepciones técnicas (`FirebaseFirestoreException`, `FirebaseAuthException`, errores de red) hacia `AppError` tipado (`NetworkUnavailable`, `PermissionDenied`, `SessionClosed`, `QrExpired`, `DuplicateAttendance`, `NotEnrolled`).

---

## 3. Estructura de Paquetes Planificada (`com.asistenciaqr.app`)

```text
com.asistenciaqr.app/
├── AsistenciaQrApp.kt               # @HiltAndroidApp
├── MainActivity.kt                  # Host Compose + Navigation
├── di/                              # Módulos Hilt (Firebase, Repositories, Dispatchers)
├── presentation/
│   ├── theme/                       # Material 3 (paletas Admin, Instructor, Aprendiz #258d19)
│   ├── navigation/                  # Rutas tipadas y RoleGuard
│   ├── components/                  # TopBars, Cards, ErrorBanners, ConfirmDialogs
│   ├── auth/                        # LoginScreen, ForgotPasswordScreen, AuthViewModel
│   ├── profile/                     # ProfileScreen, ProfileViewModel
│   ├── admin/                       # Dashboard, Users, Instructors, Learners, Groups, Audit
│   ├── instructor/                  # InstructorHome, Sessions, QrDisplayScreen, Reports
│   └── learner/                     # LearnerHome, QrScannerScreen, AttendanceResult, History
├── domain/
│   ├── model/                       # Entidades de dominio puras
│   ├── repository/                  # Interfaces de repositorio
│   ├── usecase/                     # Casos de uso por módulo
│   ├── validator/                   # Validadores de formularios y parser QR v1
│   └── result/                      # DomainResult<T> y AppError
└── data/
    ├── remote/                      # FirebaseAuthDataSource, FirestoreDataSource
    ├── mapper/                      # Conversores DocumentSnapshot <-> Domain
    ├── repository/                  # Implementaciones concretas
    └── qr/                          # QrGenerator (ZXing Core) y QrAnalyzer (CameraX + ML Kit)
```

---

## 4. Aplicación de Principios Arquitectónicos

- **SRP (Responsabilidad Única):** Cada ViewModel coordina una pantalla o flujo; cada caso de uso ejecuta una regla de negocio concreta.
- **DIP (Inversión de Dependencias):** `Presentation` y `Domain` dependen de interfaces de repositorio, jamás de implementaciones de Firebase.
- **OCP / LSP:** Manejo uniforme de resultados con `sealed interface DomainResult<out T>` y `sealed interface AppError`.
- **Inyección de Dependencias (Hilt):** Facilita sustituir repositorios reales por *fakes* en pruebas de integración y UI (ver [`ADR-005`](ADR/ADR-005-inyeccion-dependencias-hilt.md)).
- **Manejo centralizado de errores:** Un *mapper* único de errores traduce fallos de red, timeouts, permisos y validaciones en mensajes claros para la UI.

---

## 5. Seguridad de la Arquitectura y Limitaciones del QR

1. **Autorización en servidor (*Never Trust the Client*):** Todo control de rol (`ADMINISTRADOR`, `INSTRUCTOR`, `APRENDIZ`), estado `activo`, pertenencia al grupo, vigencia temporal (`request.time <= qrExpiresAt`) y unicidad (`!exists`) se aplica en **Firestore Security Rules** (y en Cloud Functions cuando aplique).
2. **Presupuesto de consultas en Security Rules:** La escritura de asistencia consume **4 lecturas** (`users`, `sessions`, `enrollments`, `!exists(attendances)`), bien por debajo del límite oficial de Cloud Firestore de **10 llamadas `get()`/`exists()`** por petición.
3. **Limitación inherente del QR ante suplantación:** Un QR visible puede ser fotografiado y compartido a distancia dentro de la ventana de vigencia. Se mitiga mediante TTL corto (defecto 5 min, mínimo 1 min), regeneración instantánea del `qrToken`, restricción por cuenta autenticada única en el grupo, monitoreo en vivo en el aula por el instructor y evaluación de Firebase App Check (ver [`ADR-004`](ADR/ADR-004-modelo-tres-roles-y-limites-anti-suplantacion-qr.md)).

---

## 6. Registros de Decisiones Arquitectónicas (ADR)

| ADR | Decisión | Estado |
| :---: | :--- | :---: |
| [`ADR-001`](ADR/ADR-001-arquitectura-mvvm-capas-compose.md) | Kotlin + Jetpack Compose + Clean MVVM (`Presentation / Domain / Data`) | Aceptada |
| [`ADR-002`](ADR/ADR-002-firebase-auth-firestore-functions-appcheck.md) | Firebase Auth + Cloud Firestore + Rules + evaluación de Functions y App Check | Aceptada |
| [`ADR-003`](ADR/ADR-003-lectura-qr-mlkit-camerax-y-generacion-zxing.md) | CameraX + ML Kit (`FORMAT_QR_CODE`) para lectura y ZXing Core para generación | Aceptada |
| [`ADR-004`](ADR/ADR-004-modelo-tres-roles-y-limites-anti-suplantacion-qr.md) | Modelo RBAC de 3 roles y mitigaciones anti-suplantación QR | Aceptada |
| [`ADR-005`](ADR/ADR-005-inyeccion-dependencias-hilt.md) | Inyección de dependencias con Hilt | Aceptada |
