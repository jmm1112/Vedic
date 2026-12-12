# AGENTS.md — Universal AI Agent & Engineering Guide for Vedic

This is the canonical entry point for all AI coding agents and human engineers working on **Vedic** (`com.vedic.app`). It is completely tool-agnostic and self-contained within this repository.

---

## 1. Project Identity

| Attribute | Value (Authoritative Source) |
| --- | --- |
| **Application Name** | Vedic |
| **Package / Application ID** | `com.vedic.app` (debug suffix `.debug`, `app/build.gradle.kts`) |
| **Version** | `0.0.3` development build (`versionCode = 3`, `app/build.gradle.kts`) |
| **Target Platform** | Native Android (Kotlin + Jetpack Compose) |
| **SDK Levels** | `minSdk = 26` (Android 8.0) · `targetSdk = 36` · `compileSdk = 36` · `buildToolsVersion = "36.0.0"` (`build-logic/convention/src/main/kotlin/com/vedic/app/buildlogic/VedicBuildPlugins.kt`) |
| **Current Status** | Phases 1–15 + `v0.0.2` published release + `v0.0.3` dev build (Browser rendering/slow-network fixes, Eddy `0.6.45-beta`, F-Droid in-app updater; `docs/PROJECT_STATUS.md`, `docs/FEATURE_STATUS.md`) |
| **Primary Technologies** | Kotlin `2.4.21`, AGP `9.1.1`, Jetpack Compose `1.13.0`, Material 3 `1.5.0`, Navigation 3 `1.2.1`, Hilt `2.60.1`, KSP `2.3.12`, Room `2.8.5`, DataStore `1.3.0` + Tink `1.24.0`, Media3 `1.11.1`, Coil `3.6.3`, Glance `1.2.0`, LiteRT-LM `0.18.0`, Backdrop `2.0.1`, Haze `2.1.0`, WebKit `1.17.0` |

---

## 2. Project Vision

**Vedic** is an offline-first, native Android Hindu scripture reading, Sanskrit learning, personal knowledge management (PKM), and scripture-grounded AI research application.

- **Target Users:** Everyday readers, Sanskrit learners, serious researchers, and Odia/Hindi/English multilingual readers seeking authentic texts with clear provenance.
- **Implemented Today (Phases 1–15 / `v0.0.2`):**
  - Bundled *Bhagavad Gita* corpus (`701` passages, `1,402` PD English + `701` MIT Hindi translations, `13` classical Sanskrit commentators + Sivananda) + automatic idempotent offline bootstrap (`BundledCorpusBootstrapper` `v8.0.0`) of all `41` bundled `.vpack` scriptures (`143,997` passages) from `assets/packs/`.
  - Universal metadata-driven Scripture & Section Overview (`ScriptureHierarchyProfile` across `Kanda/Sarga/Shloka`, `Parva/Adhyaya/Shloka`, `Mandala/Sukta/Mantra`, `Skandha/Adhyaya/Shloka`, `Pada/Sutra`, `Sthana/Adhyaya/Shloka`, `Kanda/Doha/Chaupai`, `Chapter/Verse`), dynamic app icon Hero Card (`ॐ` + Odia mandala), permanent vertical List View in Library, 13-mode Reader with real multi-layered explanations (`ScriptureExplanationResolver`) and dynamic **Language & Script Support** (`LanguageCoverageResolver`), FTS5/FTS4 unified search (`SearchRoute`), 11-script Indic transliterator, and 7-way independent language preferences.
  - Vedic Knowledge Hub PKM (`13` sections including Bookmarks, Highlights, Saved Words, Scripture Refs, Collections, Archive, Graph, Trash), Google Keep-style masonry grid, gallery/camera attachments, inline AI Formatter, upgraded Markdown editor, and centralized `Settings → Backup & Data Management` (granular JSON/Markdown/HTML/Bookmarks/Highlights/Study/opt-in AI exports, non-mutating backup verification, storage breakdown, AES-256-GCM encrypted `.vedicbackup`).
  - Dedicated `Study` top-level tab (Sanskrit word/sandhi breakdown, SM-2 flashcards, structured reading plans) + bidirectional Reader <-> Notes <-> Study <-> Browser <-> AI handoffs (`PendingAiLaunchContext`).
  - Vedic AI & RAG (`16` modes, **free keyless cloud gateways** led by **Pollinations AI** as default + **LLM7.io** + **AI Horde** + BYOK cloud providers with Tink-encrypted keys, local LAN Ollama/`llama.cpp`, on-device LiteRT-LM, inline prompt editing, `PromptInjectionGuard`, `CitationValidator`), with all provider/API key/LiteRT-LM/inference controls consolidated in `Settings → Vedic AI`.
  - Native **Vedic Browser** (`:feature:research-browser` powered by open-source Eddy Browser `0.6.45-beta` `b369678`, `Apache-2.0`, enabled in the bottom navigation bar by default and toggleable in `Settings → Design & Navigation`) with live Vedic Appearance sync, `Settings → Browser Settings`, a top toolbar by default, explicit `BrowserLoadingStage` slow-network rendering & clipped theme-painted surfaces across Light/Dark/AMOLED Dark, multi-copy bookmark removal, asset-first regex-free `ContentBlocker`, private-session download isolation, and Vedic AI page chat with follow-up context, local Browser chat history, and optional **Use scripture references**.
  - Three design engines (`Material 3 Expressive`, `Liquid Glass`, `Frosted Glass`) decoupled from `Classic` / `Modern` navigation bars, `Light`/`Dark`/`Follow System` + independent `AMOLED Dark`, `13` WCAG-AA palettes (defaulting to `Minimal Vedic`), optional 6-style Odia-inspired sacred geometry/mandala backgrounds (`OdiaMandalaBackground`), 10 adaptive launcher icons, standardized top-right `Search` + `Settings` header actions, categorized `14`-screen Settings, Media3 audio/TTS, and Glance home widgets.
