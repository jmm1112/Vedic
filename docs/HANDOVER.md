# AI Agent Handover — Vedic

**Last Updated:** 2026-12-09  
**Version:** `0.0.1` (`versionCode = 1` · 1st Public Release APK)

---

## 1. Current Development Objective

Finalized `v0.0.1 (1)` for Vedic's 1st public GitHub/F-Droid/Play Store release: created root `LICENCE.md` and linked `"View Full Licence & Data Audit on GitHub"` directly to it, updated the NVIDIA NIM endpoint to `https://integrate.api.nvidia.com/v1` (with automatic migration of legacy seeded rows), upgraded Vedic AI Chat prompt editing to inline Gemini/ChatGPT-style edit & regenerate, added an optional Navigation Bar toggle for the Vedic Research Browser, and overhauled the Research Browser with inline Vedic AI page analysis, Firefox-style search engine dropdown + custom `%s` engines, Clean/Minimal/Research Hub home screen layouts, `+` tab button with swipe-to-close + 5-second Undo, Chrome-exact Incognito biometric lock + `FLAG_SECURE`, OkHttp Download Manager (live speed/ETA/pause/resume) + built-in Photo, Media3 Video, PDF (`PdfRenderer`), Word (`.docx`), Excel (`.xlsx`/`.csv`), PowerPoint (`.pptx`) & Text/Code viewers, granular History clear (`Today` / `This Week` / `This Month` / `All Time`), and an upgraded AMOLED Force Dark MutationObserver engine moved into Browser Settings.

---

## 2. Most Recent Completed Work (`v0.0.1`)

1. **Categorized Root `LICENCE.md` & Version `0.0.1 (1)`:**
   - Added [`LICENCE.md`](../LICENCE.md) covering application code (`Apache-2.0`), all 41 scripture editions, strict copyright holds, Noto typography (`SIL OFL 1.1`), museum artworks (`CC0` / `CC BY-SA 4.0`), third-party OSS packages, and AI provenance boundaries.
   - Updated `SettingsLicencesProvenanceScreen.kt` to open `https://github.com/jmm1112/Vedic/blob/master/LICENCE.md` directly.
   - Updated version to `0.0.1` (`versionCode = 1`) across `app/build.gradle.kts`, `SettingsAboutAndChangelogScreens.kt`, `VedicUpdaterTest.kt`, `fastlane/metadata/android/en-US/changelogs/1.txt`, `README.md`, `CHANGELOG.md`, `RELEASE_NOTES.md`, `docs/assets/brand/*.svg`, and docs.
2. **NVIDIA NIM Endpoint Fix & Gemini/ChatGPT Inline AI Chat Editing:**
   - Updated `AiProviderKind.NVIDIA.defaultBaseUrl` to `https://integrate.api.nvidia.com/v1` and migrated existing local DB NVIDIA entries in `OfflineAiRepository.ensureDefaultProvidersSeeded()`.
   - Added `UserKnowledgeDao.deleteAiMessagesByIds` and `AiRepository.updateMessageAndTruncateAfter`, plus inline prompt editing + **Save & Regenerate** in `AiChatViewModel` & `AiScreen.kt` (`AiChatViewModelTest`).
3. **Navigation Bar Research Browser Toggle & Full Research Browser Overhaul:**
   - Added `UserThemeConfig.showResearchBrowserInNavBar`, `VedicTopLevelRoute.Browser`, `VedicNavigator.visibleTopLevelTabs`, localized `"Browser"` tab strings (`en`/`hi`/`or`), and the toggle switch under `Settings → Design & Navigation`.
   - Implemented `AppBrowserAiBridge` (`:app`) + `BrowserAiResearchSheet`, `BrowserDownloadController` + `BrowserDownloadsSheet`, `BrowserFileViewerDialog` (Photo, Media3 Video, `PdfRenderer` PDF, `.docx`/`.xlsx`/`.csv`/`.pptx`/text parsers), `BrowserSettingsSheet`, `BrowserIncognitoLockOverlay` + `BiometricPrompt` + `FLAG_SECURE`, swipe-to-close tab cards with 5s Undo, Search History + granular clearing, and upgraded Force Dark AMOLED MutationObserver script (`BrowserModelsAndViewersTest`).

---

## 3. Build, Verification & Release Artifacts (`v0.0.1`, Observed After Final Code Edits)

| Check / Artifact | Result | Verified Details |
| --- | --- | --- |
| `detekt` | **Passed** | `0` issues across all 26 modules |
| Unit Tests (`testDebugUnitTest`, `:app:testFdroidDebugUnitTest`, `:app:testPlaystoreDebugUnitTest`, `:core:model:test`, `:core:localisation:test`, `:core:navigation:test`) | **Passed** | `54` XML suites, `130` tests, `0` failures, `0` errors, `0` skipped |
| `:app:verifyRoborazziPlaystoreDebug` | **Passed** | `8/8` `ThemeMatrixScreenshotTest` baselines passing |
| `:app:lintFdroidRelease` & `:app:lintPlaystoreRelease` | **Passed** | `0` errors (`68` advisory warnings) |
| `cyclonedxBom` (`build/reports/cyclonedx/bom.json`) | **Passed** | `957` components, `0` GMS/Firebase deps |
| `pytest tools/data-pipeline/tests` | **Passed** | `10/10` pass across all 41 `.vpack` archives |
| `tools/security_scan.py` | **Passed** | `0` secret leaks, `0` forbidden deps/GPL artifacts, MASVS checks pass |
| `vedic-fdroid-debug.apk` | **Built & Verified** | `156,622,699` B (`149.37 MB`), SHA-256 `8A0A65A27305829B29BFBCCBA9144BA16B07AF7ACDBEF4360FBED21B2CFB5DD3`, `zipalign -c -P 16 4` & `apksigner` pass |
| `vedic-playstore-debug.apk` | **Built & Verified** | `156,622,699` B (`149.37 MB`), SHA-256 `E2362C91F7A854ED2D0E94145E45F70D15969791151BDFE70C1CB0F4DA4CBCAC`, `zipalign -c -P 16 4` & `apksigner` pass |
| `vedic-fdroid-release.apk` | **Built & Verified** | `123,398,512` B (`117.68 MB`), SHA-256 `55E9F79942E34C557878E4A4DFF0A2ABBC8E7FBC2D41237F02478B43389C30F3`, `zipalign -c -P 16 4` & `apksigner` v2 RSA-4096 pass |
| `vedic-playstore-release.apk` | **Built & Verified** | `123,398,512` B (`117.68 MB`), SHA-256 `55E9F79942E34C557878E4A4DFF0A2ABBC8E7FBC2D41237F02478B43389C30F3`, `zipalign -c -P 16 4` & `apksigner` v2 RSA-4096 pass |
| `vedic-playstore-release.aab` | **Built & Verified** | `124,174,905` B (`118.42 MB`), SHA-256 `4AA638E07C761D00CF4E74D91B11D1BC34DC14F1DF8BA26214385202EDCE4162` |

---

## 4. Known Limitations & Pending Actions

- **Release Keystore Security:** Back up `C:\Users\Jagamohan\.android\vedic-release.jks` and gitignored `keystore.properties` safely off-machine; never commit signing secrets.
- **On-Device Hardware AI / Play Matrix:** Live hardware NPU/GPU `.litertlm` inference and multi-OEM physical device WebView Force Dark testing remain open for field testing.
