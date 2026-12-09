# AI Agent Handover — Vedic

**Last Updated:** 2026-12-09  
**Version:** `0.0.1` (`versionCode = 1` · 1st Public Release APK)

---

## 1. Current Development Objective

Completed full Hindi (`hi`) offline integration + `Settings → Language & Script` secondary-language status fix (`Secondary Language: Hindi (हिन्दी)` now dynamically resolves `Available Offline`), fixed the Research Browser auto-close / ANR / WebView hardware-layer bugs (`WebSettings.getDefaultUserAgent` + `BrowserPersistenceStore` + `OkHttpClient` moved off the main thread, `VedicAppShell` `layerBackdrop`/`hazeSource` excluded from `VedicTopLevelRoute.Browser`, `onRenderProcessGone` crash recovery, non-blocking `AppBrowserAiBridge.resolveUiSummary()`), converted the Search Engine chip to icon-only while showing icon + engine name inside the dropdown menu, added **Google AI Mode** (`https://www.google.com/search?udm=50&aep=11&q=%s`), implemented **Vedic Shield & Privacy** (`VedicShieldEngine.kt`, `VedicShieldSheet.kt`, live toolbar badge) natively in Vedic UI/themes, and verified all unit/UI tests + signed APK/AAB builds + live emulator E2E run.

---

## 2. Most Recent Completed Work (`v0.0.1`)

1. **Settings Secondary Hindi Status & Research Browser Discoverability:**
   - Replaced hardcoded `setOf("en", "sa")` in `SettingsViewModel.kt` with dynamic scripture translation language resolution + Devanagari/glossary `PARTIALLY_AVAILABLE` fallback in `LanguageCoverageResolver.kt` (`SettingsViewModelTest`, `LanguageAndExplanationResolverTest`).
   - Restored `CHANGELOG.md` (`v0.0.1 (1)`), confirmed `Vedic Research Browser Tab` toggle (`showResearchBrowserInNavBar`) inside `SettingsDesignNavigationScreen.kt`, and added `"Vedic Research Browser Tab"` + `"browser"`, `"research"`, `"incognito"` keywords to `SettingsCategory.kt`.
2. **Research Browser Crash Fix, Search Engine UX, Google AI Mode & Vedic Shield & Privacy:**
   - Eliminated main-thread stalls/crashes on Browser open (`VedicInAppBrowserScreen.kt`, `BrowserDownloadManager.kt`, `AppBrowserAiBridge.kt`), excluded `VedicTopLevelRoute.Browser` from offscreen `layerBackdrop`/`hazeSource` recording (`VedicAppShell.kt`), added `onRenderProcessGone` recovery and safe `createConfiguredBrowserWebViewOrNull` fallback (`VedicInAppBrowserModels.kt`).
   - Added **Google AI Mode** (`google_ai`) to `VEDIC_BUILTIN_SEARCH_ENGINES`, updated `BrowserSearchEngineDropdownChip` (`VedicInAppBrowserSheets.kt`) to render icon-only in the search bar chip and icon + name inside the dropdown menu (`VedicBrowserAndShieldUiTest`).
   - Built **Vedic Shield & Privacy** (`VedicShieldEngine.kt`, `VedicShieldSheet.kt`) ported cleanly from the user's Arc Shield & Privacy reference into Vedic `VedicSurfaceCard` + Material 3 Expressive / Liquid Glass / Frosted Glass / AMOLED UI (`BrowserModelsAndViewersTest`, `VedicBrowserAndShieldUiTest`, live emulator verified).
3. **Verified Hindi Offline Translations & All-41-Scripture Parity (`BundledCorpusBootstrapper` `v8.0.0`):**
   - Integrated clean `MIT`-licensed Hindi Bhagavad Gita translations (`deepakrakshit/bhagavad-gita-dataset`) across all `701/701` passages into `datasets/normalised/bhagavad-gita/`, `bhagavad-gita.vpack`, and `app/src/main/assets/vedic_corpus.db`; recovered 2 additional Hindi/English pairs in `chanakya-niti.vpack` (`276/343`); and populated `titleHi` across `odia-bhagabata.vpack`, `samaveda-griffith.vpack`, and `vivekachudamani.vpack` (`41/41` complete).
   - Added `IndicTransliterator.transliterateFromOdia`, created `OfflineWordMeaningLexiconHi.kt` (`984/984` terms mirroring 100% of `OfflineWordMeaningLexicon.kt`), upgraded `OfflineWordMeaningResolver`, `ScriptureExplanationResolver`, `LanguageCoverageResolver`, `ReaderViewModel`, `ReaderScreen`, `ReaderExplanationAndLanguageCards`, `NotesHomeScreen`, `SettingsLicencesProvenanceScreen`, `LICENCE.md`, `CONTENT_LICENSES.md`, `DATA_SOURCES.md`, and `TRANSLATION_COVERAGE.md`.

