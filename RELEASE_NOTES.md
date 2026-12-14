# Vedic `v0.0.5` (Build `5`)

- Vedic now opens with one continuous splash screen. On Android 12 and newer, the emblem and compact orbit animate before the same splash fades and scales into the app.
- Android 8–11 show the static Vedic emblem before the exit transition.
- In **Settings → Browser Settings → Privacy & security → Clear browsing data**, choose which data to clear now and which to clear when you leave. Exit cleanup can include browsing history and open tabs, cookies and site data, cache, download history, or site permissions. Clearing history on exit removes tab previews too.
- Browser downloads retry automatically after a connection reset or refusal. The browser improvements come from [Eddy 0.6.46-beta](https://github.com/arcbaseproject/Eddy/releases/tag/v0.6.46-beta).

[Signed F-Droid APK](https://github.com/jmm1112/Vedic/releases/download/v0.0.5/vedic-fdroid-release.apk) · [Known issues](docs/KNOWN_ISSUES.md)

**SHA-256** `6e585f3038f32fb0c49deec98444cbc793a6d443a684c799bd4d2d4576a618ea`

All 176 focused tests passed. The APK signing certificate matches v0.0.4, and 16 KB alignment verification passed. [Verification details](docs/HANDOVER.md#2026-12-14--vedic-005)

---

# Vedic `v0.0.4` (Build `4`)

- Browser playback controls stay available when you pause. Use Play to resume or jump 10 seconds backward or forward.
- Browser messages, notifications, settings and exports use the Vedic Browser name.
- Saved notes and AI formatting results open with styled headings, lists and emphasis. Note cards show formatted excerpts, and **Edit note** opens the Markdown source.
- Choosing, replacing or removing a Browser wallpaper updates the open start page.

**Download:** [Signed F-Droid APK](https://github.com/jmm1112/Vedic/releases/download/v0.0.4/vedic-fdroid-release.apk)

**SHA-256** `2169cb9786733ba0520c208e9b2c4dbd1e261dc26a4b6ea2c6ca201c087d8029`

All 138 automated tests passed. Android 17 emulator checks covered playback controls, the Browser error message, and formatted note display. See the [verification details](docs/HANDOVER.md#2026-12-13--vedic-004) and [known issues](docs/KNOWN_ISSUES.md).

---

# Vedic `v0.0.3` (Build `3`) — Vedic Browser Rendering & Slow-Network Fixes, Eddy `0.6.45-beta` & In-App Updater

### Highlights
Updated Vedic Browser with the latest compatible Eddy Browser (`0.6.45-beta` `b369678`) improvements and enhanced loading stability across different network conditions, while preserving Vedic's centralized appearance, navigation, and settings integration.

### New
- **Eddy Browser `0.6.45-beta` Upstream Improvements (`b369678`):**
  - Multi-copy bookmark removal chooser (`BookmarkManager.ToggleResult`, `BookmarkDao.forUrl`, localized `choose_bookmark_to_remove` across all 8 locales).
  - Private-session download isolation (`privateSessionEpoch`, `privateDownloads` mutex, `sessionOpen` guard, `Transfer` redirect tracking, and malformed `data:` URI error reporting).
  - Same-mode adjacent tab selection on close and `alwaysIncognito` last-tab close handling.
- **In-App F-Droid Release Updater:** Background `VedicUpdateDownloadWorker`, `VedicUpdateDownloader`, and signing-certificate-verified `VedicUpdateInstaller` (`REQUEST_INSTALL_PACKAGES` excluded from `playstore` release manifest).

### Improved
- **Browser Loading-State Management & Homepage Transitions:** Replaced the single boolean `painted` flag with explicit `BrowserLoadingStage` transitions (`IDLE_HOME`, `STARTING`, `LOADING_BEFORE_FIRST_PAINT`, `AWAITING_VISUAL_COMMIT`, `CONTENT_VISIBLE`, `ERROR`, `RENDERER_RECOVERY`), monotonic `navigationId`/`pendingUrl` tracking, and pre-paint Stop restoration to Home.
- **Slow-Network Responsiveness & Performance:** Adopted upstream asset-first regex-free `ContentBlocker` (`isDomain()`) with a Vedic non-blocking main-thread `awaitFirstLoad()` guard, eliminated duplicate startup filter reloading (`.drop(1)`), and scoped horizontal swipe `graphicsLayer(clip = true)` strictly to active drags.
- **WebView Rendering Stability, Appearance Sync & Navigation Compatibility:** Synced unpainted WebView surfaces live across Light, Dark, and AMOLED Dark without recreating WebViews or forcibly darkening webpages, paired `ON_RESUME` with `webView.onResume()`, and hardened `VedicAppShell.bottomNavigationOverlapPadding` against `NaN`, `±Infinity`, negative padding, and spring overshoot.

### Fixed
- **Unintended White Areas Above & Below Browser Content:** Eliminated `#FFFFFF` surface bleed above the browser toolbar and behind Vedic's floating pill navigation bar by painting root/inset containers with the active theme surface prior to `.eddyHostBottomInsets(...)`, enforcing `.zIndex(1f)` chrome ordering, and clipping WebView/swipe layers (`.clipToBounds()` + `clipToOutline = true`).
- **Temporary Completely Blank White Browser Screens:** Ignored premature `about:blank`, `chrome-error://`, premature `100%` progress during `STARTING`, and stale-WebView callbacks (`tab.webView !== view`), and reset reused WebViews on every new `TabManager.load()`.
- **Cross-Theme Rendering Inconsistencies & Upstream Bugs:** Resolved Light, Dark, and AMOLED Dark pre-paint flashes, multi-copy bookmark deletion edge cases, private-session download leakage, and tab-close mode switching.

### Build Verification (`2026-12-12`)
- **Automated Regression & Static Gates:** **`197` tests across `69` suites (`0` failures, `0` errors, `0` skipped)** spanning all 26 test-containing modules (`:feature:research-browser` `90`, `:app` browser/settings `9` incl. all `5` tests in `BrowserRenderingRegressionTest`, `:feature:settings` `4`, `:core:navigation` `5`, `:core:model` `6`, `:core:localisation` `5`, plus all `20` unrelated `:core:*`/`:data:*`/`:feature:*` modules `78`), `detekt` (`0` issues), and `:feature:research-browser:assembleRelease` (`BUILD SUCCESSFUL`).
- **Verified Debug APKs (`versionCode = 3`, `versionName = "0.0.3"`):**
  - `app/build/outputs/apk/fdroid/debug/vedic-fdroid-debug.apk` (`154M`, SHA-256 `818f1a383ccdff797497f60fbcc6dcb7cc1d6d747c24a5d295c13d1bfcc563fa`)
  - `app/build/outputs/apk/playstore/debug/vedic-playstore-debug.apk` (`154M`, SHA-256 `e551c3347a3790332d474efb7736e9e08506eac712ffbd091c41a4b225d22214`)
- **Hardware Status:** Physical-device/emulator E2E visual and slow-network walkthrough remains pending on target Android hardware.

---

# Vedic `v0.0.2` — Vedic Browser, Zero-Setup Keyless AI & Inline Scripture Control (`Build 2`)

> **Ancient Wisdom. Modern Understanding.**  
> **Vedic** is an offline-first, privacy-respecting native Android Hindu scripture library, Sanskrit Learning Academy, Knowledge Hub vault, research browser, and citation-verified AI study companion built in Kotlin & Jetpack Compose with **Material 3 Expressive**.

---

## What's New in `v0.0.2`

### 1. Zero-Setup Free Keyless Cloud AI Gateways (**Pollinations AI** Default)
- **Instant AI Without an API Key:** Vedic now ships built-in keyless cloud gateways — **Pollinations AI** (`https://text.pollinations.ai/openai`, default `openai-fast`, **new fresh-install default provider**), **LLM7.io Gateway** (`https://api.llm7.io/v1`, default `gpt-oss:20b`), and **AI Horde** (`https://aihorde.net/api`, guest queue + async polling), plus **`+ Custom Free Gateway`** support in **Settings → Vedic AI**.
- **Seamless First-Run Upgrade & Preserved Keys:** Fresh installs default to **Pollinations AI** instead of an unconfigured NVIDIA profile, and `0.0.1` upgrades automatically promote unconfigured NVIDIA defaults once while **preserving every existing saved API key, verified provider, local Ollama/`llama.cpp` server, and LiteRT-LM setup**.
- **Honest Controls & Privacy Compliance:** Keyless gateways show `"Free · No Key"` badges, unlock active model switching immediately, allow optional custom token upgrades, gracefully report anonymous cooldown/quota responses (`402` / `429`), still require explicit **Cloud AI Privacy Consent** (with an anonymous shared-gateway warning), and are strictly blocked whenever **Local-Only Privacy Mode** is active.

### 2. Native **Vedic Browser** Enabled by Default (`:feature:research-browser` · Eddy `Apache-2.0`)
- **Visible by Default on Bottom Navigation & Top Toolbar:** The **Vedic Browser** tab (`showResearchBrowserInNavBar`) now defaults to **ON** on fresh installs and via a one-time `v0.0.2` upgrade migration (preserving any future toggle change in **Settings → Design & Navigation**), with the browser toolbar now defaulting to **Top** (configurable in **Browser Settings → Browser interface**) and hardened scroll-to-hide bottom padding bounds (`VedicAppShell`) preventing negative-padding crashes during fast flings.
- **Powered by Open-Source Eddy Browser (`v0.6.44-beta`, Apache-2.0):** Runs natively on Android System WebView + Jetpack Compose Material 3 Expressive with lazy startup, live dynamic Vedic app icon branding (`VedicDynamicAppLogo`), coordinated visible navigation bar insets, live palette/AMOLED/motion synchronization (`EddyAppearanceAdapter`, keeping website darkening independent of AMOLED), centralized **Settings → Browser Settings**, privacy/content filters, PiP playback, biometric password vault, downloads, and strict isolation from Vedic AI.

### 3. Inline Browser Page Chat & Toggleable **Use Scripture References**
- **Scrollable Multi-Turn Page Chat:** Summaries and follow-up questions stay together in a single scrollable transcript with the composer fixed below; regular conversations persist into **Vedic AI → Chat history → Browser** while Incognito sessions remain temporary.
- **Persistent `Use scripture references` Toggle:**
  - **ON (Default):** Grounds browser summaries and questions against offline verified verses in your Reader with clickable scripture citations and contextual cross-check actions.
  - **OFF:** Switches inline browser AI into **pure webpage assistant mode** — summarizing and answering page questions directly without triggering Reader RAG lookup or scripture citations.
- Supports `Summarize`, `Key Takeaways`, `Explain Simply`, `Quotes & Terms`, custom page Q&A, 12-language output selection, one-tap **Save to Vedic Notes**, and seamless **Continue in Vedic AI** thread handoff.

### 4. Restored Corpus Parity, Flavor Packaging & Static Quality
- **Restored `701` MIT Hindi Bhagavad Gita Translations:** Restored the bundled `vedic_corpus.db` dataset containing all `701` MIT-licensed Hindi Gita translations (`2,103` total Gita translations across `18` chapters + `13` classical commentators) alongside all `41` bundled offline `.vpack` scriptures (`143,997` passages).
- **Restored Release Naming & Flavors:** Bumped `versionCode = 2` (`0.0.2`), restored `vedic-<flavor>-<buildType>.apk` output naming (`fdroid` & `playstore` product flavors), fixed all Vedic Detekt findings, and added a vendored upstream-only baseline (`config/detekt/baseline.xml`).

---

## Core Platform Highlights

- **41-Edition Offline Corpus (`143,997` Passages):** Zero-account, zero-telemetry offline library covering Vedas, Upanishads, *Valmiki Ramayana*, *Mahabharata BORI CE*, *Bhagavad Gita*, Puranas, *Odia Bhagabata* (`52,899` verses), *Ramcharitmanas*, *Shri Hanuman Chalisa*, Darshanas, *Chanakya Niti*, Smritis, Jyotisha, and Ayurveda.
- **13-Mode Immersive Reader & 11-Script Transliterator:** 16 customizable sections, 3-tier universal Hindi/English offline Word Meaning (`984` terms + sandhi/morphology breakdown), 23 offline sacred paintings, and full English / Hindi (`हिन्दी`) / Odia (`ଓଡ଼ିଆ`) UI localisation.
- **Sanskrit Learning Academy (`Study` Tab) & Keep-Style `Notes` Vault:** 6 guided lessons, 48-letter Varṇamālā, 12 Sandhi rules, Vibhakti/Lakāra tables, SM-2 flashcards, quizzes, 2-column Keep-style cards with 10 colours, gallery/camera photo attachments, `[[WikiLinks]]`, Knowledge Graph, and AES-256-GCM `.vedicbackup`.
- **Three Decoupled Design Engines:** **Aether Prism** (Liquid Glass, default), **Vedic Silk** (Material 3 Expressive), and **Himalayan Mist** (Frosted Blur) × Classic / Modern Floating Pill navigation × `13` WCAG-AA palettes (default **`Minimal Vedic`** `#AC4A12`) × AMOLED Dark × `6` Odia sacred geometry backgrounds × `10` adaptive icons.

---

## Downloads & Integrity Verification (`v0.0.2` F-Droid Focus)

| Package | File Name | Size | SHA-256 Checksum |
| --- | --- | ---: | --- |
| **F-Droid / FOSS APK** | `vedic-fdroid-release.apk` | `119.34 MiB` (`125.14 MB`, `125,141,035` B) | `0A885E8FCE2457D397E13D9C7690B1752D109A6A8F11BF3A000134D92FBAFACB` |

- **Requirements:** Android `8.0` Oreo or higher (`minSdk = 26`, `targetSdk = 36`, `16 KB` page-aligned native libraries).
- **Release Signing Certificate (`RSA-4096`) SHA-256 Fingerprint:**  
  `87:54:BE:26:3D:4B:55:52:D2:DA:6A:D0:F4:3B:08:10:11:30:AA:B5:48:F1:69:4B:67:06:24:74:B0:BF:33:67`
- **Automated Quality Gate Results (Verified Post-Final-Edit):** `detekt` (`0` issues beyond vendored upstream `config/detekt/baseline.xml`), targeted 5-module suite at `18b1f13` (`122` tests across `31` XML reports, `0` failures, `0` skipped — following full `6e9ce64` regression pass of `72` unique XML suites / `207` tests and `verifyRoborazziPlaystoreDebug`), `:app:lintFdroidRelease` (`0` errors, `70` warnings), `:app:assembleFdroidRelease` (`zipalign -c -P 16 4` & `apksigner verify` pass), and `tools/security_scan.py` (`535` files scanned, `0` leaks).
