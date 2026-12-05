# Technical Debt — Vedic

**Last Verified:** 2026-12-05 (commit `4d2fd2d`)

| ID | Area | Description | Impact | Proposed Remediation |
| --- | --- | --- | --- | --- |
| `TD-001` | Release Verification | `:app:bundleRelease` (`app-release.aab`) and `cyclonedxBom` were verified in Phase 12 (`231933f`), while Phase 13 (`4d2fd2d`) re-verified `:app:assembleRelease` (`app-release-unsigned.apk`) | Low | Re-run `./gradlew :app:bundleRelease cyclonedxBom` before Play Store upload. |
| `TD-002` | Release Signing | Release builds produce unsigned artifacts (`app-release-unsigned.apk`) | Medium (blocks Play upload) | Configure local `keystore.properties` / CI secrets outside VCS when ready for distribution. |
| `TD-003` | Device Matrix | Phase 13 glass/navigation changes were live-verified on `Medium_Phone_API_37.0` emulator and Roborazzi; physical Android 12 (`API 31–32`) and Android 13–15 OEM devices not yet tested | Medium | Run smoke walkthrough on physical API 31/33/35 devices to validate `RenderEffect` and `RuntimeShader` behavior. |
| `TD-004` | On-Device AI | `LiteRtLmLocalEngine` (`0.18.0`) has not been profiled with a real `.litertlm` model on physical NPU/GPU/CPU hardware | Low | Benchmark token/s and memory on a physical device and update `LOCAL_AI_GUIDE.md`. |
| `TD-005` | Root Docs Consolidation | 25 Markdown files remain at the repository root alongside `docs/` | Low (cosmetic) | Kept in place intentionally to avoid breaking existing links; all new docs live in `docs/` and `docs/INDEX.md` links both. |
