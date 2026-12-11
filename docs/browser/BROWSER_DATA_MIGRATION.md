# Legacy Research Browser Data Migration — Vedic

## 1. Purpose
Users upgrading from earlier versions of Vedic may have saved bookmarks, browsing history, custom search engines, and dark-website preferences in the legacy `SharedPreferences` file `vedic_browser_prefs`.

`VedicBrowserDataMigrator` performs a **one-time, idempotent, non-destructive** migration into Eddy Browser's Room database (`EddyDatabase`) and DataStore (`SettingsStore`) on first launch of either Research Browser or `Vedic → Settings → Browser Settings`.

## 2. Field Mapping
| Legacy Source (`vedic_browser_prefs`) | Target in `:feature:research-browser` | Notes |
| --- | --- | --- |
| `browser_user_bookmarks_v1` (JSON array) | `EddyDatabase.bookmarks()` (`Bookmark`) | Deduplicated by URL via `isBookmarked(url)`; preserves title, folder, timestamp |
| `browser_browsing_history_v1` (JSON array) | `EddyDatabase.history()` (`HistoryEntry`) | Preserves title, URL, timestamp |
| `browser_preferences_v1.selectedSearchEngineId` | `SettingsStore` → `Settings.searchEngineId` | Maps matching built-in (`duckduckgo`, `google`, `startpage`, `brave`) or migrated custom engine |
| `browser_preferences_v1.customSearchEngines` | `SettingsStore` → `Settings.customEngines` | Converts legacy `{query}` placeholder to Eddy's `%s` format |
| `browser_preferences_v1.forceDarkWebsites` | `SettingsStore` → `Settings.darkenPages` | Preserves user preference for darkening web pages |

## 3. Safety Guarantees
- **Non-Destructive:** Legacy `vedic_browser_prefs` keys are never deleted during migration.
- **Idempotent:** Tracked via `vedic_eddy_migration_v1` (`migrated_legacy_research_browser_v1 = true`); subsequent launches are instant no-ops.
- **Zero Startup Cost:** Never runs on Vedic cold launch when opening Scripture Home, Library, Reader, Study, Notes, or AI.
- **Malformed-JSON Resilience:** Corrupted legacy entries are skipped safely without crashing or blocking browser startup.
