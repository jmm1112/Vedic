# Feature: Vedic Notes & Personal Knowledge Management (PKM)

- **Status:** `IMPLEMENTED AND VERIFIED`
- **Modules:** `:data:notes`, `:feature:notes`, `:core:database`, `:core:security`

## Key Files & Classes
- `data/notes/.../OfflineNotesRepository.kt`, `AnchorReconciler.kt`, `MarkdownWikiLinkParser.kt`, `NotesBackupSerializer.kt`
- `feature/notes/.../NotesHomeScreen.kt`, `NoteEditorScreen.kt`, `KnowledgeGraphCanvas.kt`, `NotesViewModel.kt`
- `core/database/.../VedicDatabases.kt`, `UserEntities.kt`, `UserKnowledgeDao.kt`

## Functionality & Data Integrity
- **Stable Anchoring:** Highlights, bookmarks, and notes bind to `AnnotationAnchorEntity` using canonical `PassageUrn`, W3C-style text quotes (exact/prefix/suffix), and SHA-256 content checksums. `AnchorReconciler` re-links anchors if corpus editions update.
- **Connected Knowledge:** Nested `NotebookEntity`s, `TagEntity`s, `CollectionEntity`s, `[[wiki-links]]` (`MarkdownWikiLinkParser` -> `NoteLinkEntity`), `NoteVersionEntity` history, FTS (`NoteFtsEntity`), and interactive `KnowledgeGraphCanvas`.
- **Encrypted Backup/Restore:** `NotesBackupSerializer` exports/imports `.vbackup` archives using AES-256-GCM (`TinkAeadProvider`) and `SafeZipValidator` (never exporting API keys).
- **Non-Destructive Migrations:** `VedicUserDatabase` v3 preserves all user data across `MIGRATION_1_2` and `MIGRATION_2_3`.

## Testing
- Verified by `AnchorReconcilerTest`, `NotesBackupSerializerTest`, `OfflineNotesRepositoryTest`, `NotesTabSectionTest`, and `VedicUserMigrationTest`.
