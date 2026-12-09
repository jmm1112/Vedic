# Data Sources & Provenance Audit — Vedic

Every external source inspected during Phase 1 is listed below with verified URLs, commit hashes (where cloned), license status, and ingestion suitability.

## 1. Primary Reference Repositories (Cloned & Inspected)

| Repository | URL | Verified Commit Hash (2026-12-03) | Repo License | Key Findings & Suitability |
| --- | --- | --- | --- | --- |
| **DharmicData** | `https://github.com/bhavykhatri/DharmicData.git` | `5622969565532699f06094aec6625a6d6c456412` | `ODbL-1.0` | Contains Gita (18 files, 701 verses), Valmiki Ramayana (7 Kandas, 23,592 shlokas), Mahabharata BORI CE + Ganguli (`sacred-texts`), Ramcharitmanas (7 Kandas), Samaveda (Griffith 1895 PD, 1,794 verses), and Rigveda/Yajurveda/Atharvaveda scraped from `vedicheritage.gov.in`. **Action:** Use Griffith Samaveda PD & BORI CE/Gita after per-author clearance; **exclude** `vedicheritage.gov.in` scrapes unless IGNCA written consent obtained. |
| **Tatva** | `https://github.com/JDhruv14/tatva.git` | `d35a83de52900a80e205bf5cdb07cee8a4e81df4` | `Apache-2.0` | Next.js + Supabase architecture (`books -> sections -> chapters -> shlokas`), canonical route IDs (`bg-1-1-1`), and interactive Sanatan literature hierarchy tree (`/structure`). **Action:** Adopt architectural lessons (4-level hierarchy, cross-link structure); no raw bundled verse DB inside repo (fetched from Supabase). |
| **BhagavadGitaApp** | `https://github.com/WirelessAlien/BhagavadGitaApp.git` | `e8022b3eeae54f5ff5f75d2df2a3c1c641a5a4ce` | `GPL-3.0` | XML/ViewBinding Kotlin Android app bundling `chapters.json`, `verse.json`, `translation.json`, `commentary.json`, and `Ramayan.json`. **Action:** **DO NOT copy code** (GPL-3.0 copyleft); its Gita JSON matches `gita/gita` (`Unlicense`). |

## 2. Additional Scripture, Linguistic, UI & Asset Repositories Audited

