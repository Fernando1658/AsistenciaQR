# Guía de Diseño Visual (Material Design 3) — AsistenciaQR

> **Archivo:** `docs/04-diseno/guia-visual.md`  
> **Versión:** `0.1.0` (Semana 1 — Diseño UI/UX)

---

## 1. Paleta de Color por Perfil

Para evitar confusiones operativas entre perfiles durante el uso en aula, cada rol cuenta con un acento primario diferenciado sobre fondos neutros claros (`#F8FAFC` / `#FFFFFF`), cumpliendo contraste WCAG AA (>= 4.5:1 en texto sobre botones):

| Perfil / Uso | Color Primario | Contenedor / Fondo Suave | Texto sobre Primario |
| :--- | :---: | :---: | :---: |
| **Administrador (`ADMINISTRADOR`)** | `#1E3A8A` (Azul Índigo Oscuro) | `#EEF2FF` | `#FFFFFF` |
| **Instructor (`INSTRUCTOR`)** | `#1D4ED8` (Azul Institucional) | `#EFF6FF` | `#FFFFFF` |
| **Aprendiz (`APRENDIZ`)** | `#258d19` (Verde Institucional) | `#EEF8EC` | `#FFFFFF` |
| **Éxito / Presente** | `#258d19` | `#E3F6E0` | `#FFFFFF` |
| **Advertencia / QR Expirado** | `#B45309` | `#FFFBEB` | `#FFFFFF` |
| **Error / Rechazo / Ausente** | `#DC2626` | `#FEF2F2` | `#FFFFFF` |

---

## 2. Tipografía y Espaciado
- **Tipografía:** Escala estándar Material 3 (`Roboto` / sistema Android):
  - Títulos de pantalla (`TitleLarge`): `20sp` SemiBold.
  - Subtítulos y tarjetas (`TitleMedium`): `16sp` Bold.
  - Cuerpo de texto (`BodyMedium`): `14sp` Regular.
  - Etiquetas y chips (`LabelSmall`): `11sp–12sp` Bold.
- **Retícula y espaciado:** Múltiplos de `8dp` (`16dp` margen horizontal estándar de pantalla, `12dp` separación entre tarjetas, esquinas redondeadas `12dp`–`16dp`).

---

## 3. Reglas de Contraste del Código QR y Accesibilidad
1. **Invariabilidad del QR:** El código QR siempre se dibuja con módulos `#000000` sobre un contenedor `#FFFFFF` con al menos `16dp` de margen interno (*quiet zone*), aun cuando el dispositivo tenga modo oscuro activo (`RNF-16`).
2. **Área táctil mínima:** Todos los botones, chips filtrables e íconos interactivos tendrán un tamaño mínimo de `48dp × 48dp` (`RNF-15`).
3. **Lectores de pantalla:** Cada ícono sin texto adjunto incluirá `contentDescription` descriptivo en español.
