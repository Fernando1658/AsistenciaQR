# Backend Firebase — AsistenciaQR (`v0.2.0`)

Directorio de configuración, reglas de seguridad, índices compuestos, servicios transaccionales (Cloud Functions v2 en TypeScript), script de carga inicial y suites de pruebas automatizadas del backend **Firebase BaaS** de **AsistenciaQR**.

---

## 1. Estructura del Directorio

```text
backend/
├── firebase.json                     # Configuracion de Firestore, Functions v2 y Emuladores locales
├── .firebaserc.example               # Plantilla segura de alias de proyecto Firebase (sin secretos)
├── firestore.rules                   # Reglas de seguridad RBAC, vigencia QR, unicidad e inmutabilidad
├── firestore.indexes.json            # 12 indices compuestos para consultas ordenadas y filtradas
├── README.md                         # Guia tecnica de configuracion, ejecucion, pruebas y despliegue
├── functions/                        # Servicios del lado del servidor (Node.js 20 + TypeScript)
│   ├── package.json
│   ├── tsconfig.json
│   └── src/
│       ├── types.ts                  # Contratos tipados de las 8 colecciones y payloads v1
│       ├── validators.ts             # Validadores puros, maquina de estados, parser QR y metricas
│       ├── services.ts               # Logica transaccional RBAC, CRUD, QR, anti-duplicados y reportes
│       └── index.ts                  # Exportacion de 11 Cloud Functions v2 HTTPS Callable + App Check
├── scripts/
│   └── seed-emulator.mjs             # Semilla inicial (Admin, Instructor, Aprendices, Grupo y Sesion QR)
└── tests/
    ├── package.json                  # Scripts de pruebas unitarias, Security Rules e integracion
    ├── validators.unit.test.mjs      # Pruebas unitarias puras de reglas de negocio y validadores
    ├── firestore.rules.test.mjs      # Suite @firebase/rules-unit-testing contra Firestore Emulator
    └── backend.services.test.mjs     # Suite de integracion extremo a extremo (Auth + Firestore Emulators)
```

---

## 2. Requisitos Previos

- **Node.js:** `v20+` (verificado en entorno local con `v24.21.0`).
- **Java JDK:** `JDK 21+` requerido por `firebase-tools` v15 para ejecutar el emulador local de Cloud Firestore.
- **Firebase CLI:** Incluido localmente en `backend/tests/node_modules/.bin/firebase` (`firebase-tools ^15.0.0`).

---

## 3. Configuración Local sin Exponer Credenciales (`RN-15`)

1. Copie la plantilla de proyecto sin versionar identificadores sensibles:
   ```powershell
   Copy-Item backend/.firebaserc.example backend/.firebaserc
   ```
   *(El archivo `backend/.firebaserc` está excluido en `.gitignore`).*
2. Compile los servicios TypeScript del backend:
   ```powershell
   Set-Location backend/functions
   npm install
   npm run build
   ```

---

## 4. Ejecución de Pruebas Automatizadas

Desde `backend/tests`:

```powershell
Set-Location backend/tests
npm install

# 1. Pruebas unitarias puras (validadores, maquina de estados, QR v1, ausencias y whereIn <= 30)
npm run test:unit

# 2. Pruebas de Firestore Security Rules en emulador local
npm run test:rules

# 3. Pruebas de integracion de servicios backend (Auth + Firestore Emulators)
npm run test:services

# 4. Suite completa unificada (Unitarias + Security Rules + Integracion Backend)
npm test
```

---

## 5. Uso del Emulador Local Interactivo y Carga de Datos (`Seed`)

Para levantar la suite local (Auth `9099`, Firestore `8080`, Functions `5001`, Emulator UI `4000`):

```powershell
Set-Location backend
npx --prefix tests firebase emulators:start --project asistenciaqr-mvp-ejemplo
```

En otra terminal, cargue los datos iniciales de demostración (Administrador, Instructor, 2 Aprendices, grupo `ADSO-3407799` y sesión `ACTIVA` con código QR v1 vigente):

```powershell
Set-Location backend
node scripts/seed-emulator.mjs
```

---

## 6. Despliegue a un Proyecto Firebase Real

Una vez autenticado con `firebase login` y configurado `backend/.firebaserc`:

- **Plan Spark (gratuito — núcleo obligatorio del MVP):**
  ```powershell
  firebase deploy --only firestore:rules,firestore:indexes
  ```
- **Plan Blaze (con Cloud Functions v2 opcionales/privilegiadas):**
  ```powershell
  firebase deploy --only firestore:rules,firestore:indexes,functions
  ```
