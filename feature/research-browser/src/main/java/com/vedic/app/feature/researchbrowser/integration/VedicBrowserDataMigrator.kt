package com.vedic.app.feature.researchbrowser.integration

import android.content.Context
import app.eddy.browser.AppContainer
import app.eddy.browser.data.database.Bookmark
import app.eddy.browser.data.database.EddyDatabase
import app.eddy.browser.data.database.HistoryEntry
import app.eddy.browser.data.models.SearchEngine
import app.eddy.browser.data.preferences.SettingsStore
import app.eddy.browser.util.UrlUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

data class LegacyMigrationReport(
    val alreadyMigrated: Boolean = false,
    val bookmarksImported: Int = 0,
    val historyImported: Int = 0,
    val customEnginesImported: Int = 0,
    val searchEngineMapped: Boolean = false,
    val darkenPagesMapped: Boolean = false,
)

/**
 * One-time, idempotent, non-destructive migrator from Vedic's legacy SharedPreferences-based
 * Research Browser (`vedic_browser_prefs`) into Eddy Browser's Room [EddyDatabase] and
 * DataStore [SettingsStore].
 *
 * Legacy keys are NEVER deleted so downgrades or inspection never lose user data.
 */
object VedicBrowserDataMigrator {
    internal const val LEGACY_PREFS_NAME = "vedic_browser_prefs"
    internal const val MIGRATION_STATE_PREFS = "vedic_eddy_migration_v1"
    internal const val KEY_MIGRATED = "migrated_legacy_research_browser_v1"

    internal const val KEY_LEGACY_PREFS = "browser_preferences_v1"
    internal const val KEY_LEGACY_BOOKMARKS = "browser_user_bookmarks_v1"
    internal const val KEY_LEGACY_HISTORY = "browser_browsing_history_v1"

    private val SUPPORTED_BUILTIN_ENGINE_MAP = mapOf(
        "duckduckgo" to "duckduckgo",
        "google" to "google",
        "startpage" to "startpage",
        "brave" to "brave",
    )

    fun migrateOnceAsync(context: Context, container: AppContainer) {
        val statePrefs = context.getSharedPreferences(MIGRATION_STATE_PREFS, Context.MODE_PRIVATE)
        if (statePrefs.getBoolean(KEY_MIGRATED, false)) return
        container.scope.launch(Dispatchers.IO) {
            runCatching {
                migrateIfNeeded(
                    context = context,
                    database = container.database,
                    settingsStore = container.settingsStore,
                )
            }
        }
    }

    suspend fun migrateIfNeeded(
        context: Context,
        database: EddyDatabase,
        settingsStore: SettingsStore,
    ): LegacyMigrationReport = withContext(Dispatchers.IO) {
        val statePrefs = context.getSharedPreferences(MIGRATION_STATE_PREFS, Context.MODE_PRIVATE)
        if (statePrefs.getBoolean(KEY_MIGRATED, false)) {
            return@withContext LegacyMigrationReport(alreadyMigrated = true)
        }

        val legacyPrefs = context.getSharedPreferences(LEGACY_PREFS_NAME, Context.MODE_PRIVATE)
        val rawBookmarks = legacyPrefs.getString(KEY_LEGACY_BOOKMARKS, null)
        val rawHistory = legacyPrefs.getString(KEY_LEGACY_HISTORY, null)
        val rawSettings = legacyPrefs.getString(KEY_LEGACY_PREFS, null)

        var bookmarksImported = 0
        var historyImported = 0
        var customEnginesImported = 0
        var searchEngineMapped = false
        var darkenPagesMapped = false

        // 1. Migrate user bookmarks into Eddy's BookmarkDao (unique on url + folderId)
        if (!rawBookmarks.isNullOrBlank()) {
            val bookmarkDao = database.bookmarks()
            val arr = runCatching { JSONArray(rawBookmarks) }.getOrNull()
            if (arr != null) {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val url = obj.optString("url").trim()
                    if (!UrlUtils.isWebUrl(url)) continue
                    val title = obj.optString("title").trim().ifBlank { UrlUtils.displayHost(url).ifBlank { url } }
                    val alreadyBookmarked = runCatching { bookmarkDao.isBookmarked(url).first() }.getOrDefault(false)
                    if (!alreadyBookmarked) {
                        val rowId = runCatching {
                            bookmarkDao.insert(
                                Bookmark(
                                    title = title,
                                    url = url,
                                    folderId = Bookmark.ROOT_FOLDER,
                                    position = i.toLong(),
                                ),
                            )
                        }.getOrDefault(-1L)
                        if (rowId > 0L) bookmarksImported++
                    }
                }
            }
        }

