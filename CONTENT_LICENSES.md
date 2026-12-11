# Content & Software License Registry — Vedic

**Principle:** Software dependencies and scripture/artwork content are governed by separate licenses and audited independently.

## 1. Content License Policy

1. **Bundled Starter Corpus (`vedic_corpus.db`)** must use only **Public Domain / CC0 / Unlicense** or explicitly **redistributable permissive/ShareAlike** editions compatible with mobile app distribution.
2. **Modern Translations & Commentaries Audit (Critical Finding from `gita/gita` & `DharmicData`):**
   Even when a GitHub aggregator carries `Unlicense` or `ODbL-1.0`, underlying modern works retain original author/trust copyrights unless aged into the public domain (e.g., Indian Copyright Act: 60 years post-mortem of author) or explicitly relicensed:
   - **Verified Public Domain / Safe Classical Works (Included in Starter Pack):**
     - **Original Sanskrit Bhagavad Gita text** (ancient public domain)
     - **Classical Sanskrit Commentaries**: Adi Shankaracharya, Anandagiri, Ramanujacharya, Venkatanatha (Vedanta Desika), Madhvacharya, Jayatirtha, Sridhara Swami, Madhusudana Saraswati, Neelakantha, Dhanpati, Vallabhacharya, Purushottamji, Abhinavagupta (pre-19th-century classical works in public domain)
     - **Shri Purohit Swami English Translation** (published 1935; author d. 1941 -> public domain)
     - **Swami Sivananda English Translation & Commentary** (author d. July 1963 -> >60 years post-mortem under Indian law; verify global territory status before commercial store release)
     - **Deepak Rakshit Hindi Bhagavad Gita Translation** (`deepakrakshit/bhagavad-gita-dataset`, **`MIT` License** — aligned cleanly across all 701 Gita verses without using held-out Gita Press / Chinmaya texts)
     - **Ralph T. H. Griffith Samaveda English Translation** (1895 -> public domain)
   - **Held Out / Require Publisher Clearance Before Bundling:**
     - Modern institutional translations/commentaries such as *Swami Ramsukhdas* (d. 2005, Gita Press), *Swami Chinmayananda* (d. 1993, Central Chinmaya Mission Trust), *Swami Tejomayananda* (living), *Swami Gambirananda* (pub. 1984 / d. 1988, Advaita Ashrama), *Swami Adidevananda* (Ramakrishna Math), *Dr. S. Sankaranarayan*, *Sri Harikrishnadas Goenka* (Gita Press). These are **excluded from automatic redistribution** unless explicit license grants are recorded.
   - **Excluded Scrapes:** `vedicheritage.gov.in` Rigveda/Yajurveda/Atharvaveda scraped into `DharmicData` (IGNCA policy forbids reproduction without written permission).
   - **GRETIL `CC BY-NC-SA 4.0`:** Permitted only under NonCommercial + ShareAlike attribution rules; segregated into explicit NC-marked optional packs or replaced by PD editions for commercial builds.
   - **Odia Wikisource (`or.wikisource.org`)**: *Odia Bhagabata* (Jagannatha Dasa, 16th century PD core; Wikisource transcription under `CC BY-SA 4.0`) — permitted with attribution and ShareAlike notice.

## 2. Software, Fonts & Assets Licenses

- **App Source Code:** Original Kotlin/Compose/Python code authored for Vedic. Zero GPL-3.0 code copied from `BhagavadGitaApp`.
- **Integrated Research Browser (`:feature:research-browser`):** **Eddy Browser** (`https://github.com/arcbaseproject/Eddy`, Arcbase Project, `Apache-2.0`, full license notice preserved at `feature/research-browser/LICENSE_EDDY_APACHE_2.0`), with bundled `readability.js` (`Apache-2.0`) and `eruda.min.js` (`MIT`) assets.
- **Gradle Dependencies:** Apache-2.0 (`AndroidLiquidGlass`, `Haze`, `Compose`, `AndroidX`, `AndroidX WebKit`, `Hilt`, `Room`, `OkHttp`, `Retrofit`, `Coil`, `Media3`, `Tink`, `LiteRT-LM`). Tracked automatically in Phase 12 via **AboutLibraries** (`com.mikepenz.aboutlibraries.plugin`) + **CycloneDX SBOM** (`org.cyclonedx.bom`).
- **Fonts:** `NotoSansDevanagari`, `NotoSerifDevanagari`, `NotoSansOriya`, `NotoSerifOriya` under `SIL OFL 1.1`.
- **Artwork:** Metropolitan Museum of Art (`CC0 1.0`), Wikimedia Commons (`PD` / `CC0` / `CC BY-SA` per-file verified), Smithsonian (`CC0 1.0`).
