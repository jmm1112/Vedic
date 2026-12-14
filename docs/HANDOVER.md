# AI Agent Handover — Vedic

**Last Updated:** 2026-12-14

**Version:** `0.0.5` (`versionCode = 5`).

---

## 2026-12-14 — Vedic 0.0.5

- `MainActivity` uses AndroidX SplashScreen for the launch and exit. The Android 12+ vector animation adds a compact orbit around the Vedic emblem. The same vector artwork is static on Android 8–11. The app fades and scales the launch window away once its content draws.
- Android’s animator setting and Vedic’s loaded motion preference govern the custom exit. The app skips the custom exit while opening to the biometric gate. The old Compose splash and its fixed hold were removed.
- Vedic Browser is synced to [Eddy `0.6.46-beta`](https://github.com/arcbaseproject/Eddy/releases/tag/v0.6.46-beta) (vendor commit `d50d026`). Clear now and Clear when I leave have separate choices. Exit cleanup removes persisted tab state and previews when history is selected. The download engine retries a dropped socket twice, reloading persisted resume state for each attempt. [Integration notes](browser/EDDY_INTEGRATION.md)
- **Release verification:** `.\gradlew.bat :feature:research-browser:testDebugUnitTest :app:testFdroidDebugUnitTest :app:testPlaystoreDebugUnitTest detekt :app:lintFdroidRelease :app:assembleFdroidRelease --continue` exited `0`. Browser passed 104 tests. Each app flavor passed 36 tests, including the splash resource checks on API 28 and 34 in light and dark modes. Detekt passed and release lint reported zero errors and 71 warnings. `python tools/security_scan.py` scanned 552 files without findings.
- **Signed F-Droid APK:** `app/build/outputs/apk/fdroid/release/vedic-fdroid-release.apk` (`com.vedic.app`, v0.0.5, code 5, 125,099,930 bytes). SHA-256 `6e585f3038f32fb0c49deec98444cbc793a6d443a684c799bd4d2d4576a618ea`. Android SDK Build Tools `apksigner verify --verbose --print-certs` and `zipalign -c -P 16 4` passed. The signing certificate matches v0.0.4.
- The in-app changelog, Fastlane changelog, and repository release notes cover the changes. See the [v0.0.5 tag](https://github.com/jmm1112/Vedic/tree/v0.0.5) for the release source.

## 2026-12-13 — Vedic 0.0.4

- Vedic Browser branding replaces Eddy in user-visible resources across all eight locales, including error pages and media notifications. New exports and Browser downloads use Vedic names. Existing database identifiers, settings files, and upstream attribution remain compatible.
- The Browser media card retains the paused session for up to 10 minutes and offers Play and 10-second backward and forward jumps. The WebView remembers the players paused by the card and forwards commands to embedded players. Tests cover the pause timeout and notification action dispatch.
- The Notes editor uses the existing Markdown renderer for saved notes and applied AI formatting. Note cards, related notes, and collection entries show formatted excerpts. **Edit note** opens the source editor. The AI preview unwraps complete Markdown responses, including uppercase language tags and tilde fences, while preserving fenced code inside the note.
- Build number and Android version code are now `4`. Release notes and Fastlane changelog are in the repository.
- Focused verification passed across Browser (93 tests), core UI (7), Notes (4), and F-Droid app (34). The Browser branding check covered all eight locale files. A Node harness exercised the shipped playback script for Pause, Play, both seeks, seek bounds, and embedded-frame forwarding. `python tools/security_scan.py` passed across 549 files.
- **Release verification:** `.\gradlew.bat :feature:research-browser:testDebugUnitTest :core:ui:testDebugUnitTest :feature:notes:testDebugUnitTest :app:testFdroidDebugUnitTest detekt :app:lintFdroidRelease :app:assembleFdroidRelease --continue` exited `0`. Detekt reported zero findings. Release lint reported zero errors and 70 warnings.
- **Signed F-Droid APK:** `app/build/outputs/apk/fdroid/release/vedic-fdroid-release.apk` (`com.vedic.app`, v0.0.4, code 4, 125,097,751 bytes). SHA-256 `2169cb9786733ba0520c208e9b2c4dbd1e261dc26a4b6ea2c6ca201c087d8029`. Android SDK Build Tools `apksigner verify --verbose --print-certs` and `zipalign -c -P 16 4` passed. The signing certificate matches v0.0.3.
- **Android 17 emulator:** Installed the signed APK with the notification permission ungranted. The Browser media card stayed visible after Pause, with Play and both seek controls. The audio fixture paused at 45.4 seconds, sought back to 35.4, sought forward to 45.4, and resumed at 45.4. A failed local page showed “Vedic Browser could not load”. A saved sample note showed a formatted excerpt on its card and a rendered heading on reopen. **Edit note** exposed the original Markdown. AI wrapper removal was exercised with deterministic test responses. Rapid typing into a new note on the heavily loaded emulator produced extra drafts. [Known issues](KNOWN_ISSUES.md)

## 2026-12-13 — Browser Background Media Controls

- **Base:** `9e646a1`. The working tree also includes the earlier release label and Browser wallpaper changes.
- Updated `MediaService` to attach an Android `MediaSession` to its existing foreground notification. Its generic title keeps browser page details out of the notification panel. The service supports Pause via the media session and the notification action and removes the card on shutdown. The existing WebView media script forwards Pause to embedded players.
- `MediaServiceTest` reproduced the missing media style before the fix and now checks the attached session, notification action, and idle cleanup. A Node check exercised the shipped media script for parent-frame Pause, rejection of unrelated frame messages, forwarding, playback speed, and seek.
- **Verification:** `.\gradlew.bat :feature:research-browser:testDebugUnitTest :app:testFdroidDebugUnitTest detekt :app:lintFdroidRelease :app:assembleFdroidRelease --continue` exited `0`. All 92 Browser tests and 34 F-Droid app tests passed. Detekt reported zero findings. F-Droid release lint reported zero errors and 70 warnings. `python tools/security_scan.py` passed across 545 files.
- **APK:** `app/build/outputs/apk/fdroid/release/vedic-fdroid-release.apk` (`com.vedic.app`, `0.0.3`, version code `3`, 125,093,415 bytes). SHA-256 `fa505a6b9e92517699ce9fd6615690f36ab8640e16e6871aaf77e190ccdefb95`. Android SDK Build Tools `apksigner verify --verbose` and `zipalign -c -P 16 4` passed.
- **Android 17 emulator:** Installed the signed APK with `POST_NOTIFICATIONS` ungranted, played an HTML audio element, pressed Home, and found **Vedic Browser** with a labeled **Pause** button in the notification shade. Pressing Pause removed the card and changed the web player's state to paused. Android's media-card accessibility description included “by null” when no artist metadata was supplied.

## 2026-12-13 — Release Label and Browser Wallpaper

- The in-app Changelog and repository changelog now label `v0.0.3` as a release.
- Eddy uses one Browser ViewModel for settings and the start page. Vedic's separate Browser Settings screen and active browser now observe the same wallpaper revision from `AppContainer`. This lets the start page reload after a save, replacement, or removal. The existing `home_wallpaper.jpg` file still holds the selected image. [Upstream Eddy wallpaper flow](https://github.com/arcbaseproject/Eddy/blob/2937c38/app/src/main/java/app/eddy/browser/browser/BrowserViewModel.kt)
- **Verification:** `.\gradlew.bat :feature:research-browser:testDebugUnitTest :app:testFdroidDebugUnitTest --tests com.vedic.app.BrowserRenderingRegressionTest detekt :app:assembleFdroidRelease --continue` exited `0` through the Gradle run wrapper. All 90 browser-module tests and six F-Droid app browser regression tests passed. Detekt reported zero findings. `python tools/security_scan.py` passed across 544 files. The wallpaper regression ran in Robolectric. Physical-device picker verification remains open.
- **APK:** `app/build/outputs/apk/fdroid/release/vedic-fdroid-release.apk` (`com.vedic.app`, `0.0.3`, version code `3`, 125,093,415 bytes). SHA-256 `3419f282aedfc383b96ea8fc93e0aa6bf36ab38d622e5d33caa7e696112b88cd`. Android SDK Build Tools `apksigner verify --verbose` and `zipalign -c -P 16 4` passed. The packaged corpus matches the source asset.

## 2026-12-12 — Bundled Bhagavad Gita Corpus CI Fix

- Commit `41b5072` replaced the packaged SQLite database with a snapshot that lacked all 701 licensed Hindi Bhagavad Gita translations. The F-Droid Room integration test failed while checking the translators for verse 2.47. [GitHub Actions run #23](https://github.com/jmm1112/Vedic/actions/runs/48980779036/job/150653001257#step:5:1)
- Restored the Hindi rows, source, license, and indexed translation text from the verified `e7ad386` asset. Rebuilt the full-text index on the pulled database, which preserves its seven IAST corrections. `test_shipped_gita_asset_includes_hindi_translations_and_search` checks the packaged database in the Python gate.
- The first local Android run passed all four corpus tests and exposed a timeout in the bottom-toolbar and bookmark dialog test. The test now opens a home tab explicitly for its rendering assertions.
- **Verification:** `.\gradlew.bat detekt testFdroidDebugUnitTest testPlaystoreDebugUnitTest :core:model:test :core:localisation:test :app:verifyRoborazziPlaystoreDebug --no-daemon --continue` passed, including 33 app tests in each flavor. `python -m pytest tools/data-pipeline/tests -q` passed all 11 tests in a Python 3.13 environment. `python tools/security_scan.py` passed across 544 files.
- `.\gradlew.bat :app:assembleFdroidRelease` built the signed `0.0.3` APK (version code `3`) at `app/build/outputs/apk/fdroid/release/vedic-fdroid-release.apk`. The APK is 125,093,415 bytes with SHA-256 `b0f56f8b662f3672feb0022968567c571f48c763f80118820365476cb362aef4`. The packaged database matches the repaired source asset. Android SDK Build Tools `apksigner verify --verbose` and `zipalign -c -P 16 4` passed.

## 2026-12-12 — Vedic Browser Rendering/Slow-Network Fixes & Eddy `0.6.45-beta` Update (`v0.0.3` Dev Build)

- **Root Causes Fixed:**
  1. **White `#FFFFFF` bands above toolbar & below content (behind floating pill nav bar):** `WebViewFactory.create()` initialized WebViews with hardcoded `Color.WHITE` inside an unclipped `AndroidView` + always-on unclipped `graphicsLayer { translationX = swipe.value }`, with no `zIndex` on `Chrome` and no theme fill behind `eddyHostBottomInsets`.
  2. **Temporary completely white browser screen with missing toolbar/homepage on slow networks:** Premature `about:blank` / non-validated `onPageCommitVisible` / `onPageFinished` / `onProgressChanged(100)` flipped `painted = true`, `TabManager.load()` did not reset `painted = false` on reused WebViews, and `ContentBlocker.awaitFirstLoad()` could block the main thread from `shouldOverrideUrlLoading()` while a duplicate startup filter reload ran.
  3. **Resume & Inset Hardening:** `VedicResearchBrowserScreen` now binds `onActivityCreated`/`onActivityDestroyed` (guarded by `isFinishing || isChangingConfigurations`) and calls `webView.onResume()` on `ON_RESUME`; `VedicAppShell.bottomNavigationOverlapPadding` clamps `NaN`/`±Infinity`/negative values.
- **Upstream Eddy Browser Update (`0853b82b` `0.6.44-beta` → `b369678` `0.6.45-beta`):**
  - **Included:** `f153076` (asset-first regex-free `ContentBlocker` + `.drop(1)` duplicate reload fix + Vedic non-blocking main-thread `awaitFirstLoad()` guard), `dd5f7a6` (`BookmarkDao.forUrl`, `BookmarkManager.ToggleResult`, `Prompt.RemoveBookmark` multi-copy `ChoiceDialog`, localized `choose_bookmark_to_remove` across all 8 locales), `d1e9bcd` / `1473b18` / `29b9dd0` (`privateSessionEpoch`, `privateDownloads` mutex, `sessionOpen` guard, `Transfer` redirect tracking, `saveDataUri` rethrow, preserving Vedic API 26–28 `FileProvider` fallback), `4c87569` & `64f563c` (same-mode adjacent tab close & `alwaysIncognito` last-tab close), `896527f` (localized strings).
  - **Intentionally Excluded:** `715e31a` (Eddy dynamic-color swatches — Vedic owns centralized Appearance), `d7bae12` / `24ada51` (AGP `9.5.3` / `verification-metadata.xml` / Eddy F-Droid manifest — keep Vedic AGP `9.1.1`).
- **Key Modified/Created Files:**
  - Browser rendering & lifecycle: `BrowserTab.kt`, `EddyWebView.kt`, `WebViewFactory.kt`, `EddyWebViewClient.kt`, `EddyChromeClient.kt`, `TabManager.kt`, `BrowserViewModel.kt`, `BrowserScreen.kt`, `VedicResearchBrowserScreen.kt`, `VedicAppShell.kt`.
  - Upstream `0.6.45-beta` port: `Daos.kt`, `BookmarkManager.kt`, `Prompts.kt`, `PromptDialogs.kt`, `ContentBlocker.kt`, `BlobDownloader.kt`, `DownloadEngine.kt`, `ContentBlockerTest.kt`, and 8 `strings.xml` files.
  - Regression tests & release metadata: `BrowserLoadingAndUpstreamRegressionTest.kt` (`9` tests), `BrowserRenderingRegressionTest.kt` (`5` tests incl. Robolectric pixel-sampling across AMOLED Dark, Standard Dark, Warm Light, slow-network inset sweeps, Bottom toolbar mode, and multi-copy bookmark dialog), `SettingsAboutAndChangelogScreens.kt` (`0.0.3` entry), `fastlane/metadata/android/en-US/changelogs/3.txt`, `ADR-006`, and all cross-agent docs.
- **Verification (Post-Final-Edit, Observed 2026-12-12):**
  - Full 26-module unit/Compose/Robolectric pass (`:feature:research-browser` `22` suites / `90` tests, `:app` targeted browser/settings `3` suites / `9` tests, plus all `24` other `:core:*`/`:data:*`/`:feature:*` modules `44` suites / `98` tests): **`69` suites, `197` tests, `0` failures, `0` errors, `0` skipped**.
  - Static analysis & release checks: `detekt` **`0` issues**; `:feature:research-browser:assembleRelease --max-workers=2` **PASSED (`47s`)**; `:feature:research-browser:lintDebug` reported **`0` errors in new/modified code** (`20` pre-existing library-only findings: `3` `:app`-declared `MissingPermission`, `10` upstream `NewApi`, `7` pre-existing `MissingTranslation` — `0` for `choose_bookmark_to_remove`). (`:app:assembleFdroidRelease` hit container OOM during parallel 27-module KSP/R8.)
  - `./gradlew :app:assembleFdroidDebug :app:assemblePlaystoreDebug --console=plain` → **BUILD SUCCESSFUL** (`48s`):
    - `app/build/outputs/apk/fdroid/debug/vedic-fdroid-debug.apk`: `154M`, SHA-256 `818f1a383ccdff797497f60fbcc6dcb7cc1d6d747c24a5d295c13d1bfcc563fa`
    - `app/build/outputs/apk/playstore/debug/vedic-playstore-debug.apk`: `154M`, SHA-256 `e551c3347a3790332d474efb7736e9e08506eac712ffbd091c41a4b225d22214`
  - `python3 tools/security_scan.py`: Scanned `531` files cleanly across all Vedic/browser sources (flagged only untouched pre-existing `app/google-services.json` placeholder).
  - **Corpus snapshot note:** GitHub Actions reproduced the separate corpus failure on `41b5072`. See the corpus fix above.
- **Pending Next Actions:** No Android emulator or ADB device is available in this execution environment; run the manual physical-device visual & slow-network checklist in `docs/browser/BROWSER_TEST_REPORT.md` (Light, Dark, AMOLED Dark, slow network, fast fling, PiP, downloads, multi-copy bookmark removal, and `alwaysIncognito` tab close) and run signed `:app:assembleFdroidRelease` on a machine with sufficient RAM before tagging `v0.0.3`.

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