- **Planned / Blocked:**
  - *Narasaraopet Hora Sastra* is **BLOCKED** (not a verified classical treatise).
  - `vedicheritage.gov.in` Rigveda/Yajurveda/Atharvaveda scrapes remain **EXCLUDED** pending written IGNCA permission.
  - Verified PD/CC0 human Odia *Bhagavad Gita* translation is **MISSING** (uses Odia script transliteration + optional labeled AI).

---

## 3. Quick Start & Mandatory Continuous Documentation Protocol

### Progressive Context Loading (Token Efficiency)
Do **not** read every documentation file upfront. Start by reading only:
1. `AGENTS.md` (this file)
2. [`docs/PROJECT_STATUS.md`](docs/PROJECT_STATUS.md)
3. [`docs/HANDOVER.md`](docs/HANDOVER.md)

Then load task-specific documentation as needed (see Section 9).

### Before Starting Any Development Task
Every AI coding agent **must**:
1. Read `AGENTS.md`, `docs/PROJECT_STATUS.md`, and `docs/HANDOVER.md`.
2. Read documentation relevant to the requested task.
3. Inspect `git status` and `git diff` to identify uncommitted changes.
4. Inspect the actual source code in the relevant modules before making assumptions.
5. Verify dependencies, routes, and architectural constraints against code.

### During Development
1. Follow existing Clean MVVM + UDF conventions and module boundaries.
2. Preserve unrelated user changes; never revert or overwrite work you did not touch.
3. Keep `DesignStyle`, `NavigationBarStyle`, `AppearanceMode`, and `amoledDarkEnabled` decoupled.
4. Track newly discovered bugs, technical debt, or architectural decisions as you go.

### After Completing Any Development Task
Before reporting a task complete, update **only the relevant** documents:
1. Relevant feature doc under [`docs/features/`](docs/features/).
2. [`docs/PROJECT_STATUS.md`](docs/PROJECT_STATUS.md) and [`docs/FEATURE_STATUS.md`](docs/FEATURE_STATUS.md) if implementation or verification status changed.
3. [`docs/HANDOVER.md`](docs/HANDOVER.md) with the latest commit, modified files, build/test results, and next actions.
4. [`docs/KNOWN_ISSUES.md`](docs/KNOWN_ISSUES.md) / [`docs/TECHNICAL_DEBT.md`](docs/TECHNICAL_DEBT.md) if issues were discovered or resolved.
5. [`docs/adr/`](docs/adr/) and [`docs/DECISION_LOG.md`](docs/DECISION_LOG.md) for significant new architectural decisions.
6. [`CHANGELOG.md`](CHANGELOG.md) for meaningful user-facing or technical changes.
7. Never claim tests or builds passed unless you ran them after your final edit and observed them pass.

