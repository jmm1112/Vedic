# Project Status — Vedic

**Last Verified:** 2026-12-05 (commit `4d2fd2d`)  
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
- **Working:** 26-module Clean MVVM + UDF setup, AGP `9.5.3` built-in Kotlin, Hilt `2.60.1` + KSP `2.3.12`, Navigation 3 `1.2.1`, dual Room DBs, AboutLibraries `15.3.0`, CycloneDX `3.6.1` SBOM (`874` components), R8 Full Mode release APK (`69,287,492` B post-Phase 13) & Phase 12 AAB (`69,081,454` B).
- **Missing / Limitations:** Release APK/AAB are currently unsigned (`app-release-unsigned.apk`); Play Store signing keystore is intentionally excluded from VCS.
- **Testing:** `detekt` (`0` issues), `:app:lintDebug` (`0` errors), `testDebugUnitTest` (`42` suites / `77` tests), `tools/security_scan.py` (`269` files clean).
- **Next Steps:** Configure local release signing keystore (never committed) when preparing Play Store distribution.

### 2. Scripture Corpus & Expansion Packs
- **Status:** `IMPLEMENTED AND VERIFIED` (Starter Gita + 7 packs) / `BLOCKED` (IGNCA Vedas & Narasaraopet Hora Sastra)
- **Modules:** `:core:database`, `:data:scripture`, `tools/data-pipeline`
- **Key Files:** `core/database/.../VedicDatabases.kt`, `data/scripture/.../OfflineScriptureRepository.kt`, `ContentPackInstaller.kt`, `PackDownloadWorker.kt`
- **Working:** Bundled *Bhagavad Gita* (`701` passages, `1,402` PD translations, `13` classical commentators + Sivananda) in `vedic_corpus.db`; `7` verified `.vpack` expansion packs (`63,379` passages) with SHA-256 verification, `SafeZipValidator`, WorkManager download, SAF import, and transactional Room FTS sync.
- **Missing / Blocked:** `vedicheritage.gov.in` Rigveda/Yajurveda/Atharvaveda scrapes are **BLOCKED** pending written IGNCA permission; *Narasaraopet Hora Sastra* is **BLOCKED** (not a verified classical treatise).
- **Testing:** `pytest tools/data-pipeline/tests` (`10/10`), `ContentPackInstallerTest`, `CorpusAssetIntegrationTest`, `CorpusPerformanceTest` (`< 50 ms` FTS).
- **Next Steps:** Source public-domain/CC-licensed Rigveda, Yajurveda, and Atharvaveda editions from non-restricted scholarly sources (e.g. GRETIL/Wikisource after per-file license check).

### 3. Home, Library, 13-Mode Reader & FTS Search
- **Status:** `IMPLEMENTED AND VERIFIED`
- **Modules:** `:feature:home`, `:feature:library`, `:feature:reader`, `:feature:search`, `:data:scripture`
- **Key Files:** `HomeScreen.kt`, `LibraryScreen.kt`, `ReaderScreen.kt`, `ReaderViewModel.kt`, `SearchScreen.kt`, `FtsQueryBuilder.kt`
- **Working:** Multi-hierarchy navigation (`Kanda -> Sarga -> Shloka`, `Mandala -> Sukta -> Mantra`, `Parva -> Adhyaya -> Shloka`, `Kanda -> Doha -> Chaupai`, `Chapter -> Verse`), 13 reading modes, 16 verse section toggles, dwell-verified reading progress, FTS5 search with suggestions, and Home Settings gear button.
- **Testing:** `HomeModelsContractTest`, `LibraryFilterTest`, `ReaderPreferencesTest`, `SearchSuggestionsTest`, `FtsQueryBuilderTest`, `OfflineScriptureRepositoryTest`, live API 37 emulator walkthrough.

### 4. Multilingual Support, Odia & Sanskrit Learning
- **Status:** `IMPLEMENTED AND VERIFIED` (UI, Transliteration, Learning) / `PARTIALLY IMPLEMENTED` (Human Odia Gita Translation)
- **Modules:** `:core:localisation`, `:data:learning`, `:feature:learning`, `:app` (`values`, `values-hi`, `values-or`)
- **Key Files:** `IndicTransliterator.kt`, `AppLocaleController.kt`, `SanskritGrammarAnalyzer.kt`, `Sm2Scheduler.kt`, `LearningScreen.kt`
- **Working:** 11-script Indic transliterator (`Devanagari`, `IAST`, `ISO-15919`, `Odia`, `Bengali`, `Gujarati`, `Telugu`, `Kannada`, `Malayalam`, `Tamil`, `Gurmukhi`), 7-way independent language preferences, runtime locale switcher, `values-hi` & `values-or` UI strings, word breakdown sheet with `CURATED_LEXICON` vs `HEURISTIC_MORPHOLOGY` provenance, SM-2 flashcards, 3 reading plans.
- **Missing / Limitations:** Verified PD/CC0 human Odia *Bhagavad Gita* translation is `0%` (app uses Odia script transliteration + optional labeled AI; *Odia Bhagabata* `52,900` passages is available via `.vpack`).
- **Testing:** `IndicTransliteratorTest`, `LocalisationResourcesTest`, `Sm2AndGrammarTest`, `LearningViewModelTest`.

