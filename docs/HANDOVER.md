# AI Agent Handover — Vedic

**Last Updated:** 2026-12-08  
**Version:** `0.2.0-alpha` (`versionCode = 2` · 1st Public Release APK)

---

## 1. Current Development Objective

Redesigned `README.md` with Flow-Tube-inspired M3 Expressive Light/Dark SVGs (using Vedic's Saffron colors and default `ic_vedic_launcher` emblem) and real live-emulator app screenshots (`docs/assets/screenshots/*.png`), consolidated changelog screens/docs cleanly as the **1st Release APK**, diagnosed and resolved the GitHub CI `Corpus Pipeline & Security Scan` failure (`48099380320`), fixed a critical 128 MB `OutOfMemoryError` in `ContentPackInstaller` via streaming JSON decoding + SQLite WAL mode, and rebuilt/verified all `vedic-*` release binaries.

---

## 2. Most Recent Completed Work (`v0.2.0-alpha`)

1. **GitHub CI Failure Diagnosis (`48099380320` — `Corpus Pipeline & Security Scan`):**
   - Root cause: `origin/master` commit `72f3d91` had `41` packs listed in `pack_catalog.json` while `datasets/manifests/` and `datasets/validated/` only contained `8` pack manifests/reports, causing `tools/data-pipeline/tests/test_packs.py` line 46 (`assert manifest_file.exists()`) to fail on GitHub Actions. Regenerating all `41` manifests & validations + repairing monotonic `verseOrder` in 17 `.vpack`s resolves this (`10/10` pytest pass).
2. **Critical OOM Fix in Streaming Content Pack Installer & SQLite WAL Mode:**
   - Live emulator testing of `vedic-fdroid-release.apk` uncovered a 134 MB (`OutOfMemoryError`) allocation in `ContentPackInstaller` (`readText()` + whole-list `decodeFromString`) when importing 52,899-verse *Odia Bhagabata*. Rewrote `ContentPackInstaller.kt` to stream `passages.json` in `500`-verse chunks using `Json.decodeToSequence` (`DecodeSequenceMode.ARRAY_WRAPPED`) and enabled Room `WRITE_AHEAD_LOGGING` in `VedicDatabases.kt`. Verified `41 Scriptures Offline · 143,997 Passages` with `0` OOMs live on `Medium_Phone_API_37.0`.
3. **Flow-Tube-Inspired `README.md`, Live App Screenshots & 1st Release Changelog:**
   - Generated 22 adaptive Light/Dark M3 Expressive SVGs in `docs/assets/brand/` using Vedic's Saffron palette and `ic_vedic_launcher` squircle emblem (replacing the lotus emoji).
   - Replaced stale mock screenshots (`ReadmeShowcaseCaptureTest.kt` & `0*_light.png`) with 9 live captures from the real release APK on `Medium_Phone_API_37.0` (`home.png`, `library.png`, `reader.png`, `study.png`, `notes.png`, `ai.png`, `settings.png`, `about.png`, `changelog.png`) and removed all `"Light Theme"` labels.
   - Updated `SettingsAboutAndChangelogScreens.kt` (`1st Release` badge, consolidated entry), `CHANGELOG.md`, `RELEASE_NOTES.md`, and `fastlane/metadata/android/en-US/changelogs/2.txt`.

---

## 3. Build, Verification & Release Artifacts (`v0.2.0-alpha`, Observed After Final Edit)

| Check / Artifact | Result | Verified Details |
| --- | --- | --- |
| `detekt` | **Passed** | `0` issues across all 26 modules |
| Unit Tests (`testDebugUnitTest`, `:app:testFdroidDebugUnitTest`, `:app:testPlaystoreDebugUnitTest`, `:core:model:test`, `:core:localisation:test`) | **Passed** | `53` XML suites, `124` tests, `0` failures, `0` errors, `0` skipped |
| `:app:verifyRoborazziPlaystoreDebug` | **Passed** | `8/8` `ThemeMatrixScreenshotTest` baselines passing |
| `:app:lintFdroidRelease` & `:app:lintPlaystoreRelease` | **Passed** | `0` errors (`68` advisory warnings) |
| `cyclonedxBom` (`build/reports/cyclonedx/bom.json`) | **Passed** | `957` components, `0` GMS/Firebase deps |
| `vedic-fdroid-debug.apk` | **Built & Verified** | `157,173,243` B (`149.89 MB`), `zipalign -c -P 16 4` & `apksigner` v2 pass |
| `vedic-playstore-debug.apk` | **Built & Verified** | `157,173,243` B (`149.89 MB`), `zipalign -c -P 16 4` & `apksigner` v2 pass |
| `vedic-fdroid-release.apk` | **Built & Verified** | `123,299,688` B (`117.59 MB`), SHA-256 `ABE65AD7C372C9F1CA65633BB8A741AB55B528B197F5C40B98C4D505DD142201`, RSA-4096 v2 signed |
| `vedic-playstore-release.apk` | **Built & Verified** | `123,299,688` B (`117.59 MB`), SHA-256 `ABE65AD7C372C9F1CA65633BB8A741AB55B528B197F5C40B98C4D505DD142201`, RSA-4096 v2 signed |
| `vedic-playstore-release.aab` | **Built & Verified** | `123,890,532` B (`118.15 MB`), SHA-256 `BB2A9DE5ED48E109CC76D4F7DFC28DE6FBF782D46B19616544336CB61D2C5421`, `SHA384withRSA` signed |

---

## 4. Known Limitations & Pending Actions

- **GitHub Push Pending User Authorization:** All local fixes (`datasets/manifests/` + `datasets/validated/` for all 41 packs, streaming `ContentPackInstaller`, `README.md`, `CHANGELOG.md`, `vedic-*` flavor naming) are ready to commit and push once requested, which will turn GitHub Actions `Corpus Pipeline & Security Scan` green.
- **Release Keystore Security:** Back up `C:\Users\Jagamohan\.android\vedic-release.jks` and gitignored `keystore.properties` safely off-machine.