| Resource | URL | Verified Hash / Status | License | Suitability & Notes |
| --- | --- | --- | --- | --- |
| **Bhagavad Gita JSON** | `https://github.com/gita/gita` | `c6fce39595445768876ddbb8d1268a9c935e1d2b` | `Unlicense` | 18 chapters, 701 verses, 21 authors (Sanskrit, Hindi, English). **Action:** Primary Gita starter structure; filter per-author translations/commentaries by copyright clearance! |
| **Bhagavad Gita Hindi Open Dataset** | `https://github.com/deepakrakshit/bhagavad-gita-dataset` | `main` (verified 2026-12-09) | `MIT` | Clean MIT-licensed 18-chapter Hindi verse translations aligned across all 701 Gita passages (including Ch. 13.1/13.2 split) alongside open Chanakya Niti (`MIT`) and Hanuman Chalisa (`Apache-2.0`) Hindi datasets. |
| **ART Hinduism** | `https://github.com/crine-in/art-hinduism` | `a53cd7eb6e95b3f29057979a3d53a24134f7252a` | `MIT` (code) / `CC BY 4.0` (metadata) / `CC BY-NC-SA 4.0` (GRETIL texts) | Draft 2020-12 JSON schemas, validation suite, catalog of 802 GRETIL TEI texts (442 Hinduism). Note `CC BY-NC-SA 4.0` NonCommercial constraint on GRETIL TEI content. |
| **Valmiki Ramayanam (shubhattin)** | `https://github.com/shubhattin/valmiki_ramayanam` | Archived (moved to `thesanskritchannel_projects`) | `MIT` | Repository archived; inspect unified successor `shubhattin/thesanskritchannel_projects` before using. |
| **Indic Primary Sources** | `https://github.com/AnotherAdhikari/indic-primary-sources` | HTTP 404 Not Found (checked 2026-12-03) | Unknown | Unavailable/private/removed; do not depend on it. |
| **GitaVisva** | `https://github.com/HimanshuMohanty-Git24/gitaviswa` | Accessible (2026-12-03) | `MIT` | Knowledge-graph design reference for Bhagavad Gita concepts. |
| **Sanskrit Linguistic Data** | `https://github.com/sanskrit/data` | Accessible | Per-submodule (`learnsanskrit.org`, `monier-williams`, `sanskrit-heritage-site`) | SLP1 lexical forms, verbs, participles, sandhi rules; ideal for data-pipeline word tables after verifying submodule licenses. |
| **Saamayik** | `https://github.com/ayushbits/saamayik` | Accessible (LREC-COLING 2024) | Verify repo/HF license (`acomquest/Saamayik`) | 53k modern English-Sanskrit prose parallel sentences; useful for modern Sanskrit example evaluation. |
| **Vidyut (Ambuda)** | `https://github.com/ambuda-org/vidyut` | Accessible | `MIT` (Ambuda) / check crate LICENSE | Rust Sanskrit infrastructure (`vidyut-lipi`, `vidyut-sandhi`, `vidyut-prakriya`); future JNI/UniFFI candidate. |
| **Indic Transliteration** | `https://github.com/indic-transliteration/sanscript.js` / `indic_transliteration` | Accessible | `MIT` | Verified multi-script transliteration rules (Devanagari, IAST, ISO, Odia, Bengali, Gujarati, Telugu, Kannada, Malayalam, Tamil). |
| **Cologne Sanskrit Lexicon / Stardict** | `sanskrit-coders/stardict-sanskrit` / CDSL | Accessible | `CC BY-SA 4.0` (CDSL) | Digitized Monier-Williams (1899) and Apte (1890) Sanskrit-English dictionaries. |
| **Wikisource (sa / or / hi / en)** | `wikisource.org`, `or.wikisource.org` | Verified via MediaWiki API | `CC BY-SA 4.0` / PD | Confirmed *Odia Bhagabata* (`ଓଡ଼ିଆ ଭାଗବତ`) full 12 Skandhas on `or.wikisource.org`; no complete aligned Odia Gita found yet. |
| **GRETIL / SARIT / DCS** | `gretil.sub.uni-goettingen.de`, `sarit.indology.info`, `sanskrit-linguistics.org/dcs` | Verified policies | GRETIL: scholarly NC / `CC BY 4.0` Zenodo / `CC BY-NC-SA 4.0`; SARIT: per-TEI header; DCS: `CC BY 3.0` | Inspect per-file header before pack inclusion. |
| **IITK Gita & Valmiki / Vedic Heritage** | `gitasupersite.iitk.ac.in`, `valmiki.iitk.ac.in`, `vedicheritage.gov.in` | Verified terms | Academic access / IGNCA restricts reproduction without written permission | Reference portals only; do not redistribute scraped assets without explicit permission. |
| **Google Fonts (Noto Indic)** | `github.com/google/fonts` (`ofl/notosansdevanagari`, `notoserifdevanagari`, `notosansoriya`, `notoseriforiya`) | Verified variable `.ttf` + `OFL.txt` | `SIL OFL 1.1` | Bundled offline inside `core:designsystem`. |
| **Open-Access Artwork** | `collectionapi.metmuseum.org`, `commons.wikimedia.org`, `si.edu/openaccess`, `archive.org` | Verified APIs | `CC0` (Met / Smithsonian), `PD`/`CC BY-SA` (Wikimedia) | Always retain artist, title, source URL, and SPDX license. |
| **UI & Glass Libraries** | `Kyant0/AndroidLiquidGlass` (`e09a0cb`), `chrisbanes/haze` (`9781a96`), `mfskys/M3E-Skills` (`547d66a`), `chrisbanes/skills` (`53184a3`) | Cloned & verified | `Apache-2.0` | Core Material 3 Expressive, Liquid Glass (`backdrop:2.0.1`), and Frosted Glass (`haze:2.1.0`) engines. |
