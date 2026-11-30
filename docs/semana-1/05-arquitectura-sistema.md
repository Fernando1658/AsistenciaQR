# 5. Propuesta de Arquitectura del Sistema — AsistenciaQR

> **Documento:** `docs/semana-1/05-arquitectura-sistema.md`  
> **Etapa:** Semana 1 — Análisis y diseño  
> **Stack:** Kotlin + Jetpack Compose + MVVM + Firebase (Auth & Cloud Firestore)

---

## 5.1. Visión general de la arquitectura

**AsistenciaQR** adopta una arquitectura **Cliente Móvil Nativo (MVVM + Clean/Repository Layer)** conectada a **Firebase como Backend-as-a-Service (BaaS)**. Esta decisión maximiza la velocidad de entrega del MVP en 4 semanas, elimina la administración de servidores propios y garantiza sincronización en tiempo real para el conteo de asistentes y validaciones atómicas mediante **Firestore Security Rules**.

```mermaid
flowchart LR
    subgraph Android["App Android (Kotlin - MVVM)"]
        UI["UI Layer<br/>(Jetpack Compose + Material 3)"]
        VM["Presentation Layer<br/>(ViewModels + StateFlow)"]
        DOM["Domain / Validators<br/>(Casos de uso y reglas QR/Forms)"]
        REPO["Data Layer<br/>(Repositories + Mappers)"]
        QR["QR Engine<br/>(CameraX + ML Kit / ZXing Core)"]
        UI --> VM
        UI --> QR
        VM --> DOM
        VM --> REPO
    end

    subgraph Firebase["Firebase Backend (Google Cloud)"]
        AUTH["Firebase Authentication<br/>(Email/Password + JWT)"]
        FS["Cloud Firestore<br/>(users, groups, enrollments,<br/>sessions, attendances)"]
        RULES["Firestore Security Rules<br/>(Roles, Vigencia QR,<br/>Pertenencia, Anti-duplicado)"]
        FS --- RULES
    end

    REPO <-->|"TLS / SDK Oficial"| AUTH
    REPO <-->|"TLS / Snapshots en Tiempo Real"| FS
```

---

## 5.2. Cobertura de API REST mediante Firebase

De acuerdo con el lineamiento técnico del proyecto, se documenta cómo **Firebase** cubre la capa de servicios sin requerir un servidor REST manual adicional para el MVP:

1. **Comunicación segura por protocolo estándar:** Tanto **Firebase Authentication** como **Cloud Firestore** operan internamente sobre **APIs REST/gRPC sobre HTTPS (TLS)** con tokens **JWT (ID Tokens)** emitidos tras autenticar al usuario.
2. **Operaciones CRUD equivalentes a endpoints:** Cada repositorio en Android encapsula las operaciones sobre los recursos (`users`, `groups`, `enrollments`, `sessions`, `attendances`), manteniendo una interfaz desacoplada que en Semana 2 se documentará con su contrato completo de operaciones, parámetros, códigos de error y reglas de acceso.
3. **Validación del lado del servidor sin backend intermedio:** Las **Firestore Security Rules** actúan como la capa de autorización y validación en servidor (verificando `request.auth.uid`, rol del usuario, `request.time <= session.qrExpiresAt`, estado `ACTIVA`, coincidencia de `qrToken`, inscripción en el grupo y `!exists` para anti-duplicado).
4. **Escalabilidad futura:** Gracias al patrón **Repository**, si en una fase posterior se integrara un API REST institucional externa, solo sería necesario añadir una fuente de datos remota adicional sin modificar las pantallas ni los ViewModels.

---

## 5.3. Estructura de paquetes Android propuesta

Paquete base: `com.asistenciaqr.app`

```text
com.asistenciaqr.app/
├── MainActivity.kt                  # Punto de entrada y host de navegación
├── AsistenciaQrApp.kt               # Inicialización global e inyección de dependencias
├── ui/
│   ├── theme/                       # Material 3 (Color, Type, Theme)
│   ├── navigation/                  # NavGraph, rutas tipadas y guardia por rol
│   ├── components/                  # Componentes reutilizables (banners, cards, inputs)
│   ├── auth/                        # LoginScreen
│   ├── teacher/                     # TeacherHome, Groups, Learners, SessionQR, History
│   └── learner/                     # LearnerHome, QrScannerScreen, AttendanceHistory
├── viewmodel/                       # StateHolders reactivos con StateFlow / UiState
│   ├── AuthViewModel.kt
│   ├── GroupsViewModel.kt
│   ├── LearnersViewModel.kt
│   ├── SessionQrViewModel.kt
│   └── AttendanceViewModel.kt
├── domain/
│   ├── model/                       # Modelos de dominio (User, Group, Session, Attendance, UserRole)
│   ├── validator/                   # FormValidator, QrPayloadParser, AttendanceValidator
│   └── result/                      # AppResult / ValidationError tipados
├── data/
│   ├── remote/                      # Fuentes de datos Firebase Auth y Firestore
│   ├── repository/                  # Implementaciones de repositorios (Auth, Group, Learner, Session, Attendance)
│   └── mapper/                      # Conversión segura DocumentSnapshot <-> Dominio
└── util/
    └── qr/                          # QrGenerator (ZXing Core) y QrCodeAnalyzer (ML Kit)
```

---

## 5.4. Contrato del código QR y flujo de validación

### Formato del payload del QR
El código QR generado por el docente contendrá un objeto JSON compacto y versionado:

```json
{
  "v": 1,
  "sessionId": "ses_8f3a91c2",
  "groupId": "grp_3407799",
  "qrToken": "b7e2c1d4-9a10-4c55-8e11-3f2a9012bc45"
}
```

