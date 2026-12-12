# Centralized Appearance Integration — Vedic × Eddy Browser

## 1. Single Source of Truth
Vedic's **`Settings → Appearance`** (`UserThemeConfig`) is the single source of truth for app-wide colors and theme mode across both Vedic and the integrated Research Browser.

`ProvideVedicEddyAppearance` resolves `LocalVedicThemeConfig.current` via `EddyAppearanceAdapter.resolve(...)` and injects a `VedicEddyThemeOverride` into `EddyTheme` via `LocalVedicEddyThemeOverride`.

## 2. Exact Mapping Matrix

| Vedic Setting (`UserThemeConfig`) | Research Browser Behavior (`EddyTheme`) |
| --- | --- |
| `AppearanceMode.LIGHT` | Light `ColorScheme` (always stays Light even if `amoledDarkEnabled == true`) |
| `AppearanceMode.DARK` | Dark `ColorScheme` |
| `AppearanceMode.FOLLOW_SYSTEM` | Dynamically tracks `isSystemInDarkTheme()` |
| `amoledDarkEnabled == true` (in effective Dark) | True `#000000` black `background` and `surface` in browser chrome & settings |
| All 13 `ThemePreset` values (11 curated presets + `MATERIAL_YOU` Dynamic Color + `CUSTOM_SEED`) | Resolved via `VedicPalettes.resolveColorScheme(...)` and applied live to Eddy's `MaterialExpressiveTheme` |
| `DesignStyle` (`Vedic Silk`, `Aether Prism`, `Himalayan Mist`) | **Intentionally isolated:** Research Browser always preserves Eddy's native Material 3 Expressive surfaces without glass/blur FBO overlays over WebView |
| `AnimationIntensity.REDUCED` | Propagated into `LocalReduceMotion` alongside Eddy's own `animations` toggle |
| Incognito Tabs | Preserves Eddy's distinctive dark purple-toned incognito visual identity (and pure black surface when AMOLED Dark is active) |

## 3. Website Darkening Independence
Enabling Vedic's **AMOLED Dark** or **Dark** mode changes only the browser UI chrome (`EddyTheme`). Websites are **not** forcibly darkened unless the user explicitly enables **`Vedic → Settings → Browser Settings → Browser interface → Darken websites`** (`Settings.darkenPages`).

## 4. Live Updates Without WebView Recreation
Because `ProvideVedicEddyAppearance` updates Compose `MaterialTheme.colorScheme` reactively and `BrowserRoot` forwards `scheme.background.toArgb()` synchronously via `SideEffect { vm.setPageBackground(...) }`, changing Vedic's theme mode (`Light`, `Dark`, `Follow System`, `AMOLED Dark`) or colour palette updates browser chrome, host bottom-inset strips, and all active unpainted/loading/errored WebViews immediately without recreating WebViews or losing tab state. Once a webpage commits its first visual frame, `WebViewFactory.applyCommittedPageBackground` restores the standard web canvas so unstyled pages remain readable without white pre-paint flashes.
