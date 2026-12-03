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
- **Phase 1 Status:** Test plan defined; automated test execution begins in Phase 2 (`./gradlew testDebugUnitTest`) and Phase 3 (`pytest`).
