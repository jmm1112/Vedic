# ADR-005: Hardware-Backed Tink Encryption & AGP 9.5.3 / Hilt 2.60.1 Toolchain

- **Decision ID:** `ADR-005`
- **Date:** 2026-12-03 (verified 2026-12-05)
- **Status:** Accepted
- **Context:** Vedic stores user-supplied BYOK AI API keys, exports encrypted note backups, and builds with AGP `9.5.3` + `litertlm-android:0.18.0`.
- **Problem:** `androidx.security:security-crypto` (`EncryptedSharedPreferences`) is deprecated; `kapt` is incompatible with modern Kotlin/AGP 9 speed/metadata; older Hilt versions fail on Kotlin 2.4+ metadata.
- **Considered Alternatives:**
  1. Legacy `EncryptedSharedPreferences` + `kapt`.
  2. `androidx.datastore:datastore-tink` + `TinkAeadProvider` (Android Keystore) + KSP `2.3.12` + Hilt `2.60.1` + AGP `9.5.3` built-in Kotlin.
- **Selected Approach:** Option 2, plus `SafeZipValidator` (zip-slip/bomb protection) and `RedactingLogger`.
- **Reasons:** Uses actively maintained Jetpack + Tink primitives, hardware-backed keys, and full AGP 9 / Kotlin 2.4.21 compatibility.
- **Consequences & Trade-offs:** Requires `org.jetbrains.kotlin.android` never be applied in Gradle build scripts and `hilt >= 2.60.1`.
- **Relevant Files:** `gradle/libs.versions.toml`, `build-logic/.../VedicBuildPlugins.kt`, `core/security/.../TinkAeadProvider.kt`, `SafeZipValidator.kt`, `RedactingLogger.kt`, `core/datastore/.../EncryptedCredentialStore.kt`.
