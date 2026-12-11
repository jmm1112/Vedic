# Licences, Provenance & Open-Source Governance — Vedic

**Application:** Vedic (`com.vedic.app`)  
**Repository:** [`https://github.com/jmm1112/Vedic`](https://github.com/jmm1112/Vedic)  
**Maintainer:** Jagamohan Mahapatra (`© 2026`)  
**Policy Principle:** Application source code, third-party software libraries, typefaces, museum artwork, sacred scripture corpora, and user-created or AI-assisted notes are governed under **strictly separated licences and provenance tiers**.

---

## Table of Contents

1. [1. Application Source Code Licence (Apache-2.0)](#1-application-source-code-licence-apache-20)
2. [2. Bundled Scripture Corpus & Scholarly Editions (41 Editions)](#2-bundled-scripture-corpus--scholarly-editions-41-editions)
3. [3. Strict Content Exclusions & Copyright Holds](#3-strict-content-exclusions--copyright-holds)
4. [4. Indic Typography & Linguistic Rules](#4-indic-typography--linguistic-rules)
5. [5. Sacred Artwork & Cultural Heritage Assets](#5-sacred-artwork--cultural-heritage-assets)
6. [6. Third-Party Open-Source Software Dependencies](#6-third-party-open-source-software-dependencies)
7. [7. Privacy, AI Provenance & Non-Derivative Content Boundaries](#7-privacy-ai-provenance--non-derivative-content-boundaries)

---

<a id="1-application-source-code-licence-apache-20"></a>
## 1. Application Source Code Licence (`Apache-2.0`)

Original Kotlin, Jetpack Compose, Android Gradle, XML, and Python data-pipeline source code authored in this repository for **Vedic** is licensed under the **Apache License, Version 2.0**:

- You may inspect, compile, audit, distribute, and fork the application source code under the terms of the [Apache License 2.0](https://www.apache.org/licenses/LICENSE-2.0).
- **Clean-Room Implementation:** Vedic contains **zero GPL-3.0 code** copied from `BhagavadGitaApp` or any copyleft Android client (`tools/security_scan.py` verifies zero copyleft code contamination on every CI run).
- **Signing & Secrets:** Release keystore files (`*.jks`, `*.keystore`, `keystore.properties`) and user API keys remain private and are excluded from version control.

---

<a id="2-bundled-scripture-corpus--scholarly-editions-41-editions"></a>
## 2. Bundled Scripture Corpus & Scholarly Editions (`41` Editions)

Every text pre-installed in Vedic's offline database (`vedic_corpus.db` + signed/checksummed `.vpack` corpus bundles in `app/src/main/assets/packs/`) is audited per-work and tagged by provenance (`VERIFIED_PUBLISHED_COMMENTARY`, `SCHOLAR_REVIEWED`, or `EDITORIAL`).

| Category / Edition Source | Works Covered | Attribution | Licence Status |
| --- | --- | --- | --- |
| **Sanskrit Wikisource** (`sa.wikisource.org`) | 33 classical Devanagari editions: Rigveda, Yajurveda (Taittiriya), Atharvaveda, Principal & Mukhya Upanishads, Bhagavata / Vishnu / Markandeya Puranas, Devi Mahatmyam, Patanjali Yoga Sutras, Sankhya Karika, Nyaya Sutras, Manu / Parashara / Yajnavalkya Smritis, Brihat Parashara Hora Shastra, Brihat Jataka, Vedanga Jyotisha, Charaka & Sushruta Samhita, Ashtavakra & Avadhuta Gita, Gita Govinda, Vivekachudamani, Yoga Vasishtha, Sri Rudrashtadhyayi, Vedic Suktas & Stotras | Classical ancient authors (Public Domain) · Wikimedia & Sanskrit Wikisource transcription volunteers | **Public Domain core / `CC BY-SA 4.0` digital transcriptions** |
| **Odia Wikisource** (`or.wikisource.org`) | Complete 12-Skandha *Odia Bhagabata* (`ଓଡ଼ିଆ ଭାଗବତ`, `52,899` verses) | Atibadi Jagannatha Dasa (16th c. PD) · Odia Wikisource Contributors | **Public Domain core / `CC BY-SA 4.0` transcription** |
| **DharmicData Open Archive** (`bhavykhatri/DharmicData`) | *Valmiki Ramayana* (`23,592` shlokas), *Mahabharata* BORI CE (*Bhishma* & *Vana Parva Ramopakhyana*), Goswami Tulsidas *Ramcharitmanas*, Ralph T. H. Griffith *Samaveda Samhita* (1895 English translation) | Classical authors (PD) · R. T. H. Griffith (1895 PD) · Bhavy Khatri & Open Contributors | **`ODbL-1.0` · `MIT` · Public Domain** |
| **Bhagavad Gita Open Corpus** (`gita/gita`) | 18 chapters, 701 verses (*Shrimad Bhagavad Gita*), 13 pre-19th-century classical Sanskrit commentaries (Adi Shankaracharya, Anandagiri, Ramanujacharya, Venkatanatha, Madhvacharya, Jayatirtha, Sridhara Swami, Madhusudana Saraswati, Neelakantha, Dhanpati, Vallabhacharya, Purushottamji, Abhinavagupta), Shri Purohit Swami English translation (1935, author d. 1941), Swami Sivananda English translation & commentary (author d. July 1963) | Classical Acharyas & Gita Initiative Contributors | **`Unlicense` · Public Domain** |
| **Bhagavad Gita Hindi Open Dataset** (`deepakrakshit/bhagavad-gita-dataset`) | Complete 18-chapter Hindi verse translations aligned across all 701 Gita passages (including Ch. 13.1/13.2 critical split) | Deepak Rakshit | **`MIT`** |
| **Chanakya Niti Dataset** (`cyberdragon55k/ChanakyaNiti`) | 17-chapter, 343-shloka *Chanakya Niti* & *Vriddha Chanakyam* Sanskrit + English/Hindi meanings (276/343 Hindi & English pairs matched) | Traditional Sanskrit text (PD) · Dataset contributors | **`MIT` · Public Domain** |
| **Shri Hanuman Chalisa** (`sanatan-learnings/hanuman-gpt`) | Complete 43-verse *Shri Hanuman Chalisa* with word-by-word glosses, transliteration, English & Hindi meanings, and devotional study guides | Goswami Tulsidas (16th c. PD) · Sanatan Learnings Contributors | **`Apache-2.0` · Public Domain** |

**ShareAlike Preservation (`CC BY-SA 4.0`):** Textual transcriptions sourced from Wikimedia / Sanskrit Wikisource / Odia Wikisource remain available under **CC BY-SA 4.0** attribution rules independent of app binary packaging.

---

<a id="3-strict-content-exclusions--copyright-holds"></a>
## 3. Strict Content Exclusions & Copyright Holds

To respect Indian copyright law (author life + 60 years), institutional terms of service, and Indological accuracy standards, Vedic intentionally **excludes** the following:

1. **Protected Modern Translations & Commentaries:** Works by *Swami Ramsukhdas* (d. 2005, Gita Press), *Swami Chinmayananda* (d. 1993, Central Chinmaya Mission Trust), *Swami Tejomayananda*, *Swami Gambirananda* (Advaita Ashrama), *Swami Adidevananda* (Ramakrishna Math), *Dr. S. Sankaranarayan*, and *Sri Harikrishnadas Goenka* (Gita Press) are held out from redistribution unless explicit publisher permission is recorded.
2. **Government Archive Scrapes (`vedicheritage.gov.in`):** Vedic scripts scraped into external repositories from IGNCA's `vedicheritage.gov.in` portal remain excluded pending written IGNCA consent; Vedic sources Rigveda, Yajurveda, and Atharvaveda Devanagari from audited Wikisource PD editions instead.
3. **Unverified Works (*Narasaraopet Hora Sastra*):** Excluded from import because archival verification indicates modern local Panchang planetary-hour tables rather than an established classical Sanskrit Jyotisha treatise.
4. **Verse Fabrication Policy:** Vedic never fabricates missing chapters, verses, translations, or human commentaries; gaps show explicit provenance badges or optional user-triggered AI assistance clearly marked as `AI_GENERATED`.

---

<a id="4-indic-typography--linguistic-rules"></a>
## 4. Indic Typography & Linguistic Rules

| Component | Source / Author | Licence | Usage in Vedic |
| --- | --- | --- | --- |
| **Noto Sans & Serif Devanagari / Oriya** | Google Noto Project | **`SIL OFL 1.1`** | Bundled offline variable `.ttf` typefaces inside `:core:designsystem` for crisp Vedic svaras & Odia script rendering |
| **Indic Transliteration Rules** | `indic-transliteration/sanscript.js` Contributors | **`MIT`** | 11-script Indic transliteration (Devanagari, IAST, ISO-15919, Odia, Bengali, Gujarati, Telugu, Kannada, Malayalam, Tamil, SLP1) |
| **BORI / GRETIL / CDSL Conventions** | Bhandarkar Oriental Research Institute · Göttingen GRETIL · Cologne Digital Sanskrit Lexicon (Monier-Williams / Apte) | **`CC BY-SA 4.0` / Scholarly Ref** | Canonical numbering, accent fidelity (`U+0951`, `U+0952`, `U+1CD0–U+1CFF`), and Sanskrit lexicon structure |

---

<a id="5-sacred-artwork--cultural-heritage-assets"></a>
## 5. Sacred Artwork & Cultural Heritage Assets

Every bundled painting and temple visual carries provenance metadata preserved inside Vedic's codebase (`:core:artwork`):

- **The Metropolitan Museum of Art & Smithsonian Open Access (`CC0 1.0`):** Museum-verified Indian miniature folios, Pahari & Malwa school illustrations, and classical iconography curated under [`CC0 1.0 Universal`](https://creativecommons.org/publicdomain/zero/1.0/).
- **Wikimedia Commons Heritage Archives (`Public Domain` / `CC BY-SA 4.0`):** Architectural and heritage plates including Konark Sun Temple (Puri, Odisha).

---

<a id="6-third-party-open-source-software-dependencies"></a>
## 6. Third-Party Open-Source Software Dependencies

Vedic's Android build integrates permissive open-source AndroidX, Kotlin, Jetpack Compose, and cryptographic libraries. Complete transitive attributions and generated notices are inspectable directly inside the app under **Settings → Licences & Data Sources → Open-Source Software Licences** (powered by **AboutLibraries** + **CycloneDX SBOM**):

- **Google / Jetpack (`Apache-2.0`):** Kotlin Stdlib, Coroutines & Serialization, Jetpack Compose, Material 3 & Material 3 Expressive, Navigation 3, Room (SQLite + FTS5/FTS4), DataStore + Tink AEAD (`com.google.crypto.tink`), Hilt, WorkManager, Biometric, Glance Widgets, Media3 ExoPlayer, LiteRT-LM (`com.google.ai.edge.litertlm`), Coil (`coil3`).
- **Integrated Research Browser (`Apache-2.0`):** **Eddy Browser** (`https://github.com/arcbaseproject/Eddy`, Arcbase Project, upstream `v0.6.44-beta`, commit `0853b82b712d32a2ea199ea74d3e9be50e8b62b8`) natively integrated in `:feature:research-browser` (`feature/research-browser/LICENSE_EDDY_APACHE_2.0`), together with bundled Mozilla Readability (`Apache-2.0`) and Eruda (`MIT`) assets. Modified solely for Vedic host integration, centralized Appearance theming, and hosting Browser Settings inside `Vedic → Settings → Browser Settings`.
- **Networking (`Apache-2.0`):** OkHttp & Retrofit (`Square`).
- **Design & Rendering (`Apache-2.0`):** `AndroidLiquidGlass` (`io.github.kyant0:backdrop`, `shapes`) and `Haze` (`dev.chrisbanes.haze`).
- **Code Quality & Testing:** JUnit (`EPL-1.0`), Truth & Roborazzi (`Apache-2.0`), MockK (`Apache-2.0`), Turbine (`Apache-2.0`), Detekt (`Apache-2.0`), Spotless (`Apache-2.0`).

---

<a id="7-privacy-ai-provenance--non-derivative-content-boundaries"></a>
## 7. Privacy, AI Provenance & Non-Derivative Content Boundaries

- **User-Owned Notes & Encrypted Backups:** Notes, highlights, bookmarks, SM-2 study cards, reading history, and browser preferences remain 100% under the user's custody and export cleanly in open JSON/Markdown/HTML or AES-256-GCM encrypted `.vedicbackup` archives.
- **Zero Built-In Analytics / Telemetry / Commercial SDKs:** F-Droid (`vedic-fdroid-release.apk`) and Play Store (`vedic-playstore-release.aab` / `.apk`) builds ship without Google Mobile Services dependencies, without Firebase SDKs, without ad networks, and with Play `dependenciesInfo` disabled.
- **User-Configured AI:** AI study answers, page summaries, and lexical explanations are triggered exclusively through user-provided BYOK keys, self-hosted Ollama/`llama.cpp`, or user-imported on-device `.litertlm` models, validated by `CitationValidator`, and explicitly labelled `AI_GENERATED`.
