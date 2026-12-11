# AI Architecture — Vedic AI

Vedic AI provides a unified, provider-agnostic conversational & contextual knowledge assistant across cloud BYOK providers, LAN-hosted open servers, and on-device LiteRT-LM models. Core reading and notes remain 100% independent of AI availability.

## 1. Provider Abstraction (`core:ai`)

`interface AiProviderClient`:
- `suspend fun listModels(config: AiProviderConfig): Result<List<AiModelDescriptor>>` (dynamic discovery via `/v1/models` or provider endpoints; never a hardcoded frozen list)
- `fun streamCompletion(request: AiCompletionRequest): Flow<AiStreamChunk>` (cancellation-aware SSE / streaming JSON / token flow)
- `suspend fun testConnection(config: AiProviderConfig): ConnectionTestResult`

### Supported Backends
1. **OpenAI-Compatible Protocol Adapter:** OpenAI, DeepSeek, Groq, OpenRouter, Mistral, `llama.cpp` HTTP server, and custom base URLs (`/v1/chat/completions`, `/v1/models`).
2. **Google Gemini Adapter:** Gemini REST/SSE streaming API + dynamic `models.list` discovery.
3. **Anthropic Claude Adapter:** Messages SSE API (`x-api-key`, `anthropic-version`).
4. **Ollama Local LAN Adapter:** Native `/api/tags` discovery and `/api/chat` NDJSON streaming (`127.0.0.1` or user-configured LAN IP; cleartext HTTP restricted via explicit per-host Opt-In / Network Security Config for private LANs only).
5. **On-Device LiteRT-LM Adapter (`com.google.ai.edge.litertlm:litertlm-android:0.18.0`):** Single-thread executor ownership (`Engine` + `Conversation`), `Backend.CPU()` / `Backend.GPU()`, `sendMessageAsync`.

## 2. Assistant Modes (16 Modes)
`GENERAL_CHAT`, `BEGINNER_EXPLANATION`, `ADVANCED_PHILOSOPHICAL`, `SANSKRIT_TEACHER`, `WORD_BY_WORD`, `TRANSLATION_ASSISTANT`, `COMPARATIVE_SCRIPTURE`, `VERSE_FINDER`, `COMMENTARY_COMPARISON`, `HISTORICAL_CONTEXT`, `DAILY_LIFE_APPLICATION`, `STUDY_TUTOR`, `NOTES_ASSISTANT`, `FLASHCARD_GENERATOR`, `QUIZ_GENERATOR`, `READING_PLAN_ASSISTANT`.

## 3. Contextual Passage & Notes Integration
- Invoking **Ask AI** from a verse, word, translation, commentary, note, or notebook passes structured metadata (`passageUrn`, `editionId`, selected span, active translations, and retrieved corpus chunks), not raw screenshots.
- **Explicit Cloud Consent Gate:** When sending personal notes/highlights to an external cloud provider, an explicit consent dialog identifies the exact destination provider (`OpenAI`, `Gemini`, etc.) and respects **Local-Only Privacy Mode** (blocks all outbound non-local AI HTTP calls).
- **Non-Destructive Note Edits:** AI summaries/tag suggestions/study guides produce a side-by-side preview requiring explicit user confirmation before modifying or appending to any personal note.

## 4. Credential Security & Error Handling
- API keys stored strictly in `datastore-tink` backed by Android Keystore AES-256-GCM; displayed masked (`sk-••••1234`).
- OkHttp logging interceptor redacts `Authorization`, `x-api-key`, and query `key=` parameters.
- Explicit typed handling for HTTP 401/403 (auth error), 429 (rate-limit backoff + retry-after), timeouts, network loss, and cancellation (Stop Generation).

## 5. Browser Page Chat

Page chat uses the configured Vedic AI provider and supplies recent answered turns as context for follow-ups. The **Use scripture references** switch enables local corpus lookup and verified Reader links. Regular page chats use the existing AI conversation store under **Browser** and can be reopened in Vedic AI Threads. See [the browser architecture](docs/browser/BROWSER_ARCHITECTURE.md#5-vedic-ai-page-chat) for session boundaries and privacy behavior.
