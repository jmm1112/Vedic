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
- **WebView-Free Browser Settings:** `VedicBrowserSettingsScreen` uses `EddySettingsViewModel` implementing `EddySettingsController`, sharing the singleton `AppContainer` (`SettingsStore`, `EddyDatabase`, `ContentBlocker`, `SitePermissions`, `PasswordManager`) without ever constructing `WebViewFactory`, `TabManager`, or any `WebView`.

## 3. Navigation & Entry Points
- **Top-Level Tab (`VedicTopLevelRoute.Browser`):** Optional Research Browser tab controlled by `Settings → Design & Navigation → Vedic Research Browser Tab`. When active, Vedic's bottom navigation bar is hidden so Eddy renders in unobstructed native full-screen mode with its original floating toolbar. Pressing Back when Eddy's internal back stack is empty returns cleanly to Vedic Home.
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
