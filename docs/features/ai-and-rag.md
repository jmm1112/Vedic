# Feature: Vedic AI & Scripture-Grounded RAG

- **Status:** `IMPLEMENTED AND VERIFIED` (Architecture, BYOK, LAN, RAG) / `IMPLEMENTED BUT NOT FULLY VERIFIED` (Live Hardware `.litertlm` Inference)
- **Modules:** `:core:ai`, `:core:rag`, `:core:network`, `:feature:ai`, `:core:datastore`

## Key Files & Classes
- `core/ai/.../VedicAiOrchestrator.kt`, `AiProviders.kt`, `LiteRtLmLocalEngine.kt`, `SseAndNdjsonStreams.kt`
- `core/rag/.../ScriptureRagRetriever.kt`, `PromptInjectionGuard.kt`, `CitationValidator.kt`
- `core/network/.../AiNetworkClient.kt`, `NetworkSecurityPolicy.kt`
- `feature/ai/.../AiScreen.kt`, `AiProviderAndModelSheet.kt`, `AiChatViewModel.kt`

## Architecture & Safety Controls
- **16 Study Modes:** Verse explanation, word/grammar breakdown, thematic synthesis, cross-scripture comparison, note summarization, etc.
- **Provider Abstraction:** Cloud BYOK (OpenAI, Gemini, Claude via SSE), local LAN (Ollama / `llama.cpp` via NDJSON), and on-device `LiteRtLmLocalEngine` (`litertlm-android:0.18.0`, CPU/GPU).
- **Security & Grounding:**
  - API keys stored only in Tink-encrypted `EncryptedCredentialStore`; never logged or backed up.
  - `AiNetworkClient` enforces `Local-Only AI` mode (`LocalOnlyNetworkBlockedException`) and redacts auth headers.
  - `PromptInjectionGuard` wraps retrieved corpus passages and user notes as untrusted reference blocks separated from system instructions.
  - `CitationValidator` verifies every cited `PassageUrn` against `vedic_corpus.db` before rendering clickable links.

## Testing
- Verified by `AiStreamsAndOrchestratorTest`, `CitationValidatorAndGuardTest`, `ScriptureRagRetrieverTest`, `NetworkPrivacyPolicyTest`, and `AiChatViewModelTest`.
