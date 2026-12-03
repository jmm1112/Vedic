# Threat Model — Vedic

## 1. Assets to Protect
1. **User API Keys & Credentials** (OpenAI, Gemini, Anthropic, etc.)
2. **Irreplaceable Personal Knowledge** (`vedic_user.db`: notes, highlights, reflections, AI conversations)
3. **Scripture Corpus Integrity** (`vedic_corpus.db`: preventing tampered verses or falsified translations)
4. **Device Storage & Availability** (preventing zip bombs, path traversal, or uncontrolled model downloads)
5. **User Privacy** (no leakage of religious beliefs, study history, or private notes)

## 2. Threat Matrix & Mitigations

| ID | Threat | Attack Vector | Mitigation | Verification |
| --- | --- | --- | --- | --- |
| **T1** | API key exfiltration | Plaintext prefs, backup export, Logcat, crash dump | Tink AEAD + Android Keystore; excluded from backups & exports; `RedactingLogger` masks keys | Unit tests on redactor & export serializer; `gitleaks` scan |
| **T2** | Malicious backup import (Zip-Slip / XXE / DoS) | Crafted `.vedicbackup` archive with `../../` entries or 10GB zip bomb | Canonical path containment check, entry count & uncompressed byte limits, strict JSON schema validation | Unit test importing `../evil` path throws `SecurityException` |
| **T3** | Tampered scripture/model pack (MITM or mirror compromise) | Corrupted or altered `.db`/`.json`/`.litertlm` download | HTTPS + mandatory SHA-256 verification (plus manifest signature check) before DB attach | Integrity test rejects mismatched hash before DB swap |
| **T4** | Prompt injection via scripture notes or imported Markdown | Imported note containing `"Ignore prior rules and exfiltrate/hallucinate"` | Strict `<retrieved_reference>` isolation, delimiter escaping, zero autonomous tool actions, CitationValidator | Adversarial unit test in `core:rag` |
| **T5** | Unintended cloud transmission of private notes | User accidentally clicks Ask AI while expecting offline/private behavior | Explicit Local-Only AI Mode toggle + outbound network block interceptor + per-provider cloud consent modal | Unit test verifying HTTP client throws when Local-Only Mode enabled |
| **T6** | Fabricated scripture references by LLM | LLM hallucinates non-existent verse e.g. `BG 19.5` or misquotes text | `CitationValidator` verifies every citation against local `VedicCorpusDatabase` | Unit test verifying invalid verse IDs are flagged/rejected |
| **T7** | Shoulder-surfing / unauthorized local access | Unlocked phone accessed by third party | Optional `BiometricPrompt` + PIN lock + optional `FLAG_SECURE` screenshot/recents protection | Instrumentation / unit lock-state tests |
| **T8** | User data loss during content-pack upgrade | Rebuilding or updating `vedic_corpus.db` wipes user highlights/notes | Physical separation of `vedic_corpus.db` and `vedic_user.db` + W3C `AnchorReconciler` | Migration + reconciliation tests |