        // 2. Migrate browsing history into Eddy's HistoryDao
        if (!rawHistory.isNullOrBlank()) {
            val historyDao = database.history()
            val arr = runCatching { JSONArray(rawHistory) }.getOrNull()
            if (arr != null) {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val url = obj.optString("url").trim()
                    if (!UrlUtils.isWebUrl(url)) continue
                    val title = obj.optString("title").trim().ifBlank { UrlUtils.displayHost(url).ifBlank { url } }
                    val visitedAt = obj.optLong("visitedAtMillis", 0L).takeIf { it > 0L } ?: System.currentTimeMillis()
                    runCatching {
                        historyDao.insert(
                            HistoryEntry(
                                url = url,
                                title = title,
                                host = UrlUtils.displayHost(url),
                                visitTime = visitedAt,
                            ),
                        )
                        historyImported++
                    }
                }
            }
        }

        // 3. Migrate compatible browser settings (search engine, custom search engines, darken pages)
        if (!rawSettings.isNullOrBlank()) {
            val obj = runCatching { JSONObject(rawSettings) }.getOrNull()
            if (obj != null) {
                val parsedCustom = parseLegacyCustomEngines(obj.optJSONArray("customSearchEngines"))
                val legacyEngineId = obj.optString("selectedSearchEngineId", "")
                val explicitDarkWebsites = if (obj.has("forceDarkWebsites") && !obj.isNull("forceDarkWebsites")) {
                    obj.optBoolean("forceDarkWebsites")
                } else {
                    null
                }

                val currentSettings = settingsStore.settings.first()
                val existingIds = currentSettings.allEngines.map { it.id }.toSet()
                val newCustom = parsedCustom.filter { it.id !in existingIds }
                customEnginesImported = newCustom.size

                val mappedEngineId = SUPPORTED_BUILTIN_ENGINE_MAP[legacyEngineId]
                    ?: (currentSettings.customEngines + newCustom).firstOrNull { it.id == legacyEngineId }?.id

                settingsStore.update { s ->
                    var next = s
                    if (newCustom.isNotEmpty()) {
                        next = next.copy(customEngines = next.customEngines + newCustom)
                    }
                    if (mappedEngineId != null) {
                        next = next.copy(searchEngineId = mappedEngineId)
                        searchEngineMapped = true
                    }
                    if (explicitDarkWebsites != null) {
                        next = next.copy(darkenPages = explicitDarkWebsites)
                        darkenPagesMapped = true
                    }
                    next
                }
            }
        }

        statePrefs.edit().putBoolean(KEY_MIGRATED, true).apply()

        LegacyMigrationReport(
            alreadyMigrated = false,
            bookmarksImported = bookmarksImported,
            historyImported = historyImported,
            customEnginesImported = customEnginesImported,
            searchEngineMapped = searchEngineMapped,
            darkenPagesMapped = darkenPagesMapped,
        )
    }

    internal fun parseLegacyCustomEngines(array: JSONArray?): List<SearchEngine> {
        if (array == null) return emptyList()
        return buildList {
            for (i in 0 until array.length()) {
                val item = array.optJSONObject(i) ?: continue
                val id = item.optString("id").trim()
                val name = item.optString("name").trim()
                val rawTemplate = item.optString("searchUrlTemplate").trim()
                val template = rawTemplate.replace("{query}", "%s")
                val hasValidScheme = template.startsWith("https://") || template.startsWith("http://")
                if (id.isNotBlank() && name.isNotBlank() && "%s" in template && hasValidScheme) {
                    add(
                        SearchEngine(
                            id = "migrated-$id",
                            name = name,
                            searchUrl = template,
                            suggestUrl = null,
                            builtIn = false,
                        ),
                    )
                }
            }
        }
    }
}
