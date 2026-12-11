# Eddy Browser Upstream Tracking — Vedic

| Field | Value |
| --- | --- |
| **Upstream Repository** | `https://github.com/arcbaseproject/Eddy` |
| **Upstream License** | Apache License 2.0 (`feature/research-browser/LICENSE_EDDY_APACHE_2.0`) |
| **Pinned Upstream Version** | `0.6.44-beta` (`versionCode = 65`) |
| **Pinned Upstream Commit** | `0853b82b712d32a2ea199ea74d3e9be50e8b62b8` |
| **Target Module in Vedic** | `:feature:research-browser` (`namespace = "app.eddy.browser"`) |
| **Vedic Integration Layer Package** | `com.vedic.app.feature.researchbrowser.integration` |

## Upstream Sync Checklist (Future Updates)
When pulling a newer commit from `arcbaseproject/Eddy`:
1. Diff `app/src/main/java/app/eddy/browser/` between `0853b82b712d32a2ea199ea74d3e9be50e8b62b8` and the new target commit.
2. Copy updated files into `feature/research-browser/src/main/java/app/eddy/browser/`, continuing to exclude standalone-only files (`EddyApp.kt`, `MainActivity.kt`, `AppIcon.kt`, `LegalSettings.kt`, `SupportSettings.kt`, `Updates.kt`, `SearchWidget.kt`, `OnboardingScreen.kt`).
3. Re-apply the documented integration hooks listed in `docs/browser/EDDY_INTEGRATION.md` Section 4.
4. Copy any new Room schema JSON files into `feature/research-browser/schemas/app.eddy.browser.data.database.EddyDatabase/` and preserve non-destructive Room migrations.
5. Verify zero `app_name` string collisions across `feature/research-browser/src/main/res/values*/strings.xml`.
6. Audit any new AndroidManifest permissions against Google Play policy (never merge `REQUEST_INSTALL_PACKAGES`, broad storage permissions, launcher aliases, widgets, or default-browser `ACTION_VIEW` intent filters).
7. Re-run `:feature:research-browser:testDebugUnitTest`, `:feature:settings:testDebugUnitTest`, and `:app:assembleDebug`.
