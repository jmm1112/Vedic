# Changelog — Vedic

All notable changes to this project will be documented in this file using [Keep a Changelog](https://keepachangelog.com/) conventions.

## [Unreleased]

### Added
- **Phase 1 Research & Documentation Suite:**
  - Audited host development environment (Android SDK 36/36.1/37.0/37.1, `android.exe` CLI + local KB, JDK 21/25, Python 3.13/3.14, Pixel 10 Pro & Medium Phone API 37.0 AVDs).
  - Inspected and recorded commit hashes & licenses for `DharmicData`, `tatva`, `BhagavadGitaApp`, `gita/gita`, `crine-in/art-hinduism`, `Kyant0/AndroidLiquidGlass`, `chrisbanes/haze`, `mfskys/M3E-Skills`, and `chrisbanes/skills`.
  - Installed workspace-scoped `m3e`, `chrisbanes-skills`, and official Android skills (`android-cli`, `agp-9-upgrade`, `litert-lm`, `adaptive`, `jetpack-compose-performance`, `navigation-3`, `navigation-event`) into `.agents/skills/`.
  - Authored all 26 core architecture, PRD, database schema, scripture schema, content license, validation, AI/RAG, security, threat model, privacy, test plan, performance, accessibility, and release docs plus `docs/FEATURE_STATUS.md`.
- **Phase 2 Native Android Foundation:**
  - Built AGP `9.5.3` / Kotlin `2.4.21` / KSP `2.3.12` / Hilt `2.60.1` multi-module project with `build-logic` convention plugins and centralized `gradle/libs.versions.toml`.
  - Implemented `:core:model` (`PassageUrn`, personalization, annotation anchors), `:core:common` (`IndicUnicodeNormalizer` preserving Vedic accents & dandas), `:core:security` (`TinkAeadProvider`, `RedactingLogger`, `SafeZipValidator`), `:core:datastore` (`VedicSettingsStore`, Tink `EncryptedCredentialStore`), `:core:database` (dual Room `VedicCorpusDatabase` + `VedicUserDatabase` with FTS4), `:core:navigation` (`VedicNavigator` multi-stack Navigation 3 shell), `:core:designsystem` (`MaterialExpressiveTheme`, `backdrop:2.0.1`, `haze:2.1.0`, bundled SIL OFL `NotoSansDevanagari`, `NotoSerifDevanagari`, `NotoSansOriya`, `NotoSerifOriya`), `:core:ui`, and `:app`.
- **Phase 3 Scripture Data Pipeline & Pre-Populated Bhagavad Gita DB:**
  - Authored `tools/data-pipeline/` (`normalizer.py`, `license_policy.py`, `ingest_gita.py`, `validate_corpus.py`, `build_sqlite.py`) and JSON schemas (`passage.schema.json`, `pack.manifest.schema.json`).
  - Ingested all 701 Bhagavad Gita passages (cross-checked against `DharmicData`, repairing 11 Devanagari OCR/conjunct defects, preserving Ch 13.1 `is_variant_recension` + 700/701 cross-references, bundling only verified PD English translations + 13 classical Sanskrit commentators + Sivananda while filtering placeholders and holding out restricted modern translations).
  - Generated and verified pre-populated `app/src/main/assets/vedic_corpus.db` (`26,808,320` B) via both `pytest` (8/8 passing) and Android Room `createFromAsset` Robolectric integration test (`CorpusAssetIntegrationTest`).
- **Phase 4 Core Reading, Library & Search:**
  - Implemented pure-Kotlin `:core:localisation` (`IndicTransliterator` across Devanagari, IAST, ISO-15919, Odia ଓଡ଼ିଆ, Bengali, Gujarati, Telugu, Kannada, Malayalam, Tamil, Gurmukhi with verified zero unassigned codepoints).
  - Implemented `:data:scripture` (`OfflineScriptureRepository`, `WordMeaningParser`, `FtsQueryBuilder`, `PlannedCatalogRegistry`, verified dwell threshold completion & streak computation, and bookmark persistence).
  - Built `:feature:home`, `:feature:library` (Library + Scripture Details + transparent availability/license badges), `:feature:reader` (13 reading modes, 16 reorderable/toggleable sections, global vs per-scripture overrides, 6 reading surface themes, `HorizontalPager` paged e-book mode, clickable word-by-word tokens, classical sampradaya commentary selector, transparent Odia/Hindi coverage notices), and `:feature:search` (instant FTS4 + direct verse ref jump).
- **Phase 5 Vedic Notes PKM, Schema v2 Migration & Encrypted Vault Backup:**
  - Upgraded `VedicUserDatabase` to v2 (`MIGRATION_1_2` without destructive fallback) adding `ai_assisted_summary`, `tags`, `note_tags`, `collections`, and `note_versions`, switching parent DAO mutations to `@Upsert` to preserve `ON DELETE CASCADE` children across edits.
  - Implemented `:data:notes` (`OfflineNotesRepository`, `AnchorReconciler`, `MarkdownWikiLinkParser`, `NotesBackupSerializer` with AES-256-GCM + PBKDF2 210k iterations and `SafeZipValidator` traversal protection).
  - Built `:feature:notes` (`NotesViewModel`, `NoteEditorViewModel`, `NotesHomeScreen`, `NoteEditorScreen`, `KnowledgeGraphCanvas`) wired via `NoteEditorRoute` in `VedicAppShell`, verified alongside `VedicUserMigrationTest`, `AnchorReconcilerTest`, `NotesBackupSerializerTest`, `OfflineNotesRepositoryTest`, and `NotesTabSectionTest`.
- **Phase 6 Personalisation, Liquid/Frosted Glass, 12 Palettes, 10 Icons & Roborazzi:**
  - Upgraded `VedicPalettes` with HSL contrast-enforced tonal generation guaranteeing WCAG AA `>= 4.5:1` across all 12 `ThemePreset`s and arbitrary `CUSTOM` hex seeds in Light, Dark, and pure `#000000` `AMOLED_BLACK` (`DesignSystemContrastTest`).
  - Built `VedicFloatingGlassBottomBar` & `VedicFloatingGlassSideRail` (`kyant:backdrop` refractive lens on Android 13+, `hazeBlur` Frosted Glass on Android 12+, M3E `NavigationSuiteScaffold` fallback, `LocalVedicFloatingNavBottomPadding`) cleanly wired into `VedicAppShell` and all root tabs.
  - Added `:feature:settings` (`SettingsViewModel`, `SettingsScreen`, `AndroidAppIconManager`) + 10 adaptive launcher icons (`ic_launcher_*`) & manifest `<activity-alias>` entries + `BiometricPrompt` lock gate & `FLAG_SECURE` screen-capture lock in `MainActivity`.
  - Recorded and verified 5 Roborazzi `1.80.0` theme matrix baselines (`m3e_saffron_light.png`, `m3e_emerald_dark.png`, `liquid_glass_royal_indigo_dark.png`, `frosted_glass_lotus_light.png`, `m3e_amoled_sacred_gold.png`) via `:app:verifyRoborazziDebug`.
- **Phase 7 Vedic AI, Scripture-Grounded RAG & LiteRT-LM:**
  - Upgraded `VedicUserDatabase` to v3 (`MIGRATION_2_3` tested 1->3) adding `ai_conversations`, `ai_messages`, `ai_providers`, and `local_ai_models`, plus `CorpusDao.getVersesByUrns`.
  - Built `:core:network` (`LocalOnlyAiInterceptor`, HTTPS/LAN guard `NetworkSecurityPolicy`, secret-redacting `RedactingHttpDiagnosticInterceptor`, typed HTTP 401/403/404/429/5xx mapping).
  - Built `:core:rag` (`ScriptureRagRetriever` with whole-verse FTS4 & multi-keyword opt-in notes recall, `PromptInjectionGuard` delimiter neutralization, `CitationValidator` verifying real URNs while rejecting fabricated refs like `BG 19.5`).
  - Built `:core:ai` & `:feature:ai` (all 16 `VedicAiMode`s, OpenAI-compatible/Gemini/Anthropic/Ollama SSE+NDJSON streaming, single-thread `LiteRtLmLocalEngine` `0.18.0` with SHA-256 import, RAM checks, and GPU manifest native libs, Cloud Consent modal, conversation folders/branching, clickable verified `SOURCES` -> Reader, and `AI_GENERATED` badges).
- **Phase 8 Sanskrit Learning Suite & First-Class Odia Localisation:**
  - Built `:data:learning` (`Sm2Scheduler`, `SanskritGrammarAnalyzer` separating curated lexicon from heuristic sandhi breakdowns, `ReadingPlansCatalog` tracking completion against verified dwell reads, `OfflineLearningRepository`).
  - Built `:feature:learning` (Flashcards with multi-script Devanagari/Odia/IAST flip cards & SM-2 grading, interactive Word & Sandhi Lab, 3 structured Bhagavad Gita Reading Plans) + upgraded Reader `WordStudyPreviewSheet` with live grammar breakdown & "Save to Flashcards".
  - Added 7-way independent Language Settings controls in `:feature:settings`, runtime `AppLocaleController` (`LocaleManager` API 33+ and `attachBaseContext` wrapper), and complete Odia (`values-or`) & Hindi (`values-hi`) UI strings (`LocalisationResourcesTest`).
- **Phase 9 Contextual Artwork, Media3 Audio & Glance Home Widgets:**
  - Built `:core:artwork` (`OpenAccessArtworkCatalog` with 6 live-verified Met Open Access `CC0`/`PD` and Wikimedia `CC BY-SA 4.0` museum/heritage artworks mapped to Gita chapters, plus `SacredArtworkBanner` combining Coil 3 caching with lifecycle- & reduced-motion-aware Konark mandala Canvas & attribution dialog).
  - Built `:core:audio` (`VedicMediaSessionService` Media3 `ExoPlayer` foreground service + `VedicAudioController` with Android `TextToSpeech` fallback strictly badged `AudioSourceBadge` `SYNTHETIC_TTS` vs `AUTHENTIC_CHANT`, `0.5..2.0x` playback speed, verse/chapter repeat modes, and sleep timer).
  - Built `:feature:widgets` (`VedicDailyVerseWidget` & `VedicReadingStreakWidget` via Jetpack Glance `1.2.0`, `DailyVerseReminderWorker` WorkManager channel/API 33 `POST_NOTIFICATIONS` permission check, and `MainActivity` `onCreate`/`onNewIntent` deep-link routing) wired into `ReaderScreen` and `SettingsScreen`.
