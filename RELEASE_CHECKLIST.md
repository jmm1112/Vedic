# Release Checklist — Vedic

## Pre-Release Engineering Gates
- [x] All modules compile cleanly (`gradlew.bat :app:assembleRelease :app:bundleRelease --no-daemon`) with R8 Full Mode minification & resource shrinking enabled
- [x] `Detekt` passes with `0` findings (`config/detekt/detekt.yml`); `tools/security_scan.py` passes across `258` source/config files *(Spotless formatting plugin declared in catalog, enforced via Detekt + CI checks)*
- [x] All `68` JVM/Robolectric tests across `40` suites (`26` modules), `10/10` Python pipeline tests, Room migrations, Tink security tests, CitationValidator, and `5/5` Roborazzi screenshot baselines pass after final code/build edit
- [x] Offline FTS `< 50 ms` timing test (`CorpusPerformanceTest`), live API 37 emulator cold-start/`meminfo` telemetry (`0` crashes), and `LeakCanary 2.14` debug runtime verified *(Baseline Profiles `.dm` generated in APK/AAB; dedicated `androidx.benchmark.macro` APK harness remains optional post-alpha)*
- [x] 200% `fontScale` semantics & Devanagari/Odia rendering verified (`AccessibilityAndScalingTest`) plus live API 37 `uiautomator` + visual audit across Home, Library, Reader, Notes, AI, Settings
- [x] Release AAB (`69,081,454` B) & APK (`69,226,036` B) analyzed via `android analyze` (`R8 9.5.29`, `8,130,696` B DEX, `95.64%` shrinking, `98.03%` mapping obfuscation)
- [x] `targetSdk` (`36`) and `compileSdk` (`37.1`) verified in `build-logic` conventions

## Provenance, Legal & Store Readiness
- [x] `CONTENT_LICENSES.md` and `DATA_SOURCES.md` match bundled Gita `vedic_corpus.db` (`701` passages) and all 7 Phase 10 `.vpack` expansion archives (`63,379` passages), `SIL OFL 1.1` Noto fonts, and Met `CC0` / Wikimedia artwork
- [x] Zero restricted modern translations (`vedicheritage.gov.in`, un-cleared modern commentaries, *Narasaraopet Hora Sastra*) or GPL-3.0 code bundled (`tools/security_scan.py` verified)
- [x] `AboutLibraries` (`15.3.0`, `193` release dependencies) renders live via Settings -> Open-Source Library Licences (`OssLicensesRoute`)
- [x] CycloneDX SBOM generated (`gradlew.bat cyclonedxBom --no-daemon` -> `build/reports/cyclonedx/bom.json`, `874` components)
- [x] Custom repository scanner (`tools/security_scan.py`) verifies zero hardcoded secrets, zero forbidden plugins/packages, and OWASP MASVS manifest flags *(Run external `gitleaks` / `osv-scanner` in CI/release environment if required by distribution policy)*
- [x] Play Store listing drafts created in `fastlane/metadata/android/en-US/{title,short_description,full_description,changelogs/1}.txt` alongside `PRIVACY_POLICY.md` *(Host Privacy Policy URL & submit Data Safety form in Play Console prior to public launch)*
- [ ] Production upload keystore provisioned outside VCS (`signingConfigs.release` via CI secret / local untracked properties before Play Console upload)
