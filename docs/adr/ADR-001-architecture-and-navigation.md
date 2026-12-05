# ADR-001: 26-Module Clean MVVM + Navigation 3 Per-Tab Architecture

- **Decision ID:** `ADR-001`
- **Date:** 2026-12-03 (verified 2026-12-05)
- **Status:** Accepted
- **Context:** Vedic combines scripture reading, PKM notes, Sanskrit learning, AI/RAG, audio, widgets, and 3 design engines.
- **Problem:** A monolithic `:app` module or single shared back stack would couple UI engines, features, and data layers, hurting build parallelism and state preservation.
- **Considered Alternatives:**
  1. Single-module app with package-level separation.
  2. Multi-module Clean MVVM with Jetpack Navigation 2 string routes.
  3. Multi-module Clean MVVM with Jetpack Navigation 3 `@Serializable` `NavKey`s and per-tab back stacks.
- **Selected Approach:** Option 3 — 26 Gradle modules (`:app`, 14 `:core:*`, 3 `:data:*`, 8 `:feature:*`) + `build-logic` convention plugins, with `VedicNavigator` owning 5 independent `SnapshotStateList<NavKey>` back stacks.
- **Reasons:** Enforces strict acyclic dependencies (feature modules never depend on sibling features), enables parallel Gradle builds, and preserves per-tab scroll/form state natively in Navigation 3.
- **Consequences & Trade-offs:** Higher initial Gradle wiring overhead (`settings.gradle.kts`, `build-logic`), offset by fast incremental builds and clean feature isolation.
- **Relevant Files:** `settings.gradle.kts`, `build-logic/.../VedicBuildPlugins.kt`, `core/navigation/.../VedicRoutes.kt`, `core/navigation/.../VedicNavigator.kt`, `app/.../VedicAppShell.kt`.
