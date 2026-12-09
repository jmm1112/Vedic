# AI Agent Handover — Vedic

**Last Updated:** 2026-12-09  
**Version:** `0.0.1` (`versionCode = 1` · 1st Public F-Droid Release APK)

---

## 1. Current Development Objective

Completed the 9-item refinement & F-Droid release cycle: bespoke brand search engine icons (`BrowserSearchEngineGlyph`), verified API-key gate hiding unverified cloud model IDs (`EncryptedCredentialStore` Tink SHA-256 verification stamps + `AiProviderProfile.isApiKeyVerified`), NVIDIA NIM default upgrade to `"nvidia/nemotron-3-ultra-550b-a55b"` upon verification, cross-verified endpoint normalization (`normalizeProviderBaseUrl`), official website update to `https://vedicc.netlify.app/`, upgraded Browser Force Dark AMOLED contrast (`BrowserNewTabStartPage`, omnibox, toolbars, tab cards, and `buildForceDarkInjectionScript`), tighter Home → Today's Verse Devanagari/transliteration spacing, dedicated `ThemePreset.MINIMAL_VEDIC` (`0xFFAC4A12`) color palette synchronized with `VedicAppIcon.MINIMAL_VEDIC`, F-Droid release APK build & verification (`vedic-fdroid-release.apk`), and updated `README.md` / release documentation.

---

## 2. Most Recent Completed Work (`v0.0.1`)

1. **AI Verification Gate, NVIDIA Nemotron Default & Cross-Verified Endpoints:**
   - Added `VerifiedProviderStamp` / `observeVerifiedBaseUrlsByProviderId()` to `EncryptedCredentialStore.kt` and `isApiKeyVerified` / `visibleActiveModelOrNull()` / `headerStatusLabel()` to `AiModels.kt`, hiding cloud model IDs until a valid key verifies (`AiScreen`, `AiQuickProviderSheet`, `SettingsAiScreen`, `NotesViewModel`, `LearningViewModel`, `SanskritAcademySections`, `ReaderViewModel`, `AppBrowserAiBridge`).
   - Changed `AiProviderKind.NVIDIA.defaultModel` from `"meta/llama-3.3-70b-instruct"` to `"nvidia/nemotron-3-ultra-550b-a55b"` (applied on unverified seed migration & initial verification, freely changeable afterward in `AiRepository.kt`).
   - Added `normalizeProviderBaseUrl` (`AiProviders.kt`) across NVIDIA (`integrate.api.nvidia.com/v1`), Gemini (`/v1beta` deduplication + `x-goog-api-key`), Anthropic (`/v1` deduplication + `anthropic-version: 2023-06-01` + `max_tokens = 4096`), OpenAI/Groq/OpenRouter, and Ollama (`/api` deduplication). Refactored `ReaderViewModel.kt` (`executeReaderAutoEnrichment`) to satisfy Detekt complexity/size gates.
2. **Exact Search Engine Icons & Optimized Force-Dark AMOLED Browser Rendering:**
   - Replaced Material placeholder icons in `BrowserSearchEngineGlyph` (`VedicInAppBrowserSheets.kt`) with custom Compose `Canvas` brand emblems for DuckDuckGo, Google (4-color `G`), Google AI Mode (4-color glow ring + Gemini sparkle star), Startpage, Brave Lion, Wikipedia serif `W`, and Qwant `Q`.
   - Fixed Light-theme contrast bugs when **Force Dark Website: AMOLED** is enabled in `VedicInAppBrowserScreen.kt`, `VedicInAppBrowserSheets.kt` (`BrowserNewTabStartPage`, `BrowserTabSwitcherOverlay`, `SwipeableBrowserTabCard`), `BrowserSettingsAndPrivacySheets.kt` (1-tap AMOLED toggle + `"Done"` button), `VedicShieldSheet.kt`, and upgraded `buildForceDarkInjectionScript` (`VedicInAppBrowserModels.kt`). Added Robolectric UI regression test (`VedicBrowserAndShieldUiTest.enablingForceDarkAmoledOnLightAppThemeRendersStartPageAndSearchCardCleanly`).
