# Vedic `v0.0.1` — 1st Official Public Release (`Build 1`)

> **Ancient Wisdom. Modern Understanding.**  
> **Vedic** is an offline-first, privacy-respecting native Android Hindu scripture library, Sanskrit Learning Academy, Knowledge Hub vault, research browser, and citation-verified AI study companion built in Kotlin & Jetpack Compose with **Material 3 Expressive**.

---

## Release Highlights (`v0.0.1`)

### 1. Authentic Offline Scripture Library (`41` Editions · `143,997` Passages)
- **Bundled Bhagavad Gita SQLite Database:** `701` passages preserving Ch. `13.1` and full Vedic accent marks (`svaras`), `1,402` public-domain English translations (*Shri Purohit Swami*, *Swami Sivananda*), **`701` MIT-licensed Hindi translations** (*deepakrakshit/bhagavad-gita-dataset*, aligned across all 18 chapters incl. Ch. `13.1`/`13.2`), and `13` pre-19th-century classical Sanskrit commentaries (*Adi Shankaracharya*, *Ramanujacharya*, *Madhvacharya*, *Sridhara Swami*, *Madhusudana Saraswati*, *Abhinavagupta*, and more).
- **Streaming `.vpack` Corpus Bootstrap (`v8.0.0`):** Zero-OOM streaming SQLite WAL ingestion across `41` verified texts spanning **Shruti Vedas** (*Rigveda*, *Yajurveda Taittiriya*, *Atharvaveda*, *Samaveda Griffith PD*, *Sri Rudrashtadhyayi*), **Upanishads**, **Itihasa** (*Valmiki Ramayana* `23,592` shlokas, *Mahabharata BORI CE*, *Ashtavakra Gita*), **Puranas** (*Bhagavata*, *Vishnu*, *Markandeya*, *Devi Mahatmyam*), **Devotional & Regional** (*Odia Bhagabata* `52,899` verses, *Ramcharitmanas*, *Shri Hanuman Chalisa* `43/43` HI/EN, *Gita Govinda*), **Darshanas & Yoga** (*Patanjali Yoga Sutras*, *Yoga Vasishtha*, *Vivekachudamani*, *Sankhya Karika*, *Nyaya Sutras*), **Smritis & Niti** (*Chanakya Niti* `276/343` MIT HI/EN, *Manu / Yajnavalkya / Parashara Smritis*), **Jyotisha**, and **Ayurveda** (*Charaka* & *Sushruta Samhitas*), all with Devanagari Hindi `titleHi` section headings (`41/41`).

### 2. 13-Mode Immersive Reader, 3-Tier Bilingual Word Meanings & Multilingual Support
- **13 Specialized Reader Modes** (`HorizontalPager` paged e-book, continuous scroll, parallel comparison, commentary matrix, focus calm, audio recitation, Sanskrit study) with `16` reorderable sections, `6` surface themes (`Match App Theme` default), and `23` offline curated Museum/Heritage artworks.
- **Universal 3-Tier Word Meaning & Hindi Study Parity:** Bundled word glosses, locally cached user-AI word analyses, and zero-fabrication offline morphological & sandhi breakdown across classical Sanskrit, Vedic Sanskrit, Odia, and Awadhi — now with **100% bilingual Hindi (`DEVA_LEXICON_HI` / `ENGLISH_VEDIC_LEXICON_HI`, 984 terms) + Hindi study summaries** across all `41` scriptures.
- **11-Script Indic Transliteration & Native UI:** Full UI localisation in **English**, **Hindi (`हिन्दी`)**, and **Odia (`ଓଡ଼ିଆ`)**, plus bidirectional **Odia ↔ Devanagari** & multi-script rendering (Devanagari, IAST, ISO-15919, Odia, Bengali, Gujarati, Telugu, Kannada, Malayalam, Tamil, Gurmukhi).

### 3. Sanskrit Learning Academy & Google Keep-Style Notes Vault
- **Dedicated `Study` Tab:** Guided curriculum lessons, interactive 48-letter *Varṇamālā*, 12 Sandhi rules, Vibhakti & Lakāra grammar tables, Vocabulary Lab, SM-2 spaced-repetition flashcards, quizzes, structured reading plans, and an inline AI Sanskrit Guru.
- **Vedic Notes Knowledge Hub:** 2-column masonry cards across `10` adaptive colours, checklists, camera/gallery photo attachments, categorized filters, expandable speed-dial `+` FAB, `[[WikiLinks]]`, knowledge graph visualization, inline AI Note Formatter, and **AES-256-GCM `.vedicbackup`** archives under **Settings → Backup & Data Management**.

### 4. Privacy-First Vedic AI & Inline Gemini/ChatGPT-Style Prompt Editing
- **100% User-Configured AI:** Zero built-in keys or mandatory cloud dependencies. Connect your own **Tink AEAD hardware-encrypted** BYOK keys for **NVIDIA AI (NIM)** (`https://integrate.api.nvidia.com/v1`), **Google Gemini**, **OpenAI**, **Anthropic Claude**, **Groq**, **OpenRouter**, local LAN **Ollama / `llama.cpp`**, or on-device **LiteRT-LM (`0.18.0`)**.
- **Inline Edit & Regenerate:** Edit any previously sent prompt directly inline inside the conversation bubble and click **Save & Regenerate** to branch/truncate subsequent turns cleanly and stream a fresh grounded answer.
- **Grounded RAG + `CitationValidator`:** `PromptInjectionGuard` delimits all scripture, note, and webpage context, while `CitationValidator` verifies every verse URN locally against `vedic_corpus.db`.

