# AI Agent Handover — Vedic

**Last Updated:** 2026-12-09  
**Version:** `0.0.1` (`versionCode = 1` · 1st Public F-Droid Release APK)

---

## 1. Current Development Objective

Prepared the Vedic repository, source code, Fastlane metadata, F-Droid build recipe ([`docs/fdroid/com.vedic.app.yml`](fdroid/com.vedic.app.yml)), and beginner walkthrough ([`docs/FDROID_PUBLISHING_GUIDE.md`](FDROID_PUBLISHING_GUIDE.md)) for **F-Droid (`fdroiddata`)** and **Orion Store** publication, and rebuilt/re-verified `vedic-fdroid-release.apk` (`v0.0.1 (1)`).

---

## 2. Most Recent Completed Work (`v0.0.1`)

1. **F-Droid Compliance & Build/Store Readiness:**
   - Added root [`LICENSE`](../LICENSE) (`Apache-2.0`) alongside [`LICENCE.md`](../LICENCE.md) so automated F-Droid/GitHub license scanners immediately detect `Apache-2.0`.
   - Hardened `MainViewModel.kt` so `fdroid` flavor builds (`BuildConfig.DISTRIBUTION_CHANNEL == "fdroid"`) never perform unsolicited startup GitHub polling or schedule background update checks (manual `Settings -> Check for Updates` remains user-initiated).
   - Fixed `fastlane/metadata/android/en-US/` store assets to match F-Droid validation limits: removed trailing period in `short_description.txt` (`76` chars < 80), trimmed `changelogs/1.txt` (`458` chars < 500), and populated `images/phoneScreenshots/` with all `8` app PNGs (`1_home.png`–`8_about.png`).
   - Created ready-to-submit F-Droid recipe [`docs/fdroid/com.vedic.app.yml`](fdroid/com.vedic.app.yml) and beginner step-by-step guide [`docs/FDROID_PUBLISHING_GUIDE.md`](FDROID_PUBLISHING_GUIDE.md).
2. **Previous Polish Batch Included in `v0.0.1`:**
   - Default `ThemePreset.MINIMAL_VEDIC` (`#AC4A12`), `"Web Rendering & AMOLED Dark (Beta)"` label, end-to-end Chrome-style Incognito lock (`BiometricPrompt` + `KeyguardManager` + salted SHA-256 custom passcode fallback), clean opaque Tab Switcher cards with edge-only swipe delete, and Browser WebView/Backdrop crash isolation.

---

## 3. Build, Verification & Release Artifact (`v0.0.1`, Observed After Final Code Edits)

| Check / Artifact | Result | Verified Details |
| --- | --- | --- |
| `detekt` | **Passed** | `0` issues across all 26 modules |
| Unit & Compose UI Tests (`testDebugUnitTest`, `:app:testFdroidDebugUnitTest`, `:core:model:test`, `:core:localisation:test`, `:core:navigation:test`) | **Passed** | `56` XML suites, `146` tests, `0` failures, `0` errors, `0` skipped (incl. `5/5` `VedicBrowserAndShieldUiTest`, `ThemeConfigMigrationTest`, `DesignSystemMatrixContrastTest`) |
| `:app:verifyRoborazziPlaystoreDebug` | **Passed** | `8/8` `ThemeMatrixScreenshotTest` baselines passing |
| `:app:lintFdroidRelease` | **Passed** | `0` errors |
| `pytest tools/data-pipeline/tests` | **Passed** | `10/10` pass across `.vpack` archives & `vedic_corpus.db` |
| `tools/security_scan.py` | **Passed** | `402` files scanned cleanly: `0` secret leaks, `0` forbidden deps/GPL artifacts, MASVS checks pass |
| `vedic-fdroid-release.apk` (`:app:assembleFdroidRelease`) | **Built & Verified** | `124,179,164` B (`118.43 MB`), SHA-256 `5F68C8115E4E78693F16B1C388BA361DC4C480CE9FCE65D3CD9CCA599FF8D155`, `zipalign -c -P 16 4` exit `0`, `apksigner verify` RSA-4096 exit `0` |
| Live Emulator / Physical Device Run | **Not Run Here** | No ADB device/emulator attached during this session |

---

## 4. Known Limitations & Pending Actions

- **Uncommitted F-Droid Preparation Changes:** `LICENSE`, `fastlane/`, `MainViewModel.kt`, `docs/fdroid/com.vedic.app.yml`, `docs/FDROID_PUBLISHING_GUIDE.md`, and synced docs remain uncommitted locally pending user authorization to commit/push.
- **GitHub Visibility & Tag `v0.0.1` Alignment:** Make `jmm1112/Vedic` **Public**, push these commits, align tag `v0.0.1` onto the pushed commit (or bump to `v0.0.2`/`2` if `v0.0.1` was already distributed), re-attach the rebuilt `vedic-fdroid-release.apk` to Release `v0.0.1`, and follow [`docs/FDROID_PUBLISHING_GUIDE.md`](FDROID_PUBLISHING_GUIDE.md) to open the Merge Request on `gitlab.com/fdroid/fdroiddata` and submit to Orion Store.
- **Play Store Builds Deferred:** Per current F-Droid focus, `:app:assemblePlaystoreRelease` / `:app:bundlePlaystoreRelease` were not rebuilt after this batch (build config unchanged and `verifyRoborazziPlaystoreDebug` passed).
- **Physical Device / Emulator Field Verification:** Recommend installing `app/build/outputs/apk/fdroid/release/vedic-fdroid-release.apk` on a physical Android device to live-check Minimal Vedic fresh-install appearance, `"Web Rendering & AMOLED Dark (Beta)"`, Tab Switcher clean selected cards, Browser open/tab-switch stability, and Incognito fingerprint/PIN/passcode lock prompts.
- **Release Keystore Security:** Keep `C:\Users\Jagamohan\.android\vedic-release.jks` and gitignored `keystore.properties` backed up off-machine; never commit signing credentials.
