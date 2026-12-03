# Translation & Language Coverage Report — Vedic

**Last Updated:** 2026-12-03 (Phase 3 Starter Gita Pack Verified; Phase 8 & 10 Expansion Queued)

## 1. Priority Language Matrix

| Language | UI Localization (`values-*`) | Display Script Transliteration | Bundled Starter Gita (`bg-701`) | Expanded Packs (Phase 10) |
| --- | --- | --- | --- | --- |
| **Sanskrit (`sa`)** | Phase 8 | Devanagari (with Vedic accents), IAST, ISO-15919, Odia, +7 Indic scripts | **100%** (`701/701` canonical verses + `13` classical Sanskrit commentators) | Vedas, Upanishads, Epics, Puranas, Darshana |
| **English (`en`)** | **100% (Default)** | Latin | **100%** PD-cleared (`Shri Purohit Swami` 701/701 + `Swami Sivananda` 701/701 + 700 commentaries) | Samaveda Griffith PD (100%), Valmiki Ramayana (86%), Mahabharata Ganguli PD, Manu Buhler PD |
| **Odia (`or`)** | **Phase 8 First-Class (`values-or`)** | **100% Sanskrit -> Odia (`Orya`) script transliteration** + `NotoSansOriya` / `NotoSerifOriya` | **Verified human Odia translation: `0/701` bundled** *(Transparent unavailability banner + optional strictly badged `AI_GENERATED` Odia explanation/translation)* | **Odia Bhagabata** (`or.wikisource.org`, 12 Skandhas, `CC BY-SA 4.0`) in Phase 10 |
| **Hindi (`hi`)** | Phase 8 (`values-hi`) | Devanagari | **Verified open-license Hindi translation: `0/701` bundled** *(Ramsukhdas / Tejomayananda / Chinmayananda held out pending publisher clearance; researching cleared PD Hindi edition)* | Ramcharitmanas (original Awadhi `awa`) |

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