### 5. Vedic Research Browser (Optional Nav Bar Tab, Inline AI, Viewers & Incognito Lock)
- **Pin to Navigation Bar:** Enable **Vedic Research Browser Tab** directly under **Settings → Design & Navigation** to access the browser straight from the bottom bar or navigation rail, alongside seamless link launching from AI and Notes.
- **Deep Inline Vedic AI Research:** Summarize any loaded webpage, extract key takeaways, cross-check teachings against bundled scriptures, inspect source rigor, or ask freeform questions inline — and save outputs directly to Vedic Notes.
- **Firefox-Style Icon-Only Search Engine Selector & Google AI Mode:** Shows only the active engine icon in the compact pill under the search bar and displays both engine icons and full names in the dropdown menu — now including **Google AI Mode** (`https://www.google.com/search?udm=50&aep=11&q=%s`) alongside **DuckDuckGo**, **Google**, **Startpage**, **Brave**, **Wikipedia**, **Qwant**, and custom `%s` search engines.
- **Vedic Shield & Privacy:** Native Jetpack Compose shield inspired by Brave/Arc Shield & Privacy with Vedic UI surfaces (Material 3 Expressive, Liquid Glass, Frosted Glass, Light/Dark/AMOLED): Balanced/Aggressive/Off modes, per-site controls & 30-min temporary pause, real-time blocked counter toolbar badge, ad/tracker/CMP banner filtering, malware guard, HTTPS upgrades with downgrade protection, tracking query parameter stripping, script/popup/fingerprinting defense, and domain allowlist.
- **Distraction-Free Browser Home & Tab Switcher:** Customize between **Clean** (default), **Minimal**, and **Research Hub** home layouts; create tabs cleanly with `+`, swipe horizontally to close any tab with a **5-second Undo bar** preserving the live session, and browse completely clutter-free.
- **100% Chrome-Authentic Incognito Mode & Screen Lock:** Isolated private tabs with zero saved search/browsing history, third-party cookie blocking, automatic `FLAG_SECURE` screen protection, and optional biometric/PIN lock when leaving Vedic (`Lock Incognito tabs when you leave Vedic`).
- **Download Manager & Built-In Media / Document Viewers:** OkHttp downloader with live **transfer speed (`KB/s`/`MB/s`), % progress, ETA, Pause/Resume (`Range` support), Cancel, Retry, Export, & Share**, paired with native viewers for **Photos** (pinch/double-tap zoom), **Videos** (Media3 ExoPlayer with seek & speed controls), **PDFs** (`PdfRenderer` with Night Paper invert mode), **Word (`.docx`)**, **Excel (`.xlsx` multi-sheet & `.csv`/`.tsv`)**, **PowerPoint (`.pptx`)**, and **Text / Markdown / Code**, plus granular History clearing (**Today**, **This Week**, **This Month**, **All Time**).
- **Upgraded AMOLED Force Dark Engine:** Moved into the **Browser Settings** panel and rebuilt with `MutationObserver`, CSS `color-scheme: dark`, `matchMedia` dark hooks, and computed-luminance container recoloring onto pitch-black `#000000`.

### 6. Visual Engines, Governance & Self-Updater
- **Three Decoupled Visual Engines:** **Aether Prism** (Liquid Glass), **Vedic Silk** (Material 3 Expressive), and **Himalayan Mist** (Frosted Blur) × **Classic** / **Modern Floating Pill** nav bar × `12` WCAG-AA palettes × **AMOLED Dark** × `6` Odia sacred geometry motifs × `10` adaptive icons.
- **Transparent Licence & Provenance Registry:** Complete software, corpus, typography, and museum art audit published in [`LICENCE.md`](https://github.com/jmm1112/Vedic/blob/master/LICENCE.md) and linked directly inside **Settings → Licences & Data Sources**.
- **Built-in GitHub Releases Updater:** User-initiated Play-compliant release checks via `Settings → Check for Updates` and **App Update**.

---

## Downloads & Integrity Verification

| Package | File Name | Size | SHA-256 Checksum |
| --- | --- | ---: | --- |
| **F-Droid / FOSS APK** | `vedic-fdroid-release.apk` | `118.39 MB` (`124,146,316` B) | `84EE7E8EA17F0D080E73CCEF043ED4B005F7EB4D0215BC7332EE76232732BBF1` |
| **Play Store APK** | `vedic-playstore-release.apk` | `118.39 MB` (`124,146,316` B) | `84EE7E8EA17F0D080E73CCEF043ED4B005F7EB4D0215BC7332EE76232732BBF1` |
| **Play Store App Bundle** | `vedic-playstore-release.aab` | `119.24 MB` (`125,035,895` B) | `D9FBFD51F5EABC0FD09486972E836651118930C27CA6950F1F88F77B12297563` |

- **Requirements:** Android `8.0` Oreo or higher (`minSdk = 26`, `targetSdk = 36`, `16 KB` page-aligned native libraries).
- **Release Signing Certificate (`RSA-4096` / `SHA384withRSA`) SHA-256 Fingerprint:**  
  `87:54:BE:26:3D:4B:55:52:D2:DA:6A:D0:F4:3B:08:10:11:30:AA:B5:48:F1:69:4B:67:06:24:74:B0:BF:33:67`
- **Automated Quality Gate Results:** `detekt` (`0` issues), `56` XML unit/UI test suites (`140` tests, `0` failures, `0` skipped), `:app:verifyRoborazziPlaystoreDebug` (`8/8` passing), `:app:lintFdroidRelease` & `:app:lintPlaystoreRelease` (`0` errors, `68` warnings), CycloneDX SBOM (`957` components, `0` GMS/Firebase deps), `pytest tools/data-pipeline/tests` (`10/10` passing), `tools/security_scan.py` clean, and live Android API 37 emulator E2E verification (`vedic-playstore-release.apk`).
