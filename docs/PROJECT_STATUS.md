# Project Status — Vedic

**Last Verified:** 2026-12-08 (`v0.2.0-alpha` / `versionCode 2`)  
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
- **Working:** 26-module Clean MVVM + UDF setup, AGP built-in Kotlin, Hilt + KSP, Navigation 3, dual Room DBs (`VedicCorpusDatabase` v1 + `VedicUserDatabase` v4 with non-destructive `MIGRATION_1_2` / `MIGRATION_2_3` / `MIGRATION_3_4`), `v0.2.0-alpha` (`versionCode = 2`), canonical `PassageUrnResolver`, Light/Dark-aware animated splash screen (`avd_vedic_splash_logo`, `values-night/themes.xml`, `VedicAnimatedSplashOverlay`), and verified debug APK build.
- **Missing / Limitations:** Release APK/AAB signing keystore is intentionally excluded from VCS.
- **Testing:** `compile_applet` (debug APK build passed across all 26 modules), `./gradlew :core:model:test :core:ai:testDebugUnitTest :core:artwork:testDebugUnitTest :core:ui:testDebugUnitTest :core:datastore:testDebugUnitTest :core:designsystem:testDebugUnitTest :feature:home:testDebugUnitTest :feature:learning:testDebugUnitTest :feature:reader:testDebugUnitTest :feature:ai:testDebugUnitTest :feature:settings:testDebugUnitTest :app:testDebugUnitTest` (all passed with `0` failures).
- **Next Steps:** Configure local release signing keystore (never committed) and run live emulator / physical device walkthrough when preparing distribution.

### 2. Scripture Corpus & Automatic Offline Bootstrap
- **Status:** `IMPLEMENTED AND VERIFIED` (Pre-populated Bhagavad Gita DB + Automatic 40-pack `.vpack` bootstrapper)
- **Modules:** `:core:database`, `:data:scripture`, `tools/data-pipeline`
- **Key Files:** `core/database/.../VedicDatabases.kt`, `data/scripture/.../OfflineScriptureRepository.kt`, `BundledCorpusBootstrapper.kt`, `PlannedCatalogRegistry.kt`, `ContentPackInstaller.kt`, `PackDownloadWorker.kt`
- **Working:** Pre-populated `app/src/main/assets/vedic_corpus.db` (`701` Bhagavad Gita passages across `18` chapters, `1,402` cleared PD translations, `9,113` classical Sanskrit & Sivananda commentaries) PLUS automatic, idempotent first-launch & upgrade-safe bootstrap (`BundledCorpusBootstrapper`, version `6.0.0`, auto-installing newly added packs and refreshing cleaned packs on existing devices without restoring user-deleted packs) loading **41 bundled authentic `.vpack` scriptures (`143,997` total passages, `0` remaining `HEADING##`/HTML/MediaWiki artifacts)** from `app/src/main/assets/packs/` — including **Shri Hanuman Chalisa** (complete 43 authentic verses by Goswami Tulsidas: 2 Opening Dohas, 40 Chaupais, 1 Closing Doha with word-by-word meanings, 2-line transliteration, English & Hindi translations, and devotional study guides), **Brihat Parashara Hora Shastra** (`98` Adhyayas, `3,995` shlokas), **Brihat Jataka**, **Vedanga Jyotisha**, **Sri Rudrashtadhyayi**, **Vedic Suktas & Mantras**, **Shvetashvatara & Chandogya Upanishads**, **Aditya Hridayam**, **Sri Lalita Sahasranama**, **Shiva Tandava Stotram**, **Bhaja Govindam & Nirvana Shatkam**, **Gita Govinda**, **Avadhuta Gita** (`8` Adhyayas, `280` shlokas), **Sankhya Karika**, **Nyaya Sutras** (`543` sutras), **Chanakya Niti** (`17` Adhyayas, `343` authentic Sanskrit shlokas with `274` matched English & Hindi meanings), **Yajnavalkya Smriti**, **Vishnu Purana**, and **Sushruta Samhita** — with zero `vedicheritage.gov.in` scrapes and zero fabricated verses. User-deleted packs (including `bhagavad-gita`) remain uninstalled after bootstrap and can be restored in one tap from Additional Sacred Archives.
- **Testing:** `ContentPackInstallerTest`, `CorpusAssetIntegrationTest` (verifying all `41` packs in `pack_catalog.json`, clean offline installs of `principal-upanishads`, `patanjali-yoga-sutras`, `devi-mahatmyam`, `vedic-suktas-mantras`, `vedanga-jyotisha`, 17-chapter/343-shloka `chanakya-niti`, and complete 43-verse `hanuman-chalisa` with word meanings & EN/HI translations, plus `bhagavad-gita` full 701-verse restore — all passing).