---

## 4. Technology Stack (Authoritative Versions)

Authoritative version definitions live in [`gradle/libs.versions.toml`](gradle/libs.versions.toml), [`gradle/wrapper/gradle-wrapper.properties`](gradle/wrapper/gradle-wrapper.properties), and [`build-logic/convention/src/main/kotlin/com/vedic/app/buildlogic/VedicBuildPlugins.kt`](build-logic/convention/src/main/kotlin/com/vedic/app/buildlogic/VedicBuildPlugins.kt).

- **Build & Language:** Gradle `9.3.1`, AGP `9.1.1` (built-in Kotlin; never apply `org.jetbrains.kotlin.android`), Kotlin `2.4.21`, KSP `2.3.12`, JDK `17`/`21` (`JavaVersion.VERSION_17` bytecode target, CI uses Temurin JDK 21).
- **UI & Design:** Jetpack Compose `1.13.0`, Material 3 `1.5.0`, Material 3 Adaptive `1.3.0`, Navigation 3 `1.2.1`, Liquid Glass `io.github.kyant0:backdrop:2.0.1` + `kyant0:shapes:1.2.1`, Frosted Glass `dev.chrisbanes.haze:haze-*:2.1.0`, Coil `3.6.3`, Glance `1.2.0`.
- **Architecture & Data:** Hilt `2.60.1`, Room `2.8.5` (with FTS5/FTS4), DataStore `1.3.0` + `datastore-tink` + `tink-android:1.24.0`, WorkManager `2.12.0`, Paging `3.5.3`, Biometric `1.4.0`.
- **Networking, Audio & AI:** OkHttp `5.5.1`, Retrofit `3.0.0`, Kotlinx Serialization `1.13.0`, Media3 `1.11.1`, LiteRT-LM `0.18.0`.
- **Quality & Release:** JUnit `4.13.2`, Truth `1.4.4`, MockK `1.14.9`, Turbine `1.2.1`, Robolectric `4.18.1`, Roborazzi `1.80.0`, Detekt `1.23.8`, Spotless `8.12.0`, LeakCanary `2.14`, AboutLibraries `15.3.0`, CycloneDX `3.6.1`.

---

## 5. Architecture Overview

Vedic uses a **27-module Clean MVVM + Unidirectional Data Flow (UDF)** architecture (`settings.gradle.kts`):

```mermaid
flowchart TD
    App[":app (Shell, DI, MainActivity, NavDisplay)"] --> Features[":feature:* (home, library, reader, search, notes, settings, ai, learning, research-browser, widgets)"]
    Features --> CoreUI[":core:ui & :core:designsystem & :core:navigation"]
    Features --> Data[":data:scripture, :data:notes, :data:learning"]
    Features --> CoreAI[":core:ai, :core:rag, :core:audio, :core:artwork"]
    Data --> CoreDB[":core:database (VedicCorpusDatabase + VedicUserDatabase)"]
    Data --> CoreDS[":core:datastore (Settings + Tink EncryptedCredentialStore)"]
    CoreAI --> CoreNet[":core:network (Local-Only & Redacting OkHttp)"]
    CoreAI --> CoreRAG[":core:rag (CitationValidator + PromptInjectionGuard)"]
    CoreDB --> CoreModel[":core:model & :core:common & :core:security"]
    CoreDS --> CoreSec[":core:security (TinkAeadProvider, SafeZipValidator, RedactingLogger)"]
```

