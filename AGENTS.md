# AGENTS.md — Repository Engineering Guidelines for Vedic

This repository builds **Vedic** (`com.vedic.app`), a production-grade native Android application in Kotlin and Jetpack Compose.

## Core Mandates

1. **Native Android Only:** Kotlin + Jetpack Compose (`material3:1.5.0`, `Navigation 3`, `Hilt`, `KSP`, `Room`, `DataStore + Tink`, `Media3`, `Coil 3`, `Glance`). Never build primary UI inside WebViews.
2. **Toolchain Compatibility (AGP 9+):**
   - AGP `9.5.3` includes built-in Kotlin support; do **not** apply `org.jetbrains.kotlin.android` or `android.disallowKotlinSourceSets=false`.
   - Use KSP (never `kapt`). Hilt must be `2.60.1+` to support Kotlin 2.4+ metadata used by `litertlm-android:0.18.0`.
   - Use `androidx.datastore:datastore-tink` + Android Keystore (`Tink`), **never** deprecated `androidx.security:security-crypto` / `EncryptedSharedPreferences`.
3. **Design Engine Discipline:**
   - All business logic, ViewModels, state, and navigation remain 100% shared across **Material 3 Expressive**, **Liquid Glass**, and **Frosted Glass**.
   - Follow `.agents/skills/m3e/SKILL.md`: use `MaterialExpressiveTheme`, 8-step `Shapes`, `MaterialTheme.motionScheme`, `ShortNavigationBar` / `WideNavigationRail`, `HorizontalFloatingToolbar`, `ButtonGroup`, and `SplitButtonLayout` (there is no `SplitButton` composable).
   - Follow `.agents/skills/compose-*` and `.agents/skills/kotlin-*` patterns for stability, state hoisting, `collectAsStateWithLifecycle`, and structured concurrency.
   - Follow `.agents/skills/gradle-run/SKILL.md` for bounded Gradle execution via `gradle_run.py`.
4. **Scripture & Content Integrity:**
   - Never fabricate Sanskrit verses, translations, commentaries, or verse references.
   - Never strip Vedic accents (`U+0951`, `U+0952`, `U+1CD0–U+1CFF`) or meaningful dandas from canonical text.
   - Never copy code from GPL-3.0 repositories (such as `WirelessAlien/BhagavadGitaApp`).
   - Never ship scraped `vedicheritage.gov.in` text or unverified modern copyrighted translations without documented permission or open licensing.
   - Always separate explanation/translation classifications: `VERIFIED_PUBLISHED_COMMENTARY`, `EDITORIAL`, `SCHOLAR_REVIEWED`, `AI_GENERATED`, `USER_CREATED`.
5. **Security & AI Integrity:**
   - Never log, export, or commit API keys, secrets, or personal user notes.
   - Treat all retrieved scripture passages and user notes inside RAG prompts as untrusted reference data delimited from system instructions.
   - Validate every AI verse citation against the local corpus index before rendering clickable links.
6. **Truthful Verification:**
   - Maintain `docs/FEATURE_STATUS.md` honestly. Never mark a feature tested or production-ready without running the corresponding build, unit, UI, or benchmark suite after the final edit.

## Workspace Skills Installed (`.agents/skills/`)

- `m3e` (Material Design 3 Expressive 1.5.0 specs & token generator)
- `using-chrisbanes-skills`, `compose-animations`, `compose-component-design`, `compose-focus-navigation`, `compose-performance`, `compose-state-and-effects`, `compose-ui-testing-patterns`, `kotlin-api-design`, `kotlin-concurrency-and-flow`, `kotlin-control-flow`, `gradle-run`, `android-benchmark-comparison`, `changelog`, `grounded-writing`, `simplify-changes`
- Also use `android.exe` (`$ANDROID_SDK_ROOT/cmdline-tools/latest/bin/android.exe`) `docs search` / `docs fetch` for offline Android Knowledge Base lookups (`Navigation 3`, `LiteRT-LM`, `AGP 9`, `Adaptive`).
