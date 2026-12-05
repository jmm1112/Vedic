# Performance Report — Vedic

**Current Status:** Phases 11–13 Verification Complete (Live API 37 GPU RenderTarget Optimization + Meminfo/ANR Audit + R8 Release APK/AAB Build).

## 1. Measured Runtime, Memory & GPU Telemetry

| Measurement | Observed Result | Test / Environment |
| --- | --- | --- |
| Offline FTS4 Verse Query | Passed `< 50.0 ms` budget (`0.353 s` full test setup + assertion) | `CorpusPerformanceTest.offlineFtsVerseQueryCompletesWithinFiftyMillisBudget` (700 verses) |
| First-Launch Cold Start (Phase 11 Baseline) | `TotalTime: 9124 ms` (`LaunchState: COLD`) | `app-debug.apk` on `Medium_Phone_API_37.0` (`adb shell am start -W`) |
| Subsequent Cold Start (Debug + LeakCanary Baseline) | `TotalTime: 6078 ms`, `WaitTime: 6083 ms` (`LaunchState: COLD`) | `app-debug.apk` on `Medium_Phone_API_37.0` (`adb shell am start -W`) |
| Offscreen GPU `RenderTarget` Allocation (Phase 13 Optimization) | Reduced from `83.52 MB (67 entries)` to **`3.11 MB (9 entries)`** (`-96.3%`) | `dumpsys gfxinfo com.vedic.app.debug` before vs after chrome-scoped backdrop gating (`app-debug.apk` `101,520,468` B) |
| Glass UI Walkthrough Memory (`dumpsys meminfo`, Phase 13) | `TOTAL PSS: 166,237` KB, `TOTAL RSS: 306,780` KB (`TOTAL SWAP: 0` KB) | Live walkthrough across Home (`M3E`, `Liquid Glass`, `Frosted Glass`), Settings Search, `Design & Navigation`, `App Icon`, `Appearance`, & Modern Pill scroll-to-hide (`com.vedic.app.debug`) |
| Live Runtime Stability | `0` fatal crashes, `0` ANRs | `adb logcat -d` across all Phase 13 walkthrough transitions |
| Leak Detection & Static Complexity | `LeakCanary 2.14` wired in `debugImplementation`; `detekt` 0 findings | Gradle `detekt` + debug APK runtime |

> [!NOTE]
> On the headless `-no-audio -no-window` SwiftShader software-rendered API 37 emulator, software Skia rasterization of the live `10.dp` navigation pill blur reports elevated software frame durations (`50th percentile: 200ms`, `50th gpu percentile: 4950ms` in `dumpsys gfxinfo`) even at `3.11 MB` `RenderTarget` footprint, while completing the full walkthrough with `0` ANRs and `0` crashes. Physical device GPU macrobenchmarks remain optional post-alpha verification.

## 2. Release Packaging & Bundle Audit

- **Latest Verified Release APK (Phase 13 Post-UI Redesign):** `app-release-unsigned.apk` (`69,287,492` bytes, ~`66.08 MiB`) compiled cleanly with `:app:assembleRelease` (`AGP 9.5.3` / `R8` Full Mode).
- **Phase 12 AAB & `android analyze` Audit (`R8 9.5.29` Baseline):**
  - `app-release-unsigned.apk` (Phase 12): `69,226,036` bytes; `app-release.aab` (Phase 12): `69,081,454` bytes (`~65.88 MiB`).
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

- **Acyclic Chrome-Only Glass Rendering:** Scope `.layerBackdrop` (`backdrop`) and `.hazeSource` (`haze`) capture strictly to active top-level navigation chrome (`10.dp` blur, gated by `showTopLevelChrome && effectiveStyle && LocalVedicRenderCapabilities`), eliminate per-card and full-screen ambient FBO allocations (`VedicSurfaceCard` uses GPU-lightweight specular glass sheens), pause off-screen artwork animations via lifecycle/visibility awareness, and fall back cleanly on Reduced Transparency, low-RAM, non-`CornerBasedShape`s, or API < 31.
- **Section-Scoped Large Corpus Reader:** Multi-thousand-verse scriptures (`Odia Bhagabata` `52,900` verses, `Mahabharata Bhishma Parva` `5,406` stanzas) load per-section instead of unbounded full-book list allocation.
- **R8 & Baseline Profiles:** Full R8 shrinking/obfuscation (`9.5.29`) + embedded Baseline Profile metadata cleanly compiled into release builds.
