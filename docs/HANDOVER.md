# AI Agent Handover — Vedic

**Last Updated:** 2026-12-09  
**Version:** `0.0.1` (`versionCode = 1` · 1st Public F-Droid Release APK)

---

## 1. Current Development Objective

Completed the latest polish & reliability pass and rebuilt the signed `v0.0.1 (1)` F-Droid APK: set `ThemePreset.MINIMAL_VEDIC` (`#AC4A12`) as the default color palette, added the `(Beta)` tag to Browser Settings' `"Web Rendering & AMOLED Dark (Beta)"`, fixed Incognito tab locking end-to-end so Android asks for fingerprint/device PIN/password (or custom in-app passcode) automatically on entry/re-entry, removed the centered swipe-delete icon bleed-through on selected tab cards, eliminated real-device Browser open/tab-switch crash vectors, updated `v0.0.1` release notes, and verified `vedic-fdroid-release.apk`.

---

## 2. Most Recent Completed Work (`v0.0.1`)

1. **Minimal Vedic Default Color Palette & Beta Rendering Label:**
   - Updated `UserThemeConfig.themePreset` default from `ThemePreset.SAFFRON` to `ThemePreset.MINIMAL_VEDIC` and `customSeedArgb` default from `0xFFC85A17` to `0xFFAC4A12` (`PersonalizationModels.kt`), updated fallback palette profiles in `VedicPalettes.kt`, and verified backward-compatible JSON migration alongside fresh-install defaults in `ThemeConfigMigrationTest.kt`.
   - Updated Browser Settings section title to `"Web Rendering & AMOLED Dark (Beta)"` (`BrowserSettingsAndPrivacySheets.kt`) and synced `SettingsAboutAndChangelogScreens.kt` + documentation.
2. **Working Chrome-Style Incognito Tab Lock & Authentication Flow:**
   - Replaced stale `remember { BiometricManager.canAuthenticate(...) }` and silent `onSuccess()` bypasses in `MainActivity.kt` with live `hasSystemDeviceLock()`, `BiometricPrompt` (`BIOMETRIC_WEAK or DEVICE_CREDENTIAL` on API 30+, `setDeviceCredentialAllowed(true)` on API 26–29), and `KeyguardManager.createConfirmDeviceCredentialIntent` fallback via pre-registered `ActivityResultContracts.StartActivityForResult`.
   - Added salted 2048-round SHA-256 custom **Incognito Passcode** storage & verification (`BrowserPreferences`, `createBrowserIncognitoPinCredentials`, `verifyBrowserIncognitoPin`) rendered via non-window M3 scrim overlays (`BrowserSetIncognitoPinDialog`, `BrowserVerifyIncognitoPinDialog`) inside `VedicInAppBrowserScreen` so lock remains active even on devices without OS screen lock.
   - Added `VedicBrowserSessionHolder` in `VedicInAppBrowserModels.kt` to preserve open tabs & lock state across top-level tab navigation, wired auto-prompting on entering Incognito or resuming locked tabs, added an inline `"Lock Incognito tabs"` switch on the Incognito Start Page (`VedicInAppBrowserSheets.kt`), masked Omnibox/WebView content when locked, and verified both OS-auth and custom-PIN flows in `VedicBrowserAndShieldUiTest.kt` (`5/5` pass).
3. **Tab Switcher Cleanliness & Browser Crash Hardening:**
   - Made `SwipeableBrowserTabCard` backgrounds 100% opaque (`compositeOver`) and restricted `SwipeToDismissBox` background rendering to active drags (`dismissDirection != Settled`) aligned to the swipe edge, eliminating the centered `DeleteOutline` icon visible through translucent selected tab cards.
   - Isolated `VedicTopLevelRoute.Browser` and `InAppBrowserRoute` from `LocalVedicLayerBackdrop` / `LocalVedicHazeState` offscreen FBO rendering in `VedicAppShell.kt`, removed off-main-thread `WebSettings.getDefaultUserAgent(context)` calls from `Dispatchers.IO`, added `hasUserEditedPrefs` disk-load guard, cleaned up `WebView` instances & parent containers on `onDispose` / `AndroidView.onRelease`, and eliminated stacked `AlertDialog`-over-`ModalBottomSheet` dialogs.

---

## 3. Build, Verification & Release Artifact (`v0.0.1`, Observed After Final Code Edits)

| Check / Artifact | Result | Verified Details |
| --- | --- | --- |
| `detekt` | **Passed** | `0` issues across all 26 modules |
| Unit & Compose UI Tests (`testDebugUnitTest`, `:app:testFdroidDebugUnitTest`, `:core:model:test`, `:core:localisation:test`, `:core:navigation:test`) | **Passed** | `56` XML suites, `146` tests, `0` failures, `0` errors, `0` skipped (incl. `5/5` `VedicBrowserAndShieldUiTest`, `ThemeConfigMigrationTest`, `DesignSystemMatrixContrastTest`) |
| `:app:verifyRoborazziPlaystoreDebug` | **Passed** | `8/8` `ThemeMatrixScreenshotTest` baselines passing |
| `:app:lintFdroidRelease` | **Passed** | `0` errors |
| `pytest tools/data-pipeline/tests` | **Passed** | `10/10` pass across `.vpack` archives & `vedic_corpus.db` |
| `tools/security_scan.py` | **Passed** | `401` files scanned: `0` secret leaks, `0` forbidden deps/GPL artifacts, MASVS checks pass |
| `vedic-fdroid-release.apk` (`:app:assembleFdroidRelease`) | **Built & Verified** | `124,179,164` B (`118.43 MB`), SHA-256 `B9E9314FE52B4EA2F4EBECACD0FE20DD8B96CC063A59E5C1F67416E51F254D62`, `zipalign -c -P 16 4` exit `0`, `apksigner verify` RSA-4096 exit `0` |
| Live Emulator / Physical Device Run | **Not Run Here** | No ADB device/emulator attached during this session |

---

## 4. Known Limitations & Pending Actions

- **Play Store Builds Deferred:** Per current F-Droid focus, `:app:assemblePlaystoreRelease` / `:app:bundlePlaystoreRelease` were not rebuilt after this batch (build config unchanged and `verifyRoborazziPlaystoreDebug` passed).
- **Physical Device / Emulator Field Verification:** Recommend installing `app/build/outputs/apk/fdroid/release/vedic-fdroid-release.apk` on a physical Android device to live-check Minimal Vedic fresh-install appearance, `"Web Rendering & AMOLED Dark (Beta)"`, Tab Switcher clean selected cards, Browser open/tab-switch stability, and Incognito fingerprint/PIN/passcode lock prompts.
- **Release Keystore Security:** Keep `C:\Users\Jagamohan\.android\vedic-release.jks` and gitignored `keystore.properties` backed up off-machine; never commit signing credentials.
