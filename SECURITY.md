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
- Unit & Robolectric tests for: Tink AEAD round-trip & tamper failure, Zip-Slip path traversal rejection, PIN brute-force rate limiting, secret redaction in logs/exports, Local-Only AI Mode outbound network blocking, and RAG prompt-injection neutralization.
- Tooling in CI: `gitleaks` (secret scanning), `osv-scanner` (CVE scanning), `CycloneDX` SBOM, and Android Lint security checks.
