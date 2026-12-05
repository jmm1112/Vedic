# ADR-003: Modular AI Provider Abstraction, LiteRT-LM & Verified RAG

- **Decision ID:** `ADR-003`
- **Date:** 2026-12-04 (verified 2026-12-05)
- **Status:** Accepted
- **Context:** Users want AI-assisted study across cloud BYOK providers (OpenAI, Gemini, Claude), local LAN servers (Ollama/`llama.cpp`), and offline on-device models, without hallucinated verse citations or privacy leaks.
- **Problem:** Hardcoding a single cloud SDK or trusting raw LLM citations risks vendor lock-in, leaked API keys, prompt injection from user notes, and fabricated scripture references.
- **Considered Alternatives:**
  1. Direct Retrofit calls to a single cloud API from `:feature:ai`.
  2. Unified `VedicAiOrchestrator` + `AiNetworkClient` (`Local-Only AI` policy & redaction) + `LiteRtLmLocalEngine` (`0.18.0`) + `ScriptureRagRetriever` / `PromptInjectionGuard` / `CitationValidator`.
- **Selected Approach:** Option 2.
- **Reasons:** Keeps all 16 AI modes provider-agnostic, enforces `LocalOnlyNetworkBlockedException` at the OkHttp layer, isolates retrieved passages/notes with delimiters, and validates every citation against `vedic_corpus.db`.
- **Consequences & Trade-offs:** Requires maintaining SSE/NDJSON parsers (`SseAndNdjsonStreams.kt`) and Hilt `2.60.1+` for `litertlm-android:0.18.0` Kotlin metadata compatibility.
- **Relevant Files:** `core/ai/.../VedicAiOrchestrator.kt`, `core/ai/.../LiteRtLmLocalEngine.kt`, `core/network/.../AiNetworkClient.kt`, `core/rag/.../CitationValidator.kt`, `core/rag/.../PromptInjectionGuard.kt`.
