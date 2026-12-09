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
- **Verified API-Key-Gated Active Model Selection:** Active model names for cloud providers stay hidden across AI Chat, Quick Provider Sheet, and Settings → Vedic AI until a valid API key is entered and verified (`EncryptedCredentialStore` Tink-encrypted signature binding).
- **NVIDIA Nemotron Default + Normalized Multi-Provider Endpoints:** Once your **NVIDIA AI (NIM)** (`https://integrate.api.nvidia.com/v1`) key verifies cleanly, Vedic defaults to **`nvidia/nemotron-3-ultra-550b-a55b`** (freely changeable afterward) alongside cross-verified, suffix-normalized endpoints for **Google Gemini**, **OpenAI**, **Anthropic Claude**, **Groq**, **OpenRouter**, local LAN **Ollama / `llama.cpp`**, and on-device **LiteRT-LM (`0.18.0`)**.
- **Inline Edit & Regenerate + Grounded RAG:** Edit any previously sent prompt directly inline inside the conversation bubble and click **Save & Regenerate**, backed by `PromptInjectionGuard` and SQLite `CitationValidator`.

### 5. Vedic Research Browser (Optional Nav Bar Tab, Inline AI, Viewers & Incognito Lock)
- **Pin to Navigation Bar:** Enable **Vedic Research Browser Tab** directly under **Settings → Design & Navigation** to access the browser straight from the bottom bar or navigation rail, alongside seamless link launching from AI and Notes.
- **Deep Inline Vedic AI Research:** Summarize any loaded webpage, extract key takeaways, cross-check teachings against bundled scriptures, inspect source rigor, or ask freeform questions inline — and save outputs directly to Vedic Notes.
- **Exact Brand Search Engine Icons & Google AI Mode:** Shows crisp custom vector icons for **DuckDuckGo**, **Google**, **Google AI Mode** (`https://www.google.com/search?udm=50&aep=11&q=%s`), **Startpage**, **Brave**, **Wikipedia**, and **Qwant** inside the compact omnibox/start-page chip and dropdown menu.
- **Vedic Shield & Privacy:** Native Jetpack Compose shield inspired by Brave/Arc Shield & Privacy with Vedic UI surfaces (Material 3 Expressive, Liquid Glass, Frosted Glass, Light/Dark/AMOLED): Balanced/Aggressive/Off modes, per-site controls & 30-min temporary pause, real-time blocked counter toolbar badge, ad/tracker/CMP banner filtering, malware guard, HTTPS upgrades with downgrade protection, tracking query parameter stripping, script/popup/fingerprinting defense, and domain allowlist.
- **Distraction-Free Browser Home & Tab Switcher:** Customize between **Clean** (default), **Minimal**, and **Research Hub** home layouts; create tabs cleanly with `+`, swipe horizontally to close any tab with a **5-second Undo bar** preserving the live session, and browse completely clutter-free.
- **100% Chrome-Authentic Incognito Mode, Screen Lock & Passcode Fallback:** Isolated private tabs with zero saved search/browsing history, third-party cookie blocking, automatic `FLAG_SECURE` screen protection, an inline `"Lock Incognito tabs"` control on the Incognito start page, automatic **Fingerprint / Face / Device PIN / Password** prompting via `BiometricPrompt` + `KeyguardManager` credential fallback (plus salted SHA-256 custom **Incognito Passcode** fallback on devices without OS lock), persistent session locking across tab navigation and backgrounding, edge-only swipe-to-close tab gestures without centered delete-icon bleed-through, and crash-hardened WebView/Liquid Glass lifecycle isolation.
- **Download Manager & Built-In Media / Document Viewers:** OkHttp downloader with live **transfer speed (`KB/s`/`MB/s`), % progress, ETA, Pause/Resume (`Range` support), Cancel, Retry, Export, & Share**, paired with native viewers for **Photos**, **Videos** (Media3 ExoPlayer), **PDFs** (`PdfRenderer`), **Word (`.docx`)**, **Excel (`.xlsx` / `.csv`)**, **PowerPoint (`.pptx`)**, and **Text / Markdown / Code**, plus granular History clearing (**Today**, **This Week**, **This Month**, **All Time**).
- **Web Rendering & AMOLED Dark (Beta):** Toggleable under Browser Settings to render high-contrast dark/AMOLED surfaces across the top bar, search bar, `"Vedic Research"` start page, tab switcher, and loaded web DOM/CSS even when the app uses Light Mode.

### 6. Visual Engines, Minimal Vedic Default Palette, Governance & Self-Updater
- **Three Decoupled Visual Engines & Default `Minimal Vedic` Palette:** **Aether Prism** (Liquid Glass), **Vedic Silk** (Material 3 Expressive), and **Himalayan Mist** (Frosted Blur) × **Classic** / **Modern Floating Pill** nav bar × **`13` WCAG-AA palettes** with **`Minimal Vedic`** (`#AC4A12`) now set as the default fresh-install theme aligned with the default app icon × **AMOLED Dark** × `6` Odia sacred geometry motifs × `10` adaptive icons, plus tighter Today's Verse Devanagari/transliteration spacing on Home.
- **Official Companion Link & Governance:** Updated About Vedic website link to [`https://vedicc.netlify.app/`](https://vedicc.netlify.app/) and complete transparent licence registry in [`LICENCE.md`](https://github.com/jmm1112/Vedic/blob/master/LICENCE.md).
- **Built-in GitHub Releases Updater:** User-initiated Play-compliant release checks via `Settings → Check for Updates` and **App Update**.

---

## Downloads & Integrity Verification (`v0.0.1` F-Droid Focus)

| Package | File Name | Size | SHA-256 Checksum |
| --- | --- | ---: | --- |
| **F-Droid / FOSS APK** | `vedic-fdroid-release.apk` | `118.43 MB` (`124,179,164` B) | `B9E9314FE52B4EA2F4EBECACD0FE20DD8B96CC063A59E5C1F67416E51F254D62` |

- **Requirements:** Android `8.0` Oreo or higher (`minSdk = 26`, `targetSdk = 36`, `16 KB` page-aligned native libraries).
- **Release Signing Certificate (`RSA-4096`) SHA-256 Fingerprint:**  
  `87:54:BE:26:3D:4B:55:52:D2:DA:6A:D0:F4:3B:08:10:11:30:AA:B5:48:F1:69:4B:67:06:24:74:B0:BF:33:67`
- **Automated Quality Gate Results (Verified Post-Final-Edit):** `detekt` (`0` issues), `56` XML unit/UI test suites (`146` tests, `0` failures, `0` skipped), `:app:verifyRoborazziPlaystoreDebug` (`8/8` passing), `:app:lintFdroidRelease` (`0` errors), `:app:assembleFdroidRelease` (`zipalign -c -P 16 4` & `apksigner verify` pass), `pytest tools/data-pipeline/tests` (`10/10` passing), and `tools/security_scan.py` (`401` files, `0` leaks).
