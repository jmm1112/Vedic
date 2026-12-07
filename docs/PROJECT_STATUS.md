# Project Status — Vedic

**Last Verified:** 2026-12-07 (`v0.2.0-alpha` / `versionCode 2`)  
**Registry Companion:** [`docs/FEATURE_STATUS.md`](FEATURE_STATUS.md)

## Status Classifications

- **IMPLEMENTED AND VERIFIED:** Source code exists, compiles cleanly, and automated tests/builds/checks passed after the final edit.
- **IMPLEMENTED BUT NOT FULLY VERIFIED:** Source code exists, but full end-to-end or device-matrix verification is pending.
- **PARTIALLY IMPLEMENTED:** Core foundations exist, but planned sub-capabilities or content coverage remain incomplete.
- **PLANNED:** Designed or scoped for future work; not yet implemented.
- **BLOCKED:** Cannot proceed without external license clearance, user-supplied credentials, or verified primary source data.
- **DEPRECATED:** Replaced by newer implementation and retained only for migration/compatibility.

---

## Feature Status Matrix

### 1. Foundation, Build & Release Tooling
- **Status:** `IMPLEMENTED AND VERIFIED`
- **Modules:** `build-logic`, `:app`, `:core:model`, `:core:common`, `:core:database`, `:core:datastore`, `:core:navigation`
- **Key Files:** `build-logic/convention/src/main/kotlin/com/vedic/app/buildlogic/VedicBuildPlugins.kt`, `gradle/libs.versions.toml`, `app/build.gradle.kts`, `.github/workflows/ci.yml`
- **Working:** 26-module Clean MVVM + UDF setup, AGP built-in Kotlin, Hilt + KSP, Navigation 3, dual Room DBs (`VedicCorpusDatabase` v1 + `VedicUserDatabase` v4 with non-destructive `MIGRATION_1_2` / `MIGRATION_2_3` / `MIGRATION_3_4`), `v0.2.0-alpha` (`versionCode = 2`), canonical `PassageUrnResolver`, and verified debug APK build.
- **Missing / Limitations:** Release APK/AAB signing keystore is intentionally excluded from VCS.
- **Testing:** `compile_applet` (debug APK build passed across all 26 modules), `gradle :core:model:test :core:database:testDebugUnitTest :core:ai:testDebugUnitTest :data:notes:testDebugUnitTest :feature:library:testDebugUnitTest :feature:notes:testDebugUnitTest :feature:ai:testDebugUnitTest :feature:reader:testDebugUnitTest :feature:settings:testDebugUnitTest :app:testDebugUnitTest --max-workers=2` (all passed with `0` failures).
- **Next Steps:** Configure local release signing keystore (never committed) and run live emulator / physical device walkthrough when preparing distribution.

### 2. Scripture Corpus & Automatic Offline Bootstrap
- **Status:** `IMPLEMENTED AND VERIFIED` (Pre-populated Bhagavad Gita DB + Automatic 21-pack `.vpack` bootstrapper) / `BLOCKED` (Narasaraopet Hora Sastra)
- **Modules:** `:core:database`, `:data:scripture`, `tools/data-pipeline`
- **Key Files:** `core/database/.../VedicDatabases.kt`, `data/scripture/.../OfflineScriptureRepository.kt`, `BundledCorpusBootstrapper.kt`, `PlannedCatalogRegistry.kt`, `ContentPackInstaller.kt`, `PackDownloadWorker.kt`
- **Working:** Pre-populated `app/src/main/assets/vedic_corpus.db` (`701` Bhagavad Gita passages across `18` chapters, `1,402` cleared PD translations, `9,113` classical Sanskrit & Sivananda commentaries) PLUS automatic, idempotent first-launch & upgrade-safe bootstrap (`BundledCorpusBootstrapper`, version `3.0.0`) loading `21` bundled authentic `.vpack` scriptures from `app/src/main/assets/packs/` (`bhagavad-gita`, `valmiki-ramayana`, `ramopakhyana`, `mahabharata-bori-ce`, `ramcharitmanas`, `patanjali-yoga-sutras`, `rigveda`, `yajurveda`, `atharvaveda`, `principal-upanishads`, `ashtavakra-gita`, `vivekachudamani`, `devi-mahatmyam`, `markandeya-purana`, `bhagavata-purana`, `manu-smriti-contextual`, `parashara-smriti`, `charaka-samhita`, `yoga-vasishtha`, `odia-bhagabata`, `hanuman-chalisa`) with zero `vedicheritage.gov.in` content and zero fabricated verses.
- **Missing / Blocked:** *Narasaraopet Hora Sastra* remains **BLOCKED** (`UNAVAILABLE` — not a verified classical treatise).
- **Testing:** `ContentPackInstallerTest`, `CorpusAssetIntegrationTest` (`bundledSqliteAssetOpensInRoomWithAll701GitaVersesAndFts`, `phase10AssetPacksInstallCleanlyAndEnableCrossScriptureFts` verifying 21 packs + installing `patanjali-yoga-sutras` & `devi-mahatmyam`, `bundledCorpusBootstrapperInstallsOfflinePacksIdempotently`, `bhagavadGitaVpackRestoresAll701VersesIntoExistingEmptyDatabase` — all passing).

