# AI Agent Handover — Vedic

**Last Updated:** 2026-12-08  
**Version:** `0.2.0-alpha` (`versionCode = 2`)  

---

## 1. Current Development Objective

Completed the **JM-Tube-Inspired In-App Updater & GitHub Releases Update Checker** for Vedic (`jmm1112/Vedic`), including a dedicated full-screen App Update screen, About Vedic integration, periodic 24-hour `WorkManager` background update notifications, startup update prompt, pre-release channel toggle, and strict Play-policy-compliant HTTPS GitHub browser download handoff (no `REQUEST_INSTALL_PACKAGES`).

---

## 2. Most Recent Completed Work (`v0.2.0-alpha`)

1. **In-App Updater & GitHub Releases Update Check (2026-12-08):**
   - Built `:core:network` updater data layer (`VedicSemanticVersion`, `VedicUpdateUrlPolicy`, `VedicReleaseModels` + categorized Markdown `parseReleaseNotes`, `VedicUpdateRepository` backed by dedicated `@UpdaterOkHttpClient` enforcing HTTPS + trusted GitHub hosts only, gracefully handling HTTP 404 / empty release lists).
   - Added persisted `AppUpdatePreferences` (`autoCheckEnabled`, `includePreReleases`, `lastCheckedEpochMs`, `skippedVersionTag`) in `:core:model` & `VedicSettingsStore`, plus 24-hour periodic `VedicUpdateCheckWorker` (`:feature:widgets`) with `App Updates` notification channel and `EXTRA_OPEN_UPDATE_SCREEN` deep-link routing in `MainActivity`.
   - Created JM-Tube-inspired `SettingsUpdateScreen` + `SettingsUpdateViewModel` (`SettingsUpdateRoute`) with dynamic app logo hero, version transition / APK size / publish date fact pills, categorized segmented Release Notes cards, overflow menu (`Check again`, `Skip this version`, `Open in GitHub`), update preferences switches, and Play-compliant bottom action bar launching verified GitHub Release / APK URLs via `Intent.ACTION_VIEW`.
   - Added live **"Check for updates"** row (with `"New"` badge when an update is available) to `Settings → About Vedic`, indexed it in Settings search, and wired a non-intrusive startup update dialog in `MainViewModel` & `VedicAppShell`.
2. **Professional Licences & Data Credits Screen + Legal Deduplication (2026-12-08):**
   - Removed the duplicate `"Open-source licences"` row from `SettingsAboutRouteScreen`'s **Legal** section and upgraded `SettingsLicencesProvenanceScreen.kt` with Open-Source Software Licences at the top (`OssLicensesScreen` untouched) and 12 verified data-source credits.
3. **About Vedic Redesign & Dedicated Full-Screen Changelog (2026-12-08):**
   - Built `SettingsAboutAndChangelogScreens.kt` + `SettingsChangelogRoute` with live `VedicDynamicAppLogo`, Creator & Developer card (`Jagamohan Mahapatra`), and full-screen expandable `SettingsChangelogScreen`.

---

## 3. Build & Test Status (`v0.2.0-alpha`, Observed After Final Edit)

| Check | Result | Notes |
| --- | --- | --- |
| `./gradlew :core:network:testDebugUnitTest :feature:settings:testDebugUnitTest --no-daemon` | **Passed** | `VedicUpdaterTest` (SemVer, HTTPS GitHub URL allowlist, Markdown release notes parser, release evaluation) and `SettingsViewModelTest` passed cleanly |
| `compile_applet` (`:app:assembleDebug`) | **Passed** | All 26 modules compiled cleanly into `app-debug.apk` |

---

## 4. Known Limitations & Pending Verification

- **Bundled Corpus Assets:** `app/src/main/assets/vedic_corpus.db` (701 Bhagavad Gita passages) AND all `41` `.vpack` archives (`143,997` passages, `0` print-markup artifacts) are bundled and verified in `app/src/main/assets/`.
- **Emulator / Physical Device Verification:** No ADB/emulator is available inside the cloud build container; live Material You wallpaper tinting, animated splash feel, and strict multilingual AI replies should be exercised on a streaming emulator or physical device.
- **Roborazzi Baselines:** Visual snapshot baselines (`:app:recordRoborazziDebug` / `:app:verifyRoborazziDebug`) should be refreshed on a workstation to reflect the updated Home, Study, Reader, and Settings UI.
- **Git Status:** No `git commit` or `git push` was performed without explicit user authorization.