- **¿Por qué no incluir la fecha de expiración solo en el QR como fuente de verdad?** Porque un usuario malintencionado podría fabricar un QR con fecha alterada. La fecha real `qrExpiresAt` y el `qrToken` vigente viven en `sessions/{sessionId}` en Firestore y son contrastados contra `request.time` del servidor.

### Diagrama de secuencia: Generación y registro de asistencia

```mermaid
sequenceDiagram
    actor D as Docente / Admin
    participant AppD as App Docente
    participant FS as Cloud Firestore + Rules
    participant AppA as App Aprendiz (ML Kit)
    actor A as Aprendiz

    D->>AppD: Crea sesión (grupo, tema, duración 5 min)
    AppD->>FS: Crea sessions/{sessionId} (status=ACTIVA, qrToken, qrExpiresAt)
    FS-->>AppD: Confirmación + Listener en tiempo real
    AppD->>AppD: ZXing genera Bitmap QR con {v, sessionId, groupId, qrToken}
    AppD-->>D: Muestra QR + cuenta regresiva + contador asistentes

    A->>AppA: Abre escáner y apunta al QR
    AppA->>AppA: ML Kit decodifica JSON y valida estructura (v=1)
    AppA->>FS: Consulta session + enrollment + verifica existencia previa
    alt Validación previa OK
        AppA->>FS: Crea attendances/{sessionId}_{uid} (registradoEn = serverTimestamp)
        FS->>FS: Rules validan: rol=APRENDIZ, ACTIVA, request.time<=qrExpiresAt, token==qrToken, inscrito, !exists
        FS-->>AppA: HTTP/RPC 200 OK
        AppA-->>A: "Asistencia registrada correctamente"
        FS-->>AppD: Snapshot actualiza contador de asistentes (+1)
    else Regla incumplida (vencido, duplicado, cerrada o sin permiso)
        FS-->>AppA: Error / Rechazo controlado
        AppA-->>A: Mensaje específico de rechazo
    end
```

---

## 5.5. Dependencias planificadas (mínimas y estándar)

Para cumplir con la restricción de **no introducir dependencias innecesarias**, el proyecto usará exclusivamente librerías oficiales y mínimas verificadas:

| Categoría | Artefacto / Versión de referencia | Propósito técnico |
| :--- | :--- | :--- |
| **UI & AndroidX** | Jetpack Compose + Material 3 + Navigation Compose + Lifecycle | Interfaz declarativa y flujo `StateFlow` en MVVM |
| **Firebase BaaS** | `com.google.firebase:firebase-bom:35.2.0` (`firebase-auth`, `firebase-firestore`) + plugin `com.google.gms.google-services:4.6.0` | Autenticación JWT y Cloud Firestore (en versiones actuales de Firebase BoM las extensiones KTX ya vienen integradas en los módulos principales) |
| **Cámara** | AndroidX CameraX `1.4.1` (`camera-camera2`, `camera-lifecycle`, `camera-view`) | Captura eficiente vinculada al ciclo de vida con `LifecycleCameraController` y `MlKitAnalyzer` |
| **Lectura QR** | `com.google.mlkit:barcode-scanning:17.3.0` | Configurado exclusivamente con `BarcodeScannerOptions` en `Barcode.FORMAT_QR_CODE` |
| **Generación QR** | `com.google.zxing:core:3.5.3` | `QRCodeWriter` con `EncodeHintType.ERROR_CORRECTION` (`M`/`H`), `CHARACTER_SET = UTF-8` y `MARGIN` controlado, sin librería pesada de UI |
| **Pruebas** | `junit`, `kotlinx-coroutines-test`, fakes en memoria / Firebase Emulator y Espresso/Compose Test | Validación unitaria, funcional y de integración |

---

## 5.6. Seguridad y cumplimiento técnico (OWASP MASVS & Límites Firestore)

1. **Principio *Never Trust the Client* (OWASP MASVS-AUTH-1):** La ocultación de botones o validaciones en Android sirven únicamente para usabilidad; toda regla crítica (rol `DOCENTE_ADMIN` / `APRENDIZ`, sesión `ACTIVA`, token vigente, `request.time <= qrExpiresAt`, pertenencia al grupo y anti-duplicado) se hace cumplir obligatoriamente en **Firestore Security Rules**.
2. **Presupuesto de lecturas en Firestore Rules:** Cloud Firestore impone un límite máximo de **10 llamadas `get()` / `exists()` / `getAfter()`** y **1.000 expresiones** por petición de documento único. El diseño de claves deterministas (`enrollments/{groupId}_{uid}` y `attendances/{sessionId}_{uid}`) resuelve la validación completa del registro de asistencia en **4 consultas totales** (`get` a `users`, `get` a `sessions`, `get` a `enrollments` y `!exists` sobre `attendances`), manteniendo holgura y baja latencia.
3. **Protección de credenciales (MASVS-STORAGE):** No se guardan secretos administrativos ni tokens en `SharedPreferences` en texto plano; el SDK de Firebase gestiona los ID Tokens de forma interna y `google-services.json` permanece excluido del control de versiones.

---

## 5.7. Referencias técnicas oficiales

- **Firebase Android BoM & Cloud Firestore:** Documentación oficial de Firebase para Android (`firebase-bom`, `firebase-auth`, `firebase-firestore`) y Firestore Security Rules (`request.time`, `exists()`, `get()`).
- **Android Developers / CameraX + ML Kit:** Guía oficial de integración `MlKitAnalyzer` con `BarcodeScannerOptions` (`FORMAT_QR_CODE`).
- **OWASP MASVS / MASTG:** Estándar de verificación de seguridad móvil (`MASVS-AUTH-1`: autenticación y autorización en servidor).
- **ZXing Core (`QRCodeWriter`):** Codificación determinista de matrices QR con nivel de corrección de errores y zona silenciosa (*quiet zone*).
