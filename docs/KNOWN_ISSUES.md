# Known Issues — Vedic

**Last Verified:** 2026-12-10

---

## 1. Open / Blocked Issues

| ID | Description | Severity | Affected Feature | Status | Details & Next Action |
| --- | --- | --- | --- | --- | --- |
| `ISS-001` | `vedicheritage.gov.in` Rigveda/Yajurveda/Atharvaveda scrapes excluded | Medium | Corpus Expansion | **BLOCKED** | IGNCA terms forbid reproduction without written permission. Use PD/CC-licensed scholarly editions instead. |
| `ISS-002` | *Narasaraopet Hora Sastra* unavailable | Low | Corpus Expansion | **BLOCKED** | Not a verified classical treatise (localized Panchang table). Marked unverified in `PlannedCatalogRegistry`. |
| `ISS-003` | No verified PD/CC0 human Odia *Bhagavad Gita* translation | Medium | Multilingual / Odia | **OPEN** | `0%` PD human Odia Gita coverage. Currently mitigated by Odia script transliteration (`IndicTransliterator`) and optional labeled AI. |
| `ISS-004` | On-device `.litertlm` inference unbenchmarked on physical hardware | Low | Vedic AI (Local) | **PENDING VERIFICATION** | `LiteRtLmLocalEngine` (`0.18.0`) compiles and passes unit/contract tests, but requires a physical device + downloaded `.litertlm` model for live GPU/CPU latency profiling. |
| `ISS-005` | Native Eddy Research Browser live WebView, PiP, download service, and biometric password vault flows pending physical-device E2E run | Low | Research Browser (`:feature:research-browser`) | **PENDING VERIFICATION** | Module compiles and JVM/Robolectric unit tests pass; run interactive manual checklist in `docs/browser/BROWSER_TEST_REPORT.md` on Android 8–16 hardware. |
| `ISS-006` | Vedic can close when the Browser navigation bar hides on a fast scroll | High | Browser / host navigation | **PADDING GUARD ADDED** | The host spring can overshoot and deliver negative overlap padding. The sampled fraction is now clamped. Use the Unreleased checklist in `docs/browser/BROWSER_TEST_REPORT.md` to confirm the reported sequence on affected hardware. |

---

## 2. Resolved Issues (Verified in Phase 13 @ `4d2fd2d`)

| ID | Description | Root Cause (Confirmed) | Verified Resolution & Regression Tests |
| --- | --- | --- | --- |
| `ISS-R01` | `Liquid Glass` RenderThread `SIGSEGV` stack overflow (`RenderNode::prepareTreeImpl`) | Cyclic `LayerBackdrop` capture where child cards sampled the same backdrop that recorded them | Separated acyclic `LocalVedicAmbientBackdrop` vs `LocalVedicLayerBackdrop` in `VedicTheme.kt` & `VedicAppShell.kt`; verified `0` crashes on live API 37 emulator. |
| `ISS-R02` | `Liquid Glass` `lens()` crash on non-`CornerBasedShape` | `Backdrop` `lens()` requires `CornerBasedShape` | Guarded shape types and capability fallbacks in `VedicRenderCapabilities.kt` & `VedicNavigationChrome.kt`; verified by `DesignSystemFallbackTest`. |
| `ISS-R03` | `Frosted Glass` / `Liquid Glass` dark-mode black/unreadable text | Content color resolved against uncomposited surface without glass backdrop luminance check | Added `VedicGlassSurfacePalette` + `ensureContrastOn(...)` compositing in `VedicPalettes.kt` & `VedicSurfaceComponents.kt`; verified across `432` combinations in `DesignSystemMatrixContrastTest` & `8/8` Roborazzi baselines. |
| `ISS-R04` | Experimental M3 `ShortNavigationBar` dropped tabs 2–5 | M3 `1.5.0-alpha` `ShortNavigationBar` layout limitation with 5 tabs | Replaced `Classic` bar with standard 5-tab Material 3 `NavigationBar` in `VedicNavigationChrome.kt`; verified all 5 tabs on API 37 emulator. |
| `ISS-R05` | Excessive GPU `RenderTarget` allocations (`83.52 MB` / `67` entries) | Per-card real-time `backdrop`/`haze` FBO capture on `VedicSurfaceCard` | Scoped real-time capture strictly to active top-level navigation chrome (`10.dp` blur) and rendered `VedicSurfaceCard` with lightweight specular sheen; `dumpsys gfxinfo` dropped to `3.11 MB` (`9` entries). |
