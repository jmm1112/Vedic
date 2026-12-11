# Research Browser Test & Verification Report

**Last Verified:** 2026-12-10  
**Module:** `:feature:research-browser` (`namespace = "app.eddy.browser"`)  
**Upstream Reference:** Eddy Browser `0.6.44-beta` (`versionCode = 65`, commit `0853b82b712d32a2ea199ea74d3e9be50e8b62b8`, Apache License 2.0)

---

## 1. Automated Verification Summary (Observed Post-Final-Edit)

All automated build and JVM/Robolectric unit test checks below were executed after the final code edit and observed to pass with exit code `0`:

| Verification Check | Command / Tool | Result | Exact Observed Counts & Output |
| --- | --- | --- | --- |
| **Full 27-Module Debug APK Build** | `compile_applet` (`assembleDebug`) | **PASSED** | `BUILD SUCCESSFUL` — produced `app/build/outputs/apk/debug/app-debug.apk` (`158,295,074` bytes), clean manifest merge, resource merge, Room KSP (`EddyDatabase` v6 + `VedicCorpusDatabase` + `VedicUserDatabase`), Hilt DI, duplicate-class check, and DEX packaging |
| **Research Browser Unit & Robolectric Tests** | `./gradlew :feature:research-browser:testDebugUnitTest` | **PASSED** | **`21` test suites, `79` tests, `0` failures, `0` errors, `0` skipped** |
| **Vedic Settings Unit Tests** | `./gradlew :feature:settings:testDebugUnitTest` | **PASSED** | **`2` test suites, `3` tests, `0` failures, `0` errors, `0` skipped** |

---

## 2. Detailed Unit Test Suite Breakdown

### 2.1 `:feature:research-browser:testDebugUnitTest` (`21` Suites · `79` Tests)

#### Upstream Eddy Browser Suites Preserved (`18` Suites · `68` Tests)
| Suite | Tests | Status |
| --- | ---: | --- |
| `app.eddy.browser.BookmarkFoldersTest` | 3 | Passed |
| `app.eddy.browser.ContentBlockerTest` | 3 | Passed |
| `app.eddy.browser.CsvTest` | 3 | Passed |
| `app.eddy.browser.DownloadNamesTest` | 7 | Passed |
| `app.eddy.browser.DownloadPolicyTest` | 3 | Passed |
| `app.eddy.browser.DownloadRangesTest` | 3 | Passed |
| `app.eddy.browser.HtmlPrettyTest` | 2 | Passed |
| `app.eddy.browser.LogEntryTest` | 1 | Passed |
| `app.eddy.browser.MenuVisibilityTest` | 1 | Passed |
| `app.eddy.browser.NetworkRulesTest` | 11 | Passed |
| `app.eddy.browser.PasswordManagerTest` | 2 | Passed |
| `app.eddy.browser.ProtectionLevelTest` | 1 | Passed |
| `app.eddy.browser.SettingsIndexTest` | 2 | Passed |
| `app.eddy.browser.SitePermissionsTest` | 4 | Passed |
| `app.eddy.browser.SpeechChunksTest` | 6 | Passed |
| `app.eddy.browser.TabDropZoneTest` | 3 | Passed |
| `app.eddy.browser.TranslateTest` | 4 | Passed |
| `app.eddy.browser.UrlUtilsTest` | 9 | Passed |

#### New Vedic Integration Suites (`3` Suites · `11` Tests)
| Suite | Tests | Coverage Verified | Status |
| --- | ---: | --- | --- |
| `com.vedic.app.feature.researchbrowser.integration.EddyAppearanceAdapterTest` | 6 | Light stays light when AMOLED toggle is enabled; Dark + AMOLED yields `#000000` background/surface; `FOLLOW_SYSTEM` reflects system dark + AMOLED; all 13 `ThemePreset` palettes (incl. `MATERIAL_YOU` & `CUSTOM`) resolve distinct light/dark/AMOLED schemes; Vedic `DesignStyle` (`Vedic Silk`/`Aether Prism`/`Himalayan Mist`) does not mutate Eddy M3E colors; `AnimationIntensity.REDUCED` propagates | Passed |
| `com.vedic.app.feature.researchbrowser.integration.EddyIntegrationSmokeTest` | 4 | Standalone `SettingsPage` entries (`ABOUT`, `SUPPORT`, `PRIVACY_POLICY`, `TERMS`) removed while all 10 native browser settings pages remain; duplicate appearance & standalone entries (`theme`, `amoled_black`, `dynamic_colors`, `app_icon`, `check_for_updates`, `default_browser`, `privacy_policy`, `terms_of_service`) excluded from `settingsIndex` while `darken_websites`, `ad_blocking`, `filter_lists`, `saved_passwords` remain; integrated `Settings()` defaults suppress onboarding/Discord/changelog; `EddyRuntimeHost` stays lazy before session launch | Passed |
| `com.vedic.app.feature.researchbrowser.integration.VedicBrowserDataMigratorTest` *(Robolectric SDK 34)* | 1 | Non-destructive, idempotent one-time migration of legacy `vedic_browser_prefs` bookmarks, history, built-in search engine (`brave`), custom `{query}` → `%s` search engine template, and `forceDarkWebsites` → `darkenPages` into Room `EddyDatabase` & DataStore `SettingsStore` without deleting legacy keys | Passed |

