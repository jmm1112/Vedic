# Build, Setup & Execution Guide — Vedic

**Last Verified:** 2026-12-05 (commit `4d2fd2d`)

---

## 1. Prerequisites

| Tool | Requirement | Source |
| --- | --- | --- |
| **JDK** | JDK 21 (Temurin recommended; bytecode target `JavaVersion.VERSION_17`) | `.github/workflows/ci.yml`, `VedicBuildPlugins.kt` |
| **Android SDK** | `compileSdk = 37.1`, `buildToolsVersion = "37.0.0"`, `targetSdk = 36`, `minSdk = 26` | `VedicBuildPlugins.kt` |
| **Gradle** | Wrapper `9.9.0` (`./gradlew` / `.\gradlew.bat`) | `gradle/wrapper/gradle-wrapper.properties` |
| **Python** | Python `3.13` + `tools/data-pipeline/requirements.txt` (only for corpus pipeline & `security_scan.py`) | `.github/workflows/ci.yml` |
| **Android Studio** | Version supporting AGP `9.5.3` | `gradle/libs.versions.toml` |

---

## 2. Environment Setup

1. **Android SDK (`local.properties`):**  
   Ensure `local.properties` (gitignored) points to your local Android SDK, or set `ANDROID_SDK_ROOT` / `ANDROID_HOME`:
   ```properties
   sdk.dir=C\:\\Users\\<user>\\AppData\\Local\\Android\\Sdk
   ```
2. **JDK (`JAVA_HOME`):**  
   Set `JAVA_HOME` to a JDK 21 installation and include `$JAVA_HOME/bin` on `PATH`.
3. **Opening in Android Studio:**  
   Open the root `Vedic/` folder, let Gradle sync using the included wrapper (`9.9.0`), and do **not** add `org.jetbrains.kotlin.android` to any module.

---

## 3. Build, Test & Verification Commands

### Windows PowerShell
```powershell
# Debug APK
.\gradlew.bat :app:assembleDebug

# Unit & Robolectric tests
.\gradlew.bat testDebugUnitTest :core:model:test :core:localisation:test

# Roborazzi screenshot verification (8 baselines)
.\gradlew.bat :app:verifyRoborazziDebug

# Static analysis & Android Lint
.\gradlew.bat detekt :app:lintDebug

# Release APK & App Bundle (R8 Full Mode, unsigned unless local signing configured)
.\gradlew.bat :app:assembleRelease :app:bundleRelease

# CycloneDX SBOM
.\gradlew.bat cyclonedxBom

# Python corpus & security checks
python tools/security_scan.py
pytest tools/data-pipeline/tests
```

### macOS / Linux
```bash
./gradlew :app:assembleDebug
./gradlew testDebugUnitTest :core:model:test :core:localisation:test
./gradlew :app:verifyRoborazziDebug
./gradlew detekt :app:lintDebug
./gradlew :app:assembleRelease :app:bundleRelease
./gradlew cyclonedxBom
python3 tools/security_scan.py
pytest tools/data-pipeline/tests
```

> **Note on Roborazzi Snapshots:** Only run `:app:recordRoborazziDebug` when you intentionally change UI visuals and want to update baselines under `app/src/test/snapshots/`.

---

## 4. Emulator, Device Installation & Logcat

### Install Debug APK
```powershell
# PowerShell (use vedic-fdroid-debug.apk or vedic-playstore-debug.apk)
adb install -r app\build\outputs\apk\fdroid\debug\vedic-fdroid-debug.apk
adb shell am start -n com.vedic.app.debug/com.vedic.app.MainActivity
```

```bash
# macOS / Linux
adb install -r app/build/outputs/apk/fdroid/debug/vedic-fdroid-debug.apk
adb shell am start -n com.vedic.app.debug/com.vedic.app.MainActivity
```

### Instrumentation Tests
```powershell
.\gradlew.bat :app:connectedDebugAndroidTest
```

### Capture Logcat & GPU Memory Stats
```powershell
# Filter for Vedic app & fatal crashes
adb logcat -v time AndroidRuntime:E libc:F DEBUG:F *:S

# Inspect RenderTarget / GPU allocations (verified 3.11 MB in Phase 13)
adb shell dumpsys gfxinfo com.vedic.app.debug
```

---

## 5. Security & Secrets Hygiene

- Never commit `*.jks`, `*.keystore`, `keystore.properties`, `.env`, or `local.properties` (all excluded in `.gitignore`).
- Release signing credentials belong only in local environment variables or an untracked `keystore.properties`.
