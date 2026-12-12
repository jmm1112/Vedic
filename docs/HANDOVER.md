# AI Agent Handover — Vedic

**Last Updated:** 2026-12-12

**Version:** `0.0.3` development build (`versionCode = 3`). Published baseline `v0.0.2`.

---

## Unreleased In-App Updates

- **Base:** `6184010`. The working tree contains the updater feature and the local `0.0.3` version bump. The published version and release tag remain `v0.0.2`.
- **Flow:** `SettingsUpdateViewModel` observes the unique `VedicUpdateDownloadWorker` request and the App Update action bar shows bytes, cancellation, verification, retry, and Install. `VedicUpdateDownloader` streams the official F-Droid release asset into app-private cache. `VedicUpdateInstaller` checks the installed signing certificates and newer version before handing the file to the system installer. Only the F-Droid release manifest requests permission to initiate package installs.
- **Verification (2026-12-12):** `.\gradlew.bat :core:network:testDebugUnitTest :feature:settings:testDebugUnitTest :app:testFdroidDebugUnitTest --tests com.vedic.app.SettingsUpdaterUiTest :app:processPlaystoreReleaseMainManifest :app:assembleFdroidRelease :app:lintFdroidRelease detekt --continue` exited `0`. Network (11), Settings (4), and Compose (1) tests passed. Detekt reported zero findings. Release lint reported zero errors and 70 warnings. The Play release manifest excludes `REQUEST_INSTALL_PACKAGES`. `python tools/security_scan.py` passed across 542 files.
- **APK:** `app/build/outputs/apk/fdroid/release/vedic-fdroid-release.apk` (`com.vedic.app`, `0.0.3`, versionCode `3`, 125,141,187 bytes). SHA-256 `CCBDD45D2093F86F4FD80011098A82B7EE677C7706C5D3D631FCD6C518D4C752`. Android SDK Build Tools `apksigner verify --verbose` and `zipalign -c -P 16 4` exited `0`.
- **Live verification:** Install a same-signed APK with the updater enabled and use a newer GitHub release with the official F-Droid asset. Watch progress, leave and reopen App Update, cancel and retry, then verify Android’s permission and confirmation dialogs. Use the original store to update installations signed by a different key.

## `v0.0.2` Browser Page Chat, Top Toolbar & Release Sync (2026-12-11)

