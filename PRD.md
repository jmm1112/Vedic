# Product Requirements Document (PRD) — Vedic

**Tagline:** *Ancient Wisdom. Modern Understanding.*  
**Package Name:** `com.vedic.app`  
**Platform:** Native Android (Kotlin, Jetpack Compose, Min SDK 26, Compile SDK 37.1)

## 1. Product Vision & Target Audience

Vedic unites five normally fragmented experiences into one trustworthy, offline-first Android knowledge platform:
1. **Premium Scripture Reader** — Distraction-free reading across phones, tablets, and foldables with adaptive Indic typography.
2. **Beginner-to-Scholar Learning System** — Simple everyday meanings, practical real-life examples, word-by-word Sanskrit breakdowns, historical context, and traditional commentaries side-by-side.
3. **Extensible Digital Scripture Archive** — Provenance-tracked, license-verified Hindu scripture library spanning Shruti, Smriti, Itihasa, Puranas, Darshana, Ayurveda, Jyotisha, and regional devotional works.
4. **Vedic Notes (Connected PKM)** — Permanent source-anchored highlights, bookmarks, rich Markdown notes, bidirectional links, collections, and SM-2 Sanskrit flashcards.
5. **Vedic AI** — Scripture-grounded RAG assistant supporting BYOK cloud models, local LAN servers (Ollama / `llama.cpp`), and optional on-device LiteRT-LM inference with strict citation verification.

**Personas:** Curious teens and beginners (need plain language, practical examples, gentle onboarding), daily spiritual readers (need fast continuation, audio, bookmarks, AMOLED/sepia modes), Sanskrit learners (word sheet, sandhi/root breakdown, flashcards), and scholars/researchers (multi-edition comparison, philosophical schools, cross-references, provenance).

## 2. Core Product Principles

- **Offline-First & Account-Free:** All reading, search, notes, vocabulary, and flashcards work with zero internet and zero mandatory accounts.
- **Scholarly Honesty:** Missing translations, unverified editions, and incomplete texts are surfaced transparently—never hidden or silently backfilled with synthetic text.
- **Clear Provenance & Labeling:** AI-generated translations, explanations, and artistic interpretations are explicitly badged and separated from authenticated texts and verified commentaries.
- **Respect Across Traditions:** Major Darshana interpretations (Advaita, Vishishtadvaita, Dvaita, Yoga, Sankhya, Nyaya, Kashmir Shaivism, Shakta, Bhakti) are presented side-by-side without flattening differences.
- **Privacy & Security by Design:** Zero telemetry on reading habits, notes, or AI chats; user-controlled local-only AI mode; Tink + Android Keystore protection.

## 3. Navigation & Information Architecture

### Five Primary Destinations (Adaptive Navigation)
Uses `NavigationSuiteScaffold` (`ShortNavigationBar` on compact, `NavigationRail` / `WideNavigationRail` on medium/expanded):
1. **Home** — Greeting, Verse of the Day, Continue Reading hero card, Reading Goals & Streak strip, Recent Notes, Saved Verses, Quick Vedic AI launch, Downloaded Content summary, Recommended Topics.
2. **Library** — Category shelves (`Gita & Epics`, `Vedas & Upanishads`, `Puranas`, `Philosophy & Yoga`, `Devotional & Regional`, `Dharma & Traditional Sciences`), grid/list toggle, filter by language/download status/favorite, availability badges, Scripture Details sheet/screen.
3. **Search** — Instant offline universal search across verses, words, translations, commentaries, notes, bookmarks, AI chats, topics, and characters; exact/prefix/transliteration-normalized/thematic distinction; filters by scripture, language, content kind.
4. **Notes** — Connected workspace with Notebooks, Nested Folders, Collections, Tags, Bookmarks, Highlights, Rich Editor (with linked verse blocks & backlinks), Personal Knowledge Graph explorer, and Import/Export/Encrypted Backup.
5. **AI** — Vedic AI conversational workspace with 16 specialized modes, context chips (from verse/note/notebook), clickable verified scripture citations, model/provider switcher, conversation folders/branching, and Local Model Manager.

**Secondary Surfaces (Top Bar / Profile / Menu):** Settings & Personalization (UI Design Style, 12 Palettes, Light/Dark/AMOLED, Reading defaults, Independent 7-dimension Language settings, Selectable App Icons, Storage & Content Packs, Security & App Lock, Accessibility, Privacy, Open-Source Licences, Scripture Attribution, Error Reporting), Vocabulary & SM-2 Flashcards, Reading Plans & History/Statistics, Audio Mini-Player & Full Player.

## 4. Functional Requirements Summary

- **Reader (Priority P0):** Customizable section order (16 section types, reorder/hide/collapse), 13 reading modes (single verse, continuous, chapter, page, focus, fullscreen, original-only, translation-only, parallel comparison, commentary comparison, Sanskrit learning, audio-assisted, compact/comfortable), per-scripture preferences, genuine reading completion tracking (scroll/dwell threshold—never auto-complete on open).
- **Multilingual (Priority P0):** Independent settings for (1) App UI language, (2) Original display script, (3) Primary translation, (4) Secondary translations, (5) Explanation language, (6) AI response language, (7) Audio language. Priority languages: Sanskrit, English, Odia, Hindi; extensible to Bengali, Assamese, Marathi, Gujarati, Punjabi, Telugu, Tamil, Kannada, Malayalam, Urdu, Nepali, Maithili, Konkani, Kashmiri, Sindhi, Dogri, Bodo, Manipuri, Santali.
- **Vedic Notes (Priority P0):** Anchor to entire scriptures, chapters, verses, multi-verse spans, words, text ranges, translations, commentaries, explanations, and AI messages via `PassageUrn` + offsets + quote + context + SHA-256 checksum. Orphaned annotation reconciliation on pack update.
- **Design Engine (Priority P0):** Instant live switch between **Material 3 Expressive**, **Liquid Glass**, and **Frosted Glass** without losing reader position, drafts, or back stack. 12 curated palettes + Dynamic Color + AMOLED Black + 10 selectable adaptive app icons.
- **Content Packs (Priority P1):** Complete Bhagavad Gita starter corpus bundled offline; modular downloadable packs with size preview, SHA-256 verification, Wi-Fi-only option, pause/resume, selective delete, and zero impact on `vedic_user.db`.
- **Audio & Artwork (Priority P1):** Media3 foreground service + media notification + Bluetooth controls + sleep timer + synthetic vs authentic recording badges; indexed contextual artwork catalog with Coil caching, parallax/Lottie/particle rendering, and automatic off-screen / reduced-motion pausing.

## 5. Non-Functional Requirements & Release Criteria

- **Performance Budgets:** Target 16.67 ms (60 Hz), 11.11 ms (90 Hz), 8.33 ms (120 Hz) frame times; Macrobenchmark startup & scroll verification; Baseline Profiles + R8 release optimization.
- **Accessibility:** WCAG AA contrast across all 12 palettes + AMOLED; 48dp minimum touch targets; 200% font scaling; TalkBack labels and semantic roles; reduced motion and reduced transparency modes.
- **Security:** OWASP MASVS alignment; zero secret leaks in logs/backups; path-traversal-safe backup import; automated tests covering Keystore/Tink, biometric gate, and citation injection defense.
