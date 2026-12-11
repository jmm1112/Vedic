# Eddy Browser Native Integration Guide — Vedic

## 1. Upstream Source
- **Project:** Eddy Browser
- **Repository:** `https://github.com/arcbaseproject/Eddy`
- **Licence:** Apache License 2.0 (preserved at `feature/research-browser/LICENSE_EDDY_APACHE_2.0`)
- **Integrated Upstream Version:** `0.6.44-beta` (`versionCode = 65`)
- **Integrated Upstream Commit:** `0853b82b712d32a2ea199ea74d3e9be50e8b62b8`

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
| `browser/BrowserViewModel.kt` | Implemented `EddySettingsController`, wired `EddyRuntimeHost.ensureBrowserSessionStarted`, added `openHostSettings`, `openUrlFromHost`, `openDownloadsFromHost` |
| `browser/BrowserScreen.kt` | Removed standalone `OnboardingScreen`, `DiscordInvite`, and `fetchChangelog()`; wired `LocalEddySecureScreenCallback` |
| `browser/MenuSheet.kt` | Routed Settings tap to `vm.openHostSettings()` (`Vedic → Settings → Browser Settings`) |
| `home/HomeScreen.kt` | Routed Customize tap to `vm.openHostSettings(SettingsPage.START_PAGE)` and wordmark to `R.string.eddy_browser_name` |
| `settings/SettingsPage.kt` | Removed `ABOUT`, `SUPPORT`, `PRIVACY_POLICY`, `TERMS`; titled `APPEARANCE` as `Browser interface` |
| `settings/AppearanceSettings.kt` | Removed duplicate Theme, AMOLED, Dynamic Color, Eddy 6-palette swatches, App Icon; kept Start page, Toolbar, Layout, Motion/Haptics, Page text size, Darken websites; added link to `Vedic → Settings → Appearance` |
| `settings/SettingsScreen.kt` | Switched to `EddySettingsController`; removed `BetaBanner`, `AboutSettings`, `RoleManager`, standalone updates |
| `settings/PrivacySettings.kt` & `SearchSettings.kt` | Switched parameter type from `BrowserViewModel` to `EddySettingsController` |
| `settings/SettingsSearch.kt` | Removed duplicate appearance and standalone entries; added `Darken websites` |
| `passwords/PasswordsScreen.kt` & `browser/SourceScreen.kt` | Extracted WebView-free `PasswordsScreenContent` / `SourceScreenContent` overloads for Vedic Browser Settings; coordinated `FLAG_SECURE` via `LocalEddySecureScreenCallback` |
| `downloads/DownloadEngine.kt`, `DownloadService.kt`, `MediaService.kt`, `ExitCleanupService.kt`, `FilterUpdateService.kt` | Routed through `EddyRuntimeHost`; added API 26–28 compatibility guards for Vedic's `minSdk = 26` |
| `res/values/strings.xml` | Renamed `app_name` to `eddy_browser_name = "Research Browser"` to prevent resource collision with Vedic's `app_name` |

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
