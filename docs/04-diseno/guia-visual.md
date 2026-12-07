# Guía de Diseño Visual (Material Design 3) — AsistenciaQR

> **Archivo:** `docs/04-diseno/guia-visual.md`  
> **Versión:** `0.1.2` (Semana 1 — Diseño UI/UX Auditado)

---

## 1. Paleta de Color por Perfil y Estados

Para evitar confusiones operativas entre perfiles durante el uso en aula, cada rol cuenta con un acento primario diferenciado sobre fondos neutros claros (`#F8FAFC` / `#FFFFFF`):

| Perfil / Uso | Color Primario | Contenedor / Fondo Suave | Texto sobre Fondo Suave | Contraste y Regla WCAG AA |
| :--- | :---: | :---: | :---: | :--- |
| **Administrador (`ADMINISTRADOR`)** | `#1E3A8A` (Azul Índigo Oscuro) | `#EEF2FF` | `#0F172A` | `#FFFFFF` sobre `#1E3A8A` (`> 9.4:1`, cumple AA normal y grande). |
| **Instructor (`INSTRUCTOR`)** | `#1D4ED8` (Azul Institucional) | `#EFF6FF` | `#1E3A8A` | `#FFFFFF` sobre `#1D4ED8` (`> 6.7:1`, cumple AA normal y grande). |
| **Aprendiz (`APRENDIZ`)** | `#258d19` (Verde Institucional) | `#EEF8EC` | `#1B6912` | `#FFFFFF` sobre `#258d19` (`4.28:1`): usar **SemiBold/Bold >= 14sp** en botones y encabezados (`>= 3:1` AA texto grande/UI); para texto normal sobre `#EEF8EC` o blanco usar `#1B6912` (`> 6.6:1`). |
| **Éxito / Presente** | `#258d19` | `#E3F6E0` | `#1B6912` | Mismo criterio de contraste verde institucional. |
| **Advertencia / QR Expirado** | `#B45309` | `#FFFBEB` | `#92400E` | `#FFFFFF` sobre `#B45309` (`5.0:1`, cumple AA). |
| **Error / Rechazo / Ausente** | `#DC2626` | `#FEF2F2` | `#991B1B` | `#FFFFFF` sobre `#DC2626` (`4.8:1`, cumple AA). |

---

## 2. Tipografía y Espaciado

- **Tipografía:** Escala Material 3 (`Roboto` / sistema Android):
  - **Títulos de pantalla (`TitleLarge`):** `20sp` SemiBold.
  - **Subtítulos y tarjetas (`TitleMedium`):** `16sp` Bold.
  - **Cuerpo de texto (`BodyMedium`):** `14sp` Regular.
  - **Etiquetas y chips (`LabelSmall`):** `11sp–12sp` Bold.
- **Retícula y espaciado:** Múltiplos de `8dp` (`16dp` margen horizontal estándar de pantalla, `12dp` separación entre tarjetas, esquinas redondeadas `12dp`–`16dp`).

---

## 3. Componentes Reutilizables y Estados Estándar (`presentation/components/`)

Todas las pantallas implementan de forma consistente cuatro estados visuales derivados de `UiState`:

1. **`LoadingStateView`:** Indicador circular centrado o esqueleto con etiqueta descriptiva (*"Cargando sesiones..."*) y bloqueo de doble pulsación en botones (`isLoading = true`).
2. **`EmptyStateView`:** Ícono neutro, título claro y acción sugerida (ej. *"Aún no hay sesiones programadas — Toca + Nueva Sesión"*).
3. **`ErrorRetryCard`:** Banner o tarjeta de error en español comprensible (`#FEF2F2` / `#DC2626`) con botón **"Reintentar"** (`>= 48dp` de alto).
4. **`ConfirmActionDialog`:** Diálogo obligatorio para acciones irreversibles o críticas (cerrar sesión de clase, cancelar sesión, cambiar rol, desactivar usuario o grupo, cerrar sesión de usuario).
5. **`StatusBadge`:** Chips semánticos para estados (`ACTIVA`, `PROGRAMADA`, `CERRADA`, `CANCELADA`, `PRESENTE`, `AUSENTE`, `ACTIVO`, `INACTIVO`).

---

## 4. Adaptabilidad, Accesibilidad y Reglas del Código QR

1. **Invariabilidad del QR (`RNF-16`):** El código QR siempre se dibuja con módulos `#000000` sobre un contenedor `#FFFFFF` con al menos `16dp` de margen interno (*quiet zone*), aun cuando el dispositivo tenga modo oscuro activo.
2. **Área táctil mínima (`RNF-15`):** Todos los botones, chips filtrables e íconos interactivos tendrán un área táctil mínima de `48dp × 48dp`.
3. **Lectores de pantalla (`RNF-15`):** Todo `Icon` o `IconButton` sin texto visible incluirá `contentDescription` en español.
4. **Adaptación a pantallas y teclado (`RNF-23`):**
   - Contenedores de formularios con `verticalScroll(rememberScrollState())` + `imePadding()` para evitar que el teclado oculte botones de guardado.
   - Límites `maxLines` con `TextOverflow.Ellipsis` controlado y soporte para escalado de fuente (`fontScale <= 1.3x`) sin cortar etiquetas críticas.
   - Soporte de `WindowSizeClass` compacto/mediano (en pantallas anchas/tablets las tarjetas estadísticas de `P-03` y el QR `P-09` se centran con `widthIn(max = 560.dp)`).
