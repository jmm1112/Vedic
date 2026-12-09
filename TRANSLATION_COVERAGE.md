# Translation & Language Coverage Report — Vedic

**Last Updated:** 2026-12-09 (`v0.0.1` · 41 Bundled Scriptures + Verified Hindi Offline Coverage)

## 1. Priority Language Matrix

| Language | UI Localization (`values-*`) | Display Script & Word Meanings | Bundled Starter Gita (`bg-701`) | Expanded Corpus (41 Editions) |
| --- | --- | --- | --- | --- |
| **Sanskrit (`sa`)** | Complete (`en` fallback where needed) | Devanagari (with Vedic accents), IAST, ISO-15919, Odia, +7 Indic scripts + 984-term offline Sanskrit/Vedic/Ayurveda/Jyotisha lexicon | **100%** (`701/701` canonical verses + `13` classical Sanskrit commentators) | **All 38 Sanskrit packs** bundled offline (`Rigveda`, `Yajurveda`, `Atharvaveda`, `Upanishads`, `Puranas`, `Valmiki Ramayana`, `Mahabharata`, `Yoga Sutras`, `Smritis`, `Ayurveda`, `Jyotisha`, `Stotras`) |
| **English (`en`)** | **100% (Default)** | Latin | **100%** PD-cleared (`Shri Purohit Swami` 701/701 + `Swami Sivananda` 701/701 + 700 commentaries) | **Valmiki Ramayana** (`20,067` MIT EN translations), **Samaveda Samhita Griffith 1895 PD** (`1,794`), **Chanakya Niti** (`276/343` MIT), **Hanuman Chalisa** (`43/43` Apache-2.0) |
| **Odia (`or`)** | **First-Class (`values-or`)** | **100% Sanskrit -> Odia (`Orya`) script transliteration** + `NotoSansOriya` / `NotoSerifOriya` + `odiaToDevanagari` word-meaning support across all 41 scriptures | **Verified human Odia Gita translation: `0/701` bundled** *(Transparent unavailability banner + optional strictly badged `AI_GENERATED` Odia explanation/translation)* | **Odia Bhagabata** (`or.wikisource.org`, 12 Skandhas, **`52,899` verses**, `CC BY-SA 4.0`, native `Orya` script preserved + bidirectional Odia <-> Devanagari conversion) |
| **Hindi / Awadhi (`hi` / `awa`)** | **First-Class (`values-hi`)** | **100% Devanagari source & Odia Bhagabata -> Devanagari transliteration** + **41/41 section `titleHi` headings** + **100% 984-term Hindi offline word-by-word glossary (`DEVA_LEXICON_HI` / `ENGLISH_VEDIC_LEXICON_HI`)** & Hindi study summaries across all 41 scriptures | **100% (`701/701`) MIT Hindi Gita** (`deepakrakshit/bhagavad-gita-dataset` aligned across all 18 chapters incl. Ch. 13.1/13.2; copyrighted Gita Press/Chinmaya texts still excluded) | **Hanuman Chalisa** (`43/43` Apache-2.0 Hindi), **Chanakya Niti** (`276/343` MIT Hindi), **Ramcharitmanas** (`2,247` Awadhi Devanagari + Hindi glossary); remaining Sanskrit editions use Devanagari + Hindi word-by-word glossary + labeled AI fallback |

## 2. Additional Indic Script Transliteration Targets (Phase 4 `:core:localisation` & Phase 8)
Using pure-Kotlin Unicode transliteration (`Noto*` variable fonts bundled in `:core:designsystem`), Vedic converts canonical Devanagari cleanly—always labeled **Transliteration (Script Conversion)** rather than translation—into:
`Devanagari`, `IAST`, `ISO-15919`, `Odia (ଓଡ଼ିଆ)`, `Bengali (বাংলা)`, `Gujarati (ગુજરાતી)`, `Telugu (తెలుగు)`, `Kannada (ಕನ್ನಡ)`, `Malayalam (മലയാളം)`, `Tamil (தமிழ்)`, and `Gurmukhi (ਪੰਜਾਬੀ)`.

## 3. Translation Classification Integrity
Every displayed translation and explanation stores and renders one mandatory provenance badge:
- `VERIFIED_PUBLISHED_COMMENTARY` (verified print/archive attribution + cleared license)
- `SCHOLAR_REVIEWED`
- `EDITORIAL` (beginner summary & real-life examples clearly marked editorial)
- `AI_GENERATED` (on-demand cached AI translation/explanation, visually distinct, never counted in verified scripture coverage)
- `USER_CREATED`
