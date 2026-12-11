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
