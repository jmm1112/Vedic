# Performance Report — Vedic

**Current Status:** Phases 11–12 Verification Complete (Live API 37 Emulator Telemetry + R8 Full Mode Release APK/AAB Audit).

## 1. Phase 11 Measured Runtime & Search Telemetry

| Measurement | Observed Result | Test / Environment |
| --- | --- | --- |
| Offline FTS4 Verse Query | Passed `< 50.0 ms` budget (`0.353 s` full test setup + assertion) | `CorpusPerformanceTest.offlineFtsVerseQueryCompletesWithinFiftyMillisBudget` (700 verses) |
| First-Launch Cold Start (DB Asset Copy) | `TotalTime: 9124 ms` (`LaunchState: COLD`) | `app-debug.apk` (`100,838,357` B) on `Medium_Phone_API_37.0` (`adb shell am start -W`) |
| Subsequent Cold Start (Debug + LeakCanary) | `TotalTime: 6078 ms`, `WaitTime: 6083 ms` (`LaunchState: COLD`) | `app-debug.apk` on `Medium_Phone_API_37.0` (`adb shell am start -W`) |
| Multi-Tab Memory Footprint (`dumpsys meminfo`) | Native Heap PSS `21,625` KB, Dalvik Heap PSS `58,621` KB, TOTAL PSS `218,110` KB, TOTAL RSS `348,544` KB | Live walkthrough across Home -> Reader -> Library -> Notes -> AI -> Settings (`com.vedic.app.debug`) |
| Live Runtime Stability | `0` fatal `AndroidRuntime:E` crashes | `adb logcat -d -s AndroidRuntime:E` after multi-tab walkthrough |
| Leak Detection & Static Complexity | `LeakCanary 2.14` wired in `debugImplementation`; `detekt` 0 findings | Gradle `detekt` + debug APK runtime |

## 2. Phase 12 R8 Release Packaging & Bundle Audit

- **Build Tooling:** AGP `9.5.3` + R8 `9.5.29` (`fullMode=true`, `isRepackageClassesEnabled=true`, `isShrinkResources=true`), Baseline Profiles embedded (`app-release-unsigned.dm`).
- **Release Artifacts (`android analyze`):**
  - `app-release-unsigned.apk`: `69,226,036` bytes (~`66.02 MiB` universal APK vs `100,838,357` B debug APK).
  - `app-release.aab`: `69,081,454` bytes (~`65.88 MiB`).
  - Uncompressed DEX size: `8,130,696` bytes (`7.75 MiB`).
  - R8 efficiency: `shrinking=95.64%`, `optimization=95.11%`, `obfuscation=95.76%`, Mapping Obfuscation `98.03%`, Resource Optimization `Optimized`.
- **AAB Contents Breakdown (Play Delivery Splits Strip Unneeded ABIs & Store Metadata):**
  - Compressed native libs by ABI: `arm64-v8a` (`9,715,732` B), `x86_64` (`10,705,315` B), `armeabi-v7a` (`6,517` B), `x86` (`7,127` B).
  - Bundled `base/assets/vedic_corpus.db`: `26,808,320` B uncompressed (`5,580,394` B compressed in bundle).
  - 7 bundled `.vpack` expansion packs (`odia-bhagabata.vpack` `5.66 MB`, `ramcharitmanas.vpack` `1.06 MB`, `mahabharata-bhishma.vpack` `1.04 MB`, `samaveda-griffith.vpack` `287 KB`, `vivekachudamani.vpack` `129 KB`, `ashtavakra-gita.vpack` `60 KB`, `principal-upanishads.vpack` `39 KB`).
  - Store-only symbol/mapping entries inside `.aab` (`com.android.tools.build.obfuscation` `111.0 MB` uncompressed, `com.android.tools.build.debugsymbols` `48.5 MB` uncompressed) are retained by Play Console and excluded from user APKs.

> [!NOTE]
> Debug APK startup timings (`6078` ms) reflect unminified debug ART verification, `LeakCanary 2.14` heap instrumentation, and first/cold class loading. Signed release macrobenchmarks on physical ARM64 hardware remain optional post-alpha verification.

## 3. Target Budgets & Verification Methods

| Metric | Target | Measurement Tool |
| --- | --- | --- |
| Frame Budget (Reader Scroll & Glass UI) | `<= 16.67 ms` (60 Hz), `<= 11.11 ms` (90 Hz), `<= 8.33 ms` (120 Hz) | `JankStats` / Compose stability |
| Cold Startup (TTID) | Minimize asset & DB work on main thread | `adb shell am start -W` + Baseline Profiles (`app-release-unsigned.dm`) |
| Offline FTS Verse Query | `< 50 ms` on corpus | `CorpusPerformanceTest` (`offlineFtsVerseQueryCompletesWithinFiftyMillisBudget`) |
| Base Release APK / AAB Size | Compact APK splits (no `.litertlm` weights bundled) | `android analyze` + AAB entry breakdown |
| Memory Stability | Zero retained Activity/Fragment/ViewModel leaks | `LeakCanary 2.14` (debug builds) |

## 4. Applied Optimizations

- **Liquid Glass & Haze Fallbacks:** Limit active `backdrop`/`haze` blurred surfaces to top/bottom floating chrome and sheets; pause off-screen artwork animations via lifecycle/visibility awareness; fall back cleanly on Reduced Transparency or API < 31.
- **Section-Scoped Large Corpus Reader:** Multi-thousand-verse scriptures (`Odia Bhagabata` `52,900` verses, `Mahabharata Bhishma Parva` `5,406` stanzas) load per-section instead of unbounded full-book list allocation.
- **R8 & Baseline Profiles:** Full R8 shrinking/obfuscation (`9.5.29`) + embedded Baseline Profile metadata cleanly compiled into release builds.
