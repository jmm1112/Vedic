# Feature: Design Engines, Navigation Bars, Themes & 13-Screen Settings

- **Status:** `IMPLEMENTED AND VERIFIED`
- **Modules:** `:core:designsystem`, `:core:ui`, `:feature:settings`, `:core:datastore`, `:app`

## Key Files & Classes
- `core/designsystem/.../VedicTheme.kt`, `VedicPalettes.kt`, `VedicRenderCapabilities.kt`, `VedicTypography.kt`, `VedicShapes.kt`
- `core/ui/.../VedicNavigationChrome.kt`, `VedicSurfaceComponents.kt`, `VedicSettingsComponents.kt`
- `feature/settings/.../SettingsDashboardScreen.kt`, `SettingsCategory.kt`, `SettingsAppearanceScreen.kt`, `SettingsDesignNavigationScreen.kt`, `SettingsAppIconScreen.kt`, `SettingsReadingAndLanguageScreens.kt`, `SettingsSystemAndDataScreens.kt`, `SettingsViewModel.kt`, `AppIconManager.kt`

## Functionality
- **Decoupled Visual Controls:** `DesignStyle` (`MATERIAL_EXPRESSIVE`, `LIQUID_GLASS`, `FROSTED_GLASS`) × `NavigationBarStyle` (`CLASSIC` 5-tab M3 `NavigationBar`, `MODERN` Liquid Glide floating pill with horizontal scrub & scroll-to-hide) × `AppearanceMode` (`FOLLOW_SYSTEM`, `LIGHT`, `DARK`) × `amoledDarkEnabled`.
- **Contrast & Stability:** `VedicGlassSurfacePalette` guarantees `>= 4.5:1` WCAG AA contrast across all `432` combinations; acyclic `LocalVedicAmbientBackdrop` vs `LocalVedicLayerBackdrop` eliminates cyclic `RenderNode` crashes and keeps `RenderTarget` allocations at `3.11 MB`.
- **13-Screen Categorized Settings + Search:** Accessible from Home's top-right Settings gear button (`>= 48dp` target), covering Appearance, Design & Navigation, Reading Preferences, Language & Script, Vedic AI, App Icon (`10` adaptive `<activity-alias>` icons), Notifications & Widgets, Downloads & Storage, Privacy & Security, Backup & Restore, Accessibility (`reduceTransparency`, `animationIntensity`), About Vedic, and Licences & Provenance (`OssLicensesRoute`).

## Testing
- Verified by `DesignSystemContrastTest`, `DesignSystemMatrixContrastTest`, `DesignSystemFallbackTest`, `ThemeConfigMigrationTest`, `ThemeMatrixScreenshotTest` (`8/8` Roborazzi), `AccessibilityAndScalingTest` (`200%` `fontScale`), `AppIconManagerTest`, `SettingsViewModelTest`, and live API 37 emulator walkthrough.
