# ADR-006: Vedic Browser Loading-Stage Pipeline, Surface Clipping & Eddy `0.6.45-beta` Upstream Sync

- **Status:** Accepted
- **Date:** 2026-12-12
- **Scope:** `:feature:research-browser`, `:app` (`VedicAppShell.kt`)

---

## Context

Field screenshots and code inspection of `:feature:research-browser` (previously synced to upstream Eddy `0.6.44-beta` `0853b82b`) revealed two rendering bugs across Light, Dark, and AMOLED Dark modes—most visible on slow networks:

1. **Unintended pure-white (`#FFFFFF`) bands above the toolbar and below browser content (behind Vedic's floating pill navigation bar):** Caused by `WebViewFactory.create()` hardcoding `Color.WHITE` on an unclipped `AndroidView` + always-on unclipped `graphicsLayer { translationX = swipe.value }`, missing `zIndex` on `Chrome`, and unpainted bottom host-inset regions behind `.eddyHostBottomInsets(...)`.
2. **Temporary completely white browser screen with missing toolbar/homepage on slow networks:** Caused by premature `painted = true` transitions on `about:blank`, `chrome-error://`, unvalidated `onPageCommitVisible`/`onPageFinished`, or premature `onProgressChanged(100)`, unreset reused WebViews in `TabManager.load()`, blocking `ContentBlocker.awaitFirstLoad()` on the main thread, a duplicate startup filter reload, and missing `webView.onResume()` in `VedicResearchBrowserScreen`.

Simultaneously, upstream Eddy Browser released `0.6.45-beta` (`b369678`) with functional improvements (multi-copy bookmark removal, asset-first regex-free `ContentBlocker`, private-session download isolation, and same-mode/`alwaysIncognito` tab-close behavior) alongside standalone Eddy theming and AGP `9.5.3` changes incompatible with Vedic's architecture.

---

## Decision

1. **Explicit `BrowserLoadingStage` State Machine:** Replace the single boolean `painted` transition with explicit stages (`IDLE_HOME`, `STARTING`, `LOADING_BEFORE_FIRST_PAINT`, `AWAITING_VISUAL_COMMIT`, `CONTENT_VISIBLE`, `ERROR`, `RENDERER_RECOVERY`) plus monotonic `navigationId` and `pendingUrl` tracking. Ignore `about:blank`, `chrome-error://`, premature `100%` progress during `STARTING`, and stale-WebView callbacks (`tab.webView !== view`).
2. **Unpainted vs. Post-Commit WebView Surface Separation:** Paint unpainted/reused/error WebViews with the active Vedic theme surface (`WebViewFactory.applyUnpaintedBackground`) synced live via `SideEffect { vm.setPageBackground(backgroundArgb) }` without recreating WebViews or forcibly darkening webpages. Apply `Color.WHITE` only after validated visual commit (`applyCommittedPageBackground`) so standard unstyled HTML pages stay readable.
3. **Strict Surface Clipping, Layering & Lifecycle Pairing:**
   - Apply `.background(surfaceBackground)` before `.eddyHostBottomInsets(...)` and `.clipToBounds()` after.
   - Enforce `.zIndex(1f)` on top/bottom `Chrome` and `.clipToBounds()` + `clipToOutline = true` on `WebContent`.
   - Apply horizontal swipe `graphicsLayer(clip = true)` only while actively dragging (`swipe.value != 0f`).
   - Pair `Lifecycle.Event.ON_RESUME` with `webView.onResume()` and bind `onActivityCreated`/`onActivityDestroyed` safely.
   - Harden `VedicAppShell.bottomNavigationOverlapPadding` against `NaN`, `±Infinity`, negative base padding, and spring overshoot.
4. **Selective Upstream Integration (`0.6.45-beta` `b369678`):**
   - **Port:** `f153076` (with Vedic main-thread non-blocking `awaitFirstLoad()` guard), `dd5f7a6`, `d1e9bcd`, `1473b18`, `29b9dd0` (preserving API 26–28 `FileProvider` fallback), `4c87569`, `64f563c`, `896527f`.
   - **Exclude:** `715e31a` (Eddy standalone dynamic-color swatches — Vedic owns Appearance centrally) and `d7bae12`/`24ada51` (AGP `9.5.3` / Eddy F-Droid manifest — keep Vedic AGP `9.1.1`).

---

## Consequences

- **Positive:** Eliminates white inset bands and pre-paint white-out screens across Light, Dark, and AMOLED Dark without artificial overlays, fixed delays, or forced website darkening; removes UI-thread filter stalls; keeps `EddyDatabase` at v6 with zero data loss; verified by `197` automated tests across `69` suites (`0` failures), `detekt` (`0` issues), `:feature:research-browser:assembleRelease`, and both debug APKs.
- **Follow-Up:** Physical-device E2E verification under throttled networks and fast flings remains tracked in [`docs/browser/BROWSER_TEST_REPORT.md`](../browser/BROWSER_TEST_REPORT.md) and [`docs/KNOWN_ISSUES.md`](../KNOWN_ISSUES.md).
