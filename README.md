# AsistenciaQR

Aplicación móvil **Android nativa en Kotlin** con **Jetpack Compose** y **Firebase** para el control integral de asistencia educativa mediante **códigos QR temporales**.

> **Estado actual:** `v0.2.0` — **Semana 2: Configuración e Implementación del Backend Firebase** (completada y verificada al 100% con `21/21` pruebas automatizadas en Firebase Local Emulator Suite; en espera de autorización para Semana 3).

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
| **UI / UX** | Jetpack Compose + Material Design 3 | Interfaces declarativas, accesibles y reactivas (Semana 3) |
| **Arquitectura** | MVVM + Clean Architecture (`Presentation` / `Domain` / `Data`) | Separación estricta de responsabilidades, SOLID y testabilidad |
| **Navegación e Inyección** | Navigation Compose + Hilt (`ADR-005`) | Enrutamiento con `RoleGuard` y desacoplamiento de dependencias |
| **Escaneo / Generación QR** | CameraX (`1.7.0`) + ML Kit (`17.3.0`) / ZXing Core (`3.5.3`) | Lectura rápida `FORMAT_QR_CODE` y generación de bitmaps alto contraste |
| **Backend BaaS (Implementado)** | Firebase Auth + Cloud Firestore + Security Rules v2 (`12` índices) | Autenticación JWT, persistencia en tiempo real y autorización RBAC en servidor |
| **Servicios Servidor (Implementado)** | Cloud Functions v2 (Node.js 20 / TypeScript) + App Check configurable | `12` servicios `onCall` transaccionales con soporte dual Spark / Blaze (`ADR-002`) |

---

## 4. Estructura del Repositorio

```text
AsistenciaQR/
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
│   ├── 05-pruebas/                        # Plan, casos críticos, matriz y resultados Semana 2
│   ├── 06-gestion/                        # Cronograma, riesgos, control de cambios y versiones
│   └── 07-manuales/                       # Preparado para manuales finales de Semana 4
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

## 5. Ejecución y Verificación del Backend (Semana 2)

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

Consulte el detalle completo de colecciones, reglas y endpoints en [`docs/03-arquitectura/servicios-backend.md`](docs/03-arquitectura/servicios-backend.md) y las evidencias de ejecución en [`docs/05-pruebas/resultados/resultados-semana-2-backend.md`](docs/05-pruebas/resultados/resultados-semana-2-backend.md).

---

## 6. Flujo de Ramas y Cronograma de 4 Semanas

Se mantienen sincronizadas las tres ramas principales bajo el flujo **`desarrollo → dev → QA → main`**:

| Semana | Etapa | Estado | Versión Hito |
| :---: | :--- | :---: | :---: |
| **1** | Análisis, Requisitos y Diseño del Proyecto | Completada y Auditada | `v0.1.2` |
| **2** | Configuración e Implementación del Backend (Firebase) | **Completada y Verificada (`backend/`)** | **`v0.2.0`** |
| **3** | Desarrollo de la Aplicación Android (Kotlin + Compose) | Pendiente de autorización | `v0.3.0` |
| **4** | Pruebas, Validación y Entrega Estable | Pendiente de autorización | `v1.0.0` |

---

## 7. Licencia

Distribuido bajo licencia **MIT**. Consulta el archivo [LICENSE](LICENSE).
