# Software Architecture — Vedic

## 1. Architectural Style

Vedic follows **Modular Clean MVVM with Unidirectional Data Flow (UDF)** and strict dependency inversion:
- **UI Layer (`feature:*`)**: Jetpack Compose screens + `@HiltViewModel` state holders exposing immutable `StateFlow<UiState>` via `stateIn(..., SharingStarted.WhileSubscribed(5_000), ...)` and `collectAsStateWithLifecycle()`.
- **Domain / Core Layer (`core:*`)**: Pure Kotlin models (`core:model`), deterministic algorithms, and cohesive domain engines (`core:scripture`, `core:search`, `core:rag`, `core:ai`, `core:localisation`).
- **Data Layer (`data:*`)**: Offline-first repositories coordinating Room (`core:database`), encrypted DataStore (`core:datastore`), Tink/Keystore (`core:security`), and OkHttp/Retrofit (`core:network`).

## 2. Module Dependency Graph

```
app
 ├── feature:home, feature:library, feature:reader, feature:search
 ├── feature:notes, feature:learning, feature:ai, feature:settings, feature:research-browser, feature:widgets
 ├── core:designsystem, core:ui, core:navigation, core:audio, core:artwork
 └── data:scripture, data:notes, data:ai
       ├── core:database (VedicCorpusDatabase + VedicUserDatabase)
       ├── core:datastore (DataStore + Tink AEAD)
       ├── core:security (Keystore, Biometric, Backup Crypto, Log Redactor)
       ├── core:network (OkHttp 5, Retrofit 3, Resumable Downloader)
       ├── core:scripture, core:search, core:localisation
       ├── core:ai, core:rag
       └── core:model, core:common
```

All Gradle modules use `build-logic` convention plugins (`vedic.android.application`, `vedic.android.library`, `vedic.android.compose`, `vedic.android.hilt`, `vedic.android.room`, `vedic.android.test`) and a single `gradle/libs.versions.toml` version catalog.

## 3. Verified Dependency Stack (December 2026 Baseline)

| Layer | Technology | Target Version | Notes |
| --- | --- | --- | --- |
| Build | AGP / Gradle / Kotlin / KSP | `9.1.1` / `9.3.1` / `2.4.21` / `2.3.12` | Built-in Kotlin in AGP 9; KSP only |
| UI | Jetpack Compose / Material 3 | `1.13.0` / `1.5.0` (stable) | `MaterialExpressiveTheme`, `MotionScheme`, 5-tab `NavigationBar` + custom floating capsule |
| Adaptive | `material3-adaptive-navigation-suite` + `adaptive` | `1.5.0` / `1.3.0` | Phone, tablet rail (`>= 600dp`), secondary-screen bar hiding |
| Glass | `io.github.kyant0:backdrop` / `dev.chrisbanes.haze` | `2.0.1` / `2.1.0` | Liquid Glass refraction + Frosted Glass blur with API fallbacks |
| Navigation | AndroidX Navigation 3 (`navigation3-runtime`, `navigation3-ui`) | `1.2.1` | Type-safe `NavKey` back stack + Hilt multibound `EntryProviderInstaller` |
| DI | Hilt + Hilt Extensions | `2.60.1` / `1.4.0` | Kotlin 2.4 metadata compatible |
| Persistence | Room (`room-runtime`, `room-ktx`, `room-paging`) + DataStore + Tink | `2.8.5` / `1.3.0` | Dual-DB isolation; `datastore-tink` replaces `security-crypto` |
| Search & Paging | SQLite FTS4/FTS5 + Paging 3 | `3.5.3` | Transliteration-normalized search index |
| Network & Serialization | OkHttp + Retrofit + `kotlinx-serialization-json` | `5.5.1` / `3.0.0` / `1.13.0` | Strict secret-redacting interceptors |
| On-Device AI | `com.google.ai.edge.litertlm:litertlm-android` | `0.18.0` | Single-thread executor ownership; `.litertlm` external download |
| Media & Artwork | Media3 + Coil 3 + Compottie/Lottie | `1.11.1` / `3.6.3` / latest | Background MediaSession + disk/memory image cache |
| Widgets & BG Work | Jetpack Glance + WorkManager + Biometric | `1.2.0` / `2.12.0` / `1.4.0` | Daily verse & streak widgets; resumable downloads |
| Testing & Audit | JUnit, MockK, Turbine, Robolectric, Roborazzi, Detekt, AboutLibraries, CycloneDX | Latest verified | Unit, DAO migration, screenshot regression, SBOM |

## 4. Dual-Database & Stable Identifier Invariants

