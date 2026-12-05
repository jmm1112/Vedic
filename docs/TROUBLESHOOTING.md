# Troubleshooting Guide — Vedic

**Last Verified:** 2026-12-05 (commit `4d2fd2d`)

---

## 1. AGP 9.5.3 / Kotlin Plugin Conflicts

- **Symptom:** Gradle fails with `org.jetbrains.kotlin.android` conflict or `android.disallowKotlinSourceSets` error.
- **Cause:** AGP `9.5.3` includes built-in Kotlin support.
- **Fix:** Never apply `org.jetbrains.kotlin.android` in `build.gradle.kts` or `build-logic`. Use the project's `vedic.android.application` / `vedic.android.library` convention plugins.

## 2. Hilt / KSP Metadata Version Mismatch

- **Symptom:** Hilt/KSP fails to read Kotlin metadata from `litertlm-android:0.18.0` or Kotlin `2.4.21` classes.
- **Fix:** Keep `hilt = "2.60.1"+` and `ksp = "2.3.12"+` in `gradle/libs.versions.toml`. Never use `kapt`.

## 3. Room Schema Export / Migration Failures

- **Symptom:** Room build error about missing schema directory or `IllegalStateException` on app upgrade.
- **Fix:** `VedicRoomPlugin` configures `schemaDirectory("$projectDir/schemas")` with `exportSchema = true`. Never add `fallbackToDestructiveMigration()` to `VedicUserDatabase`; write explicit `Migration` objects in `VedicDatabases.kt` and test them in `VedicUserMigrationTest.kt`.

## 4. Roborazzi Snapshot Mismatch

- **Symptom:** `:app:verifyRoborazziDebug` fails after an intentional UI/theme/typography change.
- **Fix:** Inspect the diff images in `app/build/outputs/roborazzi/`, confirm the visual change is intended, and regenerate baselines with `.\gradlew.bat :app:recordRoborazziDebug`.

## 5. `SplitButton` Unresolved Reference

- **Symptom:** Compile error referencing `SplitButton` in Material 3 `1.5.0`.
- **Fix:** Material 3 `1.5.0` provides `SplitButtonLayout`, not `SplitButton`.

## 6. Glass / Blur Rendering Issues on Emulator or Old Devices

- **Symptom:** Glass surfaces fall back to Material 3 Expressive or Frosted Glass.
- **Cause:** Expected behavior of `VedicRenderCapabilities` when `API < 33` (no AGSL `RuntimeShader`), `API < 31` (no `RenderEffect`), `!isHardwareAccelerated`, `isLowRamDevice`, or `reduceTransparency = true`.
- **Fix:** Check `VedicRenderCapabilities.describeFallback(...)` in `core/designsystem/.../VedicRenderCapabilities.kt`.

## 7. Gradle Daemon / Memory Pressure on Windows

- **Symptom:** `OutOfMemoryError` or stale Gradle daemon lock.
- **Fix:** `gradle.properties` sets `-Xmx3072m` and `kotlin.daemon.jvmargs=-Xmx2048m`. Run `.\gradlew.bat --stop` and retry with `--no-daemon` if needed.
