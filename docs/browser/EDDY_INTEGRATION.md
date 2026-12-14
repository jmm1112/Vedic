# Eddy Browser Native Integration Guide — Vedic

## 1. Upstream Source
- **Project:** Eddy Browser
- **Repository:** `https://github.com/arcbaseproject/Eddy`
- **Licence:** Apache License 2.0 (preserved at `feature/research-browser/LICENSE_EDDY_APACHE_2.0`)
- **Integrated Upstream Version:** `0.6.46-beta` (upstream `versionCode = 56`)
- **Integrated Upstream Commit:** `d50d026eadd8ba225ba3ac3bd8c18093eac54fbd`

## 2. Preserved Upstream Core
The following Eddy subsystems were preserved verbatim inside `:feature:research-browser` (`namespace = "app.eddy.browser"`):
- Android System WebView engine (`EddyWebView`, `EddyWebViewClient`, `EddyChromeClient`, `WebViewFactory`, `TabManager`, `TabSwitcher`, `TabThumbnailManager`)
- Floating bottom/top omnibox, swipe gestures, Find in Page, Reader Mode (`readability.js`), Page Source viewer, DevTools (`eruda.min.js`), Read Aloud, Print, Save PDF/MHT, Video Fullscreen gestures (`VideoGestureLayout`) & PiP
- Room database `EddyDatabase` (schema v6 with full exported schemas `1.json..6.json` and migrations `1..6`)
- DataStore `SettingsStore` + JSON settings export/import
- Content blocking (`ContentBlocker`, bundled `filters/eddy-ads.txt` & `filters/eddy-trackers.txt`, custom filter lists, URL tracking-parameter stripping, Privacy Report)
- Encrypted Password Manager (`PasswordManager` + Android Keystore AES-256-GCM + `ClipboardClearReceiver` 60-second auto-clear)
- Download engine (`DownloadEngine`, `DownloadService`, `BlobDownloader`, `PdfScreen`)
- Bookmarks, History, Site Permissions, Custom Search Engines, Start Page Shortcuts & Wallpaper

## 3. Excluded Standalone-Only Upstream Files
The following standalone-app files were intentionally excluded because Vedic is the host application:
- `EddyApp.kt` (replaced by lazy `EddyRuntimeHost`)
- `MainActivity.kt` (replaced by `VedicResearchBrowserScreen` + `MainActivity` PiP/deep-link hooks)
- `settings/AppIcon.kt` (Vedic owns adaptive app icons centrally in `Settings → App Icon`)
- `settings/LegalSettings.kt`, `settings/SupportSettings.kt` (Vedic owns About, Support, Privacy Policy, and Licences centrally)
- `settings/Updates.kt` (Vedic owns in-app updates via `Settings → About Vedic → Check for Updates`)
- `widget/SearchWidget.kt` (Vedic owns Glance home screen widgets)
- `onboarding/OnboardingScreen.kt` (suppressed; Vedic users enter the browser directly without standalone Eddy onboarding)