3. **Minimal Vedic Color Palette, Home Verse Tightening & Website + F-Droid README Update:**
   - Added `ThemePreset.MINIMAL_VEDIC("Minimal Vedic", 0xFFAC4A12)` (`PersonalizationModels.kt`, `VedicPalettes.kt`), bidirectionally linked with `VedicAppIcon.MINIMAL_VEDIC`, verified across all `468` theme/mode/engine contrast pairs (`DesignSystemMatrixContrastTest`).
   - Reduced vertical spacing between Devanagari original text and IAST transliteration inside Home → Today's Verse (`HomeScreen.kt`).
   - Updated official companion website URL to `https://vedicc.netlify.app/` (`SettingsAboutAndChangelogScreens.kt`, `README.md`, `pill-website-light.svg`, `pill-website-dark.svg`, `VedicUpdaterTest.kt`, `docs/PROJECT_STATUS.md`) and refocused `README.md`, `CHANGELOG.md`, `RELEASE_NOTES.md`, and `fastlane/metadata/android/en-US/full_description.txt` on `vedic-fdroid-release.apk`.

---

## 3. Build, Verification & Release Artifact (`v0.0.1`, Observed After Final Code Edits)

| Check / Artifact | Result | Verified Details |
| --- | --- | --- |
| `detekt` | **Passed** | `0` issues across all 26 modules |
| Unit & Compose UI Tests (`testDebugUnitTest`, `:app:testFdroidDebugUnitTest`, `:core:model:test`, `:core:localisation:test`, `:core:navigation:test`) | **Passed** | `56` XML suites, `142` tests, `0` failures, `0` errors, `0` skipped (`AiStreamsAndOrchestratorTest`, `DesignSystemMatrixContrastTest`, `BrowserModelsAndViewersTest`, `VedicBrowserAndShieldUiTest`, `VedicUpdaterTest`, `SettingsViewModelTest`) |
| `:app:verifyRoborazziPlaystoreDebug` | **Passed** | `8/8` `ThemeMatrixScreenshotTest` baselines passing |
| `:app:lintFdroidRelease` | **Passed** | `0` errors |
| `pytest tools/data-pipeline/tests` | **Passed** | `10/10` pass across `.vpack` archives & `vedic_corpus.db` |
| `tools/security_scan.py` | **Passed** | `401` files scanned: `0` secret leaks, `0` forbidden deps/GPL artifacts, MASVS checks pass |
| `vedic-fdroid-release.apk` (`:app:assembleFdroidRelease`) | **Built & Verified** | `124,162,700` B (`118.41 MB`), SHA-256 `DD75EDDCB774F4BDCAFCDD7B8FC9156862001BB41D9B2E971CEA3CD3F877CC05`, `zipalign -c -P 16 4` exit `0`, `apksigner verify` RSA-4096 exit `0` |
| Live Emulator / Physical Device Run | **Not Run Here** | No ADB device/emulator attached during this session |

---

## 4. Known Limitations & Pending Actions

- **Play Store Builds Deferred:** Per current F-Droid focus, `:app:assemblePlaystoreRelease` / `:app:bundlePlaystoreRelease` were not rebuilt after this batch (build config unchanged and `verifyRoborazziPlaystoreDebug` passed).
- **Physical Device / Emulator Field Verification:** Recommend sideloading `app/build/outputs/apk/fdroid/release/vedic-fdroid-release.apk` on a physical Android device to inspect the canvas search-engine emblems, NVIDIA key verification + `nvidia/nemotron-3-ultra-550b-a55b` flow, Minimal Vedic palette sync, and Browser AMOLED Force Dark rendering live.
- **Release Keystore Security:** Keep `C:\Users\Jagamohan\.android\vedic-release.jks` and gitignored `keystore.properties` backed up off-machine; never commit signing credentials.
