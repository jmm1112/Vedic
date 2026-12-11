# AI Agent Handover — Vedic

**Last Updated:** 2026-12-11  
**Version:** `0.0.2` (`versionCode = 2` · Signed F-Droid Release Ready)

---

## 1. Current Development Objective

Pulled upstream `444a3fc` (`feat(browser): integrate native Eddy Browser module and settings`), restored missing `v0.0.1` assets and Gradle packaging, and completed all **`v0.0.2`** enhancements plus full test/lint/Roborazzi/release verification for **`vedic-fdroid-release.apk`**:
1. Restored `app/src/main/assets/vedic_corpus.db` (`701` MIT Hindi Bhagavad Gita translations / `2,103` total translations), `base { archivesName.set("vedic") }`, and `fdroid`/`playstore` `productFlavors`.
2. Enabled **Vedic Browser** bottom navigation tab by default (`showResearchBrowserInNavBar = true` + one-time `migrateDefaultsForBrowserTabOnV002Once()`).
3. Upgraded app version to **`0.0.2`** (`versionCode = 2`) with updated in-app Changelog, `CHANGELOG.md`, `RELEASE_NOTES.md`, Fastlane `changelogs/2.txt`, `docs/fdroid/com.vedic.app.yml`, and `README.md`.
4. Added persistent **"Cross-check with Scriptures (Reader)"** toggle (`AiInferencePreferences.browserAiCrossCheckScriptures`) inside Browser inline AI (`VedicBrowserInlineAiSheet`).
5. Integrated **free keyless cloud AI gateways** (**Pollinations AI** as new default active provider, **LLM7.io Gateway**, **AI Horde** async submit/poll, and **`+ Custom Free Gateway`**) while preserving all existing saved BYOK keys and local Ollama/`llama.cpp`/LiteRT-LM configurations.

---

## 2. Most Recent Completed Work (`v0.0.2`)

1. **Corpus & Packaging Restoration (`app/`, `build.gradle.kts`, `config/detekt/baseline.xml`):**
   - Restored `vedic_corpus.db` from `04f19c8` so all `701` MIT Hindi Gita translations pass `CorpusAssetIntegrationTest` (`translations = 2103`).
   - Restored `archivesName = "vedic"`, `fdroid`/`playstore` product flavors, bumped `versionCode = 2` / `versionName = "0.0.2"`, resolved all 4 Vedic Detekt findings cleanly, and added `config/detekt/baseline.xml` scoped strictly to vendored `app/eddy/browser/` sources.
2. **Browser Nav Tab Default ON & Inline Scripture Cross-Check Toggle (`:core:model`, `:core:datastore`, `:core:ai`, `:app`):**
   - Set `UserThemeConfig.showResearchBrowserInNavBar = true` and called `migrateDefaultsForBrowserTabOnV002Once()` in `MainViewModel.init`.
   - Added `AiInferencePreferences.browserAiCrossCheckScriptures: Boolean = true`, conditional RAG vs pure webpage `streamDirectAssistant` routing in `VedicBrowserAiViewModel`, and Material 3 `Switch` toggle in `VedicBrowserInlineAiSheet`.
3. **Free Keyless Cloud AI Gateways (`:core:network`, `:core:ai`, `:feature:ai`, `:feature:settings`):**
   - Added `AiProviderKind.KEYLESS_CLOUD` (`pollinations-free`, `llm7-free`, custom gateways) and `AiProviderKind.AI_HORDE` (`ai-horde-free`), HTTP `402`/`429` `RateLimited` mapping in `AiNetworkClient`, `"Free · No Key"` UI badges, unlocked model selection without requiring an API key, optional token entry, cloud privacy consent notices, and one-time upgrade promotion `promoteDefaultFreeCloudProviderOnce()`.
4. **Release Documentation & Metadata (`CHANGELOG.md`, `RELEASE_NOTES.md`, `README.md`, `PRIVACY_POLICY.md`, `AGENTS.md`, `fastlane/`, `docs/`):**
   - Updated in-app `0.0.2` Changelog, `346`-char `fastlane/metadata/android/en-US/changelogs/2.txt`, `docs/fdroid/com.vedic.app.yml`, `CHANGELOG.md`, `RELEASE_NOTES.md`, `README.md`, `PRIVACY_POLICY.md`, `AGENTS.md`, `docs/PROJECT_STATUS.md`, `docs/FEATURE_STATUS.md`, and `docs/HANDOVER.md`.

---

## 3. Build & Test Verification (Observed After Final Code Edits)

| Check / Artifact | Result | Verified Details |
| --- | --- | --- |
| `detekt` | **Passed** | `0` issues beyond vendored upstream `config/detekt/baseline.xml` |
| Unit & Compose Suites (`testDebugUnitTest`, `:app:testFdroidDebugUnitTest`, `:core:model:test`, `:core:localisation:test`, `:core:navigation:test`) | **Passed** | `72` unique JUnit XML suites, `207` tests (`79` suites / `233` tests across both `:app` flavors), `0` failures, `0` errors, `0` skipped |
| `:app:verifyRoborazziPlaystoreDebug` | **Passed** | Visual regression baselines verified (exit `0`) |
| `:app:lintFdroidRelease` | **Passed** | `0` errors (`70` warnings) |
| `:app:assembleFdroidRelease` | **Passed** | `app/build/outputs/apk/fdroid/release/vedic-fdroid-release.apk` · `125,124,651` B (`119.33 MiB` / `125.12 MB`) · SHA-256 `2EE491C82CC37815AB063A9023E77D65A675665EFEE410BC5AE08EF3867E53A5` · `zipalign -c -P 16 4` & `apksigner verify` pass |
| `pytest tools/data-pipeline/tests` | **Passed** | `10 passed` in `7.19s` |
| `tools/security_scan.py` | **Passed** | `535` source/config files scanned, `0` secret leaks, `0` forbidden/GPL artifacts, MASVS checks pass |
| Live Emulator / Physical Device Run | **Not Run Here** | No ADB device/emulator attached in this build environment |

---

## 4. Known Limitations & Next Actions

- **Git Commit / Push / Tag (`v0.0.2`):** Uncommitted local changes remain intentionally uncommitted pending explicit user authorization; once approved, commit cleanly, tag `v0.0.2`, push to `origin/master`, and upload `vedic-fdroid-release.apk` with [`RELEASE_NOTES.md`](../RELEASE_NOTES.md) to GitHub Releases.
- **Physical-Device E2E Checklist (`ISS-005`):** Install `vedic-fdroid-release.apk` on physical Android 8.0–16 hardware to manually verify WebView/PiP/biometric vault and live Pollinations/AI Horde queries on device, plus any `.litertlm` local model bundle testing.
