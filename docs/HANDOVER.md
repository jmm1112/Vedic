# AI Agent Handover — Vedic

**Last Updated:** 2026-12-07  
**Version:** `0.2.0-alpha` (`versionCode = 2`)  

---

## 1. Current Development Objective

Completed the **7-Part Craftsmanship Upgrade**: 100% User-Configured AI (with NVIDIA NIM + Live Active Model Dropdown), `Match App Theme` default reading surface, Fixed Library Filter + Categorized Filter Popup, Redesigned AI Providers & Model Selection UI, Full Google Keep-Style Notes (`VedicUserDatabase` v4), and Dynamic App Logo synced to selected App Icon.

---

## 2. Most Recent Completed Work (`v0.2.0-alpha`)

1. **100% User-Based AI + NVIDIA AI (NIM) + Live Active Model Dropdown (2026-12-07):**
   - Removed built-in `FIREBASE_GEMINI` provider and `FirebaseGeminiAiService.kt` (`firebase-ai` removed from `:core:ai`). Both Vedic AI Chat and native in-Reader auto-explanations & translations now run strictly through the user's configured AI provider (BYOK Cloud API, NVIDIA NIM, Local Ollama/`llama.cpp`, or On-Device LiteRT-LM).
   - Added `AiProviderKind.NVIDIA` (`https://integrate.nvidia.com/v1`, `meta/llama-3.3-70b-instruct`), `AiRepository.discoverModelsWithKey(...)`, and redesigned provider/API-key/live-model selectors in both `SettingsAiScreen` and in-chat `AiQuickProviderSheet` (tappable from Vedic AI header).
2. **Default Reading Surface = "Match App Theme" & Fixed Library Filter Popup (2026-12-07):**
   - Changed default `ReadingSurfaceTheme` to `MATCH_APP` in `UserThemeConfig`, `ReaderScreen`, and `ReaderSettingsSheet`.
   - Fixed Library category/sort dual-selection bug in `LibraryViewModel` & `LibraryScreen` and replaced the flat mixed chip bar with a dedicated Filter icon button (`Tune`) with M3 `BadgedBox` count opening a categorized dropdown popup (`SORT BY`, `COLLECTION`, `TRADITION / CATEGORY`) plus removable active filter pills.
3. **Google Keep-Style Vedic Notes (`VedicUserDatabase` v4) & Dynamic App Logo Sync (2026-12-07):**
   - Added `color_token` to `NoteEntity` via non-destructive `VedicUserMigrations.MIGRATION_3_4` (verified 1→2→3→4 in `VedicUserMigrationTest`), `KeepNoteColorsAndChecklists.kt`, `KeepNoteCard.kt`, Keep-style 2-column staggered masonry grid / list toggle, `PINNED`/`OTHERS` sections, interactive card & editor checklists, long-press multi-select batch toolbar, quick checklist FAB, and Keep full-bleed tinted editor with bottom action bar.
   - Created `VedicDynamicAppLogo` (`:core:ui`) dynamically rendering the active adaptive launcher icon from `LocalVedicThemeConfig.current.selectedAppIcon` across `VedicOmHeroCard`, `HomeScreen` header, and `AiScreen` header, welcome canvas, and assistant avatars.

---

## 3. Build & Test Status (`v0.2.0-alpha`, Observed After Final Edit)

| Check | Result | Notes |
| --- | --- | --- |
| `compile_applet` (`:app:assembleDebug`) | **Passed** | All 26 modules compiled cleanly into `app-debug.apk` |
| `gradle :core:model:test :core:database:testDebugUnitTest :core:ai:testDebugUnitTest :data:notes:testDebugUnitTest :feature:library:testDebugUnitTest :feature:notes:testDebugUnitTest :feature:ai:testDebugUnitTest :feature:reader:testDebugUnitTest :feature:settings:testDebugUnitTest :app:testDebugUnitTest --max-workers=2` | **Passed** | All JVM and Robolectric tests passed (`BUILD SUCCESSFUL`), including `VedicUserMigrationTest` (v1→v2→v3→v4), `AiStreamsAndOrchestratorTest` (NVIDIA NIM + user-provider orchestrator), `AiChatViewModelTest`, `OfflineNotesRepositoryTest`, `LibraryFilterTest`, `SettingsViewModelTest`, and `CorpusAssetIntegrationTest` |

---

## 4. Known Limitations & Pending Verification

- **Bundled Corpus Assets:** `app/src/main/assets/vedic_corpus.db` (701 Bhagavad Gita passages) AND all `21` `.vpack` archives are bundled and verified in `app/src/main/assets/`.
- **Emulator / Physical Device Verification:** No ADB/emulator is available inside the cloud build container; live Firebase AI Logic network responses, native Reader auto-enrichment, and the redesigned AI Chat UI should be verified on an emulator or physical device.
- **Roborazzi Baselines:** Visual snapshot baselines (`:app:recordRoborazziDebug` / `:app:verifyRoborazziDebug`) should be refreshed on a workstation to reflect the redesigned AI Chat & Reader UI.
- **Git Status:** No `git commit` or `git push` was performed without explicit user authorization.
