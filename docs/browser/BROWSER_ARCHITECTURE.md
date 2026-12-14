# Research Browser Architecture — Vedic

## 1. Overview
Vedic's **Research Browser** is powered by a native source-code integration of the open-source **Eddy Browser** (`https://github.com/arcbaseproject/Eddy`, Apache License 2.0, Android System WebView + Kotlin + Jetpack Compose + Material 3 Expressive).

It completely replaces Vedic's legacy Research Browser (`VedicInAppBrowserScreen`, `VedicShieldEngine`, `BrowserDownloadManager`, etc.) while keeping Eddy Browser's original architecture, visual craft, gestures, performance, Room database, and DataStore preferences intact inside a dedicated library module: **`:feature:research-browser`**.

## 2. Module & Boundary Design

```mermaid
flowchart TD
    App[":app (MainActivity, VedicAppShell, NavDisplay)"] --> RB[":feature:research-browser"]
    App --> Settings[":feature:settings (SettingsCategory.BROWSER_SETTINGS)"]
    RB --> CoreModel[":core:model (UserThemeConfig, ThemePreset, AppearanceMode)"]
    RB --> CoreDS[":core:designsystem (VedicPalettes, LocalVedicThemeConfig)"]
    RB --> EddyEngine["app.eddy.browser.* (Native Eddy WebView, Room, DataStore, M3E UI)"]
    RB --> Integration["com.vedic.app.feature.researchbrowser.integration.*"]
```

- **Zero Feature-to-Feature Coupling:** `:feature:settings` does **not** depend on `:feature:research-browser`. `SettingsCategory.BROWSER_SETTINGS` routes via `SettingsBrowserRoute` inside `:app`'s `VedicAppShell` directly to `VedicBrowserSettingsScreen`.
- **Zero Impact on Scripture Launch (`Lazy Startup`):** `EddyRuntimeHost` lazily creates `AppContainer` only on first access to Research Browser or `Vedic → Settings → Browser Settings`. `ensureBrowserSessionStarted()` (WebView warmup, filter lists, notification channels, download collector, legacy migration) is invoked only when the Research Browser UI itself opens.
- **Lazy Browser Settings:** `VedicBrowserSettingsScreen` uses `EddySettingsViewModel` implementing `EddySettingsController`, sharing the singleton `AppContainer` (`SettingsStore`, `EddyDatabase`, `ContentBlocker`, `SitePermissions`, `PasswordManager`) without constructing `WebViewFactory`, `TabManager`, or a `WebView` on entry. Explicit cache deletion may create a temporary WebView.

## 3. Navigation & Entry Points
- **Top-Level Tab (`VedicTopLevelRoute.Browser`):** Optional Research Browser tab controlled by `Settings → Design & Navigation → Vedic Research Browser Tab`. Browser defaults the Eddy toolbar to Top. Vedic's bottom navigation stays available in the main Browser tab and can hide on scroll. Fullscreen and selected browser overlays hide the host bar. The shell clamps each animated visibility sample before passing padding to Eddy's WebView and start page. Pressing Back when Eddy's internal back stack is empty returns cleanly to Vedic Home.
- **Direct Link Route (`InAppBrowserRoute(url, title, openDownloads)`):** Opened from Notes, Vedic AI citations/links, Saved Passwords ("Open site"), and download notifications (`EddyRuntimeHost.ACTION_OPEN_BROWSER_DOWNLOADS`).
- **Centralized Browser Settings (`SettingsBrowserRoute(initialPage)`):** Opened from `Vedic → Settings → Browser Settings`, Eddy's menu **Settings** action, and Eddy's Start Page **Customize** button (landing directly on `START_PAGE`).

## 4. Key Components
| Component | Location | Responsibility |
| --- | --- | --- |
| `EddyRuntimeHost` | `feature/research-browser/.../integration/EddyRuntimeHost.kt` | Lazy singleton `AppContainer` owner, `Strings.install`, `FileProvider` authority, host launch intents, memory trim bridge |
| `EddyAppearanceAdapter` | `feature/research-browser/.../integration/EddyAppearanceAdapter.kt` | Live bridge from Vedic's `UserThemeConfig` into `EddyTheme` without recreating WebViews |
| `VedicBrowserDataMigrator` | `feature/research-browser/.../integration/VedicBrowserDataMigrator.kt` | One-time idempotent non-destructive migration of legacy `vedic_browser_prefs` into `EddyDatabase` & `SettingsStore` |
| `EddySettingsController` / `EddySettingsViewModel` | `feature/research-browser/.../settings/EddySettingsController.kt` | WebView-free settings controller shared between `BrowserViewModel` and `VedicBrowserSettingsScreen` |
| `VedicResearchBrowserScreen` | `feature/research-browser/.../integration/VedicResearchBrowserScreen.kt` | Activity-scoped host composable wiring `BrowserRoot`, file picker, camera capture, fullscreen video/PiP, permissions, print, and `FLAG_SECURE` |
| `VedicBrowserSettingsScreen` | `feature/research-browser/.../integration/VedicBrowserSettingsScreen.kt` | Hosts Eddy's `SettingsScreen`, `PasswordsScreenContent`, and `SourceScreenContent` (App Logs) inside Vedic Settings |

