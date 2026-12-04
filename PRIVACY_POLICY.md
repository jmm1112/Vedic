# Privacy Policy (Draft) — Vedic

**Effective Date:** Draft (Pre-Release)  
**Application:** Vedic (`com.vedic.app`)

## 1. Core Privacy Commitment
Vedic is engineered as a **local-first, account-free** application. We do **not** require account registration, do **not** run third-party advertising SDKs, and do **not** collect or sell your reading history, religious preferences, notes, highlights, flashcards, or AI conversations.

## 2. Data Stored Locally on Your Device
All of the following stay solely on your device unless you explicitly export or share them:
- Scripture reading progress, streaks, bookmarks, highlights, and reading plans
- Personal notes, notebooks, collections, tags, and attachments
- Sanskrit vocabulary and flashcard review progress
- AI conversation history and drafts
- Downloaded scripture packs, artwork packs, audio packs, and local `.litertlm` AI models
- API keys you add (encrypted on-device using Android Keystore & Google Tink)

## 3. Optional Network & AI Communications
Vedic connects to external servers **only when you explicitly initiate** one of the following:
- **Downloading Optional Content / Artwork / Audio / Local AI Models:** Standard HTTPS requests to configured open-access mirrors/CDNs to fetch packs you choose.
- **Using Cloud AI Providers (BYOK):** When you select a third-party cloud provider (OpenAI, Google Gemini, Anthropic, DeepSeek, Groq, OpenRouter, Mistral, or custom endpoint) and send a query, only your prompt and the specific scripture context or selected note passages (after your explicit consent) are transmitted directly from your device to that provider under that provider's privacy terms.
- **Using Local-Only AI Mode:** When Local-Only Privacy Mode is enabled, Vedic blocks all outbound cloud AI requests; only on-device (`LiteRT-LM`) or your local network server (Ollama / `llama.cpp`) is permitted.

## 4. Permissions (Least Privilege)
- `INTERNET` & `ACCESS_NETWORK_STATE`: Requested only for optional pack/model downloads, optional open-access artwork loading, and user-initiated cloud/LAN AI requests.
- `FOREGROUND_SERVICE` / `FOREGROUND_SERVICE_MEDIA_PLAYBACK`: For background Sanskrit audio recitation with notification controls.
- `POST_NOTIFICATIONS` (Android 13+, optional): Only if you opt in to daily verse, reading goal, or vocabulary reminders.
- `USE_BIOMETRIC` (optional): Only if you enable Biometric App Lock.

## 5. Data Control & Deletion
- You can export all personal notes, highlights, bookmarks, and preferences at any time via JSON, Markdown, HTML, or encrypted `.vedicbackup` archives (`Storage Access Framework`).
- You can manage or remove downloaded expansion packs in **Library**, clear local AI models or stored API keys in **Vedic AI -> Configure Models / API Keys**, or wipe all application storage through Android System App Info settings.
