# Feature: Multilingual Content, Odia Support & Sanskrit Learning

- **Status:** `IMPLEMENTED AND VERIFIED` (UI, 11-Script Transliterator, Learning) / `PARTIALLY IMPLEMENTED` (Human Odia Gita Translation `0%`)
- **Modules:** `:core:localisation`, `:core:common`, `:data:learning`, `:feature:learning`, `:app` (`values`, `values-hi`, `values-or`)

## Key Files & Classes
- `core/localisation/.../IndicTransliterator.kt`
- `core/common/.../AppLocaleController.kt`, `IndicUnicodeNormalizer.kt`
- `data/learning/.../LearningRepository.kt`, `SanskritGrammarAnalyzer.kt`, `Sm2Scheduler.kt`
- `feature/learning/.../LearningScreen.kt`, `LearningViewModel.kt`

## Functionality & Provenance
- **7-Way Independent Language Preferences (`LanguagePreferences`):** Independently configures UI locale, original script, primary/secondary translations, explanation language, AI response language, and audio language.
- **11-Script Transliteration (`ScriptOption`):** `Devanagari`, `IAST`, `ISO-15919`, `Odia`, `Bengali`, `Gujarati`, `Telugu`, `Kannada`, `Malayalam`, `Tamil`, `Gurmukhi` — preserving Vedic accents (`U+0951`, `U+0952`, `U+1CD0–U+1CFF`).
- **Sanskrit Learning:** Tapping a word in Reader opens a breakdown sheet showing transliteration, dictionary meaning, and grammar/sandhi tags strictly badged `CURATED_LEXICON` vs `HEURISTIC_MORPHOLOGY`; users can save words to `VocabularyEntity` and review with `Sm2Scheduler` spaced repetition or follow 3 structured reading plans.

## Known Limitations & Testing
- No verified PD/CC0 human Odia *Bhagavad Gita* translation is bundled yet (uses Odia transliteration + optional labeled AI; *Odia Bhagabata* `52,900` passages is available via `.vpack`).
- Verified by `IndicTransliteratorTest`, `IndicUnicodeNormalizerTest`, `LocalisationResourcesTest`, `Sm2AndGrammarTest`, and `LearningViewModelTest`.
