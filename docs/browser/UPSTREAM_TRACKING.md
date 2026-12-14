# Eddy Browser Upstream Tracking — Vedic

| Field | Value |
| --- | --- |
| **Upstream Repository** | `https://github.com/arcbaseproject/Eddy` |
| **Upstream License** | Apache License 2.0 (`feature/research-browser/LICENSE_EDDY_APACHE_2.0`) |
| **Pinned Upstream Version** | [`0.6.46-beta`](https://github.com/arcbaseproject/Eddy/releases/tag/v0.6.46-beta) (`versionCode = 56` upstream) |
| **Pinned Upstream Commit** | `d50d026eadd8ba225ba3ac3bd8c18093eac54fbd` |
| **Previous Upstream Commit** | `b369678a286943fd0997e4e0f89f1ad1b71b3faf` (`0.6.45-beta`) |
| **Target Module in Vedic** | `:feature:research-browser` (`namespace = "app.eddy.browser"`) |
| **Vedic Integration Layer Package** | `com.vedic.app.feature.researchbrowser.integration` |

## Upstream Sync History

- **2026-12-14 (`0.6.45-beta` `b369678` → `0.6.46-beta` `d50d026`)**
  - Ported the clear-browsing-data page, persisted exit categories, history and preview cleanup, bounded retry of dropped downloads, eight sets of localized labels, and upstream regression tests.
  - Vedic routes both settings entry points to the same page and arms cleanup from the browser session after the pending previous session has been handled. The app keeps its own version, Gradle toolchain, signing, and F-Droid recipe.

- **2026-12-12 (`0.6.44-beta` `0853b82b` → `0.6.45-beta` `b369678`):**
  - **Integrated:** `f153076` (bookmark multi-copy removal chooser & 8 localized `choose_bookmark_to_remove` strings), `dd5f7a6` (download settling before resume), `d1e9bcd` (private session download race/epoch fix), `1473b18` (redirected download validator URL tracking), `29b9dd0` (`saveDataUri` failure rethrow), `4c87569` & `64f563c` (`alwaysIncognito` and same-mode adjacent tab close fixes), `896527f` (asset-first `ContentBlocker` startup + regex-free `isDomain` + `.drop(1)` filter reload).
  - **Excluded intentionally:** `715e31a` (Eddy dynamic-color swatches in `AppearanceSettings.kt` — Vedic owns Appearance centrally), `d7bae12` / `24ada51` (AGP `9.5.3` / `verification-metadata.xml` / Eddy F-Droid manifest — preserve Vedic AGP `9.1.1` toolchain).
  - **Vedic additions preserved/layered:** Non-blocking main-thread `ContentBlocker.awaitFirstLoad()` guard, API 26–28 `FileProvider` fallback in `DownloadEngine.publish()`, centralized `ProvideVedicEddyAppearance`, top toolbar default, `BrowserLoadingStage` / theme-aligned WebView clipping & loading fixes, and Vedic AI / Notes integrations.

## Upstream Sync Checklist (Future Updates)
When pulling a newer commit from `arcbaseproject/Eddy`:
1. Diff `app/src/main/java/app/eddy/browser/` between `d50d026eadd8ba225ba3ac3bd8c18093eac54fbd` and the new target commit.
2. Copy updated files into `feature/research-browser/src/main/java/app/eddy/browser/`, continuing to exclude standalone-only files (`EddyApp.kt`, `MainActivity.kt`, `AppIcon.kt`, `LegalSettings.kt`, `SupportSettings.kt`, `Updates.kt`, `SearchWidget.kt`, `OnboardingScreen.kt`).
3. Re-apply the documented integration hooks listed in `docs/browser/EDDY_INTEGRATION.md` Section 4.
4. Copy any new Room schema JSON files into `feature/research-browser/schemas/app.eddy.browser.data.database.EddyDatabase/` and preserve non-destructive Room migrations.
5. Verify zero `app_name` string collisions across `feature/research-browser/src/main/res/values*/strings.xml`.
6. Audit any new AndroidManifest permissions against Google Play policy (never merge `REQUEST_INSTALL_PACKAGES`, broad storage permissions, launcher aliases, widgets, or default-browser `ACTION_VIEW` intent filters).
7. Re-run `:feature:research-browser:testDebugUnitTest`, `:feature:settings:testDebugUnitTest`, `:app:testFdroidDebugUnitTest` (browser suites), `detekt`, `:app:assembleFdroidDebug`, and `:app:assemblePlaystoreDebug`.
