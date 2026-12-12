# Codebase Map — Vedic

**Last Verified:** 2026-12-12 (`v0.0.3` dev build · Eddy `0.6.45-beta`)  
**Authoritative Module List:** [`settings.gradle.kts`](../settings.gradle.kts)

Vedic is organized into **27 Gradle modules** (`:app`, `14` `:core:*`, `3` `:data:*`, `9` `:feature:*`) plus an included `build-logic` build and Python `tools/` pipeline.

---

## 1. Build & Root Configuration

| Path | Purpose & Responsibilities | Key Files |
| --- | --- | --- |
| `build-logic/convention` | Shared Android/Compose/Hilt/Room convention plugins, SDK levels (`minSdk 26`, `targetSdk 36`, `compileSdk 36`) | `VedicBuildPlugins.kt` |
| `gradle/libs.versions.toml` | Single source of truth for all dependency & plugin versions | `libs.versions.toml` |
| `config/detekt/detekt.yml` | Detekt static analysis ruleset | `detekt.yml` |
| `tools/data-pipeline/` | Python corpus ingestion, Unicode validation, `.vpack` & SQLite builders | `build_sqlite.py`, `ingest_gita.py`, `ingest_packs.py`, `validate_corpus.py`, `license_policy.py` |
| `tools/security_scan.py` | Automated policy/secret/GPL/restricted-source scanner | `security_scan.py` |

---

## 2. Application Module (`:app`)

| Path | Responsibilities | Key Classes | Constraints |
| --- | --- | --- | --- |
| `app/` | Hilt root, Activity lifecycle, Biometric/`FLAG_SECURE`, Nav3 `NavDisplay` host, Roborazzi screenshot tests, R8 rules | `VedicApplication`, `MainActivity`, `MainViewModel`, `VedicAppShell`, `OssLicensesScreen` | Keep business logic out of `:app`; wire routes via `:core:navigation` |

---

## 3. Core Modules (`:core:*`)

| Module | Purpose & Responsibilities | Key Classes | Dependencies |
| --- | --- | --- | --- |
| `:core:model` | Pure Kotlin domain models, `PassageUrn`, personalization & annotation enums | `ScriptureModels.kt`, `PersonalizationModels.kt`, `AnnotationModels.kt`, `PassageUrn.kt` | Pure Kotlin + kotlinx-serialization; zero Android UI deps |
| `:core:common` | Dispatchers, Indic Unicode normalization, runtime locale wrapping | `VedicDispatchers`, `IndicUnicodeNormalizer`, `AppLocaleController` | `:core:model` |
| `:core:security` | Tink AEAD provider, zip-slip/bomb validator, secret-redacting logger | `TinkAeadProvider`, `SafeZipValidator`, `RedactingLogger` | Tink, Android Keystore |
| `:core:datastore` | Preferences DataStore + legacy JSON migration + Tink-encrypted API key store | `VedicSettingsStore`, `EncryptedCredentialStore` | `:core:model`, `:core:security`, DataStore |
| `:core:database` | Dual Room DBs (`VedicCorpusDatabase` v1, `VedicUserDatabase` v3 + migrations), DAOs, entities | `VedicDatabases.kt`, `CorpusDao`, `UserKnowledgeDao`, `CorpusEntities.kt`, `UserEntities.kt` | `:core:model`, Room + KSP |
| `:core:navigation` | Type-safe Navigation 3 `@Serializable` routes & per-tab back stack manager | `VedicRoutes.kt`, `VedicNavigator` | Navigation 3 runtime |
| `:core:designsystem` | `VedicTheme`, 12 WCAG-AA palettes, glass palettes, typography, 8-step shapes, capability guards | `VedicTheme.kt`, `VedicPalettes.kt`, `VedicRenderCapabilities.kt`, `VedicTypography.kt`, `VedicShapes.kt` | Compose, M3, `backdrop`, `haze`, Noto fonts |
| `:core:ui` | Shared glass/M3E surface cards, `Classic` & `Modern` nav chrome, settings widgets, state views | `VedicSurfaceComponents.kt`, `VedicNavigationChrome.kt`, `VedicSettingsComponents.kt`, `VedicStateViews.kt` | `:core:designsystem`, `:core:model` |
| `:core:localisation` | 11-script Indic transliterator (`Deva`, `IAST`, `ISO-15919`, `Orya`, `Beng`, etc.) | `IndicTransliterator` | `:core:model`, `:core:common` |
| `:core:network` | OkHttp client with `Local-Only AI` blocker & auth-header redactor | `AiNetworkClient`, `NetworkSecurityPolicy` | OkHttp, `:core:datastore`, `:core:security` |
| `:core:rag` | Hybrid FTS retriever (corpus + notes), prompt-injection delimiter, strict citation validator | `ScriptureRagRetriever`, `PromptInjectionGuard`, `CitationValidator` | `:core:database`, `:core:model` |
| `:core:ai` | 16 study modes, OpenAI/Gemini/Claude/Ollama streaming, LiteRT-LM `0.18.0` engine | `VedicAiOrchestrator`, `AiProviders.kt`, `LiteRtLmLocalEngine`, `SseAndNdjsonStreams.kt` | `:core:network`, `:core:rag`, `:core:datastore`, `litertlm-android` |
| `:core:artwork` | CC0/PD artwork catalog + Konark mandala Canvas with reduced-motion pause | `ArtworkCatalog`, `SacredArtworkBanner` | Coil 3, Compose |
| `:core:audio` | Media3 `ExoPlayer` + TTS fallback with strict `AUTHENTIC_CHANT` vs `SYNTHETIC_TTS` badge | `VedicAudioController`, `VedicMediaSessionService` | Media3, Android TTS |

