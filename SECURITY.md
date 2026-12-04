# Security Architecture — Vedic

Vedic follows **OWASP MASVS (Mobile Application Security Verification Standard)** and **MASTG** practices, verified by executable tests rather than assertions alone.

## 1. Cryptographic Storage & Key Management

- **No Deprecated APIs:** `androidx.security:security-crypto` (`EncryptedSharedPreferences` / `EncryptedFile`) is **never used**.
- **Master Key Protection:** Hardware-backed **Android Keystore** (`StrongBox` where available, TEE fallback) wraps Tink keysets (`androidx.datastore:datastore-tink:1.3.0` + `com.google.crypto.tink:tink-android`).
- **Protected Secrets:** Cloud AI API keys, local server bearer tokens, and optional app PIN salt/verifier are encrypted via Tink AEAD (`AES256_GCM`) inside private DataStore files (`MODE_PRIVATE`).
- **Optional Encrypted User Database / Sensitive Fields:** Support encrypting exported backups with password-derived keys (PBKDF2-HMAC-SHA256 + AES-256-GCM via Tink / `SecretKeyFactory`) and optional field-level / SQLCipher or Tink-encrypted note vault mode.

## 2. Application Lock & Biometrics
- `androidx.biometric:biometric:1.4.0` + `biometric-compose` (`BIOMETRIC_STRONG` or device credential fallback) with optional local PIN backup.
- Lock timeout policies: Immediate, 1 min, 5 min, 15 min.
- `FLAG_SECURE` optional toggle for screen capture/recents thumbnail masking when App Lock or Private Notes mode is enabled.

## 3. Network & Download Security
- **HTTPS Enforced:** `network_security_config.xml` sets `cleartextTrafficPermitted="false"` globally, with explicit opt-in exceptions strictly for loopback/private local AI server testing (`localhost`, `127.0.0.1`, `10.0.2.2`) or user-authorized LAN hosts.
- **Supply-Chain & Content Integrity:** All downloadable scripture packs, artwork packs, audio packs, and `.litertlm` models verify **SHA-256 digests** (and signed manifest verification where hosted on official Vedic CDN/GitHub releases) before activation. Atomic staging (`temp -> verify -> move`) prevents partial corruption.

## 4. Import Validation & Input Sanitization
- **Zip-Slip / Path-Traversal Defense:** Backup `.zip` / `.vedicbackup` and content-pack extractors canonicalize every archive entry (`target.canonicalPath.startsWith(root.canonicalPath + File.separator)`) and reject `..`, symlinks, and oversized zip bombs (`maxUncompressedBytes` limit).
- **Log Redaction:** Custom `RedactingLogger` strips bearer tokens, `sk-*`, `AIza*`, `sk-ant-*`, and query API keys before Logcat or local diagnostic output; Crash/export diagnostics never include secrets or user notes.

## 5. Automated Security Verification (Phases 5, 7, 11)
- **Phase 11 Repository & Static Security Scan (`tools/security_scan.py` + `detekt`):**
  - Scanned `255` source/config files cleanly: `0` credential/secret leaks, `0` deprecated `security-crypto` / `kapt` / `kotlin-android` plugin usages, `0` GPL-3.0 `com.wirelessalien` references, and verified OWASP MASVS manifest guards (`android:allowBackup="false"`, no global `usesCleartextTraffic="true"`).
  - `detekt` static analysis executed cleanly across all Gradle modules with `0` findings; `LeakCanary 2.14` wired exclusively in `debugImplementation`.
- Unit & Robolectric security tests pass for: Tink AEAD round-trip & tamper failure, Zip-Slip path traversal rejection (`SafeZipValidator`), PIN brute-force rate limiting, secret redaction in logs/exports (`RedactingLogger`), Local-Only AI Mode outbound network blocking (`NetworkPrivacyPolicyTest`), and RAG prompt-injection neutralization (`CitationValidatorAndGuardTest`).
- CI pipeline (`.github/workflows/ci.yml` + CycloneDX SBOM in Phase 12) integrates `tools/security_scan.py`, `detekt`, `cyclonedxBom`, and Android Lint.