## 5. Vedic AI Page Chat

Open Vedic AI from the browser toolbar or menu on a loaded page. The sheet shows the page identity, quick actions, a scrollable transcript, and a pinned follow-up composer. Regular pages summarize when opened if a provider is ready and any required cloud consent is already saved. Select a quick action or ask a question directly after granting consent. **Use scripture references** enables corpus retrieval for summaries and follow-up questions, and cited passages have Reader shortcuts.

`VedicBrowserAiViewModel` captures the selected page, bounds and escapes webpage text before sending it as an untrusted source, and supplies up to three previous answered turns for follow-ups. Explicit preset requests and typed questions use the same transcript. The app retains the open regular page's chat while the sheet is closed. **Chat history** opens Vedic AI's Threads sheet, and **Continue in Vedic AI** opens the existing conversation by ID.

The existing `AiRepository` stores each regular page thread under the **Browser** folder. Its page title, sent questions, completed replies and scripture citations live in the Vedic user database. Raw page extracts stay in memory. Incognito requires an explicit request, discards the transcript on dismissal, and skips chat history. Save to Notes is an explicit user action.

## 6. WebView Rendering, Clipping & Loading-State Architecture
- **Explicit Loading Lifecycle (`BrowserLoadingStage`):** Each `BrowserTab` tracks `IDLE_HOME` → `STARTING` → `LOADING_BEFORE_FIRST_PAINT` → `AWAITING_VISUAL_COMMIT` → `CONTENT_VISIBLE` (plus `ERROR` and `RENDERER_RECOVERY`) with a monotonic `navigationId` and `pendingUrl`. Premature `about:blank` / `chrome-error://` / stale-WebView callbacks are ignored so the UI never flashes an unpainted white WebView canvas over the Start Page or previous content on slow networks.
- **Theme-Matched Pre-Paint Surface Without Forcing Dark Websites:** `WebViewFactory` paints newly created, reused, or errored WebViews with `host.pageBackground` (kept in sync synchronously via `SideEffect` in `BrowserRoot` across Light, Dark, and AMOLED Dark) and only transitions to `Color.WHITE` inside `applyCommittedPageBackground()` once Chromium commits the real document frame. Plain unstyled HTML pages remain readable, and websites are never forcibly darkened unless `Settings.darkenPages` is enabled.
- **Strict Compositor Clipping & Chrome Z-Ordering:** `Chrome` renders at `.zIndex(1f)` over `browser_page_container`, which paints `MaterialTheme.colorScheme.background` *before* applying `eddyHostBottomInsets(...)` (protecting the strip behind Vedic's floating navigation pill) and clips strictly via `.clipToBounds()` + `WebView.clipToOutline = true`. The horizontal tab-swipe `graphicsLayer` is applied only while dragging (`swipe.value != 0f`, with `clip = true`).
- **Lifecycle & Main-Thread Responsiveness:** `VedicResearchBrowserScreen` binds `TabManager.onActivityCreated`/`onActivityDestroyed` and pairs `ON_STOP`'s `webView.onPause()` with `webView.onResume()` in `ON_RESUME`. `ContentBlocker.awaitFirstLoad()` skips blocking waits on the Android main thread so `shouldOverrideUrlLoading()` never stalls rendering during cold start.

## 7. Background Playback

When Vedic goes to the background from Browser during playback, the foreground `MediaService` publishes a `MediaStyle` notification backed by an Android `MediaSession`. Play and Pause use the standard session commands. The 10-second Back and Forward buttons use custom session commands on newer Android releases and compact notification actions on older releases.

Pausing from the card keeps the current session available for up to 10 minutes without interaction. Play resumes the web players paused by the card. Back and Forward move within the player's available seek range and also work while paused. The WebView document-start script forwards these commands to embedded players. The card uses the generic Vedic Browser title, keeping page titles and URLs out of the notification panel. Android exempts media-session notifications from the runtime notification permission. [Android notification permission](https://developer.android.com/develop/ui/compose/notifications/notification-permission#exemptions)

## 8. Browser Branding

Browser interface copy uses Vedic Browser across all eight resource locales, including offline and loading errors, notifications, and settings. Suggested export filenames use the `vedic-browser-` prefix. The dedicated download directory for new files is `Downloads/Vedic Browser`. Existing browser data and imports use the established database, settings keys, and file formats. Eddy remains credited as the upstream browser.

**Browsing data cleanup.** Both settings entry points call the same clearing routine. The `clear_on_exit` switch keeps its stored value. A new `clear_on_exit_types` key stores the selected categories. Browser startup completes any pending cleanup before restoring tabs, then observes whether cleanup is enabled for the current session. Choosing history in exit cleanup also clears persisted tab state and previews. [Browser settings](BROWSER_SETTINGS.md#browsing-data-and-exit-cleanup)
