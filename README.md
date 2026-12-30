# AsistenciaQR

Aplicación móvil **Android nativa en Kotlin** con **Jetpack Compose** y **Firebase** para el control integral de asistencia educativa mediante **códigos QR temporales**.

> **Estado actual:** `v1.0.0` — **Semana 4: Pruebas, Validación, Manuales y Entrega Estable (MVP Completado)** (`21/21` pruebas Backend + `15/15` pruebas Android JVM + `87.48%` cobertura JaCoCo en `Domain` + `0` errores Lint + `app-debug.apk` y `app-release-unsigned.apk` compilados).

---

## 1. Objetivo General

Construir desde cero una solución móvil nativa en Android que permita administrar usuarios, roles, instructores, aprendices, grupos de formación y sesiones, agilizando el registro de asistencia en aula mediante códigos QR con control de vigencia, validación en servidor y consulta de historiales, estadísticas y reportes.

---

## 2. Perfiles del Sistema

- **Administrador (`ADMINISTRADOR`):** Gestiona usuarios y roles, registra instructores y aprendices, administra grupos de formación, consulta estadísticas globales, reportes generales y supervisa la bitácora de auditoría.
- **Instructor (`INSTRUCTOR`):** Consulta sus grupos asignados, crea/administra sesiones de formación, genera y renueva códigos QR temporales, supervisa asistencia en vivo y consulta reportes e inasistencias de sus grupos.
- **Aprendiz (`APRENDIZ`):** Consulta sus grupos inscritos y sesiones programadas, escanea códigos QR con la cámara del dispositivo, recibe confirmación o rechazo detallado y consulta su historial y porcentaje personal de asistencia.

---

## 3. Stack Tecnológico

| Capa / Área | Tecnología | Propósito |
| :--- | :--- | :--- |
| **Lenguaje Móvil** | Kotlin | Desarrollo nativo Android tipado seguro y corrutinas |
| **UI / UX** | Jetpack Compose + Material Design 3 | Interfaces declarativas para `P-01`–`P-14` (`#1E3A8A` Admin, `#1D4ED8` Instructor, `#258d19` Aprendiz) |
| **Arquitectura** | MVVM + Clean Architecture (`Presentation` / `Domain` / `Data`) | Separación estricta de responsabilidades (`0` dependencias Android/Firebase en `Domain`) |
| **Navegación e Inyección** | Navigation Compose + Hilt (`ADR-005`) | Enrutamiento con `RoleGuard` y desacoplamiento de dependencias |
| **Escaneo / Generación QR** | CameraX (`1.4.2`) + ML Kit (`17.3.0`) / ZXing Core (`3.5.3`) | Lectura rápida `FORMAT_QR_CODE` y generación de bitmaps alto contraste |
| **Backend BaaS (Implementado)** | Firebase BoM `34.12.0` (Auth + Cloud Firestore + Rules + `12` índices) | Autenticación JWT, persistencia en tiempo real y autorización RBAC en servidor |
| **Servicios Servidor (Implementado)** | Cloud Functions v2 (Node.js 20 / TypeScript) + App Check configurable | `12` servicios `onCall` transaccionales con soporte dual Spark / Blaze (`ADR-002`) |

---

## 4. Estructura del Repositorio

