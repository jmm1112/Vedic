# Feature: Scripture Library, 13-Mode Reader, Search & Offline Packs

- **Status:** `IMPLEMENTED AND VERIFIED` (Starter Gita + 7 `.vpack` packs; IGNCA Vedas & *Narasaraopet Hora Sastra* `BLOCKED`)
- **Modules:** `:feature:home`, `:feature:library`, `:feature:reader`, `:feature:search`, `:data:scripture`, `:core:database`

## Key Files & Classes
- `feature/home/.../HomeScreen.kt`, `HomeViewModel.kt`
- `feature/library/.../LibraryScreen.kt`, `LibraryViewModel.kt`
- `feature/reader/.../ReaderScreen.kt`, `ReaderSettingsSheet.kt`, `ReaderViewModel.kt`
- `feature/search/.../SearchScreen.kt`, `SearchViewModel.kt`
- `data/scripture/.../OfflineScriptureRepository.kt`, `ContentPackInstaller.kt`, `PackDownloadWorker.kt`, `FtsQueryBuilder.kt`, `PlannedCatalogRegistry.kt`

## Functionality & Data Flow
- **Multi-Hierarchy Engine:** Supports `Chapter -> Verse`, `Kanda -> Sarga -> Shloka`, `Mandala -> Sukta -> Mantra`, `Parva -> Adhyaya -> Shloka`, and `Kanda -> Doha -> Chaupai`.
- **13-Mode Reader:** Configurable verse sections (16 toggles), 6 `ReadingSurfaceTheme` options, typography scaling, dwell-verified reading progress (`VerseReadEventEntity`, `ReadingProgressEntity`), audio controls, word tap -> learning sheet, and note/highlight anchoring.
- **FTS5 Search:** `FtsQueryBuilder` queries `VerseFtsEntity` in `vedic_corpus.db` (`< 50 ms` benchmarked in `CorpusPerformanceTest`).
- **Offline `.vpack` Packs:** `ContentPackInstaller` verifies SHA-256 checksums, validates archives via `SafeZipValidator`, downloads resumably via `PackDownloadWorker` (WorkManager) or imports via SAF, syncs transactionally into Room, and reconciles user anchors.

## Known Limitations & Testing
- Excludes `vedicheritage.gov.in` scrapes pending IGNCA permission.
- Verified by `OfflineScriptureRepositoryTest`, `ContentPackInstallerTest`, `FtsQueryBuilderTest`, `CorpusPerformanceTest`, `CorpusAssetIntegrationTest`, `ReaderPreferencesTest`, `SearchSuggestionsTest`, and `LibraryFilterTest`.