### 3. Home, Library, Universal Overview, 13-Mode Reader & Unified Search
- **Status:** `IMPLEMENTED AND VERIFIED`
- **Modules:** `:feature:home`, `:feature:library`, `:feature:reader`, `:feature:search`, `:data:scripture`
- **Key Files:** `HomeScreen.kt`, `LibraryScreen.kt`, `ScriptureDetailsScreen.kt`, `ReaderScreen.kt`, `ReaderViewModel.kt`, `ReaderExplanationAndLanguageCards.kt`, `ScriptureExplanationResolver.kt`, `LanguageCoverageResolver.kt`, `SearchScreen.kt`
- **Working:** Streamlined editorial Home, permanent vertical List View in Library with dedicated Filter icon (`Tune`) categorized dropdown popup (Sort By, Favorites Only, Tradition/Category with live counts, and removable active filter pills), universal metadata-driven Scripture & Section Overview + Dynamic App Logo Hero Card, `ReadingSurfaceTheme.MATCH_APP` as default reading surface & paper tone, multi-layered Reader explanations (`Simple Explanation`, `Real-Life Application`, `Key Philosophical Themes`, `Section & Narrative Context`, `Historical & Textual Context`) with **automatic native fetching & offline Room caching** (plus automatic on-demand translation) routed 100% through the user's configured AI provider (BYOK Cloud, NVIDIA NIM, Local Ollama, or On-Device LiteRT-LM), collapsible **Language & Script Support** card, upgraded `VedicMarkdownContent` renderer, and unified `SearchRoute` across all 5 tabs.
- **Testing:** `PassageUrnResolverTest`, `ScriptureHierarchyProfileTest`, `LanguageAndExplanationResolverTest`, `HomeModelsContractTest`, `LibraryFilterTest`, `ReaderPreferencesTest`, `SearchSuggestionsTest`, `FtsQueryBuilderTest`, `OfflineScriptureRepositoryTest`.

### 4. Multilingual Support, Odia & Dedicated Study Tab
- **Status:** `IMPLEMENTED AND VERIFIED` (UI, Transliteration, Study Tab, Coverage Matrix, On-Demand Cached Reader Translation) / `PARTIALLY IMPLEMENTED` (Human PD Odia Gita Translation)
- **Modules:** `:core:localisation`, `:data:learning`, `:feature:learning`, `:app` (`values`, `values-hi`, `values-or`)
- **Key Files:** `IndicTransliterator.kt`, `AppLocaleController.kt`, `SanskritGrammarAnalyzer.kt`, `Sm2Scheduler.kt`, `LearningScreen.kt`, `SettingsReadingAndLanguageScreens.kt`
- **Working:** Promoted `Study` to a top-level bottom navigation tab (`Home | Library | Study | Notes | AI`), 11-script Indic transliterator with automated health checks, 7-way independent language preferences + live coverage matrix in Settings and Reader, automatic native Reader translation with `AI_GENERATED` provenance & local caching when a language has no bundled PD translation, word breakdown sheet with provenance, SM-2 flashcards, and reading plans.
- **Missing / Limitations:** Verified PD/CC0 human Odia *Bhagavad Gita* translation remains `0%` (clearly labeled as transliteration or `AI_GENERATED` native cached translation; *Odia Bhagabata* `52,900` passages is bundled offline).
- **Testing:** `IndicTransliteratorTest`, `LocalisationResourcesTest`, `Sm2AndGrammarTest`, `LearningViewModelTest`, `LanguageAndExplanationResolverTest`.

### 5. Vedic Notes Knowledge Hub & Centralized Backup & Data Management
- **Status:** `IMPLEMENTED AND VERIFIED`
- **Modules:** `:data:notes`, `:feature:notes`, `:feature:settings`, `:core:database`
- **Key Files:** `OfflineNotesRepository.kt`, `NotesBackupSerializer.kt`, `KeepNoteColorsAndChecklists.kt`, `KeepNoteCard.kt`, `NotesHomeScreen.kt`, `NoteEditorScreen.kt`, `KnowledgeGraphCanvas.kt`, `SettingsBackupDataScreen.kt`
- **Working:** Full Google Keep-style Vedic Notes Knowledge Hub (`VedicUserDatabase` v4 `color_token` via non-destructive `MIGRATION_3_4`): 10 light/dark-adaptive note colours, 2-column staggered masonry grid / single-column list toggle, `PINNED` & `OTHERS` sections, interactive checklists on cards and in editor with collapsible ticked items, long-press multi-select batch actions (pin/colour/archive/delete), quick checklist FAB, Keep-style full-bleed tinted editor with bottom action bar (`+`, palette, labels/notebook, timestamp, `⋮` copy/share/delete/AI/snapshots/history), all 13 PKM sections, and centralized `Settings → Backup & Data Management` with colour-preserving AES-256-GCM `.vedicbackup`.
- **Testing:** `AnchorReconcilerTest`, `NotesBackupSerializerTest`, `NotesBackupVerificationTest`, `OfflineNotesRepositoryTest`, `NotesTabSectionTest`, `VedicUserMigrationTest` (v1→v2→v3→v4).