- **Module Boundaries & Dependency Direction:** `:app` wires everything; `:feature:*` depends on `:core:*` and `:data:*`, never on sibling `:feature:*` modules; `:data:*` mediates Room/DataStore/files; `:core:model` has zero Android UI dependencies.
- **Dual Room Databases:** `VedicCorpusDatabase` (read-only/pack-synced scripture corpus `vedic_corpus.db`, v1) and `VedicUserDatabase` (user notes, progress, AI history, vocabulary `vedic_user.db`, v3 with non-destructive `MIGRATION_1_2` and `MIGRATION_2_3`).
- **Navigation 3:** `VedicNavigator` (`@ActivityRetainedScoped`) owns independent per-tab `SnapshotStateList<NavKey>` back stacks (`Home`, `Library`, `Study`, `Notes`, `Ai`, plus optional `Browser` toggled via `Settings → Design & Navigation`) with unified `SearchRoute` & `SettingsRoute` header actions and "exit through Home" back behavior.
- **Theme & Glass Rendering:** `VedicTheme` resolves `ColorScheme` (`VedicPalettes`) + `VedicGlassSurfacePalette` + `VedicRenderCapabilities` (API/hardware/RAM guards) + acyclic `LocalVedicAmbientBackdrop`/`LocalVedicLayerBackdrop` and `HazeState` pairs so glass chrome never triggers cyclic `RenderNode` recursion.

Full details: [`ARCHITECTURE.md`](ARCHITECTURE.md), [`docs/CODEBASE_MAP.md`](docs/CODEBASE_MAP.md), [`docs/NAVIGATION_ARCHITECTURE.md`](docs/NAVIGATION_ARCHITECTURE.md), [`docs/THEME_ARCHITECTURE.md`](docs/THEME_ARCHITECTURE.md).

---

## 6. Repository Map & Important Entry Points

| Role | Exact File Path |
| --- | --- |
| **Application Initialization** | `app/src/main/kotlin/com/vedic/app/VedicApplication.kt` |
| **MainActivity & Biometric/FLAG_SECURE** | `app/src/main/kotlin/com/vedic/app/MainActivity.kt` |
| **App Shell State (ViewModel)** | `app/src/main/kotlin/com/vedic/app/MainViewModel.kt` |
| **Root Compose Shell & NavDisplay** | `app/src/main/kotlin/com/vedic/app/ui/VedicAppShell.kt` |
| **Navigation Routes & Navigator** | `core/navigation/src/main/kotlin/com/vedic/app/core/navigation/VedicRoutes.kt`, `VedicNavigator.kt` |
| **Home Screen** | `feature/home/src/main/kotlin/com/vedic/app/feature/home/HomeScreen.kt`, `HomeViewModel.kt` |
| **Scripture Library & Details** | `feature/library/src/main/kotlin/com/vedic/app/feature/library/LibraryScreen.kt`, `LibraryViewModel.kt` |
| **Scripture Reader (13 Modes)** | `feature/reader/src/main/kotlin/com/vedic/app/feature/reader/ReaderScreen.kt`, `ReaderViewModel.kt` |
| **Notes, Bookmarks & Graph** | `feature/notes/src/main/kotlin/com/vedic/app/feature/notes/NotesHomeScreen.kt`, `NoteEditorScreen.kt`, `KnowledgeGraphCanvas.kt` |
| **Search** | `feature/search/src/main/kotlin/com/vedic/app/feature/search/SearchScreen.kt`, `SearchViewModel.kt` |
| **AI Chat & Providers** | `feature/ai/src/main/kotlin/com/vedic/app/feature/ai/AiScreen.kt`, `AiChatViewModel.kt`, `core/ai/.../VedicAiOrchestrator.kt` |
| **Research Browser (Native Eddy `0.6.45-beta`)** | `feature/research-browser/src/main/java/com/vedic/app/feature/researchbrowser/integration/VedicResearchBrowserScreen.kt`, `VedicBrowserSettingsScreen.kt`, `EddyRuntimeHost.kt`, `EddyAppearanceAdapter.kt`; `app/eddy/browser/browser/BrowserTab.kt`, `BrowserScreen.kt`, `WebViewFactory.kt`, `BrowserViewModel.kt` |
| **Settings (Dashboard + 14 Screens)** | `feature/settings/src/main/kotlin/com/vedic/app/feature/settings/SettingsDashboardScreen.kt`, `SettingsCategory.kt`, `SettingsViewModel.kt` |
| **Theme Resolver & Palettes** | `core/designsystem/src/main/kotlin/com/vedic/app/core/designsystem/VedicTheme.kt`, `VedicPalettes.kt` |
| **Render Capabilities & Fallbacks** | `core/designsystem/src/main/kotlin/com/vedic/app/core/designsystem/VedicRenderCapabilities.kt` |
| **Classic & Modern Navigation Bars** | `core/ui/src/main/kotlin/com/vedic/app/core/ui/VedicNavigationChrome.kt` |
| **Glass & M3E Surface Cards** | `core/ui/src/main/kotlin/com/vedic/app/core/ui/VedicSurfaceComponents.kt` |
| **Appearance & App Preferences** | `core/datastore/src/main/kotlin/com/vedic/app/core/datastore/VedicSettingsStore.kt`, `core/model/.../PersonalizationModels.kt` |
| **Database Initialization & Migrations** | `core/database/src/main/kotlin/com/vedic/app/core/database/VedicDatabases.kt` |
| **Dependency Injection Modules** | `core/database/.../VedicDatabases.kt`, `data/scripture/.../ScriptureDataModule.kt`, `data/notes/.../NotesDataModule.kt` |
| **Security & Encryption** | `core/security/src/main/kotlin/com/vedic/app/core/security/TinkAeadProvider.kt`, `SafeZipValidator.kt`, `RedactingLogger.kt`, `core/datastore/.../EncryptedCredentialStore.kt` |
| **Background Workers** | `data/scripture/src/main/kotlin/com/vedic/app/data/scripture/PackDownloadWorker.kt`, `feature/widgets/src/main/kotlin/com/vedic/app/feature/widgets/DailyVerseReminderWorker.kt` |