### 3. Home, Library, Universal Overview, 13-Mode Reader & Unified Search
- **Status:** `IMPLEMENTED AND VERIFIED`
- **Modules:** `:feature:home`, `:feature:library`, `:feature:reader`, `:feature:search`, `:data:scripture`
- **Key Files:** `HomeScreen.kt`, `LibraryScreen.kt`, `ScriptureArtworkThumbnail.kt`, `ArtworkCatalog.kt`, `SacredArtworkBanner.kt`, `ScriptureDetailsScreen.kt`, `ReaderScreen.kt`, `ReaderViewModel.kt`, `ReaderExplanationAndLanguageCards.kt`, `ScriptureExplanationResolver.kt`, `LanguageCoverageResolver.kt`, `SearchScreen.kt`
- **Working:** Streamlined editorial Home with `ScriptureArtworkThumbnail` cards across all shelves, permanent vertical List View in Library with **23 verified on-disk bundled classical Indian sacred paintings**, icon-only `DeleteOutline` uninstall action on all installed Library cards including *Bhagavad Gita*, untruncated multi-line scripture titles, dedicated Filter icon (`Tune`) categorized dropdown popup, universal metadata-driven Scripture & Section Overview + Dynamic App Logo Hero Card displaying **full untruncated chapter/section names** across Scripture Details, Section Overview, and the Reader chapter strip, `ReadingSurfaceTheme.MATCH_APP` default reading surface, Immersive Reader with normalized tight line-spacing, rounded `Surface` card styling for **Transliteration**, horizontal single-line `ProvenanceBadge` pills (`Scholar Reviewed`, `Verified Source`, etc.) across Language & Script Support and Primary Translation rows, ornamental horizontal flourish dividers (`VedicOrnamentalDivider`), multi-layered native Reader explanations with offline Room caching, and unified `SearchRoute` across all 5 tabs.
- **Testing:** `PassageUrnResolverTest`, `ScriptureHierarchyProfileTest`, `LanguageAndExplanationResolverTest`, `HomeModelsContractTest`, `LibraryFilterTest`, `ReaderPreferencesTest`, `SearchSuggestionsTest`, `FtsQueryBuilderTest`, `OfflineScriptureRepositoryTest`.

### 4. Multilingual Support, Odia & Dedicated Study Tab
- **Status:** `IMPLEMENTED AND VERIFIED` (UI, Transliteration, Study Tab & Back Navigation, Coverage Matrix, Strict 12-Language AI Enforcement, On-Demand Cached Reader Translation) / `PARTIALLY IMPLEMENTED` (Human PD Odia Gita Translation)
- **Modules:** `:core:model`, `:core:localisation`, `:data:learning`, `:feature:learning`, `:app` (`values`, `values-hi`, `values-or`)
- **Key Files:** `LanguageCatalog.kt`, `IndicTransliterator.kt`, `AppLocaleController.kt`, `SanskritCurriculumCatalog.kt`, `SanskritGrammarAnalyzer.kt`, `Sm2Scheduler.kt`, `LearningScreen.kt`, `LearningViewModel.kt`, `SanskritAcademySections.kt`, `SettingsReadingAndLanguageScreens.kt`
- **Working:** Promoted `Study` to a top-level bottom navigation tab (`Home | Library | Study | Notes | AI`) with proper in-tab sub-section back stack (`BackHandler` + top-bar Back arrow in `LearningScreen` / `LearningViewModel.navigateBack()` so back gestures inside Guided Lessons, Varṇamālā, Sandhi & Tables, Flashcards, Word Lab, Quiz, AI Guru, or Study Plans return to the previous Study section / Overview instead of exiting to Home), symmetrical **2-column Sanskrit Academy Curriculum card grid**, `VedicLanguageCatalog` supporting `12` Indic & English languages, and strict output-language enforcement across Vedic AI Chat, Sanskrit AI Guru, Notes AI, and Reader Insights.
- **Missing / Limitations:** Verified PD/CC0 human Odia *Bhagavad Gita* translation remains `0%` (clearly labeled as transliteration or `AI_GENERATED` native cached translation; *Odia Bhagabata* `52,900` passages is bundled offline).
- **Testing:** `IndicTransliteratorTest`, `LocalisationResourcesTest`, `Sm2AndGrammarTest`, `LearningViewModelTest`, `LanguageAndExplanationResolverTest`.

