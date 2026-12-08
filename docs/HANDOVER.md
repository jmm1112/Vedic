# AI Agent Handover — Vedic

**Last Updated:** 2026-12-08  
**Version:** `0.2.0-alpha` (`versionCode = 2`)  

---

## 1. Current Development Objective

Completed the **Complete Shri Hanuman Chalisa Library Addition (`41` Bundled Packs, `143,997` Passages), Untruncated Full Chapter/Section Names Across All Scriptures, and Horizontal `Scholar Reviewed` Provenance Badge Fix**.

---

## 2. Most Recent Completed Work (`v0.2.0-alpha`)

1. **Complete Shri Hanuman Chalisa Added to Offline Library (2026-12-08):**
   - Built and bundled `app/src/main/assets/packs/hanuman-chalisa.vpack` (`41,792` bytes, verified SHA-256 in `pack_catalog.json`) with all **43 authentic verses** by Goswami Tulsidas (2 Opening Dohas, 40 Chaupais, 1 Closing Doha), 2-line couplet Devanagari & transliteration, complete word-by-word meanings, English & Hindi translations, and devotional study guides (Public Domain original text + Apache-2.0 `sanatan-learnings/hanuman-gpt`).
   - Wired `hc`/`hanuman-chalisa` into `PassageUrnResolver.kt`, `PlannedCatalogRegistry.kt`, and `BundledCorpusBootstrapper.kt` (`v6.0.0`, automatically installing `hanuman-chalisa` on existing devices without restoring user-deleted packs). Dedicated Hanuman Bhakti artwork (`img_hanuman_bhakti_1796665489573`) displays automatically in both Library and Immersive Reader.
2. **Full Untruncated Chapter & Section Names Across All Scriptures (2026-12-08):**
   - Removed `maxLines = 1` + ellipsis truncation on both English and original-script section titles in `ScriptureDetailsScreen.kt` (`ScriptureSectionRow`) and `VedicOmHeroCard` (`VedicHeroAndHeaderComponents.kt`), and allowed 2-line titles in `ScriptureDetailsScreen`'s TopAppBar.
   - Removed the `.take(7)` and `.take(16)` truncations in `ReaderScreen.kt` so the Reader chapter chip strip displays full section titles (`"${sec.sectionNumber}. ${sec.titleEn}"`) and the Reader top header no longer chops long scripture names mid-word.
3. **Fixed Vertical `"Scholar Reviewed"` Badge Wrapping in Language & Script Support (2026-12-08):**
   - Added `Modifier.weight(1f)` and `Arrangement.spacedBy(8.dp)` to translator label rows beside `ProvenanceBadge` in `ReaderExplanationAndLanguageCards.kt` (`LanguageAndScriptSupportCard`) and `ReaderScreen.kt` (`PRIMARY_TRANSLATION`), and enforced `maxLines = 1, softWrap = false` on `ProvenanceBadge`, `AudioSourceBadge`, and language coverage pills so badges always render cleanly in a horizontal pill.

---

## 3. Build & Test Status (`v0.2.0-alpha`, Observed After Final Edit)

| Check | Result | Notes |
| --- | --- | --- |
| `compile_applet` (`:app:assembleDebug`) | **Passed** | All 26 modules compiled cleanly into `app-debug.apk` |
| `./gradlew :core:model:test :core:ui:testDebugUnitTest :data:scripture:testDebugUnitTest :feature:library:testDebugUnitTest :feature:reader:testDebugUnitTest` | **Passed** | All 5 core/data/feature test suites passed (`0` failures) |
| `./gradlew :app:testDebugUnitTest --tests "com.vedic.app.CorpusAssetIntegrationTest"` | **Passed** | Verified all `41` bundled `.vpack` archives including complete 43-verse `hanuman-chalisa` (3 sections, word meanings, EN/HI translations) and 17-chapter / 343-shloka `chanakya-niti` |

---

## 4. Known Limitations & Pending Verification

- **Bundled Corpus Assets:** `app/src/main/assets/vedic_corpus.db` (701 Bhagavad Gita passages) AND all `41` `.vpack` archives (`143,997` passages, `0` print-markup artifacts) are bundled and verified in `app/src/main/assets/`.
- **Emulator / Physical Device Verification:** No ADB/emulator is available inside the cloud build container; live Material You wallpaper tinting, animated splash feel, and strict multilingual AI replies should be exercised on a streaming emulator or physical device.
- **Roborazzi Baselines:** Visual snapshot baselines (`:app:recordRoborazziDebug` / `:app:verifyRoborazziDebug`) should be refreshed on a workstation to reflect the updated Home, Study, Reader, and Settings UI.
- **Git Status:** No `git commit` or `git push` was performed without explicit user authorization.
