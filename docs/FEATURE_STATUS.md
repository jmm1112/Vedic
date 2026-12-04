# Feature Status Registry — Vedic

**Last Updated:** 2026-12-04 (End of Phase 9)

Status definitions:
- **Implemented & Verified:** Code exists, compiles cleanly, and automated tests/builds ran and passed after final edit.
- **Implemented (Untested):** Code written, awaiting test execution.
- **Designed / Planned:** Specified in Phase 1 architecture/PRD; code not yet written.
- **Blocked / External:** Requires user action, external license clearance, or unverified source clarification.

| Domain | Feature | Status | Target Phase | Notes / Blockers |
| --- | --- | --- | --- | --- |
| Research & Docs | Repo, License, Source & Environment Audit + 26 Docs | **Implemented & Verified** | Phase 1 | Grounded in cloned repos & SDK checks |
| Foundation | Multi-module Gradle, Hilt, Nav 3, Noto Fonts, Tink+DataStore, Dual Room DBs | **Implemented & Verified** | Phase 2 | `:app:assembleDebug` + unit tests pass across all `:core:*` and `:app` modules |
| Data Pipeline | Python validation pipeline + Bhagavad Gita `vedic_corpus.db` | **Implemented & Verified** | Phase 3 | 701 Gita passages, 1,402 PD translations, 13 classical Sanskrit commentators + Sivananda; `pytest` (8/8) + Room `createFromAsset` Robolectric test pass |
| Reader & Library | Home, Library, Scripture Details, 13-Mode Reader, Search | **Implemented & Verified** | Phase 4 | `:core:localisation`, `:data:scripture`, `:feature:home`, `:feature:library`, `:feature:reader`, `:feature:search` compile cleanly & pass tests (`701` verses, 13 modes, 16 sections, 11-script transliterator, FTS search, dwell-verified completion) |
| Vedic Notes | Dual-DB Anchored Notes, Notebooks, Graph, Encrypted Backup | **Implemented & Verified** | Phase 5 | `:data:notes`, `:feature:notes`, `VedicUserDatabase` v2 `MIGRATION_1_2`, `AnchorReconciler`, `NotesBackupSerializer` (AES-256-GCM + `SafeZipValidator`) verified by tests |
| Personalisation | Liquid Glass, Frosted Glass, 12 Palettes, AMOLED, 10 Icons | **Implemented & Verified** | Phase 6 | `:core:designsystem` WCAG AA `>=4.5:1` verified (`DesignSystemContrastTest`), `LiquidGlass`/`FrostedGlass`/`M3E` adaptive chrome, `:feature:settings`, 10 adaptive launcher icons (`AppIconManagerTest`), Biometric/`FLAG_SECURE`, & 5 Roborazzi baselines verified |
| Vedic AI & RAG | BYOK Cloud, Tink Keys, RAG Citation Validator, LiteRT-LM | **Implemented & Verified** | Phase 7 | `:core:network` (Local-Only & redacting OkHttp interceptors), `:core:rag` (`CitationValidator`, `PromptInjectionGuard`, passage+notes FTS retriever), `:core:ai` (16 modes, OpenAI/Gemini/Claude/Ollama streaming, LiteRT-LM `0.18.0` CPU/GPU), `:feature:ai` + `VedicUserDatabase` v3 `MIGRATION_2_3` verified by tests |
| Learning & Odia | Word Sheet, Flashcards, Plans, Full `values-or` UI & Translit | **Implemented & Verified** | Phase 8 | `:data:learning` (`Sm2Scheduler`, `SanskritGrammarAnalyzer` with explicit `CURATED_LEXICON` vs `HEURISTIC_MORPHOLOGY` provenance, 3 structured reading plans), `:feature:learning`, Reader word-save-to-flashcards, 7-way independent language settings, runtime `AppLocaleController`, & verified `values-or` / `values-hi` UI strings (`LocalisationResourcesTest`). Verified PD/CC0 human Odia Gita translation source still 0% (uses Odia script transliteration + optional labeled AI) |
| Artwork & Audio | CC0/PD Artwork Catalog, Canvas/Motion, Media3, Glance Widgets | **Implemented & Verified** | Phase 9 | `:core:artwork` (6 live-verified Met `CC0` / Wikimedia Commons `PD` & `CC BY-SA 4.0` artworks + procedural Konark mandala Canvas pausing under `REDUCED` motion & background lifecycle), `:core:audio` (`VedicMediaSessionService` Media3 `ExoPlayer` + Android `TextToSpeech` fallback strictly badged `SYNTHETIC_TTS` vs `AUTHENTIC_CHANT` with speed/repeat/sleep controls in Reader), `:feature:widgets` (Glance Daily Verse & Streak widgets, WorkManager `DailyVerseReminderWorker` + deep links in `MainActivity`, Settings toggle) verified cleanly (`:app:assembleDebug` + `testDebugUnitTest` exit 0) |
| Corpus Expansion | Vedas, Epics, Upanishads, Puranas, Odia Bhagabata, Darshana | Designed / Planned | Phase 10 | Excluded `vedicheritage.gov.in` scrapes pending written IGNCA permission |
| Corpus Gap | *Narasaraopet Hora Sastra* | **Blocked / Unverified** | Phase 10 | Research shows localized Panchang Hora table for Narasaraopet, AP, not a verified classical treatise |
| QA & Release | Tests, Roborazzi, Detekt, MASVS, Benchmarks, CI/CD, AAB, SBOM | Designed / Planned | Phases 11-12 | — |