1. **Database Isolation:** `vedic_corpus.db` (scripture packs, lexicons, cross-refs, artwork metadata) and `vedic_user.db` (notes, highlights, anchors, progress, vocabulary, flashcards, AI chats) never share tables. Reinstalling or upgrading a scripture pack replaces/upserts only `vedic_corpus.db` rows.
2. **Canonical Passage URN:** Every verse/mantra/prose unit carries a deterministic `passageUrn` (e.g., `vedic:bg:2.47`, `vedic:bg:13.1a`, `vedic:rv:1.1.1`, `vedic:vr:5.1.1`, `vedic:mbh:06.024.047`, `vedic:rcm:1.doha.1`).
3. **Resilient Anchoring:** Every highlight/note stores `(passageUrn, editionId, targetField, contentVersion, contentChecksum, startOffset, endOffset, exactQuote, prefixContext, suffixContext)`. If a corpus pack updates text, the `AnchorReconciler` automatically re-binds by exact checksum -> quote+context search -> safe orphaned preservation.

## 5. Design Engine & Decoupled Navigation Architecture (`core:designsystem` + `core:ui`)

A shared `VedicTheme`, `VedicGlassSurfacePalette`, and `LocalVedicRenderCapabilities` drives three surface engines orthogonally paired with `NavigationBarStyle` (`CLASSIC` vs `MODERN` floating pill):
- `DesignStyle.MATERIAL_EXPRESSIVE`: `MaterialExpressiveTheme`, tonal `surfaceContainer*` hierarchy, spring `MotionScheme`, expressive shapes.
- `DesignStyle.LIQUID_GLASS`: `backdrop:2.0.1` (`rememberLayerBackdrop`, `drawBackdrop` with `vibrancy()`, `blur(10.dp)`, corner-guarded `lens()`, specular borders) on top-level navigation chrome with acyclic RenderNode topology (never attaching `.layerBackdrop` to cards or self-ancestors) + lightweight glossy glass `VedicSurfaceCard` + automatic graceful fallback via `VedicRenderCapabilities`.
- `DesignStyle.FROSTED_GLASS`: `haze:2.1.0` (`rememberHazeState`, `hazeSource`, `hazeBlur` at `10.dp` on active chrome bars only) + translucent bordered `VedicSurfaceCard` + contrast-enforced `VedicGlassSurfacePalette` compositing against background luminance.

All three share independent `AppearanceMode` (`SYSTEM`, `LIGHT`, `DARK`), orthogonal `amoledDarkEnabled` toggle (with JSON migration from legacy `AMOLED_BLACK`), `ThemePreset` (12 presets + Dynamic Color + Custom Seed), sans-serif UI `VedicTypography`, and `VedicEditorialTypography` reading typography.

## 6. Navigation 3 & Categorized Settings Architecture

Each feature defines a `@Serializable NavKey` route in `core:navigation` (or its feature API) and registers its `EntryProviderInstaller` + `BackStackMatcher` via Hilt `@IntoSet`. `VedicNavigator` owns a saveable `SnapshotStateList<NavKey>` (with duplicate-push guards and per-tab back stacks for Home, Library, Study, Notes, AI, and Browser) so switching themes, design engines, or rotating screens preserves drafts. `VedicAppShell` automatically hides top-level bottom navigation/rails on secondary destinations (including `SettingsRoute`, its 14 dedicated category routes, and `OssLicensesRoute`) and clamps animated bottom-navigation overlap padding (`bottomNavigationOverlapPadding`) against overshoot, `NaN`, `±Infinity`, and negative values.

## 7. Native Research Browser Architecture (`:feature:research-browser` · Eddy `0.6.45-beta`)

`:feature:research-browser` integrates open-source Eddy Browser (`Apache-2.0`, synced to upstream `0.6.45-beta` `b369678`) with an isolated Room database (`EddyDatabase` v6), isolated `SettingsStore`, centralized Vedic appearance sync (`ProvideVedicEddyAppearance` / `EddyAppearanceAdapter`, keeping `darkenPages` independent of AMOLED Dark), and an explicit `BrowserLoadingStage` state machine (`IDLE_HOME`, `STARTING`, `LOADING_BEFORE_FIRST_PAINT`, `AWAITING_VISUAL_COMMIT`, `CONTENT_VISIBLE`, `ERROR`, `RENDERER_RECOVERY`). Unpainted WebViews use the active Vedic theme surface (`WebViewFactory.applyUnpaintedBackground`), switching to `Color.WHITE` only after validated visual commit (`applyCommittedPageBackground`). `BrowserScreen` paints theme backgrounds prior to `.eddyHostBottomInsets(...)`, clips WebView/swipe layers, enforces `zIndex(1f)` chrome ordering, and pairs `ON_RESUME` with `webView.onResume()`. See [`docs/browser/BROWSER_ARCHITECTURE.md`](docs/browser/BROWSER_ARCHITECTURE.md) and [`docs/adr/ADR-006-browser-rendering-and-eddy-upstream.md`](docs/adr/ADR-006-browser-rendering-and-eddy-upstream.md).
