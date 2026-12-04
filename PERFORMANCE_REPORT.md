# Performance Report — Vedic

**Current Status:** Phase 11 Empirical Verification Complete (Debug Multi-Module + Live API 37 Emulator Telemetry; Release R8 Size/Startup Scheduled for Phase 12.)

## 1. Phase 11 Measured Telemetry

| Measurement | Observed Result | Test / Environment |
| --- | --- | --- |
| Offline FTS4 Verse Query | Passed `< 50.0 ms` budget (`0.353 s` full test setup + assertion) | `CorpusPerformanceTest.offlineFtsVerseQueryCompletesWithinFiftyMillisBudget` (700 verses) |
| First-Launch Cold Start (DB Asset Copy) | `TotalTime: 9124 ms` (`LaunchState: COLD`) | `app-debug.apk` (`100,838,357` B) on `Medium_Phone_API_37.0` (`adb shell am start -W`) |
| Subsequent Cold Start (Debug + LeakCanary) | `TotalTime: 6078 ms`, `WaitTime: 6083 ms` (`LaunchState: COLD`) | `app-debug.apk` on `Medium_Phone_API_37.0` (`adb shell am start -W`) |
| Multi-Tab Memory Footprint (`dumpsys meminfo`) | Native Heap PSS `21,625` KB, Dalvik Heap PSS `58,621` KB, TOTAL PSS `218,110` KB, TOTAL RSS `348,544` KB | Live walkthrough across Home -> Reader -> Library -> Notes -> AI -> Settings (`com.vedic.app.debug`) |
| Live Runtime Stability | `0` fatal `AndroidRuntime:E` crashes | `adb logcat -d -s AndroidRuntime:E` after multi-tab walkthrough |
| Leak Detection & Static Complexity | `LeakCanary 2.14` wired in `debugImplementation`; `detekt` 0 findings | Gradle `detekt` + debug APK runtime |

> [!NOTE]
> Debug APK startup timings (`6078` ms) reflect unminified debug ART verification, `LeakCanary 2.14` heap instrumentation, bundled `vedic_corpus.db` (`26.8 MB`), 7 `.vpack` expansion archives, and multi-ABI `litertlm` native libraries. Release R8 APK/AAB footprint and Play-split sizing are measured in Phase 12.

## 2. Performance Targets & Budgets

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
