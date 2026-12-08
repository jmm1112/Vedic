# Release Notes — Vedic (`v0.2.0-alpha` · 1st Release APK / `versionCode 2`)

*First public signed production release of Vedic — an offline-first native Android Hindu scripture library, multilingual reader, Sanskrit Learning Academy, Vedic Knowledge Hub, and privacy-respecting AI study assistant.*

### Highlights in the 1st Release (`v0.2.0-alpha`)
- **Complete 41-Edition Offline Scripture Library (`143,997` Passages):** Pre-populated 701-verse *Bhagavad Gita* database (`1,402` public-domain English translations + `13` classical commentators) paired with automatic offline `.vpack` bootstrap (`BundledCorpusBootstrapper v7.0.0`) spanning Vedas, Upanishads, Epics, Puranas, *Odia Bhagabata* (52,900 verses), *Ramcharitmanas*, *Shri Hanuman Chalisa*, *Chanakya Niti*, Darshanas, Smritis, Jyotisha, and Ayurveda.
- **13-Mode Immersive Reader & Universal 3-Tier Word Meaning:** Bundled glosses, offline classical Sanskrit/Vedic/Odia/Awadhi lexicon & sandhi stemmer (`OfflineWordMeaningResolver`), and optional locally cached AI word meanings, with 11-script Indic transliteration, untruncated chapter names, 23 unique bundled classical paintings, and Media3/TTS audio recitation.
- **Sanskrit Learning Academy & Knowledge Hub Notes:** 2-column Sanskrit Academy (`6` lessons, `48`-letter Varṇamālā, Sandhi & grammar tables, SM-2 flashcards, quizzes, reading plans, inline AI Guru) and Google Keep-style Vedic Notes (`10` adaptive colours, photos, filters, `[[WikiLinks]]`, knowledge graph, inline AI Formatter, and AES-256-GCM encrypted `.vedicbackup`).
- **100% User-Configured Privacy-First AI & Multi-Tab Browser:** Local-Only Mode (on-device LiteRT-LM or LAN Ollama/`llama.cpp`) or Tink-encrypted BYOK cloud providers (NVIDIA NIM, Gemini, OpenAI, Anthropic, Groq, OpenRouter) with `CitationValidator`, multimodal attachments, live web search, and theme-synced Force-Dark In-App Browser.
- **Aether Prism UI, Adaptive Icon & GitHub Releases Updater:** Aether Prism, Vedic Silk (M3E), and Himalayan Mist themes, scroll-hidden Modern Floating Pill bar, 12 WCAG-AA palettes, AMOLED Dark mode, redesigned About/Licences/Changelog screens, Glance widgets, and Play-compliant GitHub Releases update checker.

### Signed Release Packages & Verification (`v0.2.0-alpha`)
- **F-Droid Release APK:** `vedic-fdroid-release.apk` (`117.59 MB`, 100% FOSS, zero Firebase/GMS stubs, zero Play `DependencyInfo`)
- **Play Store Release APK & AAB:** `vedic-playstore-release.apk` & `vedic-playstore-release.aab` (`118.14 MB`, 16 KB ELF page-aligned)
- **Automated Verification:** `detekt` (`0` issues), `:app:lintFdroidRelease` & `:app:lintPlaystoreRelease` (`0` errors), `55` XML unit/Robolectric test suites (`140/140` passing), `16/16` Roborazzi visual checks, `pytest` (`10/10`), CycloneDX SBOM (`957` components), and `tools/security_scan.py` (`0` leaks/policy violations).
