# Theme & Visual Architecture — Vedic

**Last Verified:** 2026-12-05 (commit `4d2fd2d`)  
**Companion:** [`DESIGN_SYSTEM.md`](../DESIGN_SYSTEM.md)  
**Key Files:**
- `core/model/src/main/kotlin/com/vedic/app/core/model/PersonalizationModels.kt`
- `core/designsystem/src/main/kotlin/com/vedic/app/core/designsystem/VedicTheme.kt`
- `core/designsystem/src/main/kotlin/com/vedic/app/core/designsystem/VedicPalettes.kt`
- `core/designsystem/src/main/kotlin/com/vedic/app/core/designsystem/VedicRenderCapabilities.kt`
- `core/designsystem/src/main/kotlin/com/vedic/app/core/designsystem/VedicTypography.kt`
- `core/designsystem/src/main/kotlin/com/vedic/app/core/designsystem/VedicShapes.kt`
- `core/datastore/src/main/kotlin/com/vedic/app/core/datastore/VedicSettingsStore.kt`
- `core/ui/src/main/kotlin/com/vedic/app/core/ui/VedicSurfaceComponents.kt`
- `core/ui/src/main/kotlin/com/vedic/app/core/ui/VedicNavigationChrome.kt`

---

## 1. Decoupled Personalization Axes (`UserThemeConfig`)

In Phase 13, Vedic decoupled four previously entangled visual preferences in `UserThemeConfig`:

1. **`DesignStyle` (Surface & Chrome Material):**
   - `MATERIAL_EXPRESSIVE` (`material3:1.5.0` `MaterialExpressiveTheme`, tonal elevation, 8-step `VedicShapes`)
   - `LIQUID_GLASS` (`io.github.kyant0:backdrop:2.0.1` refractive lens + blur + vibrancy)
   - `FROSTED_GLASS` (`dev.chrisbanes.haze:2.1.0` translucent blur + specular rims)
2. **`NavigationBarStyle` (Navigation Chrome Geometry):**
   - `CLASSIC` — Docked 5-tab Material 3 `NavigationBar`
   - `MODERN` — Floating pill-shaped Liquid Glide bar with spring lens stretch, horizontal scrub with haptics, optional selected-tab label beside icon, and scroll-to-hide
3. **`AppearanceMode` (Brightness):**
   - `FOLLOW_SYSTEM`, `LIGHT`, `DARK`
4. **`amoledDarkEnabled` (Boolean):**
   - Independent pure-black (`#000000`) surface override when dark mode is active.
   - Legacy `AppearanceMode.AMOLED_BLACK` JSON is automatically migrated by `migrateLegacyThemeConfigJson(...)` in `VedicSettingsStore.kt` (`ThemeConfigMigrationTest`).

---

## 2. Theme Resolution & Contrast Guarantees

- **12 Palettes (`ThemePreset`):** `SAFFRON`, `SACRED_GOLD`, `MAROON`, `LOTUS_PINK`, `EMERALD_GREEN`, `KRISHNA_BLUE`, `HIMALAYAN_WHITE`, `SANDALWOOD`, `ROYAL_INDIGO`, `MONOCHROME`, `MATERIAL_YOU` (dynamic Android 12+ colors), `CUSTOM` (`customSeedArgb`).
- **Semantic Glass Tokens (`VedicGlassSurfacePalette`):** `VedicPalettes.resolveGlassPalette(...)` computes contrast-verified container, content, and specular rim colors for every `(DesignStyle × ThemePreset × AppearanceMode × AMOLED)` combination.
- **Automated Contrast Proof:** `DesignSystemMatrixContrastTest` verifies `>= 4.5:1`–`7.0:1` WCAG AA contrast across all `432` combinations.

---

## 3. Acyclic Glass Rendering & Capability Guards

- **Capability Guard (`VedicRenderCapabilities`):**
  - `supportsLiquidGlass`: requires `API >= 33` (`TIRAMISU`), `isHardwareAccelerated`, `!isLowRamDevice`, `supportsRuntimeShader`, and `supportsRenderEffect`.
  - `supportsFrostedGlass`: requires `API >= 31` (`S`), `isHardwareAccelerated`, and `supportsRenderEffect`.
  - `reduceTransparency = true` forces `DesignStyle.MATERIAL_EXPRESSIVE` for maximum legibility.
- **Acyclic Backdrop Separation (`VedicTheme.kt` & `VedicAppShell.kt`):**
  - `LocalVedicAmbientBackdrop` / `LocalVedicAmbientHazeState` record only the ambient background.
  - `LocalVedicLayerBackdrop` / `LocalVedicHazeState` record scrollable screen content strictly for sibling overlay navigation chrome (`10.dp` blur).
  - `VedicSurfaceCard` uses GPU-lightweight specular rims + sheen without per-card offscreen `RenderTarget` allocations (`3.11 MB` total `RenderTarget` footprint on API 37).

---

## 4. Typography, Shapes, Motion & Launcher Icons

- **Typography (`VedicTypography.kt`):** `VedicTypography` uses modern `FontFamily.SansSerif` for app UI; `VedicEditorialTypography` preserves serif/editorial styles for scripture reading; bundled `NotoSansDevanagari`, `NotoSerifDevanagari`, `NotoSansOriya`, `NotoSerifOriya` (`SIL OFL 1.1`).
- **Shapes (`VedicShapes.kt`):** 8-step Material 3 Expressive `Shapes` (`extraSmall` `4.dp` through `extraExtraLarge` `36.dp`).
- **Motion:** `AnimationIntensity.FULL` uses `MotionScheme.expressive()`; `SUBTLE` / `REDUCED` use `MotionScheme.standard()` and pause ambient Canvas animations.
- **Launcher Icons (`VedicAppIcon` & `AppIconManager`):** 10 `<activity-alias>` entries in `AndroidManifest.xml` (`AppIconManagerTest`).
