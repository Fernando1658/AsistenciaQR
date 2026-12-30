# Material de Sustentación del Proyecto — AsistenciaQR (`v1.0.0`)

> **Archivo:** `docs/07-manuales/material-sustentacion.md`  
> **Propósito:** Guía estructurada para la presentación académica, demostración técnica y defensa de decisiones de ingeniería de **AsistenciaQR**.

---

## 1. Planteamiento del Problema y Propuesta de Valor

- **Problema identificado:** El registro manual de asistencia en ambientes de formación consume tiempo de clase, genera errores de transcripción, dificulta detectar ausencias tempranas y carece de trazabilidad consolidada por grupo, sesión y aprendiz.
- **Solución construida:** Aplicación Android nativa en **Kotlin + Jetpack Compose** integrada con **Firebase BaaS**, organizada por tres roles (`ADMINISTRADOR`, `INSTRUCTOR`, `APRENDIZ`), donde cada sesión genera un **código QR temporal firmado por un token aleatorio UUID (`v1`)**, validado obligatoriamente en los servidores de Cloud Firestore (`request.time`, pertenencia al grupo y clave única anti-duplicados).

---

## 2. Arquitectura y Stack Tecnológico (Puntos Clave de Defensa)

| Decisión | Elección Real Implementada | Por qué se eligió (Argumento de Sustentación) |
| :--- | :--- | :--- |
| **Arquitectura Móvil** | **Clean Architecture + MVVM** (`Presentation / Domain / Data`) + **Dagger Hilt** | Desacopla totalmente las reglas de negocio (`Domain` con `0` imports de Android/Firebase, `RNF-11`) permitiendo pruebas unitarias JVM rápidas y verificación de cobertura con **JaCoCo**. |
| **Backend BaaS** | **Firebase Auth + Cloud Firestore + Security Rules v2 + Cloud Functions v2 (TS)** | Tiempo real nativo en el monitor de asistentes del instructor, reloj oficial del servidor (`request.time`), soporte gratuito en **plan Spark** y escalado transaccional a **plan Blaze** (`DP-01`, `DP-02`). |
| **Motor QR** | **ZXing Core (`3.5.3`)** para generación + **CameraX (`1.4.2`) + ML Kit (`17.3.0`)** para lectura | Generación determinista de alto contraste (`#000000/#FFFFFF`, `RNF-16`) y escaneo rápido con modelo *bundled* restringido a `FORMAT_QR_CODE` sin dependencias heredadas. |
| **Identidad UI/UX** | Material 3 diferenciada por perfil (`#1E3A8A` Admin, `#1D4ED8` Instructor, **`#258d19` Aprendiz**) | Reduce errores operativos en aula, cumple contraste WCAG AA (`#1B6912` sobre `#EEF8EC`) y mantiene acceso de **1 toque** al escáner para el aprendiz. |

---

## 3. Seguridad y Validaciones Críticas (Never Trust the Client)

1. **¿Por qué no basta validar en la app Android?** Porque un cliente modificado podría manipular la hora del teléfono o intentar enviar dos registros. Por ello **Cloud Firestore Security Rules (`backend/firestore.rules`)** impone en servidor:
   - Cuenta activa (`activo == true`) y rol exacto (`ADMINISTRADOR` / `INSTRUCTOR` / `APRENDIZ`).
   - Sesión en estado `ACTIVA` cuyo grupo tenga matrícula `ACTIVA` (`enrollments/{groupId}_{uid}`).
   - Coincidencia exacta de `qrTokenUsado == session.qrToken` y vigencia `request.time <= session.qrExpiresAt`.
   - Unicidad atómica mediante ID determinista `attendances/{sessionId}_{uid}` y regla `!exists(...)`, consumiendo apenas **4 lecturas cacheadas** (límite Firestore: `10`).
2. **Transparencia sobre limitación física del QR (`RN-13`):** Un QR proyectado puede fotografiarse y reenviarse por mensajería. Se explica con rigor que ningún QR prueba presencia física por sí solo, y se mitiga mediante TTL configurable (`1..60` min), botón **Regenerar QR** (invalida el token previo al instante), vinculación estricta al `uid` autenticado, lista nominal en vivo frente al instructor y Firebase App Check (`DP-03`).

---

## 4. Estructura Sugerida de Exposición (10–12 Minutos)

| Tiempo | Bloque | Qué Mostrar |
| :---: | :--- | :--- |
| `0:00 – 2:00` | **Problema y Requisitos** | Alcance de `28` RF, `24` RNF, `28` HU y modelo de `3` roles (`SRS.md`, `modelo-er.drawio`). |
| `2:00 – 4:30` | **Arquitectura y Backend** | Capas `Presentation/Domain/Data`, `8` colecciones Firestore, reglas RBAC (`<= 4` lecturas) y `12` Cloud Functions v2 (`servicios-backend.md`). |
| `4:30 – 8:00` | **Demostración Técnica en Vivo** | 1) Ejecución `npm test` (Emulador Auth+Firestore) y `seed-emulator.mjs`.<br/>2) Flujo en app: Admin crea grupo/matrícula → Instructor inicia sesión y proyecta QR (`#1D4ED8`) → Aprendiz (`#258d19`) escanea, confirma y se rechaza duplicado/token viejo → Reporte de ausencias y `%`. |
| `8:00 – 10:00` | **Calidad, Trazabilidad y Cierre** | Resultados reales de pruebas (Backend + JVM + JaCoCo + Lint), flujo Git `dev → QA → main` (`v0.1.2` → `v0.2.0` → `v0.3.0` → `v1.0.0`) y conclusiones. |

---

## 5. Preguntas Frecuentes de Sustentación y Respuestas Técnicas

- **¿Por qué usaron colecciones raíz planas en Firestore en lugar de subcolecciones profundas?**  
  Porque un Aprendiz consulta su historial transversal y sus grupos sin depender de consultas `CollectionGroup` ni lecturas N+1; además las claves deterministas `{groupId}_{uid}` y `{sessionId}_{uid}` permiten validar pertenencia y duplicidad en `O(1)` dentro del presupuesto de `4` lecturas de Security Rules.
- **¿Cómo garantizan que `documento` y `codigoFicha` no se dupliquen sin `UNIQUE` SQL?**  
  Mediante colecciones índice deterministas (`unique_documents/{documento}` y `group_codes/{codigoFicha}`) escritas atómicamente con `!exists(...)` en transacción/`WriteBatch`.
- **¿Qué pasa si un grupo o aprendiz se desactiva tras haber registrado asistencias?**  
  Se aplica inactivación lógica (`activo = false`, `estado = INACTIVO`) y `allow delete: if false` en reglas, preservando intactos los reportes y auditorías históricas (`RN-06`, `RN-17`).
- **¿Por qué la app requiere internet para registrar asistencia QR?**  
  Por regla `RN-18` / `RNF-24`: validar tokens expirados offline usando la hora local del dispositivo permitiría fraude manipulando el reloj del teléfono; el servidor debe validar `request.time` y el último `qrToken` vigente.