- **Crash diagnosis & fix (`18b1f13`):** A connected API 37 Samsung Galaxy A55 recorded repeated main-thread `IllegalArgumentException: Padding must be non-negative` crashes in the existing Vedic build. `VedicAppShell` clamps the sampled spring value before calculating host overlap padding. The regression test exercises overshoot in both directions.
- **Browser & AI changes (`18b1f13`):** `Settings.toolbarPosition` now defaults to Top. `VedicBrowserAiViewModel`, `VedicBrowserInlineAiSheet`, and `VedicAiOrchestrator` manage the scrollable page transcript and bounded follow-up context with **Use scripture references** toggle (`browserAiCrossCheckScriptures`). Regular threads persist through `AiRepository` under **Browser** in Vedic AI; Incognito remains temporary. See [Browser Architecture](browser/BROWSER_ARCHITECTURE.md#5-vedic-ai-page-chat).
- **Focused verification (`18b1f13`):** `.\gradlew.bat :app:assembleFdroidRelease :app:lintFdroidRelease :feature:research-browser:testDebugUnitTest :core:navigation:test :core:ai:testDebugUnitTest :feature:ai:testDebugUnitTest :app:testFdroidDebugUnitTest detekt --continue` passed (`122` tests across `31` XML reports: Browser `81`, navigation `5`, core AI `6`, AI feature `3`, F-Droid app `27`, `0` failures/errors/skipped; Detekt `0` issues; release lint `0` errors / `70` warnings), following the full `6e9ce64` pass (`72` unique XML suites / `207` tests + `verifyRoborazziPlaystoreDebug` + `pytest`).
- **Final F-Droid APK (`v0.0.2` Build 2):** `app/build/outputs/apk/fdroid/release/vedic-fdroid-release.apk` (`com.vedic.app`, `125,141,035` bytes · `119.34 MiB` / `125.14 MB`, SHA-256 `0A885E8FCE2457D397E13D9C7690B1752D109A6A8F11BF3A000134D92FBAFACB`), verified with `apksigner verify` (RSA-4096) & `zipalign -c -P 16 4`.
- **Device follow-up:** Interactive physical-device walkthrough (immediate fling + live provider check) from [the test report](browser/BROWSER_TEST_REPORT.md#4-manual-physical-device--emulator-checks-still-required) remains pending.

## 1. Current Development Objective

Pulled upstream `444a3fc` (`feat(browser): integrate native Eddy Browser module and settings`), restored missing `v0.0.1` assets and Gradle packaging, and completed all **`v0.0.2`** enhancements plus full test/lint/Roborazzi/release verification for **`vedic-fdroid-release.apk`**:
1. Restored `app/src/main/assets/vedic_corpus.db` (`701` MIT Hindi Bhagavad Gita translations / `2,103` total translations), `base { archivesName.set("vedic") }`, and `fdroid`/`playstore` `productFlavors`.
2. Enabled **Vedic Browser** bottom navigation tab by default (`showResearchBrowserInNavBar = true` + one-time `migrateDefaultsForBrowserTabOnV002Once()`).
3. Upgraded app version to **`0.0.2`** (`versionCode = 2`) with updated in-app Changelog, `CHANGELOG.md`, `RELEASE_NOTES.md`, Fastlane `changelogs/2.txt`, `docs/fdroid/com.vedic.app.yml`, and `README.md`.
4. Added persistent **"Cross-check with Scriptures (Reader)"** toggle (`AiInferencePreferences.browserAiCrossCheckScriptures`) inside Browser inline AI (`VedicBrowserInlineAiSheet`).
5. Integrated **free keyless cloud AI gateways** (**Pollinations AI** as new default active provider, **LLM7.io Gateway**, **AI Horde** async submit/poll, and **`+ Custom Free Gateway`**) while preserving all existing saved BYOK keys and local Ollama/`llama.cpp`/LiteRT-LM configurations.

---

## 2. Most Recent Completed Work (`v0.0.2`)

1. **Corpus & Packaging Restoration (`app/`, `build.gradle.kts`, `config/detekt/baseline.xml`):**
   - Restored `vedic_corpus.db` from `04f19c8` so all `701` MIT Hindi Gita translations pass `CorpusAssetIntegrationTest` (`translations = 2103`).
   - Restored `archivesName = "vedic"`, `fdroid`/`playstore` product flavors, bumped `versionCode = 2` / `versionName = "0.0.2"`, resolved all 4 Vedic Detekt findings cleanly, and added `config/detekt/baseline.xml` scoped strictly to vendored `app/eddy/browser/` sources.
2. **Browser Nav Tab Default ON & Inline Scripture Cross-Check Toggle (`:core:model`, `:core:datastore`, `:core:ai`, `:app`):**
   - Set `UserThemeConfig.showResearchBrowserInNavBar = true` and called `migrateDefaultsForBrowserTabOnV002Once()` in `MainViewModel.init`.
   - Added `AiInferencePreferences.browserAiCrossCheckScriptures: Boolean = true`, conditional RAG vs pure webpage `streamDirectAssistant` routing in `VedicBrowserAiViewModel`, and Material 3 `Switch` toggle in `VedicBrowserInlineAiSheet`.
3. **Free Keyless Cloud AI Gateways (`:core:network`, `:core:ai`, `:feature:ai`, `:feature:settings`):**
   - Added `AiProviderKind.KEYLESS_CLOUD` (`pollinations-free`, `llm7-free`, custom gateways) and `AiProviderKind.AI_HORDE` (`ai-horde-free`), HTTP `402`/`429` `RateLimited` mapping in `AiNetworkClient`, `"Free · No Key"` UI badges, unlocked model selection without requiring an API key, optional token entry, cloud privacy consent notices, and one-time upgrade promotion `promoteDefaultFreeCloudProviderOnce()`.
4. **Release Documentation & Metadata (`CHANGELOG.md`, `RELEASE_NOTES.md`, `README.md`, `PRIVACY_POLICY.md`, `AGENTS.md`, `fastlane/`, `docs/`):**
   - Updated in-app `0.0.2` Changelog, `346`-char `fastlane/metadata/android/en-US/changelogs/2.txt`, `docs/fdroid/com.vedic.app.yml`, `CHANGELOG.md`, `RELEASE_NOTES.md`, `README.md`, `PRIVACY_POLICY.md`, `AGENTS.md`, `docs/PROJECT_STATUS.md`, `docs/FEATURE_STATUS.md`, and `docs/HANDOVER.md`.

---

## 3. Build & Test Verification (Observed After Final Code Edits)

| Check / Artifact | Result | Verified Details |
| --- | --- | --- |
| `detekt` | **Passed** | `0` issues beyond vendored upstream `config/detekt/baseline.xml` |
| Unit & Compose Suites (`testDebugUnitTest`, `:app:testFdroidDebugUnitTest`, `:core:model:test`, `:core:localisation:test`, `:core:navigation:test`) | **Passed** | `72` unique JUnit XML suites, `207` tests (`79` suites / `233` tests across both `:app` flavors), `0` failures, `0` errors, `0` skipped |
| `:app:verifyRoborazziPlaystoreDebug` | **Passed** | Visual regression baselines verified (exit `0`) |
| `:app:lintFdroidRelease` | **Passed** | `0` errors (`70` warnings) |
| `:app:assembleFdroidRelease` | **Passed** | `app/build/outputs/apk/fdroid/release/vedic-fdroid-release.apk` · `125,141,035` B (`119.34 MiB` / `125.14 MB`) · SHA-256 `0A885E8FCE2457D397E13D9C7690B1752D109A6A8F11BF3A000134D92FBAFACB` · `zipalign -c -P 16 4` & `apksigner verify` pass |
| `pytest tools/data-pipeline/tests` | **Passed** | `10 passed` in `7.19s` |
| `tools/security_scan.py` | **Passed** | `535` source/config files scanned, `0` secret leaks, `0` forbidden/GPL artifacts, MASVS checks pass |
| Live Emulator / Physical Device Run | **Not Run Here** | Physical-device E2E fling & live-provider walkthrough pending on target hardware |

---

## 4. Known Limitations & Next Actions

- **GitHub Release (`v0.0.2`):** Synced release notes & docs committed/pushed to `origin/master` with annotated tag `v0.0.2` updated cleanly; upload `app/build/outputs/apk/fdroid/release/vedic-fdroid-release.apk` (`SHA-256: 0A885E8FCE2457D397E13D9C7690B1752D109A6A8F11BF3A000134D92FBAFACB`) with [`RELEASE_NOTES.md`](../RELEASE_NOTES.md) on GitHub Releases.
- **Physical-Device E2E Checklist (`ISS-005`):** Install `vedic-fdroid-release.apk` on physical Android 8.0–16 hardware to manually verify WebView/PiP/biometric vault and live Pollinations/AI Horde queries on device, plus any `.litertlm` local model bundle testing.