### 6. Vedic AI & Scripture-Grounded RAG
- **Status:** `IMPLEMENTED AND VERIFIED` (100% User-Configured Cloud BYOK + NVIDIA NIM + Live Active Model Dropdown + Local Ollama/LiteRT-LM + RAG + Clean Markdown Renderer) / `IMPLEMENTED BUT NOT FULLY VERIFIED` (Live Hardware `.litertlm` Inference)
- **Modules:** `:core:network`, `:core:rag`, `:core:ai`, `:core:ui`, `:feature:ai`, `:feature:settings`
- **Key Files:** `VedicAiOrchestrator.kt`, `AiProviders.kt`, `AiRepository.kt`, `LiteRtLmLocalEngine.kt`, `ScriptureRagRetriever.kt`, `CitationValidator.kt`, `PromptInjectionGuard.kt`, `VedicMarkdownContent.kt`, `AiScreen.kt`, `AiQuickProviderSheet.kt`, `SettingsAiScreen.kt`
- **Working:** 100% user-configured AI powering both Vedic AI Chat and native in-Reader explanations & translations (built-in Firebase Gemini removed). Supports **NVIDIA AI (NIM)** (`integrate.nvidia.com/v1`), Google Gemini, OpenAI, Anthropic, Groq, OpenRouter, Custom OpenAI-Compatible, Local LAN Ollama/`llama.cpp`, and On-Device LiteRT-LM. Redesigned provider selector modal (`Cloud API Providers` vs `Local & On-Device AI`), Tink-encrypted API key entry with visibility toggle, live **"Verify Key & Fetch Models"** API discovery into a searchable active model dropdown (available both in `Settings → Vedic AI` and directly inside the Vedic AI tab header), dynamic app logo synced to selected app icon, and upgraded `VedicMarkdownContent`.
- **Missing / Limitations:** Physical-device NPU/GPU inference with a real `.litertlm` model bundle remains unverified on hardware.
- **Testing:** `AiStreamsAndOrchestratorTest`, `CitationValidatorAndGuardTest`, `ScriptureRagRetrieverTest`, `NetworkPrivacyPolicyTest`, `AiChatViewModelTest`.

### 7. Design System, Odia Sacred Geometry, Navigation Bars, Themes & Settings
- **Status:** `IMPLEMENTED AND VERIFIED`
- **Modules:** `:core:designsystem`, `:core:ui`, `:feature:settings`, `:app`
- **Key Files:** `VedicTheme.kt`, `VedicPalettes.kt`, `VedicRenderCapabilities.kt`, `VedicNavigationChrome.kt`, `VedicHeroAndHeaderComponents.kt`, `OdiaMandalaBackground.kt`, `VedicAppShell.kt`, `SettingsDashboardScreen.kt`
- **Working:** Decoupled `DesignStyle` × `NavigationBarStyle` × `AppearanceMode` × `AMOLED Dark`, standardized top-right `Search` + `Settings` header actions (`48dp` targets), reusable Odia-inspired sacred geometry/mandala Canvas (`6` styles: `Odia Jhoti`, `Lotus Mandala`, `Minimal Sacred Geometry`, `Temple Geometry`, `Manuscript Border`, `Om Halo`) with toggle + selector in `Settings → Appearance`, 12 WCAG-AA palettes, 10 adaptive launcher icons, and searchable 13-screen Settings.
- **Testing:** `VedicNavigatorTest`, `DesignSystemContrastTest`, `DesignSystemMatrixContrastTest`, `DesignSystemFallbackTest`, `ThemeConfigMigrationTest`, `AppIconManagerTest`, `SettingsViewModelTest`.

### 8. Security, Privacy, Artwork, Audio & Widgets
- **Status:** `IMPLEMENTED AND VERIFIED`
- **Modules:** `:core:security`, `:core:datastore`, `:core:artwork`, `:core:audio`, `:feature:widgets`
- **Key Files:** `TinkAeadProvider.kt`, `EncryptedCredentialStore.kt`, `SafeZipValidator.kt`, `RedactingLogger.kt`, `ArtworkCatalog.kt`, `VedicAudioController.kt`, `VedicGlanceWidgets.kt`
- **Working:** Hardware-backed Tink AEAD keystore, Biometric/`FLAG_SECURE` lock, zip-slip/bomb protection, secret redaction, CC0/PD artworks, Media3 audio + TTS fallback, Glance widgets, WorkManager reminders.
- **Testing:** `SecurityPrimitivesTest`, `TinkAeadCryptoContractTest`, `ArtworkCatalogTest`, `AudioPolicyContractTest`, `WidgetContractTest`.
