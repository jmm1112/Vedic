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
