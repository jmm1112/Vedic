# AI Agent Handover — Vedic

**Last Updated:** 2026-12-10  
**Version:** `0.0.1` (`versionCode = 1` · Unreleased Native Eddy Browser Integration)

---

## 1. Current Development Objective

Completed the native source-code integration of open-source **Eddy Browser** (`https://github.com/arcbaseproject/Eddy`, Apache License 2.0, pinned at `0.6.44-beta` / `versionCode = 65` / commit `0853b82b712d32a2ea199ea74d3e9be50e8b62b8`) into **Vedic** as a dedicated 27th module (`:feature:research-browser`), completely replacing Vedic's legacy Research Browser while preserving Eddy's original Kotlin/Compose Material 3 Expressive UI, Android System WebView engine, privacy shields, downloads, reader mode, and data architecture.

---

## 2. Most Recent Completed Work (Native Eddy Research Browser Integration)

1. **Dedicated Native Module (`:feature:research-browser`):**
   - Added `:feature:research-browser` (`namespace = "app.eddy.browser"`) to `settings.gradle.kts` and `app/build.gradle.kts`, plus `androidx-webkit` (`1.17.0`) and `androidx-graphics-shapes` (`1.1.0`) to `gradle/libs.versions.toml`.
   - Integrated 86 native Eddy Browser Kotlin source files, Room schemas `1.json..6.json`, JS/filter assets (`eruda.min.js`, `readability.js`, `filters/`), search engine icons, and 8 localized `strings.xml` files (renaming Eddy's library `app_name` to `eddy_browser_name` to avoid shadowing Vedic's launcher label).
   - Built `EddyRuntimeHost` for strict lazy initialization (zero startup impact during normal scripture reading) and wired `VedicResearchBrowserScreen` into `VedicAppShell` for both `VedicTopLevelRoute.Browser` and `InAppBrowserRoute` (hiding Vedic's bottom navigation bar during fullscreen browser sessions) plus PiP/memory/deep-link hooks in `MainActivity`.
2. **Centralized Vedic Appearance & Browser Settings Integration:**
   - Implemented `EddyAppearanceAdapter` mapping Vedic's `UserThemeConfig` (`Light`/`Dark`/`Follow System`, independent `AMOLED Dark`, all 13 `ThemePreset` palettes incl. Material You & Custom Seed, and `AnimationIntensity`) live into `EddyTheme` without recreating WebViews, while isolating Eddy's Material 3 Expressive UI from Vedic's `DesignStyle` (`Vedic Silk`/`Aether Prism`/`Himalayan Mist`) and keeping `darkenPages` independent of AMOLED mode.
   - Added `SettingsCategory.BROWSER_SETTINGS` (`SettingsBrowserRoute`) → `VedicBrowserSettingsScreen` powered by a WebView-free `EddySettingsController` (`EddySettingsViewModel`), routing Eddy's menu **Settings** and Start Page **Customize** straight into `Vedic → Settings → Browser Settings`.
   - Removed duplicate Appearance controls (`Theme`, `AMOLED black`, `Dynamic colors`, 6-palette picker, `App icon`) and standalone Eddy identity (`About Eddy`, `Support`, `Privacy Policy`, `Terms of Service`, `Updates`, `BetaBanner`, `Onboarding`, `DiscordInvite`, `fetchChangelog`, default-browser prompts/intent filters, standalone launcher icons/widget).
3. **Play-Compliant Manifest, Non-Destructive Legacy Migration, Cleanup & Documentation:**
   - Merged only Play-compliant permissions into `app/src/main/AndroidManifest.xml` (no `REQUEST_INSTALL_PACKAGES`, no broad storage permissions, no default-browser intent filters), added `android:supportsPictureInPicture="true"`, and extended `app/src/main/res/xml/file_paths.xml` with `capture/` under Vedic's existing `${applicationId}.fileprovider`.
   - Implemented one-time, idempotent, non-destructive `VedicBrowserDataMigrator` migrating legacy `vedic_browser_prefs` bookmarks, history, built-in/custom search engines (normalizing `{query}` → `%s`), and `forceDarkWebsites` → `darkenPages` into `EddyDatabase` & `SettingsStore`.
   - Retired all legacy Research Browser files (`AppBrowserAiBridge.kt`, 9 files in `core/ui/.../VedicInAppBrowser*` / `Browser*` / `VedicShield*`, and 2 obsolete test files) and strictly isolated browsing data/passwords/incognito from Vedic AI.
   - Added full Apache-2.0 attribution in `SettingsLicencesProvenanceScreen.kt`, `LICENCE.md`, `CONTENT_LICENSES.md`, `feature/research-browser/LICENSE_EDDY_APACHE_2.0`, updated `PRIVACY_POLICY.md`, authored complete `docs/browser/` documentation (8 guides), and synced `AGENTS.md`, `README.md`, `docs/PROJECT_STATUS.md`, `docs/KNOWN_ISSUES.md`, `CHANGELOG.md`, and `RELEASE_NOTES.md`.
4. **Vedic Browser Branding, Dynamic App Logo, Visible Nav Bar & Deep Inline Vedic AI + Notes Integration:**
   - Renamed user-facing `"Research Browser"` to **`Vedic Browser`** (`strings.xml`, `SettingsDesignNavigationScreen`, `SettingsCategory`) and rendered `VedicDynamicAppLogo` live above **"Vedic Browser"** on the Start Page via `LocalEddyBrandLogo` so changing the app icon in `Settings → App Icon` updates the browser Start Page emblem immediately.
   - Enabled Vedic's bottom navigation bar (Classic docked, Modern floating pill, and wide-screen side rail) on `VedicTopLevelRoute.Browser` with clean bottom-inset coordination (`LocalEddyHostBottomPadding` / `LocalEddyHostNavBarDocked`) across Eddy's address bar, Start Page, snackbars, and `TabSwitcher`, automatically hiding the nav bar during fullscreen video, Eddy fullscreen mode, IME typing, and secondary browser overlays while keeping WebView isolated from LayerBackdrop/Haze FBO sampling.
   - Added deep inline **Vedic AI Summarize & Page Research** (`VedicBrowserAiViewModel` + `VedicBrowserInlineAiSheet`) reachable from both the toolbar sparkle button and the browser menu, powered by Vedic's real `VedicAiOrchestrator` (Summarize, Key Takeaways, Scripture Cross-Check with clickable verified citations to `ReaderRoute`, Explain Simply, Quotes & Terms, custom Q&A, 12-language selector, incognito auto-send opt-in, cloud consent gate, one-tap **Save to Vedic Notes** & direct page clipping, and **Continue in Vedic AI** handoff).

---

## 3. Build & Test Verification (Observed After Final Code Edits)

| Check / Artifact | Result | Verified Details |
| --- | --- | --- |
| `compile_applet` (`assembleDebug`) | **Passed** | `Build succeeded - the applet is compiled` across all 27 modules |
| `:feature:research-browser:testDebugUnitTest` | **Passed** | `21` XML suites, `80` tests, `0` failures, `0` errors, `0` skipped (`EddyIntegrationSmokeTest` updated for Vedic Browser branding & `BrowserAiPageContext`) |
| `:feature:settings:testDebugUnitTest` | **Passed** | `2` XML suites, `3` tests, `0` failures, `0` errors, `0` skipped |
| Live Emulator / Physical Device Run | **Not Run Here** | No ADB device/emulator available in this build environment |

---

## 4. Known Limitations & Next Actions

- **Physical-Device E2E Checklist (`ISS-005`):** Install the built APK on Android 8.0–16 hardware and run through the manual verification checklist in [`docs/browser/BROWSER_TEST_REPORT.md`](browser/BROWSER_TEST_REPORT.md) (lazy cold launch, fullscreen bottom-bar hiding, live Appearance switching without WebView reload, `Settings → Browser Settings`, multi-tab/incognito/ad-blocking/downloads/PiP/Reader Mode/biometric password vault, and legacy upgrade migration).
- **Full Repo Regression & Release Packaging:** Before cutting the next public release APK, run the full multi-module test suite (`testDebugUnitTest`), `detekt`, release lint, and `tools/security_scan.py`.