### 5. Vedic Notes & Personal Knowledge Management (PKM)
- **Status:** `IMPLEMENTED AND VERIFIED`
- **Modules:** `:data:notes`, `:feature:notes`, `:core:database`
- **Key Files:** `OfflineNotesRepository.kt`, `AnchorReconciler.kt`, `MarkdownWikiLinkParser.kt`, `NotesBackupSerializer.kt`, `NotesHomeScreen.kt`, `NoteEditorScreen.kt`, `KnowledgeGraphCanvas.kt`
- **Working:** `PassageUrn` + W3C-style quote + SHA-256 anchored notes, highlights, bookmarks, nested notebooks, tags, `[[wiki-links]]`, interactive knowledge graph, note version history, and AES-256-GCM encrypted `.vbackup` export/import with `SafeZipValidator`.
- **Testing:** `AnchorReconcilerTest`, `NotesBackupSerializerTest`, `OfflineNotesRepositoryTest`, `NotesTabSectionTest`, `VedicUserMigrationTest`.

### 6. Vedic AI & Scripture-Grounded RAG
- **Status:** `IMPLEMENTED AND VERIFIED` (Architecture, Cloud BYOK, RAG, On-Device Wiring) / `IMPLEMENTED BUT NOT FULLY VERIFIED` (Live Hardware `.litertlm` Inference)
- **Modules:** `:core:network`, `:core:rag`, `:core:ai`, `:feature:ai`
- **Key Files:** `VedicAiOrchestrator.kt`, `AiProviders.kt`, `LiteRtLmLocalEngine.kt`, `ScriptureRagRetriever.kt`, `CitationValidator.kt`, `PromptInjectionGuard.kt`, `AiScreen.kt`
- **Working:** 16 AI study modes, OpenAI/Gemini/Claude/Ollama SSE & NDJSON streaming, Tink-encrypted BYOK API keys, Local-Only AI mode (`LocalOnlyNetworkBlockedException`), RAG over corpus + user notes with injection delimiters and strict corpus citation validation, LiteRT-LM `0.18.0` engine integration.
- **Missing / Limitations:** Cloud/LAN/on-device inference requires user-supplied API keys, local Ollama server, or downloaded `.litertlm` model file; on-device NPU/GPU inference was not benchmarked on physical hardware with a real `.litertlm` bundle.
- **Testing:** `AiStreamsAndOrchestratorTest`, `CitationValidatorAndGuardTest`, `ScriptureRagRetrieverTest`, `NetworkPrivacyPolicyTest`, `AiChatViewModelTest`.

### 7. Design System, Navigation Bars, Themes & Settings
- **Status:** `IMPLEMENTED AND VERIFIED`
- **Modules:** `:core:designsystem`, `:core:ui`, `:feature:settings`, `:app`
- **Key Files:** `VedicTheme.kt`, `VedicPalettes.kt`, `VedicRenderCapabilities.kt`, `VedicNavigationChrome.kt`, `VedicSurfaceComponents.kt`, `VedicAppShell.kt`, `SettingsDashboardScreen.kt`, `AppIconManager.kt`
- **Working:** Decoupled `DesignStyle` (`MATERIAL_EXPRESSIVE`, `LIQUID_GLASS`, `FROSTED_GLASS`) × `NavigationBarStyle` (`CLASSIC` 5-tab M3 `NavigationBar` / `MODERN` Liquid Glide floating pill with horizontal scrub & scroll-to-hide) × `AppearanceMode` × independent `AMOLED Dark`; 12 WCAG-AA contrast-verified palettes (`432` combinations); `VedicRenderCapabilities` hardware/API/RAM guards; acyclic glass backdrop fixing `SIGSEGV` crash & reducing `RenderTarget` memory from `83.52 MB` to `3.11 MB`; categorized 13-screen Settings + search; 10 adaptive launcher icons.
- **Testing:** `DesignSystemContrastTest`, `DesignSystemMatrixContrastTest`, `DesignSystemFallbackTest`, `ThemeConfigMigrationTest`, `ThemeMatrixScreenshotTest` (`8/8` Roborazzi), `AppIconManagerTest`, `SettingsViewModelTest`, live API 37 emulator walkthrough.

### 8. Security, Privacy, Artwork, Audio & Widgets
- **Status:** `IMPLEMENTED AND VERIFIED`
- **Modules:** `:core:security`, `:core:datastore`, `:core:artwork`, `:core:audio`, `:feature:widgets`
- **Key Files:** `TinkAeadProvider.kt`, `EncryptedCredentialStore.kt`, `SafeZipValidator.kt`, `RedactingLogger.kt`, `ArtworkCatalog.kt`, `VedicAudioController.kt`, `VedicMediaSessionService.kt`, `VedicGlanceWidgets.kt`, `DailyVerseReminderWorker.kt`
- **Working:** Hardware-backed Tink AEAD keystore, Biometric/`FLAG_SECURE` lock in `MainActivity`, zip-slip/bomb protection, secret redaction, 6 verified CC0/PD artworks + Konark mandala Canvas, Media3 `ExoPlayer` + TTS fallback (`SYNTHETIC_TTS` vs `AUTHENTIC_CHANT` badged), Glance Daily Verse & Streak widgets, WorkManager reminders.
- **Testing:** `SecurityPrimitivesTest`, `TinkAeadCryptoContractTest`, `ArtworkCatalogTest`, `AudioPolicyContractTest`, `WidgetContractTest`.