## 4. Minimal Integration Modifications to Upstream Files
| Upstream File | Purpose of Modification |
| --- | --- |
| `ui/theme/Theme.kt` | Added `LocalVedicEddyThemeOverride` (live Vedic palette/mode/AMOLED/reduced-motion bridge) and `LocalEddySecureScreenCallback` |
| `AppContainer.kt` | Routed download notification intents via `EddyRuntimeHost.hostLaunchIntent` |
| `data/models/Models.kt` | Defaults the browser toolbar to Top. An existing saved Top or Bottom selection is retained. |
| `browser/BrowserTab.kt`, `EddyWebView.kt`, `WebViewFactory.kt`, `EddyWebViewClient.kt`, `EddyChromeClient.kt`, `TabManager.kt` | Added `BrowserLoadingStage` state machine with `navigationId` / `pendingUrl`, `EddyWebView.appliedBackgroundColor` tracking, `clipToOutline = true`, theme-aligned unpainted WebView background switching to `Color.WHITE` only after validated visual commit, stale-WebView & `about:blank`/`chrome-error://` callback guards, reused-WebView `painted = false` reset, and safe `runCatching` algorithmic darkening check |
| `browser/BrowserViewModel.kt` | Implemented `EddySettingsController`, wired `EddyRuntimeHost.ensureBrowserSessionStarted`, added `openHostSettings`, `openUrlFromHost`, `openDownloadsFromHost`, live `setPageBackground` sync across unpainted WebViews, pre-paint `reloadOrStop` Home restoration, and upstream `0.6.45-beta` `privateSessionEpoch`, bookmark multi-copy chooser, and `.drop(1)` filter reload |
| `browser/BrowserScreen.kt` | Removed standalone `OnboardingScreen`, `DiscordInvite`, and `fetchChangelog()`; wired `LocalEddySecureScreenCallback`; added synchronous `SideEffect` `setPageBackground`, theme-painted root/column/inset surfaces, `.zIndex(1f)` on `Chrome`, strict `.clipToBounds()` on `browser_page_container` & `WebContent`, conditional swipe `graphicsLayer(clip = true)`, and clamped `eddyHostBottomInsets` |
| `privacy/ContentBlocker.kt` | Integrated upstream `0.6.45-beta` asset-first loading and regex-free `isDomain()`, plus a main-thread non-blocking guard in `awaitFirstLoad()` so `shouldOverrideUrlLoading()` never stalls UI rendering |
| `browser/MenuSheet.kt` | Routed Settings tap to `vm.openHostSettings()` (`Vedic → Settings → Browser Settings`) |
| `home/HomeScreen.kt` | Routed Customize tap to `vm.openHostSettings(SettingsPage.START_PAGE)` and wordmark to `R.string.eddy_browser_name` |
| `settings/SettingsPage.kt` | Removed `ABOUT`, `SUPPORT`, `PRIVACY_POLICY`, `TERMS`; titled `APPEARANCE` as `Browser interface` |
| `settings/AppearanceSettings.kt` | Removed duplicate Theme, AMOLED, Dynamic Color, Eddy 6-palette swatches, App Icon; kept Start page, Toolbar, Layout, Motion/Haptics, Page text size, Darken websites; added link to `Vedic → Settings → Appearance` |
| `settings/SettingsScreen.kt` | Switched to `EddySettingsController`; removed `BetaBanner`, `AboutSettings`, `RoleManager`, standalone updates |
| `settings/PrivacySettings.kt` & `SearchSettings.kt` | Switched parameter type from `BrowserViewModel` to `EddySettingsController` |
| `settings/SettingsSearch.kt` | Removed duplicate appearance and standalone entries; added `Darken websites` |
| `passwords/PasswordsScreen.kt` & `browser/SourceScreen.kt` | Extracted WebView-free `PasswordsScreenContent` / `SourceScreenContent` overloads for Vedic Browser Settings; coordinated `FLAG_SECURE` via `LocalEddySecureScreenCallback` |
| `downloads/DownloadEngine.kt`, `BlobDownloader.kt`, `DownloadService.kt`, `MediaService.kt`, `ExitCleanupService.kt`, `FilterUpdateService.kt` | Integrated upstream `0.6.45-beta` private-session download mutex/settling/redirect validator/data-URI failure fixes, routed through `EddyRuntimeHost`, and preserved API 26–28 compatibility guards for Vedic's `minSdk = 26` |
| `res/values*/strings.xml` | Renamed `app_name` to `eddy_browser_name = "Vedic Browser"` to prevent resource collision with Vedic's `app_name` and added localized `choose_bookmark_to_remove` strings from `0.6.45-beta` |

Eddy `0.6.46-beta` adds persisted exit-cleanup categories in `SettingsStore`, the Clear browsing data route under Privacy & security, and bounded connection retries in `DownloadPolicy`. `BrowserViewModel` handles the pending marker before restoring tabs and arms the service after startup. `EddySettingsViewModel` shares the clearing routine with `BrowserViewModel`.

## 5. Retired Legacy Vedic Browser Files
Replaced and removed cleanly:
- `app/src/main/kotlin/com/vedic/app/ai/AppBrowserAiBridge.kt`
- `core/ui/src/main/kotlin/com/vedic/app/core/ui/VedicInAppBrowserScreen.kt`
- `core/ui/src/main/kotlin/com/vedic/app/core/ui/VedicInAppBrowserModels.kt`
- `core/ui/src/main/kotlin/com/vedic/app/core/ui/VedicInAppBrowserSheets.kt`
- `core/ui/src/main/kotlin/com/vedic/app/core/ui/BrowserSettingsAndPrivacySheets.kt`
- `core/ui/src/main/kotlin/com/vedic/app/core/ui/BrowserMediaAndDocumentViewers.kt`
- `core/ui/src/main/kotlin/com/vedic/app/core/ui/BrowserDownloadManager.kt`
- `core/ui/src/main/kotlin/com/vedic/app/core/ui/BrowserAiBridge.kt`
- `core/ui/src/main/kotlin/com/vedic/app/core/ui/VedicShieldEngine.kt`
- `core/ui/src/main/kotlin/com/vedic/app/core/ui/VedicShieldSheet.kt`
