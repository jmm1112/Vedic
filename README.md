# Vedic — Ancient Wisdom. Modern Understanding.

Vedic is a native Android Hindu scriptures, Sanskrit learning, personal knowledge management, and scripture-grounded AI research platform built with Kotlin, Jetpack Compose, Material 3 Expressive, Liquid Glass (`backdrop`), and Frosted Glass (`haze`).

- **Package ID:** `com.vedic.app` (`v0.1.0-alpha`, `versionCode 1`)
- **SDK Levels:** Minimum Android 8.0 (`API 26`) · Target `API 36` · Compile `API 37.1`
- **Architecture:** 26-module Clean MVVM + Unidirectional Data Flow, offline-first dual Room databases (`vedic_corpus.db` + `vedic_user.db`), Navigation 3, Hilt `2.60.1`, KSP, AGP `9.5.3`, R8 Full Mode
- **Project Status:** Phases 1–13 Verified (`77` automated unit/Robolectric tests across `42` suites, `10/10` Python pipeline tests, `8/8` Roborazzi baselines, `detekt` 0 issues, `:app:lintDebug` pass, live API 37 emulator verification with `0` crashes/`0` ANRs, R8 Release APK `69,287,492` B & Phase 12 AAB/CycloneDX SBOM). See [FEATURE_STATUS.md](docs/FEATURE_STATUS.md) and [PRODUCTION_READINESS.md](PRODUCTION_READINESS.md).

## Key Capabilities

1. **Extensible Scripture Library & Immersive Reader** — Multi-hierarchy scripture engine (`Kanda -> Sarga -> Shloka`, `Mandala -> Sukta -> Mantra`, `Parva -> Adhyaya -> Shloka`, `Kanda -> Doha -> Chaupai`, `Chapter -> Verse`) with customizable verse sections, reading modes, typography, and real progress tracking.
2. **First-Class Multilingual & Odia Support** — Independent UI, original script, primary/secondary translations, explanation, AI response, and audio languages, prioritizing Sanskrit, English, Odia (`Noto Sans Oriya` / `Noto Serif Oriya`), and Hindi, plus 10+ Indic script transliterations.
3. **Interactive Sanskrit Learning** — Word-level sheet with transliteration, dictionary meanings, grammar/sandhi metadata (clearly separating curated linguistic data from inferred analysis), personal vocabulary bank, and SM-2 spaced-repetition flashcards.
4. **Vedic Notes (Connected Personal Knowledge)** — Source-anchored highlights, bookmarks, and rich Markdown notes bound to stable `PassageUrn` + W3C-style text quotes + SHA-256 content checksums, bidirectional backlinks, nested notebooks, and encrypted backup/restore.
5. **Vedic AI & Scripture-Grounded RAG** — Modular cloud BYOK (Keystore + Tink AEAD), local LAN servers (Ollama / `llama.cpp`), and optional on-device inference via LiteRT-LM (`0.18.0`), backed by hybrid offline FTS + citation verification that rejects fabricated verse IDs.
6. **Three Interchangeable Design Engines & Decoupled Navigation Bar** — Material 3 Expressive (`material3:1.5.0`), Apple-inspired Liquid Glass (`io.github.kyant0:backdrop:2.0.1`), and Frosted Glass (`dev.chrisbanes.haze:2.1.0`), paired independently with `Classic` docked 5-tab bar or `Modern` Liquid Glide floating pill (`label-beside-selected-icon`, horizontal scrub-to-switch, scroll-to-hide), plus `Light`/`Dark`/`Follow System` + independent `AMOLED Dark`, 12 contrast-verified palettes, selectable adaptive launcher icons, and categorized 13-screen `Settings`.
7. **Contextual Artwork & Media3 Audio** — Attribution-tracked open-access/PD artwork with reduced-motion fallbacks, plus Media3 playback distinguishing authentic human recitation from synthetic TTS.

## Documentation Index

- **Engineering & Product:** [AGENTS.md](AGENTS.md) · [PRD.md](PRD.md) · [ARCHITECTURE.md](ARCHITECTURE.md) · [DESIGN_SYSTEM.md](DESIGN_SYSTEM.md) · [IMPLEMENTATION_PLAN.md](IMPLEMENTATION_PLAN.md) · [Feature Status](docs/FEATURE_STATUS.md)
- **Data & Provenance:** [DATABASE_SCHEMA.md](DATABASE_SCHEMA.md) · [SCRIPTURE_DATA_SCHEMA.md](SCRIPTURE_DATA_SCHEMA.md) · [SCRIPTURE_CATALOG.md](SCRIPTURE_CATALOG.md) · [DATA_SOURCES.md](DATA_SOURCES.md) · [CONTENT_LICENSES.md](CONTENT_LICENSES.md) · [CONTENT_VALIDATION_REPORT.md](CONTENT_VALIDATION_REPORT.md) · [TRANSLATION_COVERAGE.md](TRANSLATION_COVERAGE.md)
- **AI & RAG:** [AI_ARCHITECTURE.md](AI_ARCHITECTURE.md) · [RAG_ARCHITECTURE.md](RAG_ARCHITECTURE.md) · [LOCAL_AI_GUIDE.md](LOCAL_AI_GUIDE.md)
- **Security & Privacy:** [SECURITY.md](SECURITY.md) · [THREAT_MODEL.md](THREAT_MODEL.md) · [PRIVACY_POLICY.md](PRIVACY_POLICY.md)
- **Quality & Release:** [TEST_PLAN.md](TEST_PLAN.md) · [PERFORMANCE_REPORT.md](PERFORMANCE_REPORT.md) · [ACCESSIBILITY_REPORT.md](ACCESSIBILITY_REPORT.md) · [PRODUCTION_READINESS.md](PRODUCTION_READINESS.md) · [RELEASE_CHECKLIST.md](RELEASE_CHECKLIST.md) · [CHANGELOG.md](CHANGELOG.md) · [RELEASE_NOTES.md](RELEASE_NOTES.md)