### 5. Vedic Notes Knowledge Hub & Centralized Backup & Data Management
- **Status:** `IMPLEMENTED AND VERIFIED`
- **Modules:** `:data:notes`, `:feature:notes`, `:feature:settings`, `:core:database`
- **Key Files:** `OfflineNotesRepository.kt`, `NotesBackupSerializer.kt`, `KeepNoteColorsAndChecklists.kt`, `KeepNoteCard.kt`, `NoteImageStorage.kt`, `NoteInlineAiSheet.kt`, `NotesHomeScreen.kt`, `NoteEditorScreen.kt`, `KnowledgeGraphCanvas.kt`, `SettingsBackupDataScreen.kt`
- **Working:** Full Google Keep-style Vedic Notes Knowledge Hub (`VedicUserDatabase` v4 `color_token` via non-destructive `MIGRATION_3_4`): 10 light/dark-adaptive note colours, 2-column staggered masonry grid / single-column list toggle, `PINNED` & `OTHERS` sections, Library-style `Tune` categorized filter dropdown popup with active filter count badge (Sort By, Content Type, Note Colour, Notebooks, Labels, Reset All) & removable active filter chips, gallery photo picker (`PickVisualMedia`) & live camera capture (`TakePicture` via `FileProvider`) with local app-private image storage (`NoteImageStorage`) and inline card/editor/preview thumbnails, animated Google Keep expandable speed-dial `+` FAB (`Text`, `List`, `Notebook` with scrim & `BackHandler`), in-memory empty-checklist/note guard preventing ghost `"Untitled Note"` rows on exit, inline **Vedic AI & Note Formatter** bottom sheet (`NoteInlineAiSheet`) with direct in-place **`Replace Note`** / **`Append`** / **`Set as TL;DR`**, plus all 13 PKM sections and AES-256-GCM `.vedicbackup`.
- **Testing:** `AnchorReconcilerTest`, `NotesBackupSerializerTest`, `NotesBackupVerificationTest`, `OfflineNotesRepositoryTest`, `NotesTabSectionTest`, `VedicUserMigrationTest` (v1→v2→v3→v4).

### 6. Vedic AI, Live Web Search, Multi-Tab In-App Browser & Scripture-Grounded RAG
- **Status:** `IMPLEMENTED AND VERIFIED` (100% User-Configured Cloud BYOK + NVIDIA NIM + Live Active Model Dropdown + Strict 12-Language Replies + Multimodal File/Photo/Video Upload + One-Time Cloud Consent + Web Search & Multi-Tab Force-Dark In-App Browser + Local Ollama/LiteRT-LM + RAG + Stable Scroll-Flexible IME Composer) / `IMPLEMENTED BUT NOT FULLY VERIFIED` (Live Hardware `.litertlm` Inference)
- **Modules:** `:core:network`, `:core:rag`, `:core:ai`, `:core:ui`, `:feature:ai`, `:feature:settings`
- **Key Files:** `VedicAiOrchestrator.kt`, `VedicWebSearchService.kt`, `VedicInAppBrowserModels.kt`, `VedicInAppBrowserSheets.kt`, `VedicInAppBrowserScreen.kt`, `AiProviders.kt`, `AiAttachmentHelper.kt`, `AiRepository.kt`, `LiteRtLmLocalEngine.kt`, `ScriptureRagRetriever.kt`, `CitationValidator.kt`, `PromptInjectionGuard.kt`, `VedicMarkdownContent.kt`, `AiScreen.kt`, `AiQuickProviderSheet.kt`, `SettingsAiScreen.kt`
- **Working:** 100% user-configured AI powering Vedic AI Chat, inline Sanskrit AI Guru, inline Notes AI & Formatter, and native in-Reader explanations & translations with strict `VedicLanguageCatalog` output-language enforcement and an inline language selector chip right inside the AI composer. Supports **NVIDIA AI (NIM)**, Google Gemini, OpenAI, Anthropic, Groq, OpenRouter, Custom OpenAI-Compatible, Local LAN Ollama/`llama.cpp`, and On-Device LiteRT-LM, plus one-time Cloud AI Consent, Gemini-style multimodal uploads/live capture, stable scroll-adaptive IME composer lift, live Web Search, a full **Multi-Tab Theme-Synced Force-Dark In-App Browser** (live WebView pool, Tab Switcher grid, New Tab Start Page with sacred quick links, smart media-preserving Force Dark web mode, Desktop Site, Find in Page, Text Zoom, Bookmarks & History, Copy/Share/Clear Data, one-tap Save to Note), live active model dropdown, and `VedicMarkdownContent`.
- **Missing / Limitations:** Physical-device NPU/GPU inference with a real `.litertlm` model bundle remains unverified on hardware.
- **Testing:** `AiStreamsAndOrchestratorTest`, `CitationValidatorAndGuardTest`, `ScriptureRagRetrieverTest`, `NetworkPrivacyPolicyTest`, `AiChatViewModelTest`.

