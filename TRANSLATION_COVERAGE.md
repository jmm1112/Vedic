# Translation & Language Coverage Report — Vedic

**Last Updated:** 2026-12-04 (Phase 3 Starter Gita + Phase 10 Expansion Packs Verified)

## 1. Priority Language Matrix

| Language | UI Localization (`values-*`) | Display Script Transliteration | Bundled Starter Gita (`bg-701`) | Expanded Packs (Phase 10) |
| --- | --- | --- | --- | --- |
| **Sanskrit (`sa`)** | Complete (`en` fallback where needed) | Devanagari (with Vedic accents), IAST, ISO-15919, Odia, +7 Indic scripts | **100%** (`701/701` canonical verses + `13` classical Sanskrit commentators) | **Principal Upanishads** (`172`), **Ashtavakra Gita** (`298`), **Vivekachudamani** (`562`), **Mahabharata Bhishma Parva** (`5,406` + IAST) |
| **English (`en`)** | **100% (Default)** | Latin | **100%** PD-cleared (`Shri Purohit Swami` 701/701 + `Swami Sivananda` 701/701 + 700 commentaries) | **Samaveda Samhita Griffith 1895 PD (`1,794` verses)** |
| **Odia (`or`)** | **Phase 8 First-Class (`values-or`)** | **100% Sanskrit -> Odia (`Orya`) script transliteration** + `NotoSansOriya` / `NotoSerifOriya` | **Verified human Odia Gita translation: `0/701` bundled** *(Transparent unavailability banner + optional strictly badged `AI_GENERATED` Odia explanation/translation)* | **Odia Bhagabata** (`or.wikisource.org`, 12 Skandhas, **`52,900` verses**, `CC BY-SA 4.0`, native `Orya` script preserved) |
| **Hindi / Awadhi (`hi` / `awa`)** | Phase 8 (`values-hi`) | Devanagari | **Verified open-license Hindi Gita translation: `0/701` bundled** *(Ramsukhdas / Tejomayananda / Chinmayananda held out pending publisher clearance)* | **Ramcharitmanas** (all 7 Kandas, **`2,247` blocks** tagged `awa` Awadhi) |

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