---

## 4. Data Modules (`:data:*`)

| Module | Responsibilities | Key Classes |
| --- | --- | --- |
| `:data:scripture` | Scripture repository, FTS query builder, word-meaning parser, `.vpack` installer & WorkManager downloader | `OfflineScriptureRepository`, `ScriptureRepository`, `ContentPackInstaller`, `PackDownloadWorker`, `FtsQueryBuilder`, `WordMeaningParser`, `PlannedCatalogRegistry` |
| `:data:notes` | Notes/highlights/bookmarks repository, W3C anchor reconciler, `[[wiki-link]]` parser, encrypted `.vbackup` | `OfflineNotesRepository`, `NotesRepository`, `AnchorReconciler`, `MarkdownWikiLinkParser`, `NotesBackupSerializer` |
| `:data:learning` | Vocabulary bank, SM-2 spaced-repetition scheduler, Sanskrit grammar analyzer, reading plans | `LearningRepository`, `Sm2Scheduler`, `SanskritGrammarAnalyzer` |

---

## 5. Feature Modules (`:feature:*`)

Feature modules depend on `:core:*` and `:data:*`, **never on sibling `:feature:*` modules**.

| Module | Screens & ViewModels |
| --- | --- |
| `:feature:home` | `HomeScreen`, `HomeViewModel` (daily verse, continue reading, quick actions, Settings gear) |
| `:feature:library` | `LibraryScreen` (including `ScriptureDetailsRouteScreen` & pack manager), `LibraryViewModel` |
| `:feature:reader` | `ReaderScreen`, `ReaderSettingsSheet`, `ReaderViewModel` (13 modes, 16 section toggles, audio, word tap, notes) |
| `:feature:search` | `SearchScreen`, `SearchViewModel` (FTS5 search, scripture/language filters, suggestions) |
| `:feature:notes` | `NotesHomeScreen`, `NoteEditorScreen`, `KnowledgeGraphCanvas`, `NotesViewModel` |
| `:feature:settings` | `SettingsDashboardScreen`, `SettingsCategory`, `SettingsAppearanceScreen`, `SettingsDesignNavigationScreen`, `SettingsAppIconScreen`, `SettingsReadingAndLanguageScreens`, `SettingsSystemAndDataScreens`, `SettingsViewModel`, `SettingsCategoryViewModels`, `AppIconManager` |
| `:feature:ai` | `AiScreen`, `AiProviderAndModelSheet`, `AiChatViewModel` |
| `:feature:learning` | `LearningScreen`, `LearningViewModel` (flashcards, vocabulary, reading plans) |
| `:feature:research-browser` | `VedicResearchBrowserScreen`, `VedicBrowserSettingsScreen`, `EddyRuntimeHost`, `EddyAppearanceAdapter`, `VedicBrowserDataMigrator`; vendored Eddy `0.6.45-beta` (`BrowserTab` / `BrowserLoadingStage`, `BrowserScreen`, `BrowserViewModel`, `TabManager`, `WebViewFactory`, `EddyWebViewClient`, `EddyChromeClient`, `ContentBlocker`, `DownloadEngine`, `BookmarkManager`) |
| `:feature:widgets` | `VedicGlanceWidgets`, `DailyVerseReminderWorker`, `WidgetCoordinator`, `WidgetNavigationExtras` |