### 7. Design System, Odia Sacred Geometry, Navigation Bars, Themes & Settings
- **Status:** `IMPLEMENTED AND VERIFIED`
- **Modules:** `:core:designsystem`, `:core:ui`, `:feature:settings`, `:app`
- **Key Files:** `VedicTheme.kt`, `VedicPalettes.kt`, `VedicRenderCapabilities.kt`, `VedicAppLogo.kt`, `VedicAnimatedSplashOverlay.kt`, `VedicNavigationChrome.kt`, `VedicHeroAndHeaderComponents.kt`, `OdiaMandalaBackground.kt`, `VedicAppShell.kt`, `SettingsDashboardScreen.kt`, `SettingsAppearanceScreen.kt`, `SettingsDesignNavigationScreen.kt`, `SettingsAppIconScreen.kt`
- **Working:** Decoupled `DesignStyle` (**Vedic Silk**, **Aether Prism**, **Himalayan Mist**) × `NavigationBarStyle` × `AppearanceMode` × `AMOLED Dark`, flexible scroll-hidden bottom navigation bar across all 5 top-level tabs (`Home`, `Library`, `Study`, `Notes`, `Vedic AI`) with fling-snap physics, live dynamic `LocalVedicFloatingNavBottomPadding`, and `LocalVedicNavBarIsDocked` inset coordination (smoothly gliding the Notes Speed-Dial FAB & Vedic AI Composer Bar down when the bar hides), fixed dynamic **Material You** adaptive launcher icon (`drawable-v31/ic_launcher_bg_material_you.xml`), live Material You `VedicDynamicAppLogo`, opt-in **Bidirectional Theme ↔ App Icon Colour Sync** (`syncThemeAndAppIcon`), Light/Dark/AMOLED **Animated Splash Screen**, standardized top-right `Search` + `Settings` header actions, 6 Odia sacred geometry styles, 12 WCAG-AA palettes, 10 adaptive launcher icons, and searchable 13-screen Settings.
- **Testing:** `VedicNavigatorTest`, `DesignSystemContrastTest`, `DesignSystemMatrixContrastTest`, `DesignSystemFallbackTest`, `ThemeConfigMigrationTest`, `AppIconManagerTest`, `SettingsViewModelTest`.

### 8. Security, Privacy, Artwork, Audio & Widgets
- **Status:** `IMPLEMENTED AND VERIFIED`
- **Modules:** `:core:security`, `:core:datastore`, `:core:artwork`, `:core:audio`, `:feature:widgets`
- **Key Files:** `TinkAeadProvider.kt`, `EncryptedCredentialStore.kt`, `SafeZipValidator.kt`, `RedactingLogger.kt`, `ArtworkCatalog.kt`, `VedicAudioController.kt`, `VedicGlanceWidgets.kt`
- **Working:** Hardware-backed Tink AEAD keystore, Biometric/`FLAG_SECURE` lock, zip-slip/bomb protection, secret redaction, CC0/PD artworks, Media3 audio + TTS fallback, Glance widgets, WorkManager reminders.
- **Testing:** `SecurityPrimitivesTest`, `TinkAeadCryptoContractTest`, `ArtworkCatalogTest`, `AudioPolicyContractTest`, `WidgetContractTest`.
