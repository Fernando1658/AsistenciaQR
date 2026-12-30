# Manual Técnico — AsistenciaQR (`v1.0.0`)

> **Archivo:** `docs/07-manuales/manual-tecnico.md`  
> **Versión:** `1.0.0` · **Stack:** Kotlin `2.1.0` · Jetpack Compose · Dagger Hilt `2.54` · Firebase BoM `34.12.0` · Cloud Functions v2 (TypeScript)

---

## 1. Arquitectura General del Sistema

**AsistenciaQR** implementa una arquitectura cliente-servidor desacoplada compuesta por:
1. **Aplicación Android Nativa (`app/`):** Patrón **Clean Architecture + MVVM** dividido estrictamente en `presentation/`, `domain/` y `data/`, con inyección de dependencias **Dagger Hilt** y programación reactiva mediante Kotlin Coroutines + `StateFlow`.
2. **Backend Firebase BaaS (`backend/`):** **Firebase Authentication** (identidad JWT), **Cloud Firestore + Security Rules v2** (persistencia en tiempo real, integridad y autorización RBAC obligatoria en servidor) y **Cloud Functions v2 (`onCall`)** con soporte dual para operación en plan gratuito **Spark** y plan **Blaze** (`ADR-002`).

---

## 2. Estructura de Paquetes de la Aplicación Android (`com.asistenciaqr.app`)

| Paquete / Archivo | Capa | Responsabilidad Principal |
| :--- | :---: | :--- |
| `AsistenciaQrApp.kt` / `AppCheckInstaller.kt` (`debug`/`release`) | App / Seguridad | Inicialización `@HiltAndroidApp` y registro por variante de Firebase App Check (`DebugAppCheckProviderFactory` en debug; `PlayIntegrityAppCheckProviderFactory` en release). |
| `MainActivity.kt` | Presentation | Host único Compose (`enableEdgeToEdge`) que aplica `AsistenciaQrTheme` dinámico por rol activo. |
| `di/AppModules.kt` | DI (Hilt) | Provee singletons de Firebase (`FirebaseApp`, `FirebaseAuth`, `FirebaseFirestore`), enlaces `@Binds` de los `6` repositorios y fábricas de `15` casos de uso. |
| `domain/model/DomainModels.kt` | Domain (Pura) | Enums (`RolUsuario`, `EstadoGrupo`, `EstadoInscripcion`, `EstadoSesion`) y entidades (`Usuario`, `Grupo`, `Inscripcion`, `SesionFormacion`, `Asistencia`, `EventoAuditoria`, `QrPayload`, `EstadisticasAsistencia`, `ReporteGrupoResumen`, `EstadisticasAprendiz`). **Sin imports `android.*` ni `firebase.*` (`RNF-11`).** |
| `domain/result/DomainResult.kt` | Domain (Pura) | `DomainResult<T>` (`Success` / `Error`) y catálogo tipado `AppError` en español. |
| `domain/validator/Validators.kt` | Domain (Pura) | `FormValidator`, `SessionStateMachine` (`RN-07`) y `QrPayloadParser` para esquema JSON QR `v1`. |
| `domain/repository/Repositories.kt` | Domain (Pura) | Interfaces `AuthRepository`, `UserRepository`, `GroupRepository`, `SessionRepository`, `AttendanceRepository`, `AuditRepository`. |
| `domain/usecase/*.kt` | Domain (Pura) | Casos de uso encapsulando reglas de negocio (`RN-01`–`RN-18`), normalización de datos y cálculos de ausencias/porcentajes (`CalculateAttendanceStatsUseCase`). |
| `data/mapper/*.kt` | Data | Traducción de excepciones Firebase (`FirebaseErrorMapper`) y conversión `DocumentSnapshot ↔ Domain` (`FirestoreMappers`). |
| `data/qr/QrGenerator.kt` & `QrAnalyzer.kt` | Data (QR) | `QrGenerator` (ZXing Core `3.5.3`, `#000000` sobre `#FFFFFF`) y `QrCodeAnalyzer` (ML Kit `17.3.0` restringido a `FORMAT_QR_CODE` con pausa anti-doble lectura sobre CameraX `1.4.2`). |
| `data/repository/*.kt` | Data | Implementaciones Firestore/Auth con consultas `Source.SERVER` en validaciones críticas, instancia secundaria `secondary-provisioning-*` (`DP-01` Spark), particionamiento `whereIn` en lotes `<= 30` (`RNF-22`) y registro automático en `audit_logs`. |
| `presentation/theme/Theme.kt` | Presentation | Sistema de diseño Material 3 con colores diferenciados (`#1E3A8A` Admin, `#1D4ED8` Instructor, `#258d19` Aprendiz). |
| `presentation/components/CommonComponents.kt` | Presentation | Componentes reutilizables (`RoleTopAppBar`, `LoadingStateView`, `EmptyStateView`, `ErrorRetryCard`, `StatusBadge`, `ConfirmActionDialog`). |
| `presentation/navigation/NavGraph.kt` | Presentation | Rutas tipadas (`P-01`–`P-14`), `RoleGuard` global por `RolUsuario`, diálogo de confirmación de salida, cancelación de *listeners* y limpieza de *back stack*. |
| `presentation/{auth,profile,admin,instructor,learner}/` | Presentation | Pantallas Jetpack Compose y `ViewModels` estatales por cada módulo funcional. |

