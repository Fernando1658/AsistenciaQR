# AsistenciaQR

Aplicación móvil **Android nativa en Kotlin** para el **control de asistencia educativa mediante códigos QR**, respaldada por **Firebase** (Authentication y Cloud Firestore).

> Proyecto MVP desarrollado bajo un cronograma estructurado de 4 semanas con control de calidad por ramas (`dev`, `QA`, `main`).

---

## Objetivos

- **Objetivo general:** Agilizar y asegurar el registro de asistencia de aprendices en sesiones de clase mediante códigos QR temporales validados en tiempo real.
- **Objetivos específicos:**
  1. Diferenciar de forma segura los perfiles de **Docente/Administrador** y **Aprendiz**.
  2. Permitir la gestión CRUD de **grupos**, **aprendices** y **sesiones de clase**.
  3. Generar códigos QR únicos por sesión con ventana de vigencia controlada.
  4. Validar automáticamente registros duplicados, códigos expirados, sesiones inactivas y permisos de usuario.
  5. Proveer consulta de historial de asistencia para docentes y aprendices.

---

## Funcionalidades del MVP

### Perfil Docente / Administrador
- Inicio de sesión autenticado y verificación de rol.
- Gestión CRUD de **grupos** (fichas/cursos) y asignación de **aprendices**.
- Creación, activación y cierre de **sesiones de clase**.
- Generación y visualización en pantalla de **código QR por sesión** con contador de expiración y conteo de asistentes en vivo.
- Consulta de **historial de asistencia** por grupo, sesión o aprendiz.

### Perfil Aprendiz
- Inicio de sesión autenticado.
- Escaneo del código QR de la sesión desde la cámara del dispositivo.
- Validación en tiempo real (vigencia del código, pertenencia al grupo, unicidad de registro).
- Confirmación visual inmediata y consulta de su **historial personal de asistencias**.

---

## Stack Tecnológico

| Capa | Tecnología | Propósito |
| :--- | :--- | :--- |
| Lenguaje | **Kotlin** | Desarrollo Android nativo moderno y tipado seguro |
| UI | **Jetpack Compose + Material 3** | Interfaces declarativas, limpias y responsivas |
| Arquitectura | **MVVM + Repository Pattern** | Separación de responsabilidades y testabilidad |
| Lectura QR | **CameraX + Google ML Kit Barcode Scanning** | Escaneo rápido y offline-capable en cámara |
| Generación QR | **ZXing Core (`com.google.zxing:core`)** | Generación determinista de bitmaps QR |
| Backend / BaaS | **Firebase Authentication** | Autenticación de usuarios y gestión de sesiones |
| Base de datos | **Cloud Firestore** | Almacenamiento NoSQL en tiempo real y reglas de seguridad |
| Pruebas | **JUnit 4, Kotlin Coroutines Test, Firebase Emulator / Espresso** | Pruebas unitarias, de integración y funcionales |

---

## Estructura del Repositorio

```text
AsistenciaQR/
├── config/
│   └── google-services.example.json       # Plantilla sin credenciales para Firebase
├── docs/
│   └── semana-1/                          # Fuente técnica: SRS, análisis, HU, CU, MER, arquitectura y prototipos
│       ├── 00-SRS-AsistenciaQR.md         # Especificación formal de requisitos
│       ├── diagramas/
│       │   ├── modelo-er.drawio           # Modelo Entidad-Relación editable
│       │   └── casos-de-uso/              # Diagramas UML modulares (CU_00 a CU_05 .drawio)
│       └── mockups/                       # Prototipos visuales de interfaz (SVG)
├── documentacion/                         # Documentación organizada por formato para lectura
│   ├── md/                                # Archivos Markdown
│   ├── pdf/                               # Documentos exportados en PDF
│   └── word/                              # Documentos editables en Word (.docx)
├── .gitignore
├── LICENSE
└── README.md
```

*(Los módulos de backend Firebase en `firebase/` y código Android en `app/` se incorporarán progresivamente en las semanas 2 y 3).*

---

## Flujo de Ramas y Control de Calidad

Este repositorio mantiene **tres ramas principales** sincronizadas:

- **`main`**: Versiones estables y verificadas del proyecto. Solo recibe integraciones aprobadas desde `QA`.
- **`QA`**: Rama de pruebas, revisión de coherencia y control de calidad antes de promover cambios a `main`.
- **`dev`**: Rama principal de desarrollo e integración continua de nuevas funcionalidades y entregables.

---

## Requisitos e Instalación (Entorno de Desarrollo)

1. **Android Studio** (Koala / Ladybug o superior) con **Android SDK 34+**.
2. **JDK 17** (incluido habitualmente en Android Studio JBR).
3. Dispositivo físico Android (API 24+) o emulador con cámara habilitada para pruebas de escaneo QR.
4. Cuenta y proyecto en **Firebase Console** (Authentication + Cloud Firestore habilitados).

### Configuración inicial

```bash
# 1. Clonar el repositorio
git clone https://github.com/Fernando1658/AsistenciaQR.git
cd AsistenciaQR

# 2. Cambiar a la rama de desarrollo si se va a trabajar en nuevas funcionalidades
git checkout dev
```

5. Descarga tu archivo `google-services.json` desde Firebase Console y colócalo en `app/google-services.json` (usa `config/google-services.example.json` como referencia de estructura; nunca subas credenciales reales al repositorio).

---

## Estado del Cronograma (4 Semanas)

- **Semana 1 — Análisis y diseño:** Completada ([`docs/semana-1/`](docs/semana-1/README.md))
- **Semana 2 — Backend (Firebase):** Pendiente de autorización
- **Semana 3 — Frontend (Android Kotlin):** Pendiente de autorización
- **Semana 4 — Pruebas y despliegue MVP:** Pendiente de autorización

---

## Licencia

Distribuido bajo la licencia **MIT**. Consulta el archivo [LICENSE](LICENSE) para más información.