Complete module-by-module map: [`docs/CODEBASE_MAP.md`](docs/CODEBASE_MAP.md).

---

## 7. Mandatory Development Rules

1. **Native Kotlin & Jetpack Compose Only:** Never build primary UI inside WebViews. Follow `.agents/skills/m3e/SKILL.md` (if available) and existing `MaterialExpressiveTheme` / `VedicSurfaceCard` / `VedicNavigationChrome` patterns.
2. **AGP 9 & Toolchain Rules:** Never apply `org.jetbrains.kotlin.android` or `android.disallowKotlinSourceSets=false`. Use KSP (never `kapt`). Use `androidx.datastore:datastore-tink` + `TinkAeadProvider`, never deprecated `EncryptedSharedPreferences`.
3. **Preserve Conventions & Reuse Components:** Reuse `:core:ui`, `:core:designsystem`, `:core:security`, and `:data:*` abstractions before adding new ones or new dependencies.
4. **Database Safety:** Never introduce destructive migrations (`fallbackToDestructiveMigration` is prohibited on `VedicUserDatabase`). Export Room schemas (`exportSchema = true`) and write migration tests.
5. **Scripture & Content Integrity:** Never fabricate Sanskrit verses, translations, commentaries, or references. Never strip Vedic accents (`U+0951`, `U+0952`, `U+1CD0–U+1CFF`) or meaningful dandas. Never copy GPL-3.0 code (`BhagavadGitaApp`) or ship `vedicheritage.gov.in` scrapes without permission. Always distinguish `VERIFIED_PUBLISHED_COMMENTARY`, `EDITORIAL`, `SCHOLAR_REVIEWED`, `AI_GENERATED`, and `USER_CREATED`.
6. **Security & AI Integrity:** Never log, export, or commit API keys, secrets, signing passwords, or private notes. Delimit retrieved scripture/notes in RAG prompts (`PromptInjectionGuard`) and validate every AI citation (`CitationValidator`) against `vedic_corpus.db`.
7. **Honest Verification & Git Hygiene:** Never mark a feature verified or claim tests passed without running them after your final edit. Never overwrite unrelated uncommitted changes or remove existing functionality without authorization.

---

## 8. Build, Test & Verification Commands

Full setup, Android Studio, emulator, Logcat, and troubleshooting guide: [`docs/BUILD_AND_SETUP.md`](docs/BUILD_AND_SETUP.md) and [`docs/TROUBLESHOOTING.md`](docs/TROUBLESHOOTING.md).

