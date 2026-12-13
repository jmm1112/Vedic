# Known Issues — Vedic

**Last Verified:** 2026-12-13

---

## 1. Open / Blocked Issues

| ID | Description | Severity | Affected Feature | Status | Details & Next Action |
| --- | --- | --- | --- | --- | --- |
| `ISS-001` | `vedicheritage.gov.in` Rigveda/Yajurveda/Atharvaveda scrapes excluded | Medium | Corpus Expansion | **BLOCKED** | IGNCA terms forbid reproduction without written permission. Use PD/CC-licensed scholarly editions instead. |
| `ISS-002` | *Narasaraopet Hora Sastra* unavailable | Low | Corpus Expansion | **BLOCKED** | Not a verified classical treatise (localized Panchang table). Marked unverified in `PlannedCatalogRegistry`. |
| `ISS-003` | No verified PD/CC0 human Odia *Bhagavad Gita* translation | Medium | Multilingual / Odia | **OPEN** | `0%` PD human Odia Gita coverage. Currently mitigated by Odia script transliteration (`IndicTransliterator`) and optional labeled AI. |
| `ISS-004` | On-device `.litertlm` inference unbenchmarked on physical hardware | Low | Vedic AI (Local) | **PENDING VERIFICATION** | `LiteRtLmLocalEngine` (`0.18.0`) compiles and passes unit/contract tests, but requires a physical device + downloaded `.litertlm` model for live GPU/CPU latency profiling. |
| `ISS-005` | Native Eddy Research Browser live WebView (slow-network/AMOLED), PiP, download service, and biometric password vault flows pending physical-device E2E run | Low | Research Browser (`:feature:research-browser`) | **PENDING VERIFICATION** | Module compiles cleanly (`0.6.45-beta`), `90` browser unit/Robolectric tests + `BrowserRenderingRegressionTest` pixel-sampling pass; run interactive manual checklist in `docs/browser/BROWSER_TEST_REPORT.md` on Android 8–16 hardware. |
| `ISS-006` | Vedic can close when the Browser navigation bar hides on a fast scroll | High | Browser / host navigation | **PADDING GUARD HARDENED (DEVICE PENDING)** | `VedicAppShell.bottomNavigationOverlapPadding` clamps sampled spring fractions and guards `NaN`/`±Infinity`/negative base padding (`BrowserRenderingRegressionTest` passes). Confirm the reported fling sequence on affected hardware per `docs/browser/BROWSER_TEST_REPORT.md`. |
| `ISS-007` | Rapid entry into a new note can create extra drafts | Medium | Notes | **OPEN** | An Android 17 emulator under load produced four notes after one new-note session with rapid title and body entry. Check how the initial note ID is assigned across overlapping saves and add a regression test. |

---

## 2. Resolved Issues (Verified in Phase 13 @ `4d2fd2d`)

| ID | Description | Root Cause (Confirmed) | Verified Resolution & Regression Tests |
| --- | --- | --- | --- |
| `ISS-R01` | `Liquid Glass` RenderThread `SIGSEGV` stack overflow (`RenderNode::prepareTreeImpl`) | Cyclic `LayerBackdrop` capture where child cards sampled the same backdrop that recorded them | Separated acyclic `LocalVedicAmbientBackdrop` vs `LocalVedicLayerBackdrop` in `VedicTheme.kt` & `VedicAppShell.kt`; verified `0` crashes on live API 37 emulator. |
| `ISS-R02` | `Liquid Glass` `lens()` crash on non-`CornerBasedShape` | `Backdrop` `lens()` requires `CornerBasedShape` | Guarded shape types and capability fallbacks in `VedicRenderCapabilities.kt` & `VedicNavigationChrome.kt`; verified by `DesignSystemFallbackTest`. |
| `ISS-R03` | `Frosted Glass` / `Liquid Glass` dark-mode black/unreadable text | Content color resolved against uncomposited surface without glass backdrop luminance check | Added `VedicGlassSurfacePalette` + `ensureContrastOn(...)` compositing in `VedicPalettes.kt` & `VedicSurfaceComponents.kt`; verified across `432` combinations in `DesignSystemMatrixContrastTest` & `8/8` Roborazzi baselines. |
| `ISS-R04` | Experimental M3 `ShortNavigationBar` dropped tabs 2–5 | M3 `1.5.0-alpha` `ShortNavigationBar` layout limitation with 5 tabs | Replaced `Classic` bar with standard 5-tab Material 3 `NavigationBar` in `VedicNavigationChrome.kt`; verified all 5 tabs on API 37 emulator. |
| `ISS-R05` | Excessive GPU `RenderTarget` allocations (`83.52 MB` / `67` entries) | Per-card real-time `backdrop`/`haze` FBO capture on `VedicSurfaceCard` | Scoped real-time capture strictly to active top-level navigation chrome (`10.dp` blur) and rendered `VedicSurfaceCard` with lightweight specular sheen; `dumpsys gfxinfo` dropped to `3.11 MB` (`9` entries). |
| `ISS-R06` | Vedic Browser pure-white (`#FFFFFF`) top/bottom bands & temporary full-screen white-out with missing toolbar/homepage on slow networks | Hardcoded `Color.WHITE` WebView inside unclipped `AndroidView` & always-on swipe `graphicsLayer`, missing `zIndex` on `Chrome`, unstyled `eddyHostBottomInsets` region, premature `about:blank`/`100%` `painted = true` flips, unreset reused WebViews, and blocking main-thread `ContentBlocker.awaitFirstLoad()` | Implemented `BrowserLoadingStage` state machine, theme-matched unpainted WebViews (`applyUnpaintedBackground` / post-commit `applyCommittedPageBackground`), `zIndex(1f)` chrome, `.background(surfaceBackground)` before `.eddyHostBottomInsets(...)` + `.clipToBounds()` + `clipToOutline = true`, conditional swipe `graphicsLayer(clip = true)`, `ON_RESUME` WebView resume pairing, and non-blocking main-thread `ContentBlocker` guard; verified by `BrowserLoadingAndUpstreamRegressionTest` (`9` tests) and `BrowserRenderingRegressionTest` (`2` tests incl. AMOLED/Dark/Warm Light Robolectric pixel sampling). Physical-device E2E confirmation pending. |
| `ISS-R07` | Upstream Eddy `0.6.44-beta` bookmark-copy removal, regex filter-list latency, private-download leakage on session end, and tab-close mode-switching bugs | Upstream Eddy `0.6.44-beta` behaviors resolved in `0.6.45-beta` (`b369678`) | Ported verified `0.6.45-beta` commits (`f153076`, `dd5f7a6`, `d1e9bcd`, `1473b18`, `29b9dd0`, `4c87569`, `64f563c`, `896527f`) while preserving Vedic Appearance, Top toolbar default, AI chat, Save to Notes, and `EddyDatabase` v6; verified by `90/90` `:feature:research-browser` tests & `detekt` (`0` issues). |
