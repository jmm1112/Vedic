<div align="center">

  <a href="https://github.com/jmm1112/Vedic">
    <picture>
      <source media="(prefers-color-scheme: dark)" srcset="docs/assets/brand/vedic-hero-dark.svg">
      <img alt="Vedic — Ancient Wisdom. Modern Understanding." src="docs/assets/brand/vedic-hero-light.svg" width="100%">
    </picture>
  </a>

  <h3>An offline-first, privacy-respecting Hindu scripture reader, Sanskrit Learning Academy, connected notes vault, and citation-verified Vedic AI workspace — built in Kotlin &amp; Jetpack Compose with Material 3 Expressive.</h3>

  <p>
    <a href="#download">
      <picture>
        <source media="(prefers-color-scheme: dark)" srcset="docs/assets/brand/pill-github-dark.svg">
        <img alt="Get Latest APK on GitHub Releases" src="docs/assets/brand/pill-github-light.svg" height="58">
      </picture>
    </a>
    <a href="#download">
      <picture>
        <source media="(prefers-color-scheme: dark)" srcset="docs/assets/brand/pill-fdroid-dark.svg">
        <img alt="F-Droid FOSS APK" src="docs/assets/brand/pill-fdroid-light.svg" height="58">
      </picture>
    </a>
    <a href="https://vedicc.netlify.app/">
      <picture>
        <source media="(prefers-color-scheme: dark)" srcset="docs/assets/brand/pill-website-dark.svg">
        <img alt="Official Website vedicc.netlify.app" src="docs/assets/brand/pill-website-light.svg" height="58">
      </picture>
    </a>
  </p>

  <p>
    <picture>
      <source media="(prefers-color-scheme: dark)" srcset="docs/assets/brand/split-android-dark.svg">
      <img alt="Android 8.0+ (API 26–36)" src="docs/assets/brand/split-android-light.svg" height="32">
    </picture>
    <a href="#changelog">
      <picture>
        <source media="(prefers-color-scheme: dark)" srcset="docs/assets/brand/split-release-dark.svg">
        <img alt="1st Release v0.0.1" src="docs/assets/brand/split-release-light.svg" height="32">
      </picture>
    </a>
    <a href="#offline-corpus-analytics">
      <picture>
        <source media="(prefers-color-scheme: dark)" srcset="docs/assets/brand/split-corpus-dark.svg">
        <img alt="41 Books · 143,997 Verses" src="docs/assets/brand/split-corpus-light.svg" height="32">
      </picture>
    </a>
    <a href="PRIVACY_POLICY.md">
      <picture>
        <source media="(prefers-color-scheme: dark)" srcset="docs/assets/brand/split-privacy-dark.svg">
        <img alt="Offline · Zero Trackers" src="docs/assets/brand/split-privacy-light.svg" height="32">
      </picture>
    </a>
    <a href="#verifying-authenticity">
      <picture>
        <source media="(prefers-color-scheme: dark)" srcset="docs/assets/brand/split-signed-dark.svg">
        <img alt="Signed SHA-256 RSA-4096" src="docs/assets/brand/split-signed-light.svg" height="32">
      </picture>
    </a>
    <a href="LICENCE.md">
      <picture>
        <source media="(prefers-color-scheme: dark)" srcset="docs/assets/brand/split-license-dark.svg">
        <img alt="Open Source and CC BY-SA Governance" src="docs/assets/brand/split-license-light.svg" height="32">
      </picture>
    </a>
  </p>

  <p>
    <a href="#why-vedic"><b>Why Vedic</b></a> ·
    <a href="#screenshots"><b>Screenshots</b></a> ·
    <a href="#download"><b>Download</b></a> ·
    <a href="#changelog"><b>Changelog</b></a> ·
    <a href="#key-capabilities"><b>Features</b></a> ·
    <a href="#offline-corpus-analytics"><b>Corpus</b></a> ·
    <a href="#architecture--ai-pipelines"><b>Architecture</b></a> ·
    <a href="#data-sources--licences"><b>Licences</b></a>
  </p>

