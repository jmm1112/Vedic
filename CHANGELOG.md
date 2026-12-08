# Changelog — Vedic

All notable changes for official public releases of Vedic are documented in this file.

## [0.0.1] — 1st Release APK (2026-12-09)

*First public signed production release (`versionCode = 1`) shipping full offline access to 41 verified authentic scriptures, the 13-mode Immersive Reader, Sanskrit Learning Academy, Google Keep-style Knowledge Hub Notes, 100% user-configured Vedic AI with inline prompt editing, a full Vedic Research Browser with built-in viewers and Incognito biometric lock, and Aether Prism Material 3 Expressive design.*

### Added
- **Offline Corpus (`41` Editions · `143,997` Passages):**
  - Pre-populated 701-verse *Bhagavad Gita* SQLite corpus (`1,402` public-domain translations, `13` classical Sanskrit commentators + Swami Sivananda, preserving Ch 13.1 alongside standard 700-verse numbering and Vedic accents).
  - Idempotent automatic offline `.vpack` bootstrap (`BundledCorpusBootstrapper` `v7.0.0`) delivering `41` SHA-256 verified scriptures with monotonic `verseOrder` across Vedas, Principal & Mukhya Upanishads, *Valmiki Ramayana*, *Mahabharata BORI CE*, *Odia Bhagabata* (52,900 verses), *Ramcharitmanas*, *Shri Hanuman Chalisa* (43 verses), *Chanakya Niti* (17 chapters / 343 shlokas), *Brihat Parashara Hora Shastra*, Darshanas, Smritis, Puranas, Stotras, and Ayurveda.
- **Immersive Reader, Universal Word Meaning & Multilingual Support:**
  - `13` reading modes (`HorizontalPager` paged e-book and continuous scroll), `16` configurable reading sections, `6` surface themes (`Match App Theme` default), and `23` unique bundled classical sacred artworks retained cleanly under R8.
  - Universal 3-tier **Word Meaning** across all `41` scriptures (`OfflineWordMeaningResolver` for Sanskrit/Vedic/Odia/Awadhi + inflection/sandhi breakdown, bundled glosses, and cached user-AI word meanings) plus `11`-script Indic transliteration and full English, Hindi (`values-hi`), and Odia (`values-or`) localisation.
- **Sanskrit Learning Academy & Vedic Notes Vault:**
  - Promoted dedicated **Study** tab with 2-column M3E curriculum grid, `6` guided lessons, `48`-letter Varṇamālā, `12` Sandhi rules, Vibhakti/Lakāra tables, SM-2 spaced-repetition flashcards, quizzes, reading plans, and inline AI Sanskrit Guru.
  - 13-section Google Keep-style **Notes** vault (`10` adaptive colours, gallery/camera photo attachments, category `Tune` filter menu, expandable speed-dial FAB, Markdown editor with undo/redo, `[[WikiLinks]]`, `#tags`, knowledge graph, inline AI Formatter, and AES-256-GCM `.vedicbackup` export/restore in centralized `Settings → Backup & Data Management`).
- **Privacy-First Vedic AI, Inline Prompt Editing & Full Vedic Research Browser:**
  - `16` scripture research & study modes with strict 12-language reply control, `PromptInjectionGuard`, SQLite-backed `CitationValidator`, and Gemini/ChatGPT-style **inline user prompt editing & regeneration** across BYOK cloud providers (NVIDIA NIM at `https://integrate.api.nvidia.com/v1`, Gemini, OpenAI, Anthropic, Groq, OpenRouter with Hardware Keystore + Tink AEAD), local LAN Ollama/`llama.cpp`, and on-device LiteRT-LM (`0.18.0`).
  - Full **Vedic Research Browser** (optional top-level tab toggle in `Settings → Design & Navigation`) with deep inline Vedic AI page research sheet, Firefox-style Search Engine dropdown + custom search engines (`%s`), Clean / Minimal / Research Hub home customization, `+` tab creation with horizontal swipe-to-close + 5-second Undo bar, Chrome-exact Incognito mode + biometric screen lock (`FLAG_SECURE`), OkHttp Download Manager (live speed, ETA, pause/resume/retry) with built-in Photo, Media3 Video, PDF (`PdfRenderer`), Word (`.docx`), Excel (`.xlsx`/`.csv`), PowerPoint (`.pptx`) & Code/Text Viewers, granular Search & Browsing History clearing (`Today`, `This Week`, `This Month`, `All Time`), and upgraded AMOLED Force Dark MutationObserver engine inside Browser Settings.
- **Visual System, Audio, Widgets & Self-Updater:**
  - Three decoupled design engines (**Aether Prism** default liquid glass, **Vedic Silk** M3E, **Himalayan Mist** frosted blur) × scroll-hidden **Modern Floating Pill** / Classic nav bars × `12` WCAG-AA palettes × `AMOLED Dark` × `6` Odia sacred geometry backgrounds × `10` adaptive launcher icons with optional bidirectional Theme ↔ App Icon colour sync.
  - Media3 foreground service + TTS recitation (`AUTHENTIC_CHANT` vs `SYNTHETIC_TTS`), Glance Daily Verse & Reading Streak widgets, and Play-compliant GitHub Releases in-app update checker (`jmm1112/Vedic`, 24-hour `VedicUpdateCheckWorker`, dedicated Changelog, Licences & App Update screens).

### Release Packages & Verification (`vedic-*` Naming)
- Configured clean `fdroid` and `playstore` distribution flavors with `base.archivesName = "vedic"`, producing:
  - `vedic-fdroid-release.apk` (100% FOSS, zero Firebase/GMS stubs, zero Play `DependencyInfo`)
  - `vedic-playstore-release.apk` and `vedic-playstore-release.aab` (`16 KB` page-aligned native libraries)
  - `vedic-fdroid-debug.apk` and `vedic-playstore-debug.apk`
