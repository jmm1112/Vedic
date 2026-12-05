# Test Plan & Quality Assurance Strategy — Vedic

## 1. Automated Verification Stack

| Layer | Tooling | Scope |
| --- | --- | --- |
| Python Pipeline | `pytest`, `jsonschema` | Dataset parsing, UTF-8/BOM normalization, missing/duplicate verse detection, 700/701 recension handling, SHA-256 deterministic DB builds |
| Kotlin Unit Tests | `JUnit 4/5`, `MockK`, `Turbine`, `Coroutines Test` | ViewModels, `AnchorReconciler`, Indic transliteration, SM-2 flashcards, `CitationValidator`, prompt-injection sanitizer, Tink encryption, Zip-Slip guard |
| Database & Migrations | `Room Testing`, `Robolectric` | FTS4/FTS5 search accuracy, dual-DB isolation on pack upgrade, Room schema migration tests |
| Compose UI & Screenshots | `Compose UI Test`, `Roborazzi` + `Robolectric` | Reader layouts, theme switching, M3E vs Liquid Glass vs Frosted Glass vs AMOLED visual regression, 200% font scale |
| End-to-End Flows | `Maestro` + Android Emulator (`Medium_Phone_API_37.0` / `Pixel_10_Pro`) | Onboarding -> Reader -> Highlight/Note -> Search -> AI Citation jump |
| Static & Security Analysis | `Android Lint`, `Detekt`, `ktlint`/`Spotless`, `gitleaks`, `osv-scanner` | Zero errors/warnings in CI |

## 2. Critical Test Matrix (Must Pass Before Release)

1. **Scripture & Multilingual Rendering:** Sanskrit Vedic accent marks (`U+0951`/`U+0952`), Odia conjunct characters & vowel signs (`NotoSansOriya`), Hindi, transliteration vs translation separation.
2. **Annotation & Notes Durability:** Highlight persistence across process death/rotation; `AnchorReconciler` exact & fallback matching when corpus pack updates; bidirectional note backlinks; autosave & version history; password-protected backup import/export & Zip-Slip rejection.
3. **AI & RAG Integrity:** Provider auth error/429 handling, streaming cancellation, `CitationValidator` rejecting invented references, prompt-injection defense, Local-Only Privacy Mode blocking outbound cloud calls.
4. **Resilience & Personalisation:** Theme/style switching without losing draft/scroll, icon alias switching without duplicate icons, predictive back navigation, edge-to-edge insets, low-storage & network-loss download recovery.

## 3. Execution Status
- **Phases 2–13 Verified (Latest Broad Gate Pass):**
  - **Unit & Robolectric Suites (`testDebugUnitTest`):** `77` tests across `42` JUnit XML suites (`0` failures, `0` errors, `0` skipped), including `DesignSystemMatrixContrastTest` (`432`-combination WCAG matrix), `ThemeConfigMigrationTest`, `AccessibilityAndScalingTest` (200% `fontScale`), `SettingsViewModelTest`, `AppIconManagerTest`, `LocalisationResourcesTest`, `CorpusPerformanceTest` (`< 50 ms` FTS4), `ContentPackInstallerTest`, and `CorpusAssetIntegrationTest`.
  - **Roborazzi Visual Matrix (`:app:verifyRoborazziDebug`):** `8/8` snapshot baselines passing across Material 3 Expressive, Liquid Glass, Frosted Glass, Classic 5-tab `NavigationBar`, Modern Floating Pill, Dark, and `#000000` AMOLED Dark.
  - **Python Corpus Pipeline (`pytest`):** `10/10` expansion/ingestion tests passing.
  - **Static & Security Checks:** `detekt` (`0` findings), `:app:lintDebug` (`0` errors), and `tools/security_scan.py` (`269` source/config files passed cleanly).
  - **Live API 37 Emulator Walkthrough (`Medium_Phone_API_37.0`):** `final_walk.py` verified Home gear icon -> searchable Settings dashboard -> Design & Navigation (`M3E`, `Frosted Glass`, `Liquid Glass`, `Modern Navigation Bar` toggle) -> App Icon grid -> Appearance (`Dark` + `AMOLED Dark` + palettes) -> Home `Liquid Glass` / `Frosted Glass` Modern Floating Pill scroll-to-hide/reveal with `0` crashes and `0` ANRs.
