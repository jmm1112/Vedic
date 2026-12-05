# Roadmap — Vedic

**Last Verified:** 2026-12-05 (commit `4d2fd2d`)

Phases 1–13 (Foundation, Gita Corpus, Reader/Search, Vedic Notes PKM, 3 Design Engines + 13-Screen Settings, Vedic AI/RAG, Learning/Odia UI, Artwork/Media3/Widgets, 7 Expansion Packs, QA/Security, Release Tooling, and UI/UX Redesign) are complete.

## Near-Term Priorities

1. **Release Signing & Bundle Re-Verification:**
   - Re-run `:app:bundleRelease` and `cyclonedxBom` on post-Phase 13 `master`.
   - Set up release signing keystore (never committed to VCS) and verify Play Internal Testing upload.
2. **Physical Device Validation:**
   - Test `Liquid Glass`, `Frosted Glass`, `Modern` nav bar, and `LiteRT-LM` on physical Android 12–16 devices.
3. **Corpus & Translation Expansion (License-Cleared Only):**
   - Source public-domain or CC-licensed Rigveda, Yajurveda, and Atharvaveda texts from non-IGNCA scholarly archives.
   - Source or commission a verified PD/CC0 Odia *Bhagavad Gita* translation.
4. **In-App `.litertlm` Model Manager:**
   - Add resumable in-app model download/verification UI for curated Gemma/Qwen `.litertlm` bundles.