**Windows PowerShell:**
```powershell
.\gradlew.bat :app:assembleDebug
.\gradlew.bat testDebugUnitTest :core:model:test :core:localisation:test
.\gradlew.bat :app:verifyRoborazziDebug
.\gradlew.bat detekt :app:lintDebug
.\gradlew.bat :app:assembleRelease :app:bundleRelease
python tools/security_scan.py
pytest tools/data-pipeline/tests
```

**macOS / Linux:**
```bash
./gradlew :app:assembleDebug
./gradlew testDebugUnitTest :core:model:test :core:localisation:test
./gradlew :app:verifyRoborazziDebug
./gradlew detekt :app:lintDebug
./gradlew :app:assembleRelease :app:bundleRelease
python3 tools/security_scan.py
pytest tools/data-pipeline/tests
```

---

## 9. Documentation Index & Task Routing

Master index: [`docs/INDEX.md`](docs/INDEX.md).

| Task Type | Load These Documents |
| --- | --- |
| **Any Task (Always First)** | `AGENTS.md` -> [`docs/PROJECT_STATUS.md`](docs/PROJECT_STATUS.md) -> [`docs/HANDOVER.md`](docs/HANDOVER.md) |
| **UI, Themes, Glass, Nav Bar** | [`DESIGN_SYSTEM.md`](DESIGN_SYSTEM.md), [`docs/THEME_ARCHITECTURE.md`](docs/THEME_ARCHITECTURE.md), [`docs/NAVIGATION_ARCHITECTURE.md`](docs/NAVIGATION_ARCHITECTURE.md) |
| **AI, RAG, Local Models** | [`AI_ARCHITECTURE.md`](AI_ARCHITECTURE.md), [`RAG_ARCHITECTURE.md`](RAG_ARCHITECTURE.md), [`LOCAL_AI_GUIDE.md`](LOCAL_AI_GUIDE.md) |
| **Database & Scripture Corpus** | [`DATABASE_SCHEMA.md`](DATABASE_SCHEMA.md), [`SCRIPTURE_DATA_SCHEMA.md`](SCRIPTURE_DATA_SCHEMA.md), [`SCRIPTURE_CATALOG.md`](SCRIPTURE_CATALOG.md), [`DATA_SOURCES.md`](DATA_SOURCES.md), [`CONTENT_LICENSES.md`](CONTENT_LICENSES.md) |
| **Security & Privacy** | [`SECURITY.md`](SECURITY.md), [`THREAT_MODEL.md`](THREAT_MODEL.md), [`PRIVACY_POLICY.md`](PRIVACY_POLICY.md) |
| **Build, Tests, Bugs, Debt** | [`docs/BUILD_AND_SETUP.md`](docs/BUILD_AND_SETUP.md), [`TEST_PLAN.md`](TEST_PLAN.md), [`docs/KNOWN_ISSUES.md`](docs/KNOWN_ISSUES.md), [`docs/TECHNICAL_DEBT.md`](docs/TECHNICAL_DEBT.md), [`docs/TROUBLESHOOTING.md`](docs/TROUBLESHOOTING.md) |
| **Research Browser (Eddy)** | [`docs/browser/BROWSER_ARCHITECTURE.md`](docs/browser/BROWSER_ARCHITECTURE.md), [`docs/browser/EDDY_INTEGRATION.md`](docs/browser/EDDY_INTEGRATION.md), [`docs/browser/BROWSER_SETTINGS.md`](docs/browser/BROWSER_SETTINGS.md), [`docs/browser/APPEARANCE_INTEGRATION.md`](docs/browser/APPEARANCE_INTEGRATION.md), [`docs/browser/UPSTREAM_TRACKING.md`](docs/browser/UPSTREAM_TRACKING.md) |
| **Feature Deep Dives & ADRs** | [`docs/features/`](docs/features/), [`docs/adr/`](docs/adr/), [`docs/DECISION_LOG.md`](docs/DECISION_LOG.md), [`docs/EXTERNAL_REFERENCES.md`](docs/EXTERNAL_REFERENCES.md) |