### 2.2 `:feature:settings:testDebugUnitTest` (`2` Suites · `3` Tests)
| Suite | Tests | Coverage Verified | Status |
| --- | ---: | --- | --- |
| `com.vedic.app.feature.settings.AppIconManagerTest` | 1 | Dynamic launcher icon alias management unchanged | Passed |
| `com.vedic.app.feature.settings.SettingsViewModelTest` | 2 | `SettingsCategory.BROWSER_SETTINGS` indexed in Vedic Settings search (`"browser"`) and `"eddy-browser"` Apache-2.0 credit present in `VEDIC_DATA_CREDITS` | Passed |

---

## 3. Issues Caught & Fixed During Verification

1. **Legacy `{query}` Custom Search Engine Placeholder Normalization:** `VedicBrowserDataMigratorTest` caught that legacy Vedic custom search engine URL templates using `{query}` (instead of `%s`) were skipped during migration. Updated `VedicBrowserDataMigrator.parseLegacyCustomEngines` to normalize `{query}` → `%s` prior to validation.
2. **Material 3 `ColorScheme` Equality:** `EddyAppearanceAdapterTest` confirmed Material 3 `ColorScheme` uses reference equality rather than structural equality; verified full serialized token equality across `Vedic Silk`, `Aether Prism`, and `Himalayan Mist`.
3. **Manifest & Resource Merging:** Renamed Eddy's library `app_name` string resource to `eddy_browser_name` so Vedic's launcher label (`Vedic`) is never shadowed across any locale (`values`, `values-de`, `values-es`, `values-fr`, `values-it`, `values-pt-rBR`, `values-ru`, `values-zh-rCN`).

---

## 4. Manual Physical-Device / Emulator Checks Still Required

For the Unreleased update, open Browser and immediately fling the start page upward, then scroll back down. Repeat after opening a long webpage and with the toolbar at Top and Bottom. Verify the host navigation hides and returns while Vedic stays foregrounded. In page chat, run a summary and two follow-ups, check that the earlier turns remain visible, then reopen the conversation from **Chat history** after restarting. Also verify that an incognito question is absent from Threads.

The automated update checks passed for toolbar preferences, padding overshoot, the page chat transcript and inference context, regular and incognito history handling, and history navigation. See [Handover](../HANDOVER.md#unreleased-browser-update-2026-12-11) for the exact Gradle command and APK verification.


Because this build environment does not provide an Android Emulator or ADB runtime, the following interactive end-to-end checks **have not been executed on a live device yet** and should be run on Android 8.0–16 hardware:

1. **Cold Launch & Lazy Initialization:** Launch Vedic into `Home` / `Library` / `Reader` and confirm zero WebView initialization lag or memory growth before opening Research Browser.
2. **Fullscreen Browser & Bottom Bar Isolation:** Open Research Browser from the optional `Browser` tab and from an external link (`InAppBrowserRoute`); verify Vedic's bottom navigation bar hides cleanly and Back returns predictably to Vedic.
3. **Live Appearance Sync Without WebView Reload:** Load a webpage in Research Browser, switch `Vedic → Settings → Appearance` across `Light`, `Dark`, `Follow System`, `AMOLED Dark`, `Minimal Vedic`, `Material You`, and `Custom Accent`, and return to confirm live theme updates without recreating or reloading WebViews. Verify `Darken websites` works independently of AMOLED Dark.
4. **Centralized Browser Settings (`Settings → Browser Settings`):** Open from both Vedic Settings and Eddy's menu **Settings** / Start Page **Customize**; test search, filter list updates, site permissions, Saved Passwords biometric unlock, data export/import, and Reset Settings.
5. **Core WebView & Media Features:** Test multi-tab browsing, private/incognito tab isolation (`FLAG_SECURE` + exit cleanup), ad/tracker/cookie-banner blocking, downloads notification & foreground service (`DownloadService`), background audio (`MediaService`), fullscreen video + Picture-in-Picture (`onUserLeaveHint`), Reader Mode, Page Capture sharing via `${applicationId}.fileprovider`, and Eruda/View Source.
6. **Legacy Upgrade Migration:** Upgrade over a previous Vedic build with legacy bookmarks/history/custom search engines in `vedic_browser_prefs` and confirm one-time migration into Eddy's bookmarks/history/search settings.
