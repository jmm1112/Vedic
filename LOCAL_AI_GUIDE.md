# Local & On-Device AI Guide — Vedic

Vedic supports two offline/private local AI paths without bloating the base APK.

## 1. On-Device Inference (`LiteRT-LM`)

- **Runtime:** Google AI Edge **`com.google.ai.edge.litertlm:litertlm-android:0.18.0`** (`minSdk 24`).
- **Why LiteRT-LM over bundling GGUF/llama.cpp:** Official Kotlin API (`Engine`, `EngineConfig`, `Conversation`, `SamplerConfig`, `sendMessageAsync`), native CPU & GPU (`libOpenCL.so` / `libvndksupport.so` with `required="false"`) support, and clean `.litertlm` single-file distribution without bundling multi-hundred-MB native model payloads in the APK.
- **Model Packaging Policy:** `.litertlm` weights are **never** stored inside `assets/` or base APK. Users download or import compatible `.litertlm` files into `context.filesDir/models/` or `getExternalFilesDir("models")`.

### Recommended Compatible Models (`litert-community` on Hugging Face)
| Model | Approximate Size | Recommended RAM | Best For |
| --- | --- | --- | --- |
| `Qwen3-0.6B.litertlm` | ~0.6 GB | 4 GB+ devices | Fast offline Q&A, keyword summarization, flashcard drafts |
| `gemma-4-E2B-it.litertlm` | ~2.6 GB | 8 GB+ devices | Rich multilingual explanations & higher-quality RAG synthesis |

### Lifecycle & Threading Mandates (Verified against LiteRT-LM Skill)
- Own `Engine` and `Conversation` on one dedicated single-thread `ExecutorService`.
- Call `Engine(config).initialize()` strictly off the main thread; store `engine` only after `initialize()` returns.
- Always cancel streaming (`conversation.cancelProcess()`) before `close()`, and close `Conversation` then `Engine` once each (guarded by `Mutex`).
- On GPU backend failures (e.g., missing vendor OpenCL), fall back cleanly to `Backend.CPU()`.

## 2. Local Model Manager Features
- Device RAM & free storage pre-flight compatibility check (`ActivityManager.MemoryInfo`)
- Import existing `.litertlm` file via Android Storage Access Framework (`ACTION_OPEN_DOCUMENT`)
- Download manager with Wi-Fi-only toggle, progress reporting, pause/resume (WorkManager), and **mandatory SHA-256 checksum verification**
- Context length & sampling controls (`temperature`, `topK`, `topP`), deletion/storage reclamation, and on-device tokens/sec benchmark utility

## 3. Locally Hosted LAN Server (Ollama / `llama.cpp`)
- Connect to Ollama (`http://<host>:11434`) or `llama.cpp` server (`http://<host>:8080/v1`) running on user's desktop/laptop.
- Auto-discovers installed models via `/api/tags` or `/v1/models`.
- **Cleartext HTTP Scope:** Allowed strictly for loopback (`127.0.0.1`, `localhost`, `10.0.2.2`) and explicitly user-configured private RFC-1918 LAN endpoints—never for remote cloud endpoints (`https://` enforced).
