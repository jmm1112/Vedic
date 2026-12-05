# Feature: Security, Encryption & Privacy

- **Status:** `IMPLEMENTED AND VERIFIED`
- **Modules:** `:core:security`, `:core:datastore`, `:core:network`, `:app`

## Key Files & Classes
- `core/security/.../TinkAeadProvider.kt`, `SafeZipValidator.kt`, `RedactingLogger.kt`
- `core/datastore/.../EncryptedCredentialStore.kt`
- `core/network/.../AiNetworkClient.kt`, `NetworkSecurityPolicy.kt`
- `app/.../MainActivity.kt`, `app/src/main/res/xml/network_security_config.xml`

## Security Controls
- **Hardware-Backed Encryption:** `TinkAeadProvider` + `androidx.datastore:datastore-tink` encrypt BYOK AI API keys in `EncryptedCredentialStore` and `.vbackup` archives in `NotesBackupSerializer` (zero `EncryptedSharedPreferences`).
- **App Lock & Screen Protection:** `MainActivity` enforces optional `BiometricPrompt` (`BIOMETRIC_WEAK` / `DEVICE_CREDENTIAL`) and `WindowManager.LayoutParams.FLAG_SECURE`; `android:allowBackup="false"` in `AndroidManifest.xml`.
- **Archive & Log Hardening:** `SafeZipValidator` blocks zip-slip path traversal and decompression bombs on `.vpack` and `.vbackup` imports; `RedactingLogger` and `AiNetworkClient` strip bearer/API secrets.
- **Local-Only AI Mode:** `NetworkSecurityPolicy` blocks outbound cloud AI requests when `localOnlyAiMode = true`.

## Testing
- Verified by `SecurityPrimitivesTest`, `TinkAeadCryptoContractTest`, `NetworkPrivacyPolicyTest`, `NotesBackupSerializerTest`, and `tools/security_scan.py` (`269` files clean).
