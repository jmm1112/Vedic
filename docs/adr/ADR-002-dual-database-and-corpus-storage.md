# ADR-002: Dual Room Databases & Offline `.vpack` Corpus Storage

- **Decision ID:** `ADR-002`
- **Date:** 2026-12-03 (verified 2026-12-05)
- **Status:** Accepted
- **Context:** Vedic ships an offline-first starter *Bhagavad Gita* corpus (`701` passages), supports `7` large expansion packs (`63,379` passages), and stores irreplaceable user notes, highlights, flashcards, and AI chats.
- **Problem:** Mixing mutable user PKM data with replaceable/expandable scripture corpus data in one SQLite database risks user data loss during corpus updates or pack installs.
- **Considered Alternatives:**
  1. Single Room database for both scripture and user data.
  2. Dual Room databases: `VedicCorpusDatabase` (`vedic_corpus.db`) + `VedicUserDatabase` (`vedic_user.db`) linked by stable `PassageUrn` + W3C text-quote + SHA-256 anchors.
- **Selected Approach:** Option 2 — Dual Room databases with `ContentPackInstaller` syncing `.vpack` archives transactionally into `VedicCorpusDatabase` and `AnchorReconciler` preserving user notes across corpus updates.
- **Reasons:** Enables zero-risk corpus pack install/uninstall, clean FTS5 indexing on both DBs, and strict non-destructive migrations (`MIGRATION_1_2`, `MIGRATION_2_3`) on `VedicUserDatabase`.
- **Consequences & Trade-offs:** Cross-DB joins are not possible in SQL; repositories coordinate queries in Kotlin and use `AnchorReconciler` to validate anchors.
- **Relevant Files:** `core/database/.../VedicDatabases.kt`, `core/model/.../PassageUrn.kt`, `data/scripture/.../ContentPackInstaller.kt`, `data/notes/.../AnchorReconciler.kt`.
