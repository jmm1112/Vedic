# Performance Report — Vedic

**Current Status:** Phase 1 Target Budgets & Tooling Baseline (No app code benchmarked yet; empirical measurements will be recorded in Phases 4, 6, and 11.)

## 1. Performance Targets

| Metric | Target | Measurement Tool |
| --- | --- | --- |
| Frame Budget (Reader Scroll & Glass UI) | `<= 16.67 ms` (60 Hz), `<= 11.11 ms` (90 Hz), `<= 8.33 ms` (120 Hz) | `JankStats`, `Perfetto`, Macrobenchmark |
| Cold Startup (TTID) | `< 700 ms` on mid-range profile | Macrobenchmark + Baseline Profile (`androidx.baselineprofile`) |
| Offline FTS Verse Query | `< 50 ms` on corpus (`701` starter -> `100k+` expanded) | Microbenchmark / Room DAO timing test |
| Base Release APK / AAB Size | Keep compact (no bundled `.litertlm` weights or multi-GB corpora) | `bundletool`, `android analyze` |
| Memory Stability | Zero retained Activity/Fragment/ViewModel leaks | `LeakCanary` (debug builds) |

## 2. Architectural Optimizations Planned

- **Liquid Glass & Haze Fallbacks:** Limit active `backdrop`/`haze` blurred surfaces to top/bottom floating chrome and sheets; pause off-screen artwork animations and Lottie loops via lifecycle/visibility awareness; fall back to flat/tonal translucent surfaces on API < 31, low-RAM devices, or Reduced Transparency mode.
- **Compose Stability:** Immutable `@Immutable`/`@Stable` UI state classes, `progress: () -> Float` deferred reads on M3E indicators, `LazyColumn` keyed by `passageUrn` + Paging 3 for large chapters (Mahabharata/Ramayana).
- **R8 & Baseline Profiles:** Full R8 shrinking/obfuscation in release + Baseline Profile startup/scroll rules in Phase 11.
