# Documentation Index — Vedic

**Last Verified:** 2026-12-05 (commit `4d2fd2d`)  
**Canonical Entry Point:** [`AGENTS.md`](../AGENTS.md)

This index routes AI agents and engineers to the right document without loading unnecessary context. Existing root-level documents are preserved in place to avoid breaking existing links.

---

## 1. Mandatory Agent Onboarding (Read First)

1. [`AGENTS.md`](../AGENTS.md) — Identity, rules, entry points, stack, and continuous documentation protocol.
2. [`docs/PROJECT_STATUS.md`](PROJECT_STATUS.md) — Detailed feature implementation & verification matrix (aligned with [`docs/FEATURE_STATUS.md`](FEATURE_STATUS.md)).
3. [`docs/HANDOVER.md`](HANDOVER.md) — Current branch/commit, recent work, known regressions, and next actions.

---

## 2. Architecture, Codebase & Navigation

| Document | Purpose |
| --- | --- |
| [`ARCHITECTURE.md`](../ARCHITECTURE.md) | High-level system architecture and design principles |
| [`docs/CODEBASE_MAP.md`](CODEBASE_MAP.md) | All 26 Gradle modules + `build-logic` + `tools/` responsibilities and key classes |
| [`docs/NAVIGATION_ARCHITECTURE.md`](NAVIGATION_ARCHITECTURE.md) | Navigation 3 per-tab back stacks, `VedicNavigator`, routes, deep links |
| [`docs/THEME_ARCHITECTURE.md`](THEME_ARCHITECTURE.md) | `VedicTheme`, 12 palettes, `AMOLED Dark`, `DesignStyle` × `NavigationBarStyle`, `VedicRenderCapabilities` |
| [`DESIGN_SYSTEM.md`](../DESIGN_SYSTEM.md) | Material 3 Expressive, Liquid Glass (`backdrop`), Frosted Glass (`haze`), typography, shapes, motion |
| [`docs/DECISION_LOG.md`](DECISION_LOG.md) | Summary index of Architectural Decision Records ([`docs/adr/`](adr/)) |

---

## 3. Data, Corpus, AI & Security

| Document | Purpose |
| --- | --- |
| [`DATABASE_SCHEMA.md`](../DATABASE_SCHEMA.md) | `VedicCorpusDatabase` (v1) & `VedicUserDatabase` (v3) schema and migrations |
| [`SCRIPTURE_DATA_SCHEMA.md`](../SCRIPTURE_DATA_SCHEMA.md) | Canonical passage URN, `.vpack` manifest/passage schemas, commentary provenance |
| [`SCRIPTURE_CATALOG.md`](../SCRIPTURE_CATALOG.md) | Bundled Gita + 7 expansion packs + blocked/planned texts |
| [`DATA_SOURCES.md`](../DATA_SOURCES.md) | Audited external data repositories and suitability |
| [`CONTENT_LICENSES.md`](../CONTENT_LICENSES.md) | Public Domain / CC0 / CC BY-SA / excluded copyrights |
| [`CONTENT_VALIDATION_REPORT.md`](../CONTENT_VALIDATION_REPORT.md) | Corpus integrity & Unicode validation results |
| [`TRANSLATION_COVERAGE.md`](../TRANSLATION_COVERAGE.md) | Language & commentary coverage audit |
| [`AI_ARCHITECTURE.md`](../AI_ARCHITECTURE.md) | Multi-provider BYOK cloud, LAN Ollama, LiteRT-LM on-device engine |
| [`RAG_ARCHITECTURE.md`](../RAG_ARCHITECTURE.md) | Hybrid FTS retriever, `PromptInjectionGuard`, `CitationValidator` |
| [`LOCAL_AI_GUIDE.md`](../LOCAL_AI_GUIDE.md) | On-device LiteRT-LM setup and model guidance |
| [`SECURITY.md`](../SECURITY.md) | Tink AEAD, Biometric lock, `FLAG_SECURE`, `SafeZipValidator`, `RedactingLogger` |
| [`THREAT_MODEL.md`](../THREAT_MODEL.md) | Threat analysis and mitigations |
| [`PRIVACY_POLICY.md`](../PRIVACY_POLICY.md) | Offline-first and zero-telemetry privacy policy |

---

## 4. Build, Quality, Issues & Roadmap

| Document | Purpose |
| --- | --- |
| [`docs/BUILD_AND_SETUP.md`](BUILD_AND_SETUP.md) | JDK, SDK, Gradle, Android Studio, emulator, Logcat, and CI commands |
| [`docs/TROUBLESHOOTING.md`](TROUBLESHOOTING.md) | Common AGP 9, KSP, Hilt, Room, Glass, and Python pipeline fixes |
| [`TEST_PLAN.md`](../TEST_PLAN.md) | Unit, Robolectric, Roborazzi, A11y, performance, and emulator test plan |
| [`docs/KNOWN_ISSUES.md`](KNOWN_ISSUES.md) | Resolved & open issues with root causes and verification status |
| [`docs/TECHNICAL_DEBT.md`](TECHNICAL_DEBT.md) | Known technical debt and cleanup priorities |
| [`docs/ROADMAP.md`](ROADMAP.md) | Remaining corpus, localization, release signing, and future work |
| [`docs/EXTERNAL_REFERENCES.md`](EXTERNAL_REFERENCES.md) | External UI & scripture reference projects (JM Tube, Meetube, DharmicData, Tatva, BhagavadGitaApp) |
| [`PRODUCTION_READINESS.md`](../PRODUCTION_READINESS.md) | Release readiness, R8, CycloneDX SBOM, and Play Store draft status |
| [`ACCESSIBILITY_REPORT.md`](../ACCESSIBILITY_REPORT.md) | 200% scaling, contrast matrix, touch targets, reduced motion/transparency |
| [`PERFORMANCE_REPORT.md`](../PERFORMANCE_REPORT.md) | FTS latency & GPU `RenderTarget` memory profiling |
| [`CHANGELOG.md`](../CHANGELOG.md) | Versioned change history |
| [`RELEASE_NOTES.md`](../RELEASE_NOTES.md) | User-facing release notes |

---

## 5. Feature Deep Dives (`docs/features/`)

- [`scripture-reader.md`](features/scripture-reader.md) — Library, Details, 13-mode Reader, Search, Offline Packs
- [`multilingual-and-learning.md`](features/multilingual-and-learning.md) — 7-way language matrix, 11-script transliterator, Word Sheet, SM-2 Flashcards, Plans
- [`notes-and-pkm.md`](features/notes-and-pkm.md) — Anchored notes, highlights, bookmarks, wiki-links, graph, encrypted backup
- [`ai-and-rag.md`](features/ai-and-rag.md) — 16 AI modes, cloud BYOK, local/on-device AI, RAG & citation verification
- [`design-navigation-settings.md`](features/design-navigation-settings.md) — 3 design engines, Classic/Modern nav bars, 12 palettes, AMOLED, 13-screen Settings, app icons
- [`audio-artwork-widgets.md`](features/audio-artwork-widgets.md) — Media3 audio/TTS, CC0/PD artwork, Glance widgets, notifications
- [`security-and-privacy.md`](features/security-and-privacy.md) — Tink AEAD, Biometric/`FLAG_SECURE`, `SafeZipValidator`, local-only AI mode
