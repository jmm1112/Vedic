# ADR-004: Decoupled Design Engines, Navigation Bars, AMOLED & Acyclic Glass Rendering

- **Decision ID:** `ADR-004`
- **Date:** 2026-12-05 (Phase 13)
- **Status:** Accepted
- **Context:** Earlier phases coupled `AMOLED_BLACK` into `AppearanceMode`, coupled `DesignStyle` to navigation bar geometry, used experimental `ShortNavigationBar` (which dropped tabs 2–5), and allowed cyclic `LayerBackdrop` captures on `VedicSurfaceCard` (causing RenderThread `SIGSEGV` and `83.52 MB` `RenderTarget` allocations).
- **Problem:** Users could not pair Material 3 Expressive with a Modern floating pill bar (or Liquid Glass with a Classic bar), dark-mode glass cards had contrast failures, and GPU memory/crashes occurred on API 37.
- **Considered Alternatives:**
  1. Remove `Liquid Glass` / `Frosted Glass` entirely.
  2. Decouple `DesignStyle`, `NavigationBarStyle`, `AppearanceMode`, and `amoledDarkEnabled`; separate acyclic ambient vs chrome backdrops; reserve real-time `backdrop`/`haze` capture strictly for top-level navigation chrome; enforce `VedicGlassSurfacePalette` contrast tokens and `VedicRenderCapabilities` hardware guards.
- **Selected Approach:** Option 2.
- **Reasons:** Preserves all three visual engines with `0` crashes, `0` ANRs, `3.11 MB` `RenderTarget` footprint, and `>= 4.5:1` WCAG AA contrast across all `432` theme combinations.
- **Consequences & Trade-offs:** `VedicSurfaceCard` renders lightweight specular glass sheen rather than per-card live backdrop blur; legacy `UserThemeConfig` JSON requires `migrateLegacyThemeConfigJson(...)`.
- **Relevant Files:** `core/model/.../PersonalizationModels.kt`, `core/designsystem/.../VedicTheme.kt`, `VedicPalettes.kt`, `VedicRenderCapabilities.kt`, `core/ui/.../VedicNavigationChrome.kt`, `VedicSurfaceComponents.kt`, `core/datastore/.../VedicSettingsStore.kt`.
