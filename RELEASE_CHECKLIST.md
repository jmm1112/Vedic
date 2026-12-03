# Release Checklist — Vedic

## Pre-Release Engineering Gates
- [ ] All modules compile cleanly (`./gradlew assembleRelease bundleRelease`) with R8 minification & resource shrinking enabled
- [ ] `Detekt`, `ktlint`/`Spotless`, and `Android Lint` pass with zero errors
- [ ] All JVM unit tests, Room migration tests, Tink security tests, and Roborazzi screenshot regression tests pass after final edit
- [ ] Macrobenchmark startup/scroll & LeakCanary checks pass with zero leaks
- [ ] TalkBack navigation & 200% font scaling verified across Home, Library, Reader, Search, Notes, AI, Settings
- [ ] `bundletool validate` & size audit run on generated `.aab`
- [ ] `targetSdk` verified compliant with current Google Play policy (API 36+ / 37)

## Provenance, Legal & Store Readiness
- [ ] `CONTENT_LICENSES.md` and `DATA_SOURCES.md` match 100% of bundled datasets, fonts, and artwork
- [ ] No restricted modern translations (`vedicheritage.gov.in`, un-cleared modern commentaries) or GPL-3.0 code bundled
- [ ] `AboutLibraries` OSS license screen renders all Gradle & font notices (`SIL OFL 1.1`, `Apache-2.0`, `MIT`)
- [ ] CycloneDX SBOM generated (`./gradlew cyclonedxBom`)
- [ ] `gitleaks` and `osv-scanner` report zero secrets or critical unresolved CVEs
- [ ] Play Store listing draft, Data Safety declaration, Privacy Policy URL, feature graphic spec, and release notes reviewed
- [ ] Production keystore handled strictly outside VCS (CI secret or user-supplied local signing config; never fabricated or committed)