</div>

---

<a id="why-vedic"></a>
## Why Vedic?

Most scripture apps are either cloud-tethered readers with ads and trackers, incomplete single-text PDFs without Sanskrit roots, or AI chatbots that hallucinate verse numbers.

**Vedic** puts an authentic, self-contained library of **41 classical editions (`143,997` passages)** right on your device. Every commentary, word-by-word gloss, user note, flashcard, and AI citation is strictly separated by provenance, stored locally, and verifiable against primary Sanskrit, Odia, and Awadhi texts—with **zero mandatory accounts, zero ads, and zero telemetry**.

---

<a id="screenshots"></a>
## Screenshots

<div align="center">
  <table>
    <tr>
      <td align="center"><b>Home &amp; Daily Verse</b><br><img src="docs/assets/screenshots/home.png" alt="Vedic Home Screen" width="250"></td>
      <td align="center"><b>41-Scripture Library</b><br><img src="docs/assets/screenshots/library.png" alt="Vedic Scripture Library" width="250"></td>
      <td align="center"><b>Immersive Reader</b><br><img src="docs/assets/screenshots/reader.png" alt="Vedic Immersive Reader" width="250"></td>
    </tr>
  </table>
  <details>
    <summary><b>More screenshots (Sanskrit Academy, Notes Vault, Vedic AI, Settings, About &amp; Changelog)</b></summary>
    <br>
    <table>
      <tr>
        <td align="center"><b>Sanskrit Academy</b><br><img src="docs/assets/screenshots/study.png" alt="Vedic Sanskrit Learning Academy" width="250"></td>
        <td align="center"><b>Vedic Notes Vault</b><br><img src="docs/assets/screenshots/notes.png" alt="Vedic Notes Knowledge Hub" width="250"></td>
        <td align="center"><b>Vedic AI &amp; RAG</b><br><img src="docs/assets/screenshots/ai.png" alt="Vedic AI Chat Workspace" width="250"></td>
      </tr>
      <tr>
        <td align="center"><b>Categorized Settings</b><br><img src="docs/assets/screenshots/settings.png" alt="Vedic Settings Dashboard" width="250"></td>
        <td align="center"><b>About Vedic</b><br><img src="docs/assets/screenshots/about.png" alt="About Vedic Screen" width="250"></td>
        <td align="center"><b>1st Release Changelog</b><br><img src="docs/assets/screenshots/changelog.png" alt="Vedic Changelog Screen" width="250"></td>
      </tr>
    </table>
  </details>
</div>

---

<a id="download"></a>
## Download

### Latest F-Droid Release (`v0.0.5` · Build `5`)

