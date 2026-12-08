# Technical Debt — Vedic

**Last Verified:** 2026-12-08 (`v0.2.0-alpha` / `72f3d91`)

| ID | Area | Description | Impact | Proposed Remediation |
| --- | --- | --- | --- | --- |
| `TD-001` | Release Verification | `vedic-fdroid-release.apk`, `vedic-playstore-release.apk`, `vedic-playstore-release.aab`, and `cyclonedxBom` verified cleanly on `0.2.0-alpha` | Resolved | Keep re-verifying per release tag. |
| `TD-002` | Release Signing | Signed via external keystore (`vedic-release.jks`) + gitignored `keystore.properties`; falls back safely to `vedic-*-release-unsigned.apk` when keystore omitted (CI / F-Droid) | Resolved | Never commit keystore or `keystore.properties`. |
| `TD-003` | Device Matrix | Phase 13 glass/navigation changes were live-verified on `Medium_Phone_API_37.0` emulator and Roborazzi; physical Android 12 (`API 31–32`) and Android 13–15 OEM devices not yet tested | Medium | Run smoke walkthrough on physical API 31/33/35 devices to validate `RenderEffect` and `RuntimeShader` behavior. |
| `TD-004` | On-Device AI | `LiteRtLmLocalEngine` (`0.18.0`) has not been profiled with a real `.litertlm` model on physical NPU/GPU/CPU hardware | Low | Benchmark token/s and memory on a physical device and update `LOCAL_AI_GUIDE.md`. |
| `TD-005` | Root Docs Consolidation | 25 Markdown files remain at the repository root alongside `docs/` | Low (cosmetic) | Kept in place intentionally to avoid breaking existing links; all new docs live in `docs/` and `docs/INDEX.md` links both. |
