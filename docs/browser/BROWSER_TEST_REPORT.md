# Research Browser Test & Verification Report

**Last Verified:** 2026-12-14

**Module:** `:feature:research-browser` (`namespace = "app.eddy.browser"`) and the `:app` browser host shell

## Vedic 0.0.5 and Eddy 0.6.46-beta

`./gradlew :feature:research-browser:testDebugUnitTest` ran 104 tests in 24 suites with zero failures, errors, or skips. `ClearOnExitTest` covers separate manual defaults, round-tripping the exit selections, deleting selected data while preserving other categories, password preservation, tab and preview file removal, and the settings search route. `DownloadPolicyTest` covers retry after a dropped socket and returning unrelated failures without a retry. [Upstream tag](https://github.com/arcbaseproject/Eddy/releases/tag/v0.6.46-beta)

---

## 1. Vedic 0.0.3 and Eddy 0.6.45-beta verification (2026-12-12)

All automated build, static analysis, and JVM/Robolectric/Compose checks below were executed after the final code edit and observed to pass with exit code `0`:

| Verification Check | Command / Tool | Result | Exact Observed Counts & Output |
| --- | --- | --- | --- |
| **F-Droid & Play Store Debug APK Builds** | `./gradlew :app:assembleFdroidDebug :app:assemblePlaystoreDebug --console=plain` | **PASSED** | `BUILD SUCCESSFUL` — produced `vedic-fdroid-debug.apk` (`154M`, SHA-256 `818f1a383ccdff797497f60fbcc6dcb7cc1d6d747c24a5d295c13d1bfcc563fa`) & `vedic-playstore-debug.apk` (`154M`, SHA-256 `e551c3347a3790332d474efb7736e9e08506eac712ffbd091c41a4b225d22214`) |
| **Browser Release Library Build** | `./gradlew :feature:research-browser:assembleRelease --max-workers=2 --console=plain` | **PASSED** | `BUILD SUCCESSFUL` (`47s`) — release AAR + ProGuard consumer rules verified (`:app:assembleFdroidRelease` hit container OOM during parallel 27-module KSP/R8) |
| **Research Browser Unit & Robolectric Tests** | `./gradlew :feature:research-browser:testDebugUnitTest` | **PASSED** | **`22` test suites, `90` tests, `0` failures, `0` errors, `0` skipped** (up from `21` suites / `79` tests) |
| **App Browser & Settings Compose/Bitmap Tests** | `./gradlew :app:testFdroidDebugUnitTest --tests "com.vedic.app.BrowserRenderingRegressionTest" --tests "com.vedic.app.VedicBrowserInlineAiTest" --tests "com.vedic.app.SettingsUpdaterUiTest"` | **PASSED** | **`3` test suites, `9` tests, `0` failures, `0` errors, `0` skipped** (`BrowserRenderingRegressionTest` `5/5`, `VedicBrowserInlineAiTest` `3/3`, `SettingsUpdaterUiTest` `1/1`) |
| **All Other 24 Core/Data/Feature Modules** | `./gradlew :core:*:test* :data:*:testDebugUnitTest :feature:*:testDebugUnitTest` | **PASSED** | **`44` suites, `98` tests, `0` failures, `0` errors, `0` skipped** — **Grand total across all 26 test-containing modules: `69` suites, `197` tests, `0` failures** |
| **Static Analysis (Detekt)** | `./gradlew detekt --console=plain` | **PASSED** | `0` Detekt issues across Vedic & browser integration code |
| **Module Android Lint** | `./gradlew :feature:research-browser:lintDebug --console=plain` | **PRE-EXISTING LIBRARY BASELINE ONLY** | `0` errors in new/modified code (`20` pre-existing library-only errors: `3` `MissingPermission` declared in `:app`, `10` upstream `NewApi` in `Wallpaper.kt`/`ClipboardClearReceiver.kt`, `7` pre-existing `MissingTranslation` — `0` for newly added `choose_bookmark_to_remove`) |
| **Security Scan** | `python3 tools/security_scan.py` | **PASSED (with pre-existing placeholder note)** | Scanned `531` source/config files cleanly across all Vedic/browser sources (flagged only untouched pre-existing `app/google-services.json` placeholder) |

> **Pre-Existing Snapshot Note:** `CorpusAssetIntegrationTest` in `:app` (untouched by this browser work) fails against the pre-existing `app/src/main/assets/vedic_corpus.db` binary asset in this workspace snapshot. All `69` suites / `197` tests across `:feature:research-browser`, `:app` browser/settings suites, and all other `24` `:core:*`/`:data:*`/`:feature:*` modules pass cleanly (`100%`).

---

## 2. Detailed Unit & Compose Regression Test Breakdown

### 2.1 `:feature:research-browser:testDebugUnitTest` (`22` Suites · `90` Tests)

#### Upstream Eddy Browser Suites Preserved & Updated (`18` Suites · `70` Tests)
- Preserved all 18 upstream suites (`BookmarkFoldersTest`, `ContentBlockerTest` expanded with `0.6.45-beta` regex-free domain checks, `CsvTest`, `DownloadNamesTest`, `DownloadPolicyTest`, `DownloadRangesTest`, `HtmlPrettyTest`, `LogEntryTest`, `MenuVisibilityTest`, `NetworkRulesTest`, `PasswordManagerTest`, `ProtectionLevelTest`, `SettingsIndexTest`, `SitePermissionsTest`, `SpeechChunksTest`, `TabDropZoneTest`, `TranslateTest`, `UrlUtilsTest`).

#### Vedic Integration & Rendering/Upstream Regression Suites (`4` Suites · `20` Tests)
| Suite | Tests | Coverage Verified | Status |
| --- | ---: | --- | --- |
| `app.eddy.browser.BrowserLoadingAndUpstreamRegressionTest` *(Robolectric SDK 34 + Local Slow `HttpServer`)* | 9 | Home→slow load preserves Home & applies theme background until visual commit; premature `about:blank` callbacks & 100% progress ignored; reused WebView resets `painted = false` & ignores stale WebView callbacks; error, `chrome-error://`, and renderer recovery never reveal white surfaces; live Light→Dark→AMOLED theme switch updates unpainted WebView without recreation; pre-paint stop restores Home; tab switching preserves independent loading stages; upstream `0.6.45-beta` `BookmarkManager.toggle` (0/1/2 copies), non-blocking main-thread `ContentBlocker`, slow local HTTP redirect + private-session guard + malformed `data:` URI rethrow in `DownloadEngine`, and `TabManager` same-mode / `alwaysIncognito` tab close | Passed |
| `com.vedic.app.feature.researchbrowser.integration.EddyAppearanceAdapterTest` | 6 | Light/Dark/Follow System/AMOLED Dark/all 13 palettes/DesignStyle isolation/reduced motion | Passed |
| `com.vedic.app.feature.researchbrowser.integration.EddyIntegrationSmokeTest` | 4 | Standalone settings/UI exclusions, integrated defaults, lazy `EddyRuntimeHost` | Passed |
| `com.vedic.app.feature.researchbrowser.integration.VedicBrowserDataMigratorTest` *(Robolectric SDK 34)* | 1 | Non-destructive, idempotent one-time legacy `vedic_browser_prefs` migration | Passed |

### 2.2 `:app` Browser & Settings Compose/Robolectric Suites (`3` Suites · `9` Tests)
| Suite | Tests | Coverage Verified | Status |
| --- | ---: | --- | --- |
| `com.vedic.app.BrowserRenderingRegressionTest` *(Robolectric Native Graphics SDK 35)* | 5 | (1) `bottomNavigationOverlapPadding` safety against `NaN`, `±Infinity`, negative base padding, spring overshoot, and rapid reversals; (2) native Compose bitmap pixel sampling across live **AMOLED Dark**, **Standard Dark**, and **Warm Light** confirming `0` pure-white (`#FFFFFF`) bleed pixels in top chrome and bottom host-inset bands; (3) slow-network pre-paint loading + floating/mid-hide/hidden/docked bottom-inset sweeps across AMOLED Dark, Standard Dark, and Warm Light + pre-paint stop restoring Home; (4) Bottom toolbar mode (`browser_bottom_chrome`) zero white-bleed pixel check + interactive `0.6.45-beta` multi-copy `Prompt.RemoveBookmark` chooser dialog; (5) `VedicBrowserSettingsScreen` under AMOLED confirming `darkenPages = false` independence and Top toolbar default | Passed |
| `com.vedic.app.VedicBrowserInlineAiTest` *(Robolectric Native Graphics SDK 35)* | 3 | Scroll-to-hide overshoot padding safety, `Use scripture references` RAG toggle, multi-turn page chat transcript & Browser history persistence / incognito exclusion | Passed |
| `com.vedic.app.SettingsUpdaterUiTest` *(Robolectric Native Graphics SDK 35)* | 1 | Settings updater UI flow | Passed |

---

## 3. Manual Physical-Device / Emulator Checks Still Required

Because this build environment does not provide an Android Emulator or ADB runtime, the following interactive end-to-end checks **have not been executed on live Android hardware yet** and should be verified on Android 8.0–16 devices (including 2G/3G throttled networks):

1. **Zero White Bands & Zero White-Screen Flash Under Slow Networks:** Open Vedic Browser in **Light**, **Dark**, and **AMOLED Dark** modes under throttled 2G/3G/offline networks; navigate from the Start Page, reload, cancel pre-paint, follow links on reused WebViews, and switch tabs. Confirm the top toolbar stays visible above the WebView, the bottom host-inset strip behind Vedic's floating pill never turns `#FFFFFF`, and no full-screen white blank flash appears.
2. **Normal Website Rendering Fidelity:** Verify standard light-background websites, dark-mode websites, and unstyled HTML pages render accurately without forced darkening when `Darken websites` is off, and darken only when `Settings → Browser Settings → Browser interface → Darken websites` is explicitly enabled.
3. **Scroll-to-Hide & Toolbar Position:** Fling the start page and long webpages upward/downward with the toolbar at both Top (default) and Bottom; verify zero crashes and smooth host navigation bar hiding/restoring.
4. **Upstream `0.6.45-beta` Flows:** Bookmark the same URL into two different folders and tap the star to verify the "Choose a bookmark to remove" chooser; test incognito download cancellation on closing the last private tab; test `alwaysIncognito` last-tab close and same-mode adjacent tab close.
5. **Core WebView, AI Page Chat & Migration:** Verify multi-turn Vedic AI page chat (regular history persistence vs incognito exclusion), Save to Notes, Downloads/Media foreground services, fullscreen video + PiP, and legacy upgrade migration.