```text
AsistenciaQR/
├── app/                                   # Aplicación Android Kotlin + Compose + Hilt (Semana 3)
│   └── src/
│       ├── main/java/com/asistenciaqr/app/
│       │   ├── di/                        # Módulos Dagger Hilt (Firebase, Repositorios, UseCases)
│       │   ├── domain/                    # Entidades, validadores, contratos y UseCases puros
│       │   ├── data/                      # Repositorios Firebase, mappers y motor QR (ML Kit/ZXing)
│       │   └── presentation/              # Tema M3, componentes, NavGraph y módulos por rol (P-01..P-14)
│       ├── debug/java/.../                 # AppCheckInstaller Debug (DebugAppCheckProviderFactory)
│       ├── release/java/.../               # AppCheckInstaller Release (PlayIntegrityAppCheckProviderFactory)
│       └── test/                          # Pruebas unitarias JVM (15/15 aprobadas) + JaCoCo Domain (87.48%)
├── gradle/                                # Gradle Wrapper 8.11.1 + libs.versions.toml
├── backend/                               # Backend Firebase implementado y probado (Semana 2)
│   ├── firebase.json                      # Configuración de Firestore, Functions v2 y Emuladores
│   ├── .firebaserc.example                # Plantilla de alias de proyecto sin credenciales sensibles
│   ├── firestore.rules                    # Reglas RBAC, validación QR, unicidad e inmutabilidad
│   ├── firestore.indexes.json             # 12 índices compuestos de Cloud Firestore
│   ├── README.md                          # Guía de instalación, pruebas y despliegue del backend
│   ├── functions/                         # 12 Cloud Functions v2 en TypeScript (types, validators, services)
│   ├── scripts/seed-emulator.mjs          # Script de carga inicial para emuladores locales
│   └── tests/                             # 21 pruebas automatizadas (Unitarias + Rules + Integración)
├── config/
│   └── google-services.example.json       # Plantilla Android sin claves reales
├── docs/                                  # Fuente documental y diagramas editables (.md, .drawio, .svg)
│   ├── 01-analisis/                       # Visión, alcance, actores, SRS, HU y reglas de negocio
│   ├── 02-modelado/                       # Casos de uso, diagramas UML, modelo/diccionario y trazabilidad
│   ├── 03-arquitectura/                   # Arquitectura, servicios-backend.md, diagramas y 5 ADRs
│   ├── 04-diseno/                         # Prototipos SVG, interfaz de usuario y guía visual (#258d19 Aprendiz)
│   ├── 05-pruebas/                        # Plan, casos críticos, matriz y resultados Semanas 2–4
│   ├── 06-gestion/                        # Cronograma, riesgos, control de cambios y versiones
│   └── 07-manuales/                       # Manual de usuario, técnico, instalación y sustentación (`v1.0.0`)
├── documentacion/                         # Espejo documental completo en 3 formatos
│   ├── md/                                # Copias Markdown
│   ├── pdf/                               # Documentos exportados en PDF
│   └── word/                              # Documentos editables en Word (.docx)
├── .gitignore
├── CHANGELOG.md
├── LICENSE
└── README.md
```

---

## 5. Compilación, Pruebas y Despliegue (`v1.0.0`)

### 5.1. Aplicación Android (Semanas 3–4)

```powershell
# Opcional: copiar app/google-services.json desde Firebase Console para conectar un proyecto real
# (el proyecto compila sin credenciales comprometidas en Git)

.\gradlew.bat testDebugUnitTest jacocoDomainReport lintDebug assembleDebug assembleRelease
```

### 5.2. Backend Firebase (Semanas 2 y 4)

```powershell
# 1. Compilar servicios TypeScript
Set-Location backend/functions
npm install
npm run build

# 2. Ejecutar las 21 pruebas automatizadas (Unitarias + Firestore Security Rules + Integración)
Set-Location ../tests
npm install
npm test
```

Consulta los manuales finales en [`docs/07-manuales/README.md`](docs/07-manuales/README.md), la referencia de servicios en [`docs/03-arquitectura/servicios-backend.md`](docs/03-arquitectura/servicios-backend.md) y el informe final QA en [`docs/05-pruebas/resultados/resultados-semana-4-entrega.md`](docs/05-pruebas/resultados/resultados-semana-4-entrega.md).

---

## 6. Flujo de Ramas y Cronograma de 4 Semanas

Se mantienen sincronizadas las tres ramas principales bajo el flujo **`desarrollo → dev → QA → main`**:

| Semana | Etapa | Estado | Versión Hito |
| :---: | :--- | :---: | :---: |
| **1** | Análisis, Requisitos y Diseño del Proyecto | Completada y Auditada | `v0.1.2` |
| **2** | Configuración e Implementación del Backend (Firebase) | Completada y Verificada (`backend/`) | `v0.2.0` |
| **3** | Desarrollo de la Aplicación Android (Kotlin + Compose) | Completada y Compilada (`app/`) | `v0.3.0` |
| **4** | Pruebas, Validación, Manuales y Entrega Estable | **Completada y Entregada (`MVP`)** | **`v1.0.0`** |

---

## 7. Licencia

Distribuido bajo licencia **MIT**. Consulta el archivo [LICENSE](LICENSE).
