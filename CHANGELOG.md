# Changelog — Vedic

All notable changes for official public releases of Vedic are documented in this file.

## [Unreleased]

## [0.0.5] — Android Splash Screen and Browser Privacy (2026-12-14)

### Added

- Browser Settings → Privacy & security → Clear browsing data has separate choices for **Clear now** and **Clear when I leave**. On exit, you can choose browsing history and open tabs, cookies and site data, cache, download history, or site permissions.

### Fixed

- Browser downloads retry automatically after a connection reset or refusal. Clearing browsing history on exit also removes tab previews. These improvements are adapted from [Eddy 0.6.46-beta](https://github.com/arcbaseproject/Eddy/releases/tag/v0.6.46-beta).
- Vedic launches with one splash screen. Android 12 and newer animate the Vedic emblem and compact orbit, then fade and scale the same splash away. Android 8–11 show a static emblem before the exit transition.

## [0.0.4] — Vedic Browser Controls and Formatted Notes (2026-12-13)

### Fixed
- Browser start-page wallpapers update when you choose, replace, or remove an image in Browser Settings.
- Browser audio and video show a media card in Android’s notification panel. Pause keeps the card available for up to 10 minutes, with Play and 10-second backward and forward controls.
- Browser notifications, error pages, settings, and file exports use the Vedic Browser name.
- Notes render AI-formatted text after applying it. Saved notes open in a formatted reading view, and note cards render Markdown excerpts. Tap **Edit note** to change the Markdown source.

## [0.0.3] — Vedic Browser Rendering & Slow-Network Fixes, Eddy 0.6.45-beta & In-App Updater (2026-12-12)

### Added
- **F-Droid In-App Updater:** F-Droid release builds download Vedic updates from **App Update**, with animated progress, cancellation, retry, and APK verification before opening Android's install confirmation.
- **Eddy Browser `0.6.45-beta` Upstream Update (`b369678`):** Integrated multi-copy bookmark removal chooser (with 8 localized `choose_bookmark_to_remove` strings), faster asset-first `ContentBlocker` loading with regex-free domain validation and no duplicate startup reload, private-session download epoch/mutex race fixes, redirected download validator tracking, `saveDataUri` failure handling, and same-mode / `alwaysIncognito` tab-close fixes—while preserving centralized Vedic Appearance, top toolbar default, and API 26–28 compatibility.

### Fixed
- Restored all 701 licensed Hindi Bhagavad Gita translations and Hindi full-text search in the bundled starter database.
- **Vedic Browser White Bands & Full-Screen White Flash (Light, Dark & AMOLED Dark):**
  - Eliminated unintended pure-white (`#FFFFFF`) bands above the browser toolbar and behind Vedic's floating bottom navigation bar by painting theme surfaces before host insets, clipping the WebView container (`clipToBounds` + `clipToOutline`), elevating browser `Chrome` via `zIndex(1f)`, and scoping horizontal tab-swipe `graphicsLayer(clip = true)` to active drags only.
  - Eliminated temporary blank white browser screens with missing toolbar/homepage on slow networks by introducing an explicit `BrowserLoadingStage` state machine (`navigationId` / `pendingUrl`), matching unpainted/reused/errored WebView surfaces to the live Vedic theme background until validated visual commit (restoring normal web canvas on commit without forcibly darkening websites), ignoring premature `about:blank` / `chrome-error://` / stale-WebView callbacks, pairing `ON_RESUME` `webView.onResume()`, and preventing main-thread stalls in `ContentBlocker.awaitFirstLoad()`.
  - Hardened `bottomNavigationOverlapPadding` against `NaN`, `±Infinity`, and negative inputs alongside the existing spring overshoot fix.

## [0.0.2] — Vedic Browser Page Chat, Default Keyless Cloud AI & Inline Controls (2026-12-11)

*Second public signed F-Droid release (`versionCode = 2`) promoting the native Eddy-powered Vedic Browser (with bottom tab enabled by default, top toolbar default, scrollable page chat, and **Use scripture references** toggle), introducing zero-setup free keyless cloud AI gateways (**Pollinations AI** as default), fixing browser scroll-to-hide layout padding, and restoring the full 701-verse MIT Hindi Bhagavad Gita corpus and APK flavor packaging.*

### Added
- **Zero-Setup Free Keyless Cloud AI Gateways:**
  - Added built-in keyless cloud providers (**Pollinations AI** at `https://text.pollinations.ai/openai` set as the new fresh-install default provider replacing unconfigured NVIDIA, **LLM7.io Gateway** at `https://api.llm7.io/v1`, and **AI Horde** async submit/poll at `https://aihorde.net/api`), plus **`+ Custom Free Gateway`** support under **Settings → Vedic AI**.
  - Users can now use Vedic AI immediately without obtaining or verifying an API key, with `"Free · No Key"` badges, unlocked model selection (`AiProviderProfile.requiresAuthKey = false`), optional API-key token support, explicit cloud-consent privacy notices for anonymous gateways, HTTP `402`/`429` cooldown/rate-limit handling (`AiClientException.RateLimited`), and strict enforcement of **Local-Only Privacy Mode** (blocking keyless gateways alongside BYOK cloud endpoints).
  - Existing configured BYOK keys and local Ollama/`llama.cpp`/LiteRT-LM backends are preserved cleanly; unconfigured `nvidia-cloud` defaults auto-upgrade once to `pollinations-free` (`promoteDefaultFreeCloudProviderOnce`).
- **Browser Inline Page Chat & Toggleable Scripture References:**
  - Added multi-turn **Vedic Browser** page chat keeping summaries and follow-up replies in one scrollable transcript with composer positioned cleanly below the transcript; regular threads persist to **Vedic AI → Chat history → Browser** while Incognito chats remain temporary.
  - Added a persistent **Use scripture references** Material 3 switch inside the **Vedic Browser** inline AI sheet (`AiInferencePreferences.browserAiCrossCheckScriptures`, default `true`), allowing users to toggle between Reader RAG scripture citations and pure webpage summarization/Q&A.
- **Native Research Browser Integration (`:feature:research-browser`, Eddy Browser `Apache-2.0`):**
  - Integrated open-source **Eddy Browser** (`v0.6.44-beta`, Apache License 2.0, `https://github.com/arcbaseproject/Eddy`) natively on Android System WebView + Material 3 Expressive with lazy `EddyRuntimeHost` startup, **Vedic Browser** Start Page branding (`VedicDynamicAppLogo`), visible Vedic navigation bar coordination, **Vedic AI** inline page research sheet (12-language output, **Save to Vedic Notes**, **Continue in Vedic AI** thread handoff), live `EddyAppearanceAdapter` palette/AMOLED/motion sync (keeping `darkenPages` independent of AMOLED), centralized **`Settings → Browser Settings`** (`SettingsBrowserRoute`), one-time `VedicBrowserDataMigrator`, and Play-compliant permissions/isolation.

### Changed & Fixed
- **Vedic Browser Nav Tab & Top Toolbar Defaults:** Enabled `UserThemeConfig.showResearchBrowserInNavBar = true` for fresh installs alongside a one-time upgrade migration (`migrateDefaultsForBrowserTabOnV002Once`), and defaulted `Settings.toolbarPosition` to Top on fresh installs/resets (configurable in **Browser Settings → Browser interface**).
- **Browser Scroll-to-Hide Padding Fix:** Constrained the browser's bottom navigation clearance across spring scroll-to-hide animations in `VedicAppShell` to prevent `IllegalArgumentException: Padding must be non-negative` crashes during fast scrolls.
- **Bumped Version & Restored Release Packaging:** Updated app version to **`0.0.2`** (`versionCode = 2`), restored `base { archivesName.set("vedic") }`, restored `fdroid` and `playstore` `productFlavors` in `app/build.gradle.kts`, and restored all **`701` MIT Hindi Bhagavad Gita translations** inside `app/src/main/assets/vedic_corpus.db` (`2,103` total bundled Gita translations across all 18 chapters).
- **Code Quality & Static Analysis:** Resolved all Vedic Detekt findings (`ComplexCondition`, `ReturnCount`, `TooGenericExceptionCaught`, `ThrowsCount`) and added `config/detekt/baseline.xml` strictly scoped to vendored upstream `app/eddy/browser/` sources.

### Release Artifact (`vedic-fdroid-release.apk`)
- **F-Droid / FOSS APK:** `vedic-fdroid-release.apk` (`119.34 MiB` / `125.14 MB`, `125,141,035` B · SHA-256 `0A885E8FCE2457D397E13D9C7690B1752D109A6A8F11BF3A000134D92FBAFACB`, `16 KB` zipaligned & V2 RSA-4096 verified).

## [0.0.1] — 1st Release APK (2026-12-09)

*First public signed production release (`versionCode = 1`) shipping full offline access to 41 verified authentic scriptures, 701 MIT Hindi + 1,402 PD English Bhagavad Gita translations, bilingual Hindi/English offline word meanings across all 41 scriptures, the 13-mode Immersive Reader, Sanskrit Learning Academy, Google Keep-style Knowledge Hub Notes, 100% user-configured Vedic AI with inline prompt editing, a full Vedic Research Browser with built-in viewers and Incognito biometric lock, and Aether Prism Material 3 Expressive design.*

### Added
- **Offline Corpus (`41` Editions · `143,997` Passages):**
  - Pre-populated 701-verse *Bhagavad Gita* SQLite corpus (`1,402` public-domain English translations, `701` MIT Hindi translations aligned across all 18 chapters incl. Ch. `13.1`/`13.2`, `13` classical Sanskrit commentators + Swami Sivananda, preserving Ch. `13.1` alongside standard 700-verse numbering and Vedic accents).
  - Idempotent automatic offline `.vpack` bootstrap (`BundledCorpusBootstrapper` `v8.0.0`) delivering `41` SHA-256 verified scriptures with monotonic `verseOrder` and Devanagari `titleHi` section headings across all `41/41` scriptures (including *Bhagavad Gita* `701/701` Hindi, *Shri Hanuman Chalisa* `43/43` Hindi, *Chanakya Niti* `276/343` Hindi, *Ramcharitmanas* `2,247` Awadhi Devanagari, *Odia Bhagabata* `52,899` verses, Vedas, Upanishads, Epics, Puranas, Darshanas, Smritis, Jyotisha, and Ayurveda).
- **Immersive Reader, Universal Word Meaning & Multilingual Support:**
  - `13` reading modes (`HorizontalPager` paged e-book and continuous scroll), `16` configurable reading sections, `6` surface themes (`Match App Theme` default), and `23` unique bundled classical sacred artworks retained cleanly under R8.
  - Universal 3-tier **Word Meaning** across all `41` scriptures (`OfflineWordMeaningResolver` & `DEVA_LEXICON_HI` / `ENGLISH_VEDIC_LEXICON_HI` 984-term bilingual English & Hindi glossary for Sanskrit/Vedic/Odia/Awadhi + inflection/samasa/sandhi breakdown, bundled glosses, Hindi study summaries in `ScriptureExplanationResolver`, and cached user-AI word meanings) plus bidirectional Odia ↔ Devanagari & `11`-script Indic transliteration and full English, Hindi (`values-hi`), and Odia (`values-or`) localisation.
- **Sanskrit Learning Academy & Vedic Notes Vault:**
  - Promoted dedicated **Study** tab with 2-column M3E curriculum grid, `6` guided lessons, `48`-letter Varṇamālā, `12` Sandhi rules, Vibhakti/Lakāra tables, SM-2 spaced-repetition flashcards, quizzes, reading plans, and inline AI Sanskrit Guru.
  - 13-section Google Keep-style **Notes** vault (`10` adaptive colours, gallery/camera photo attachments, category `Tune` filter menu, expandable speed-dial FAB, Markdown editor with undo/redo, `[[WikiLinks]]`, `#tags`, knowledge graph, inline AI Formatter, and AES-256-GCM `.vedicbackup` export/restore in centralized `Settings → Backup & Data Management`).
- **Privacy-First Vedic AI, Inline Prompt Editing & Full Vedic Research Browser:**
  - `16` scripture research & study modes with strict 12-language reply control, `PromptInjectionGuard`, SQLite-backed `CitationValidator`, and Gemini/ChatGPT-style **inline user prompt editing & regeneration** across BYOK cloud providers (NVIDIA NIM at `https://integrate.api.nvidia.com/v1`, Gemini, OpenAI, Anthropic, Groq, OpenRouter with Hardware Keystore + Tink AEAD), local LAN Ollama/`llama.cpp`, and on-device LiteRT-LM (`0.18.0`).
  - Full **Vedic Research Browser** (optional top-level tab toggle in `Settings → Design & Navigation`, also directly discoverable via Settings Search `"browser"`, `"research"`, or `"incognito"`) with **Vedic Shield & Privacy** (balanced/aggressive/off modes, per-site overrides, 30-min pause, ads/trackers/CMP banner/tracking-param blocking, malware guard, HTTPS upgrades, script & fingerprinting defenses, allowlist, live toolbar badge, and Material 3 Expressive / Liquid Glass / Frosted Glass / AMOLED styling), deep inline Vedic AI page research sheet, Firefox-style icon-only Search Engine chip expanding to icon+name menu with **Google AI Mode**, **DuckDuckGo**, **Google**, **Startpage**, **Brave**, **Wikipedia**, **Qwant**, & custom `%s` search engines, Clean / Minimal / Research Hub home customization, `+` tab creation with edge-aligned swipe-to-close (zero centered delete bleed-through on selected cards) + 5-second Undo bar, Chrome-style Incognito Lock (OS Fingerprint/Face/`KeyguardManager` credential fallback + salted SHA-256 custom passcode fallback, session persistence across tab navigation, auto-prompt on entry/return, `FLAG_SECURE`), OkHttp Download Manager (live speed, ETA, pause/resume/retry) with built-in Photo, Media3 Video, PDF (`PdfRenderer`), Word (`.docx`), Excel (`.xlsx`/`.csv`), PowerPoint (`.pptx`) & Code/Text Viewers, granular Search & Browsing History clearing (`Today`, `This Week`, `This Month`, `All Time`), WebView/backdrop crash isolation & parent-detachment cleanup, and **Web Rendering & AMOLED Dark (Beta)** inside Browser Settings.
- **Home, Visual System, Audio, Widgets & Self-Updater:**
  - Compact vertical spacing between Devanagari original text and IAST transliteration inside Home → **Today's Verse**.
  - Three decoupled design engines (**Aether Prism** default liquid glass, **Vedic Silk** M3E, **Himalayan Mist** frosted blur) × scroll-hidden **Modern Floating Pill** / Classic nav bars × **`13` WCAG-AA palettes** with **`Minimal Vedic`** (`#AC4A12`) now set as the default fresh-install palette matched to the default `MINIMAL_VEDIC` launcher icon × `AMOLED Dark` × `6` Odia sacred geometry backgrounds × `10` adaptive launcher icons with optional bidirectional Theme ↔ App Icon colour sync.
  - Updated official Vedic companion URL across **About Vedic** (`Settings → About → Contact → Website`), README, and assets to `https://vedicc.netlify.app/`.
  - Media3 foreground service + TTS recitation (`AUTHENTIC_CHANT` vs `SYNTHETIC_TTS`), Glance Daily Verse & Reading Streak widgets, and Play-compliant GitHub Releases in-app update checker (`jmm1112/Vedic`, 24-hour `VedicUpdateCheckWorker`, dedicated Changelog, Licences & App Update screens).
- **Verified AI Key Gate, Endpoints & Browser Search Engine + AMOLED Polish:**
  - Cloud AI model IDs remain hidden until a valid API key is entered and verified (`AiProviderProfile.isApiKeyVerified` backed by SHA-256 signature checks inside Tink-encrypted `EncryptedCredentialStore`); NVIDIA AI (NIM) now selects **`nvidia/nemotron-3-ultra-550b-a55b`** upon verification (user-changeable afterward), with URL normalization audited across NVIDIA, Gemini, OpenAI, Groq, Anthropic, and Ollama endpoints.
  - Upgraded Research Browser search engine selector with custom Canvas vector brand icons (`DuckDuckGo`, `Google`, `Google AI Mode`, `Startpage`, `Brave`, `Wikipedia`, `Qwant`), labeled **Web Rendering & AMOLED Dark (Beta)** in Browser Settings, and fixed Force Dark AMOLED browser contrast (`BrowserNewTabStartPage`, omnibox, toolbars, tab cards, and upgraded DOM/CSS MutationObserver injection) when enabled under Light or Dark themes.

### Release Packaging Focus (`vedic-fdroid-release.apk`)
- Focused `v0.0.1` distribution on the 100% FOSS F-Droid release build and store readiness:
  - Disabled unsolicited startup and background update-check polling specifically in `fdroid` builds (`MainViewModel.kt`, keeping manual `Settings -> Check for Updates` user-initiated).
  - Added root `LICENSE` (`Apache-2.0`), F-Droid-compliant `fastlane/metadata/android/en-US/` (trimmed `short_description.txt` without trailing dot, `<500`-char `changelogs/1.txt`, `8` `phoneScreenshots/` PNGs), [`docs/fdroid/com.vedic.app.yml`](docs/fdroid/com.vedic.app.yml), and [`docs/FDROID_PUBLISHING_GUIDE.md`](docs/FDROID_PUBLISHING_GUIDE.md).
  - `vedic-fdroid-release.apk` (`124,179,164` B · `118.43 MB`, SHA-256 `5F68C8115E4E78693F16B1C388BA361DC4C480CE9FCE65D3CD9CCA599FF8D155`, `16 KB` zipaligned & RSA-4096 `apksigner` verified, zero Firebase/GMS stubs, zero Play `DependencyInfo`)
  - Local `fdroid` debug variant (`vedic-fdroid-debug.apk`); Play Store `.aab`/`.apk` targets remain configured for separate release builds.
