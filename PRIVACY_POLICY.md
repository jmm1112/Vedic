# Privacy Policy — Vedic

**Effective Date:** 2026  
**Application:** Vedic (`com.vedic.app`)

## 1. Core Privacy Commitment
Vedic is engineered as a **local-first, account-free** application. We do **not** require account registration, do **not** run third-party advertising SDKs or analytics trackers, and do **not** collect or sell your reading history, religious preferences, notes, highlights, flashcards, browsing history, saved passwords, or AI conversations.

## 2. Data Stored Locally on Your Device
All of the following stay solely on your device unless you explicitly export or share them:
- Scripture reading progress, streaks, bookmarks, highlights, and reading plans
- Personal notes, notebooks, collections, tags, and attachments
- Sanskrit vocabulary and flashcard review progress
- AI conversation history and drafts
- Downloaded scripture packs, artwork packs, audio packs, and local `.litertlm` AI models
- API keys you add (encrypted on-device using Android Keystore & Google Tink)
- **Integrated Research Browser Data (Powered by Eddy Browser):** Bookmarks, browsing history, open tabs, download records, site permissions, filter-list caches, and saved logins (encrypted with Android Keystore AES-256-GCM and gated behind device screen lock) are stored locally in the browser's private Room database and DataStore.

## 3. Integrated Research Browser Privacy & AI Isolation
- **Strict Isolation from Vedic AI:** Your Research Browser history, bookmarks, open tabs, cookies, site storage, incognito tabs, and saved passwords are **never** automatically read by, indexed into, or sent to Vedic AI or any cloud AI provider.
- **Vedic AI Page Chat:** When you use page chat, the configured provider receives the current page's title, address, and bounded readable text, your request, and relevant recent chat turns. With cloud AI this requires saved cloud consent. Regular chats are stored locally in Vedic AI's Browser folder and can be deleted from Threads. The raw page extract is held in memory.
- **On-Device Content Blocking:** Ad blocking, tracker blocking, and URL tracking-parameter stripping run locally using bundled and optional user-enabled filter lists.
- **Incognito Sessions:** Incognito tabs use isolated WebView storage profiles where supported by Android System WebView, never persist browsing history or page chat transcripts, and apply `FLAG_SECURE` screenshot/recents protection by default (configurable in **Settings → Browser Settings → Privacy & security**).
- **Zero Telemetry:** Standalone browser update checks, remote changelogs, and third-party telemetry are disabled inside Vedic.

## 4. Optional Network & AI Communications
Vedic connects to external servers **only when you explicitly initiate** one of the following:
- **Browsing the Web in Research Browser:** Direct requests from Android System WebView to websites you visit, search suggestions sent to your selected search engine (toggleable off in **Settings → Browser Settings → General**), and optional filter-list updates you enable or trigger.
- **Downloading Optional Content / Artwork / Audio / Local AI Models:** Standard HTTPS requests to configured open-access mirrors/CDNs to fetch packs you choose.
- **Using Free Keyless Cloud AI Gateways (Pollinations AI, LLM7.io, AI Horde, or Custom Free Gateways):** Built-in keyless cloud gateways allow immediate AI testing without creating an API key. Just like BYOK cloud providers, no prompt or page/scripture snippet leaves your device until you explicitly accept Vedic's Cloud AI consent prompt, and requests remain governed by the selected gateway's privacy and rate-limit policies. An incognito page is analyzed only when you explicitly send a page chat request.
- **Using Cloud AI Providers (BYOK):** When you select a third-party cloud provider (OpenAI, Google Gemini, Anthropic, DeepSeek, Groq, OpenRouter, Mistral, NVIDIA NIM, or custom endpoint) and send a query, only your prompt and the specific scripture context or selected note passages (after your explicit consent) are transmitted directly from your device to that provider under that provider's privacy terms.
- **Using Local-Only AI Mode:** When Local-Only Privacy Mode is enabled, Vedic blocks all outbound cloud AI requests — including both keyless cloud gateways and BYOK endpoints — permitting only on-device (`LiteRT-LM`) or your local network server (Ollama / `llama.cpp`).
- **Checking for Vedic App Updates:** Optional manual or toggleable GitHub Releases check for Vedic (`jmm1112/Vedic`). In F-Droid release builds, tapping **Download update** starts a transfer from GitHub into private app storage. Tapping **Install** opens Android’s confirmation after Vedic verifies the APK.

## 5. Permissions (Least Privilege)
- `INTERNET` & `ACCESS_NETWORK_STATE`: For Research Browser web navigation, optional pack/model downloads, optional update checks, and user-initiated cloud/LAN AI requests.
- `FOREGROUND_SERVICE`, `FOREGROUND_SERVICE_MEDIA_PLAYBACK` & `FOREGROUND_SERVICE_DATA_SYNC`: For background Sanskrit audio recitation, browser background media playback controls, and active browser downloads.
- `POST_NOTIFICATIONS` (Android 13+, runtime): Optional — only for daily verse reminders or active download/media progress notifications.
- `CAMERA`, `RECORD_AUDIO`, `MODIFY_AUDIO_SETTINGS`, `ACCESS_FINE_LOCATION` & `ACCESS_COARSE_LOCATION` (runtime, never requested at startup): Requested only on demand when you explicitly grant a specific website permission inside the Research Browser (e.g., web camera upload, voice search, or site geolocation), and controllable per-site in **Settings → Browser Settings → Privacy & security → Site permissions**.
- `USE_BIOMETRIC` (optional): Only if you enable Biometric App Lock or unlock Saved Passwords via your device screen lock.
- `VIBRATE`: For tactile haptic feedback when enabled.

## 6. Data Control & Deletion
- You can export personal notes, highlights, bookmarks, and Vedic preferences at any time via JSON, Markdown, HTML, or encrypted `.vedicbackup` archives (`Storage Access Framework`).
- Open **Settings → Browser Settings → Privacy & security → Clear browsing data** to clear browser history, cookies and site data, cache, the download list, site permissions, or saved passwords. **Clear when I leave** has separate choices and keeps saved passwords. If you select history for exit cleanup, Vedic also removes open tabs and their previews.
- You can manage or remove downloaded expansion packs in **Library**, clear local AI models or stored API keys in **Settings → Vedic AI**, or wipe all application storage through Android System App Info settings.
