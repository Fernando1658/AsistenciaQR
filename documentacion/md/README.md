# AsistenciaQR

Aplicación móvil **Android nativa en Kotlin** con **Jetpack Compose** y **Firebase** para el control integral de asistencia educativa mediante **códigos QR temporales**.

> **Estado actual:** `v0.1.0` — **Semana 1: Análisis, Requisitos y Diseño del Proyecto** (reconstrucción integral desde cero siguiendo buenas prácticas de ingeniería de software, arquitectura limpia en capas y trazabilidad completa).

---

## 1. Objetivo General

Construir desde cero una solución móvil nativa en Android que permita administrar usuarios, roles, instructores, aprendices, grupos de formación y sesiones, agilizando el registro de asistencia en aula mediante códigos QR con control de vigencia, validación en servidor y consulta de historiales, estadísticas y reportes.

---

## 2. Perfiles del Sistema

- **Administrador (`ADMINISTRADOR`):** Gestiona usuarios y roles, registra instructores y aprendices, administra grupos de formación, consulta estadísticas globales, reportes generales y supervisa el sistema.
- **Instructor (`INSTRUCTOR`):** Consulta sus grupos asignados, crea/administra sesiones de formación, genera y renueva códigos QR temporales, supervisa asistencia en vivo y consulta reportes e inasistencias de sus grupos.
- **Aprendiz (`APRENDIZ`):** Consulta sus grupos inscritos y sesiones programadas, escanea códigos QR con la cámara del dispositivo, recibe confirmación o rechazo detallado y consulta su historial y porcentaje personal de asistencia.

---

## 3. Stack Tecnológico Planificado

| Capa / Área | Tecnología | Propósito |
| :--- | :--- | :--- |
| **Lenguaje** | Kotlin | Desarrollo nativo Android tipado seguro y corrutinas |
| **UI / UX** | Jetpack Compose + Material Design 3 | Interfaces declarativas, accesibles y reactivas |
| **Arquitectura** | MVVM + Clean Architecture (`Presentation` / `Domain` / `Data`) | Separación estricta de responsabilidades, SOLID y testabilidad |
| **Navegación** | Navigation Compose | Enrutamiento tipado con guardias de rol |
| **Inyección de Dependencias** | Hilt (evaluado en `ADR-005`) | Desacoplamiento entre ViewModels, casos de uso y repositorios |
| **Escaneo QR** | CameraX + Google ML Kit Barcode Scanning (`FORMAT_QR_CODE`) | Lectura rápida y eficiente vinculada al ciclo de vida |
| **Generación QR** | ZXing Core (`QRCodeWriter`) | Generación determinista de bitmaps QR de alto contraste |
| **Backend / BaaS** | Firebase Authentication + Cloud Firestore + Security Rules | Autenticación, persistencia en tiempo real y autorización en servidor |
| **Lógica confiable / Protección** | Cloud Functions + Firebase App Check (evaluados en `ADR-002`) | Operaciones privilegiadas (gestión de usuarios/roles) y mitigación de abuso |

---

## 4. Estructura Documental y del Repositorio

```text
AsistenciaQR/
├── config/
│   └── google-services.example.json       # Plantilla de configuración sin credenciales reales
├── docs/                                  # Fuente documental y diagramas editables (.md, .drawio, .svg)
│   ├── 01-analisis/                       # Visión, alcance, actores, SRS, HU y reglas de negocio
│   │   ├── requisitos/SRS.md
│   │   ├── vision-alcance.md
│   │   ├── identificacion-actores.md
│   │   ├── historias-usuario.md
│   │   └── reglas-negocio.md
│   ├── 02-modelado/                       # Casos de uso, diagramas UML, modelo/diccionario de datos
│   │   ├── casos-uso/
│   │   ├── diagramas-uml/
│   │   ├── modelo-datos/
│   │   ├── diccionario-datos.md
│   │   └── trazabilidad.md
│   ├── 03-arquitectura/                   # Arquitectura de software, diagramas y ADRs
│   │   ├── arquitectura-software.md
│   │   ├── diagramas/
│   │   └── ADR/
│   ├── 04-diseno/                         # Prototipos SVG, interfaz de usuario y guía visual
│   │   ├── prototipos/
│   │   ├── interfaz-usuario.md
│   │   └── guia-visual.md
│   ├── 05-pruebas/                        # Plan de pruebas, casos críticos, matriz y resultados
│   ├── 06-gestion/                        # Cronograma, matriz de riesgos, control de cambios y versiones
│   └── 07-manuales/                       # Preparado para manuales de Semana 4
├── documentacion/                         # Documentación organizada por formato para lectura
│   ├── md/                                # Copias Markdown
│   ├── pdf/                               # Documentos exportados en PDF
│   └── word/                              # Documentos editables en Word (.docx)
├── .gitignore
├── CHANGELOG.md
├── LICENSE
└── README.md
```

---

## 5. Flujo de Ramas y Versionamiento

Se mantienen obligatoriamente tres ramas principales sincronizadas bajo el flujo **`desarrollo → dev → QA → main`**:

- **`main`:** Versiones estables y verificadas (`v0.1.0`, etc.).
- **`QA`:** Rama de validación y control de calidad previa a `main`.
- **`dev`:** Rama principal de desarrollo e integración continua.

Convenciones adoptadas:
- **Commits:** Conventional Commits (`docs:`, `feat:`, `fix:`, `test:`, `refactor:`, `chore:`).
- **Versionamiento:** Semantic Versioning (`MAJOR.MINOR.PATCH`), detallado en [docs/06-gestion/control-versiones.md](docs/06-gestion/control-versiones.md) y registrado en [CHANGELOG.md](CHANGELOG.md).

---

## 6. Cronograma de 4 Semanas

| Semana | Etapa | Estado | Versión Hito |
| :---: | :--- | :---: | :---: |
| **1** | Análisis, Requisitos y Diseño del Proyecto | Completada (`docs/`) | `0.1.0` |
| **2** | Configuración e Implementación del Backend (Firebase) | Pendiente de autorización | `0.2.0` |
| **3** | Desarrollo de la Aplicación Android (Kotlin + Compose) | Pendiente de autorización | `0.3.0` |
| **4** | Pruebas, Validación y Entrega Estable | Pendiente de autorización | `1.0.0` |

---

## 7. Licencia

Distribuido bajo licencia **MIT**. Consulta el archivo [LICENSE](../../LICENSE).
