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

## Startup Appearance

`MainActivity` installs the AndroidX splash screen before it creates the app window. The light and dark startup themes display the Vedic emblem. Android 12 and newer use an animated vector that rotates the compact orbit and eases the emblem into place. Android 8–11 load the static version of the same artwork.

Once the first app frame draws, the exit listener fades and scales the launch view and removes it. The exit is shorter with Vedic’s **Subtle** motion setting. The listener removes the splash immediately when Android animations are disabled, when the loaded app motion setting is **Reduced**, or when Vedic opens to the biometric lock screen. [Android SplashScreen API](https://developer.android.com/develop/ui/views/launch/splash-screen#customize-animation)

## Testing
- Verified by `DesignSystemContrastTest`, `DesignSystemMatrixContrastTest`, `DesignSystemFallbackTest`, `ThemeConfigMigrationTest`, `ThemeMatrixScreenshotTest` (`8/8` Roborazzi), `AccessibilityAndScalingTest` (`200%` `fontScale`), `AppIconManagerTest`, `SettingsViewModelTest`, and live API 37 emulator walkthrough.

## In-App Update Downloads

**Settings → About Vedic → Check for Updates** preserves the GitHub release notes and update preferences. In the signed F-Droid release build, **Download update** fetches the release’s `vedic-fdroid-release.apk` through a unique, cancellable WorkManager download. The action bar displays animated byte progress and switches to **Install** after verification. A queued transfer waits for a network connection. Completed downloads remain available while the cached APK survives.

Vedic streams the transfer into private cache, validates HTTPS release asset redirects, checks the asset size and available GitHub SHA-256 digest, and verifies the package name, release version, newer version code, and installed signing certificates. **Install** opens the Android Package Installer using a read-only FileProvider URI. On first use Android can require permission to install from Vedic. Return to App Update and tap **Install** again after granting it. If another store signed the installed app with a different key, use that store’s update path. The install permission is scoped to `app/src/fdroidRelease/AndroidManifest.xml`.

JM Tube uses a persistent worker and an installer session callback. Vedic uses the same download and verification stages, with Android’s installer owning the final confirmation. See [Android long-running workers](https://developer.android.com/develop/background-work/background-tasks/persistent/how-to/long-running) and [PackageManager install permission](https://developer.android.com/reference/android/content/pm/PackageManager#canRequestPackageInstalls()).