| Distribution | Artifact | Size & SHA-256 | Notes |
| --- | --- | --- | --- |
| **F-Droid / FOSS Direct APK (Primary)** | [vedic-fdroid-release.apk](https://github.com/jmm1112/Vedic/releases/download/v0.0.5/vedic-fdroid-release.apk) | `125,099,930` bytes<br>`6e585f3038f32fb0c49deec98444cbc793a6d443a684c799bd4d2d4576a618ea` | Signed F-Droid flavor, with 16 KB alignment and in-app updates through GitHub Releases |
| **Debug Build (F-Droid)** | `vedic-fdroid-debug.apk` | Local build (`com.vedic.app.debug`) | Side-by-side installable for development testing |

- **Requirements:** Android 8.0 Oreo or newer (`minSdk = 26`, `targetSdk = 36`).
- **Release notes:** [Vedic v0.0.5 on GitHub](https://github.com/jmm1112/Vedic/releases/tag/v0.0.5).
- **Unsigned CI / F-Droid Buildserver:** Building `:app:assembleFdroidRelease` without local signing keys cleanly outputs `vedic-fdroid-release-unsigned.apk`.

<a id="verifying-authenticity"></a>
### Verifying Authenticity

Verify downloaded APKs using [AppVerifier](https://github.com/soupslurpr/AppVerifier) or Android SDK `apksigner` before installing:

**Release Certificate SHA-256 Fingerprint (`RSA-4096`):**
`87:54:BE:26:3D:4B:55:52:D2:DA:6A:D0:F4:3B:08:10:11:30:AA:B5:48:F1:69:4B:67:06:24:74:B0:BF:33:67`

---

<a id="changelog"></a>
## Changelog

### `v0.0.5` (Build `5`)

- Vedic starts with one Android splash screen and a fade into the app. Android 12 and newer animate the emblem and its compact orbit. Android 8–11 display the static emblem.

- **Vedic Browser:** Separate clear-now and clear-on-exit choices, tab preview cleanup, and download retry after connection resets or refusals.

### `v0.0.4` (Build `4`)

- Vedic Browser media controls support Play, Pause, and 10-second backward and forward jumps. The card stays available after pausing.
- Browser messages and exports use the Vedic Browser name.
- Notes open with styled Markdown after applying Vedic AI formatting, and the Notes list shows formatted excerpts.

### `v0.0.3` (Build `3`)
- **Vedic Browser Rendering & Slow-Network Stability:** Eliminated unintended pure-white (`#FFFFFF`) top/bottom bands and temporary full-screen white-out screens during slow-network loads across Light, Dark, and AMOLED Dark modes via explicit `BrowserLoadingStage` state transitions, theme-matched unpainted WebView surfaces, clipped chrome/inset layers, `ON_RESUME` WebView pairing, and hardened `bottomNavigationOverlapPadding`.
- **Eddy Browser `0.6.45-beta` (`b369678`) & In-App Updater:** Ported multi-copy bookmark removal, asset-first regex-free `ContentBlocker` (non-blocking on UI thread), private-session download isolation, and same-mode/`alwaysIncognito` tab-close improvements while preserving Vedic Appearance and Top toolbar default, alongside F-Droid in-app release download & signature verification.

### `v0.0.2` — Vedic Browser Page Chat, Default Keyless Cloud AI & Inline Controls (`2026-12-11`)

> This marks Vedic's **2nd signed F-Droid FOSS public release** (`vedic-fdroid-release.apk`, `versionCode = 2`).

- **Zero-Setup Free Keyless Cloud AI Gateways:** Added built-in keyless cloud gateways (**Pollinations AI** as the new default active provider replacing unconfigured NVIDIA, **LLM7.io Gateway**, and **AI Horde** + **`+ Custom Free Gateway`**) with `"Free · No Key"` badges, unlocked model switching, optional API token support, explicit cloud-consent privacy notices, HTTP `402`/`429` cooldown feedback, and strict enforcement of **Local-Only Privacy Mode** — while preserving existing BYOK keys and local Ollama/`llama.cpp`/LiteRT-LM models.
- **Native Vedic Browser Page Chat, Top Toolbar & Scroll Padding Fix:** Integrated open-source **Eddy Browser** (`Apache-2.0`, `:feature:research-browser`) enabled by default on the bottom navigation bar (toggleable in **Settings → Design & Navigation**), sporting dynamic app icon branding, visible nav bar insets with guarded scroll-to-hide padding, live Vedic theme/AMOLED sync, centralized **`Settings → Browser Settings`**, a top toolbar by default, and a scrollable inline **Vedic AI** page chat transcript with persistent **Use scripture references** toggle. Regular page chats save in **Vedic AI → Threads** under **Browser**.
- **Restored Hindi Corpus Parity & Packaging:** Restored all **`701` MIT Hindi Bhagavad Gita translations** inside `vedic_corpus.db`, restored `vedic` APK naming and `fdroid`/`playstore` product flavors, resolved all Vedic Detekt issues cleanly, and published updated `fastlane` & `fdroiddata` release metadata.

<details>
<summary><b>Previous Release (`v0.0.1` · 2026-12-09)</b></summary>
<br>

- **41-Edition Offline Corpus (`143,997` Passages):** Pre-populated 701-verse *Bhagavad Gita* SQLite corpus paired with streaming `.vpack` bootstrap (`BundledCorpusBootstrapper v8.0.0`) spanning Vedas, Upanishads, Epics, Puranas, *Odia Bhagabata* (52,899 verses), *Ramcharitmanas*, *Shri Hanuman Chalisa*, *Chanakya Niti*, Darshanas, Smritis, Jyotisha, and Ayurveda.
- **13-Mode Immersive Reader, 3-Tier Bilingual Glosses & Sanskrit Academy:** Tightened Today's Verse layout, 3-tier `OfflineWordMeaningResolver` (`984` bilingual EN/HI terms + sandhi breakdown), 11-script transliteration, 23 sacred paintings, Media3/TTS audio, 2-column Sanskrit Academy (`Study` tab), Google Keep-style Notes vault, and AES-256-GCM `.vedicbackup`.
- **Aether Prism UI, Minimal Vedic Palette & Verified-Key BYOK AI:** Decoupled **Aether Prism**, **Vedic Silk**, and **Himalayan Mist**, scroll-hidden Modern Floating Pill bar, `13` WCAG-AA palettes with **`Minimal Vedic`** default, AMOLED Dark, Glance widgets, `LICENCE.md`, and GitHub Releases updater.

</details>

See the full details in [`CHANGELOG.md`](CHANGELOG.md) or inside the app under **Settings → About Vedic → Changelog**.

---

<a id="key-capabilities"></a>
## Key Capabilities

<table>
  <tr>
    <td width="50%" valign="top">
      <h3>Offline Scripture Library</h3>
      <ul>
        <li><strong>41 verified classical editions (<code>143,997</code> verses)</strong> auto-installed cleanly via streaming SQLite WAL import with zero network required.</li>
        <li>Universal hierarchy resolution: <strong>Kanda/Sarga</strong>, <strong>Parva/Adhyaya</strong>, <strong>Mandala/Sukta</strong>, <strong>Skandha</strong>, <strong>Pada/Sutra</strong>, <strong>Sthana</strong>, and <strong>Doha/Chaupai</strong>.</li>
        <li>Clear provenance separation across <code>VERIFIED_PUBLISHED_COMMENTARY</code>, <code>SCHOLAR_REVIEWED</code>, <code>EDITORIAL</code>, <code>AI_GENERATED</code>, and <code>USER_CREATED</code>.</li>
      </ul>
    </td>
    <td width="50%" valign="top">
      <h3>Reader, Localisation &amp; Audio</h3>
      <ul>
        <li><strong>13 reading modes</strong> (paged e-book &amp; continuous scroll), <strong>16 customizable sections</strong>, 6 paper tones, and 23 unique offline sacred paintings.</li>
        <li><strong>11-script Indic transliteration</strong> (Devanagari, IAST, ISO-15919, Odia, Bengali, Gujarati, Telugu, Kannada, Malayalam, Tamil, Gurmukhi) &amp; full English / Hindi / Odia UI.</li>
        <li>Media3 foreground recitation + TTS fallback explicitly badged <code>AUTHENTIC_CHANT</code> vs <code>SYNTHETIC_TTS</code>.</li>
      </ul>
    </td>
  </tr>
  <tr>
    <td width="50%" valign="top">
      <h3>Sanskrit Academy &amp; Notes PKM</h3>
      <ul>
        <li>Dedicated <strong>Study</strong> tab: 6 lessons, 48-letter Varṇamālā, 12 Sandhi rules, declension/conjugation tables, 50-term Vocabulary Lab, quizzes, SM-2 flashcards, and AI Guru.</li>
        <li>Google Keep-inspired <strong>Notes</strong>: 2-column staggered masonry grid, 10 adaptive colours, interactive checklists, gallery/camera images, verse anchors, and knowledge graph.</li>
        <li>Centralized <strong>Backup &amp; Data Management</strong> with AES-256-GCM <code>.vedicbackup</code> export, non-mutating archive verification, and JSON/Markdown/HTML exports.</li>
      </ul>
    </td>
    <td width="50%" valign="top">
      <h3>Grounded AI, Privacy &amp; Personalisation</h3>
      <ul>
        <li><strong>Zero-setup free keyless cloud AI</strong> (Pollinations AI default, LLM7.io &amp; AI Horde) alongside Tink-encrypted BYOK cloud keys, local Ollama/llama.cpp, or offline <code>.litertlm</code> bundles.</li>
        <li>Biometric lock, <code>FLAG_SECURE</code> screen protection, zip-slip protection, Local-Only AI transport interceptor, and Glance home widgets.</li>
        <li><strong>3 decoupled design engines</strong> (Aether Prism, Vedic Silk, Himalayan Mist), Classic/Modern nav chrome, 13 WCAG-AA palettes (incl. dedicated Minimal Vedic), AMOLED Dark, 6 Odia sacred motifs, and 10 adaptive icons.</li>
      </ul>
    </td>
  </tr>
</table>

---

<a id="offline-corpus-analytics"></a>
## Offline Corpus & Sacred Art

<div align="center">
  <img src="docs/assets/vedic_corpus_chart.svg" alt="Vedic Offline Corpus Distribution — 41 Scriptures, 143,997 Passages" width="100%" />
</div>

<br>

```mermaid
pie showData
    title Share of 143,997 Bundled Offline Passages by Sanatan Dharma Tradition
    "Devotional & Regional (7 texts)" : 55615
    "Itihasa Epics (5 texts)" : 30724
    "Puranas & Shakti (4 texts)" : 21369
    "Shruti Vedas & Suktas (7 texts)" : 13929
    "Ayurveda Samhitas (2 texts)" : 10059
    "Jyotisha & Hora (2 texts)" : 4429
    "Dharma, Niti & Smriti (4 texts)" : 3761
    "Darshanas & Yoga (7 texts)" : 3697
    "Upanishads (3 packs)" : 414
```

<details>
<summary><strong>Expand Complete 41-Scripture Offline Catalog (143,997 Passages)</strong></summary>
<br>

| Tradition | Bundled Editions | Passages | Licence(s) |
| --- | --- | ---: | --- |
| **Devotional & Regional (7)** | *Odia Bhagabata* (52,899), *Ramcharitmanas* (2,247), *Gita Govinda* (350), *Shri Hanuman Chalisa* (43), *Aditya Hridayam* (33), *Sri Lalita Sahasranama* (24), *Shiva Tandava Stotram* (19) | **55,615** | `CC BY-SA 4.0`, `Apache-2.0`, `PD` |
| **Itihasa Epics (5)** | *Valmiki Ramayana* (23,592), *Mahabharata: Bhishma Parva BORI CE* (5,406), *Ramopakhyana* (727), *Srimad Bhagavad Gita* (701), *Ashtavakra Gita* (298) | **30,724** | `MIT`, `ODbL-1.0`, `Unlicense`, `CC BY-SA 4.0` |
| **Puranas & Shakti (4)** | *Vishnu Purana* (7,864), *Srimad Bhagavata Purana* (7,603), *Markandeya Purana* (5,237), *Devi Mahatmyam / Durga Saptashati* (665) | **21,369** | `CC BY-SA 4.0` |
| **Shruti Vedas & Suktas (7)** | *Rigveda Samhita* (5,357), *Atharvaveda Samhita* (3,692), *Yajurveda Taittiriya* (2,907), *Samaveda Griffith PD* (1,794), *Vedic Suktas & Mantras* (84), *Vedanga Jyotisha* (83), *Sri Rudrashtadhyayi* (12) | **13,929** | `CC BY-SA 4.0`, `PD Mark 1.0` |
| **Ayurveda Treatises (2)** | *Sushruta Samhita* (8,504), *Charaka Samhita* (1,555) | **10,059** | `CC BY-SA 4.0` |
| **Jyotisha & Hora (2)** | *Brihat Parashara Hora Shastra* (3,995), *Brihat Jataka* (434) | **4,429** | `CC BY-SA 4.0` |
| **Dharma, Niti & Smriti (4)** | *Manu Smriti Contextual Archive* (1,885), *Yajnavalkya Smriti* (1,014), *Parashara Smriti* (519), *Chanakya Niti* (343) | **3,761** | `CC BY-SA 4.0`, `MIT` |
| **Darshanas & Yoga (7)** | *Yoga Vasishtha* (2,003), *Vivekachudamani* (562), *Nyaya Sutras* (543), *Avadhuta Gita* (280), *Patanjali Yoga Sutras* (195), *Sankhya Karika* (73), *Bhaja Govindam & Nirvana Shatkam* (41) | **3,697** | `CC BY-SA 4.0` |
| **Upanishads (3)** | *Principal Upanishads (Isha, Kena, Mundaka, Aitareya)* (172), *Shvetashvatara Upanishad* (123), *Chandogya Upanishad* (119) | **414** | `CC BY-SA 4.0` |

</details>

<details>
<summary><strong>Explore Sacred Artwork Gallery &amp; Three Design Engines Showcase</strong></summary>
<br>
<div align="center">
  <img src="docs/assets/vedic_artwork_gallery.jpg" alt="Vedic Bundled Classical Indian Sacred Artwork Showcase" width="100%" />
  <br><br>
  <img src="docs/assets/vedic_design_showcase.jpg" alt="Vedic Three Design Engines — Vedic Silk, Aether Prism, Himalayan Mist" width="100%" />
</div>
</details>

---

<a id="architecture--ai-pipelines"></a>
## Architecture & Build

Vedic follows a **27-module Clean MVVM + Unidirectional Data Flow** architecture powered by Kotlin `2.4.21`, AGP `9.1.1` (built-in Kotlin), Gradle `9.3.1`, Jetpack Compose `1.13.0`, Material 3 `1.5.0`, Navigation 3 `1.2.1`, Hilt `2.60.1`, Room `2.8.5` (WAL + FTS4/FTS5), DataStore `1.3.0` + Tink `1.24.0`, Backdrop `2.0.1`, Haze `2.1.0`, Media3 `1.11.1`, Glance `1.2.0`, LiteRT-LM `0.18.0`, and AndroidX WebKit `1.17.0` (`:feature:research-browser`).

<details>
<summary><strong>View Architecture &amp; Grounded RAG Pipeline Diagrams</strong></summary>
<br>

```mermaid
flowchart TD
    classDef app fill:#FCE9D9,stroke:#C85A17,stroke-width:2px,color:#2A1C12
    classDef feature fill:#FFF6EC,stroke:#D9821E,stroke-width:1.5px,color:#2A1C12
    classDef ui fill:#E8F1FC,stroke:#2D5A9E,stroke-width:1.5px,color:#162D52
    classDef data fill:#E4F4EC,stroke:#1E7454,stroke-width:1.5px,color:#123E2D
    classDef ai fill:#F1E8FC,stroke:#6B469E,stroke-width:1.5px,color:#2E1B4D
    classDef core fill:#F4ECE4,stroke:#8B7562,stroke-width:1.5px,color:#2A1C12

    App[":app Shell · MainActivity · NavDisplay · Hilt Root"]:::app
    Features[":feature:* (home, library, reader, learning, notes, ai, search, settings, research-browser, widgets)"]:::feature
    Presentation[":core:ui · :core:designsystem · :core:navigation · :core:artwork · :core:audio"]:::ui
    DomainData[":data:scripture · :data:notes · :data:learning"]:::data
    Intelligence[":core:ai · :core:rag · :core:network"]:::ai
    Foundation[":core:database (Dual Room DBs) · :core:datastore + Tink · :core:security · :core:model"]:::core

    App --> Features
    Features --> Presentation
    Features --> DomainData
    Features --> Intelligence
    DomainData --> Foundation
    Intelligence --> Foundation
```

```mermaid
flowchart LR
    classDef step fill:#FFFDF9,stroke:#C85A17,stroke-width:1.5px,color:#2A1C12
    classDef guard fill:#FCE9D9,stroke:#9A3B1E,stroke-width:2px,color:#2A1C12
    classDef verified fill:#E4F4EC,stroke:#1E7454,stroke-width:2px,color:#123E2D

    Q["User Query / Verse"]:::step --> FTS["FTS4/5 Offline Corpus (vedic_corpus.db)"]:::step
    FTS --> PIG["PromptInjectionGuard"]:::guard
    PIG --> LLM["User AI (Cloud BYOK · Ollama · LiteRT-LM)"]:::step
    LLM --> CV["CitationValidator (SQLite URN Verify)"]:::guard
    CV --> OUT["Verified Card + Clickable Passage Pills"]:::verified
```

</details>

### Building From Source

Requires JDK `17` or `21` and Android SDK (`minSdk = 26`, `targetSdk = 36`, `compileSdk = 36`, `buildTools = 36.0.0`):

```bash
git clone https://github.com/jmm1112/Vedic.git
cd Vedic

# Assemble F-Droid Debug APK (vedic-fdroid-debug.apk)
./gradlew :app:assembleFdroidDebug

# Run all JVM & Robolectric unit tests across modules & F-Droid flavor
./gradlew testDebugUnitTest :app:testFdroidDebugUnitTest :core:model:test :core:localisation:test :core:navigation:test

# Verify visual regression snapshots (Roborazzi)
./gradlew :app:verifyRoborazziPlaystoreDebug

# Static analysis, F-Droid Release Lint, Corpus Pipeline tests & Security Scan
./gradlew detekt :app:lintFdroidRelease
pytest tools/data-pipeline/tests
python3 tools/security_scan.py

# Build F-Droid Release APK (vedic-fdroid-release.apk)
./gradlew :app:assembleFdroidRelease
```

---

<a id="data-sources--licences"></a>
## Data Sources & Licences

Vedic maintains clear separation between application source code, third-party open-source dependencies, typography, museum imagery, and classical texts. Restricted modern translations and unpermitted government scrapes (`vedicheritage.gov.in`) are excluded.

| Source / Archive | Contribution | Licence |
| --- | --- | --- |
| **[Sanskrit Wikisource](https://sa.wikisource.org)** | Primary Devanagari texts for 33 classical scriptures (Vedas, Upanishads, Puranas, Darshanas, Smritis, Jyotisha, Ayurveda, Stotras) | `CC BY-SA 4.0` |
| **[Odia Wikisource](https://or.wikisource.org)** | Complete 12-Skandha *Odia Bhagabata* by Atibadi Jagannatha Dasa (`52,899` verses) | `CC BY-SA 4.0` |
| **[DharmicData](https://github.com/bhavykhatri/DharmicData)** | *Valmiki Ramayana*, *Mahabharata BORI CE*, *Ramcharitmanas*, Griffith *Samaveda* (1895 PD), Gita cross-verification | `ODbL-1.0` · `MIT` · `PD` |
| **[gita/gita](https://github.com/gita/gita)** | *Bhagavad Gita* 701-verse structure, 13 classical Sanskrit commentaries, Shri Purohit Swami & Swami Sivananda PD translations | `Unlicense` · `PD` |
| **[cyberdragon55k/ChanakyaNiti](https://github.com/cyberdragon55k/ChanakyaNiti)** | Matched English & Hindi meanings for 17-chapter / 343-shloka *Chanakya Niti* | `MIT` |
| **[sanatan-learnings/hanuman-gpt](https://github.com/sanatan-learnings/hanuman-gpt)** | Goswami Tulsidas *Shri Hanuman Chalisa* bilingual meanings, transliteration & study notes | `Apache-2.0` · `PD` |
| **[Google Noto Fonts](https://fonts.google.com/noto)** | Bundled `Noto Sans / Serif Devanagari` & `Noto Sans / Serif Oriya` variable fonts | `SIL OFL 1.1` |
| **[The Met](https://www.metmuseum.org/about-the-met/policies-and-documents/open-access) · [Smithsonian](https://www.si.edu/openaccess) · [Wikimedia Commons](https://commons.wikimedia.org)** | Open-access museum miniatures & Odisha temple architectural heritage | `CC0 1.0` · `CC BY-SA 4.0` |
| **[AndroidX](https://developer.android.com/jetpack) · [Backdrop](https://github.com/Kyant0/AndroidLiquidGlass) · [Haze](https://github.com/chrisbanes/haze)** | Compose UI, Material 3 Expressive, Aether Prism liquid glass & Himalayan Mist frosted glass | `Apache-2.0` |
| **[Eddy Browser](https://github.com/arcbaseproject/Eddy)** | Native source-code Research Browser (`:feature:research-browser`, synced to `0.6.46-beta`) with Material 3 Expressive UI, Android System WebView, privacy shields, downloads, and reader mode | `Apache-2.0` |

See [`LICENCE.md`](LICENCE.md), [`CONTENT_LICENSES.md`](CONTENT_LICENSES.md), [`DATA_SOURCES.md`](DATA_SOURCES.md), or **Settings → About Vedic → Licence** inside the app.

---

<a id="documentation-hub"></a>
## Documentation Hub

| Domain | Key Documents |
| --- | --- |
| **Engineering & Status** | [`AGENTS.md`](AGENTS.md) · [`ARCHITECTURE.md`](ARCHITECTURE.md) · [`docs/PROJECT_STATUS.md`](docs/PROJECT_STATUS.md) · [`docs/FEATURE_STATUS.md`](docs/FEATURE_STATUS.md) · [`docs/CODEBASE_MAP.md`](docs/CODEBASE_MAP.md) |
| **Design & Navigation** | [`DESIGN_SYSTEM.md`](DESIGN_SYSTEM.md) · [`docs/THEME_ARCHITECTURE.md`](docs/THEME_ARCHITECTURE.md) · [`docs/NAVIGATION_ARCHITECTURE.md`](docs/NAVIGATION_ARCHITECTURE.md) |
| **Research Browser (Eddy)** | [`docs/browser/BROWSER_ARCHITECTURE.md`](docs/browser/BROWSER_ARCHITECTURE.md) · [`docs/browser/EDDY_INTEGRATION.md`](docs/browser/EDDY_INTEGRATION.md) · [`docs/browser/BROWSER_SETTINGS.md`](docs/browser/BROWSER_SETTINGS.md) · [`docs/browser/APPEARANCE_INTEGRATION.md`](docs/browser/APPEARANCE_INTEGRATION.md) · [`docs/browser/BROWSER_SECURITY.md`](docs/browser/BROWSER_SECURITY.md) |
| **Corpus & Provenance** | [`DATABASE_SCHEMA.md`](DATABASE_SCHEMA.md) · [`SCRIPTURE_CATALOG.md`](SCRIPTURE_CATALOG.md) · [`DATA_SOURCES.md`](DATA_SOURCES.md) · [`CONTENT_LICENSES.md`](CONTENT_LICENSES.md) · [`TRANSLATION_COVERAGE.md`](TRANSLATION_COVERAGE.md) |
| **AI, Security & Releases** | [`AI_ARCHITECTURE.md`](AI_ARCHITECTURE.md) · [`RAG_ARCHITECTURE.md`](RAG_ARCHITECTURE.md) · [`LOCAL_AI_GUIDE.md`](LOCAL_AI_GUIDE.md) · [`SECURITY.md`](SECURITY.md) · [`PRIVACY_POLICY.md`](PRIVACY_POLICY.md) · [`CHANGELOG.md`](CHANGELOG.md) · [`docs/FDROID_PUBLISHING_GUIDE.md`](docs/FDROID_PUBLISHING_GUIDE.md) |

---

<div align="center">
  <strong>Crafted with devotion &amp; engineering precision by <a href="https://github.com/jmm1112">Jagamohan Mahapatra</a></strong><br>
  <sub><a href="https://vedicc.netlify.app/">Website</a> · <a href="https://github.com/jmm1112/Vedic">GitHub Repository</a> · <a href="https://github.com/jmm1112/Vedic/releases">Latest F-Droid Release APK</a></sub>
</div>