---

## 3. Build, Verification & Release Artifacts (`v0.0.1`, Observed After Final Code Edits)

| Check / Artifact | Result | Verified Details |
| --- | --- | --- |
| `detekt` | **Passed** | `0` issues across all 26 modules |
| Unit & Compose UI Tests (`testDebugUnitTest`, `:app:testFdroidDebugUnitTest`, `:app:testPlaystoreDebugUnitTest`, `:core:model:test`, `:core:localisation:test`, `:core:navigation:test`) | **Passed** | `56` XML suites, `140` tests, `0` failures, `0` errors, `0` skipped (incl. `BrowserModelsAndViewersTest`, `VedicBrowserAndShieldUiTest`, `SettingsViewModelTest`) |
| `:app:verifyRoborazziPlaystoreDebug` | **Passed** | `8/8` `ThemeMatrixScreenshotTest` baselines passing |
| `:app:lintFdroidRelease` & `:app:lintPlaystoreRelease` | **Passed** | `0` errors (`68` advisory warnings) |
| `cyclonedxBom` (`build/reports/cyclonedx/bom.json`) | **Passed** | `957` components, `0` GMS/Firebase deps |
| `pytest tools/data-pipeline/tests` | **Passed** | `10/10` pass across all 41 `.vpack` archives & `vedic_corpus.db` |
| `tools/security_scan.py` | **Passed** | `401` files scanned: `0` secret leaks, `0` forbidden deps/GPL artifacts, MASVS checks pass |
| Live Emulator E2E (`vedic-playstore-release.apk`) | **Passed** | Verified `Secondary Language: Hindi (हिन्दी)` = `Available Offline`, Browser tab stable (`PID 9134`, 0 `AndroidRuntime` errors), icon-only chip, dropdown icons + `Google AI Mode`, & `Vedic Shield & Privacy` |
| `vedic-fdroid-debug.apk` | **Built & Verified** | `164,858,605` B (`157.22 MB`), SHA-256 `1DEC32419B37D105C0629587CAA03F67E878FDCE3DFC6E838F2EE45F4493AD7D`, `zipalign -c -P 16 4` & `apksigner` pass |
| `vedic-playstore-debug.apk` | **Built & Verified** | `164,858,605` B (`157.22 MB`), SHA-256 `F0366CB45847449102867110517C6345CD8D2E6547BBAEF8C4AAC574A3C899FA`, `zipalign -c -P 16 4` & `apksigner` pass |
| `vedic-fdroid-release.apk` | **Built & Verified** | `124,146,316` B (`118.39 MB`), SHA-256 `84EE7E8EA17F0D080E73CCEF043ED4B005F7EB4D0215BC7332EE76232732BBF1`, `zipalign -c -P 16 4` & `apksigner` v2 RSA-4096 pass |
| `vedic-playstore-release.apk` | **Built & Verified** | `124,146,316` B (`118.39 MB`), SHA-256 `84EE7E8EA17F0D080E73CCEF043ED4B005F7EB4D0215BC7332EE76232732BBF1`, `zipalign -c -P 16 4` & `apksigner` v2 RSA-4096 pass |
| `vedic-playstore-release.aab` | **Built & Verified** | `125,035,895` B (`119.24 MB`), SHA-256 `D9FBFD51F5EABC0FD09486972E836651118930C27CA6950F1F88F77B12297563`, `jarsigner -verify` passes |

---

## 4. Known Limitations & Pending Actions

- **Hindi Prose Translation Scope:** Copyrighted modern Hindi editions (*Swami Ramsukhdas* Gita Press, *Swami Chinmayananda*, *Swami Tejomayananda*) remain intentionally excluded (`license_policy.py`), and `38` Sanskrit/Odia scriptures without open public-domain Hindi verse-by-verse datasets display Devanagari script (`Odia Bhagabata` via `IndicTransliterator.transliterateFromOdia`), the `984`-term Hindi offline word-by-word glossary, Hindi study summaries, and optional clearly labeled AI translation (`AI_GENERATED`).
- **Release Keystore Security:** Back up `C:\Users\Jagamohan\.android\vedic-release.jks` and gitignored `keystore.properties` safely off-machine; never commit signing secrets.
- **On-Device Hardware AI / Play Matrix:** Live hardware NPU/GPU `.litertlm` inference and multi-OEM physical device WebView Force Dark testing remain open for field testing.