---

## 3. Modelo de Datos, Reglas de Seguridad y Cloud Functions (`backend/`)

*(Especificación detallada de endpoints y matrices por rol disponible en [`servicios-backend.md`](../03-arquitectura/servicios-backend.md)).*

### 3.1. Colecciones e Índices Compuestos (`8` colecciones, `12` índices)
- **`users/{uid}`**, **`unique_documents/{documento}`** (`RN-03`), **`groups/{groupId}`**, **`group_codes/{codigoFicha}`** (`RN-03`), **`enrollments/{groupId}_{aprendizUid}`** (`RN-05`), **`sessions/{sessionId}`**, **`attendances/{sessionId}_{aprendizUid}`** (`RN-10`) y **`audit_logs/{logId}`** (`RF-28`, `RN-12`).
- Configurados en [`backend/firestore.indexes.json`](../../backend/firestore.indexes.json).

### 3.2. Garantías de Seguridad en [`backend/firestore.rules`](../../backend/firestore.rules)
- **Presupuesto optimizado (`RNF-12`, `CP-PERF-03`):** El alta de asistencia evalúa `4` rutas cacheadas (`users/{uid}`, `!exists(attendances/{id})`, `enrollments/{groupId}_{uid}`, `sessions/{sessionId}`), muy por debajo del límite de `10`.
- **Anti-autobloqueo Admin (`RN-16`):** Un Administrador no puede cambiar su propio campo `activo` a `false` ni degradar su propio `rol`.
- **Conservación histórica (`RN-06`, `RN-12`, `RN-17`):** `allow delete: if false` en `users`, `groups`, `enrollments`, `sessions`, `attendances` y `audit_logs`, más `allow update: if false` en `attendances` y `audit_logs`.
- **Integridad QR y reloj de servidor (`RN-08`, `RN-09`, `RN-18`):** Toda asistencia exige `request.resource.data.registradoEn == request.time`, `session.estado == 'ACTIVA'`, `session.qrToken == qrTokenUsado` y `request.time <= session.qrExpiresAt`.

### 3.3. Servicios de Servidor TypeScript (`backend/functions/src/`)
Implementados en [`types.ts`](../../backend/functions/src/types.ts), [`validators.ts`](../../backend/functions/src/validators.ts), [`services.ts`](../../backend/functions/src/services.ts) e [`index.ts`](../../backend/functions/src/index.ts): `adminCreateUser`, `adminUpdateUser`, `adminCreateGroup`, `adminUpdateGroup`, `adminAssignGroupInstructors`, `adminUpsertEnrollment`, `createSession`, `regenerateSessionQr`, `transitionSessionState`, `registerAttendance`, `sessionAttendanceReport` y `adminDashboardStats`.

---

## 4. Contrato del Código QR (`QrPayload v1`)

Tanto el generador `QrGenerator` (`P-09`) como el lector `QrPayloadParser` (`P-12`) y el servicio `registerAttendance` utilizan JSON compacto UTF-8:

```json
{
  "v": 1,
  "sessionId": "ses_20261221_01",
  "groupId": "grp_adso_3407799",
  "qrToken": "9f8c2a1b-4d3e-4a7f-9b12-0c5e8a7d6f10"
}
```

### 4.1. Mitigaciones y Limitación Explícita Anti-Suplantación (`RN-13`, `ADR-004`)
Un código QR proyectado puede ser fotografiado y reenviado durante su ventana de vigencia. El sistema no afirma que el QR sustituya la verificación presencial física; mitiga el riesgo combinando TTL acotado (`1..60` min), botón instantáneo **Regenerar QR**, clave única vinculada al UID autenticado `{sessionId}_{uid}`, conteo nominal en vivo en `P-09` y soporte App Check (`DP-03`).

---

## 5. Estrategia de Pruebas y Mantenimiento

| Capa / Entorno | Comando de Verificación | Cobertura Real Verificada (`v1.0.0`) |
| :--- | :--- | :--- |
| **Backend Firebase** | `npm test` en `backend/tests/` (JDK 21+) | `21/21` (`7` unitarias + `12` Security Rules + `2` flujos integrales Auth/Firestore Emulators) |
| **Android JVM & JaCoCo** | `.\gradlew.bat testDebugUnitTest jacocoDomainReport` | Ver reporte en [`resultados-semana-4-entrega.md`](../05-pruebas/resultados/resultados-semana-4-entrega.md) |
| **Calidad Estática y Build** | `.\gradlew.bat lintDebug assembleDebug assembleRelease` | `0` errores Lint; `0` imports prohibidos en `Domain`; generación de APKs Debug y Release |
