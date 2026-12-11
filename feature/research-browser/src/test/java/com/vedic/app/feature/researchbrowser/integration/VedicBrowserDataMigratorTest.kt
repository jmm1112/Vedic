package com.vedic.app.feature.researchbrowser.integration

import android.content.Context
import androidx.room.Room
import app.eddy.browser.data.database.EddyDatabase
import app.eddy.browser.data.models.ToolbarPosition
import app.eddy.browser.data.preferences.SettingsStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class VedicBrowserDataMigratorTest {

    private lateinit var context: Context
    private lateinit var database: EddyDatabase
    private lateinit var settingsStore: SettingsStore

    @Before
    fun setUp() {
        context = RuntimeEnvironment.getApplication()
        context.getSharedPreferences(VedicBrowserDataMigrator.LEGACY_PREFS_NAME, Context.MODE_PRIVATE).edit().clear().commit()
        context.getSharedPreferences(VedicBrowserDataMigrator.MIGRATION_STATE_PREFS, Context.MODE_PRIVATE).edit().clear().commit()
        database = Room.inMemoryDatabaseBuilder(context, EddyDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        settingsStore = SettingsStore(context)
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun toolbarDefaultsToTopAndRespectsSavedBottomChoice() = runBlocking {
        assertEquals(ToolbarPosition.TOP, settingsStore.settings.first().toolbarPosition)
        settingsStore.update { it.copy(toolbarPosition = ToolbarPosition.BOTTOM) }
        settingsStore.update { it.copy(darkenPages = true) }
        assertEquals(ToolbarPosition.BOTTOM, settingsStore.settings.first().toolbarPosition)
    }

    @Test
    fun migratesLegacyBookmarksHistoryCustomEngineAndDarkenPagesNonDestructivelyAndIdempotently() = runBlocking {
        val legacyPrefs = context.getSharedPreferences(VedicBrowserDataMigrator.LEGACY_PREFS_NAME, Context.MODE_PRIVATE)
        val bookmarksJson = """
            [
              {"id":"b1","title":"Sanskrit Wikisource","url":"https://sa.wikisource.org/wiki/मुख्यपृष्ठम्","folder":"Scriptures","createdAtEpochMs":1700000001000},
              {"id":"b2","title":"Vedic Portal","url":"https://vedic.netlify.app","folder":"","createdAtEpochMs":1700000002000}
            ]
        """.trimIndent()
        val historyJson = """
            [
              {"id":"h1","title":"Bhagavad Gita","url":"https://sa.wikisource.org/wiki/भगवद्गीता","visitedAtEpochMs":1700000003000}
            ]
        """.trimIndent()
        val prefsJson = """
            {
              "selectedSearchEngineId": "brave",
              "forceDarkWebsites": true,
              "customSearchEngines": [
                {"id":"c1","name":"Wisdom Library","searchUrlTemplate":"https://www.wisdomlib.org/search?q={query}"}
              ]
            }
        """.trimIndent()

        legacyPrefs.edit()
            .putString(VedicBrowserDataMigrator.KEY_LEGACY_BOOKMARKS, bookmarksJson)
            .putString(VedicBrowserDataMigrator.KEY_LEGACY_HISTORY, historyJson)
            .putString(VedicBrowserDataMigrator.KEY_LEGACY_PREFS, prefsJson)
            .commit()

        val firstReport = VedicBrowserDataMigrator.migrateIfNeeded(context, database, settingsStore)

        assertFalse(firstReport.alreadyMigrated)
        assertEquals(2, firstReport.bookmarksImported)
        assertEquals(1, firstReport.historyImported)
        assertEquals(1, firstReport.customEnginesImported)
        assertTrue(firstReport.searchEngineMapped)
        assertTrue(firstReport.darkenPagesMapped)

        val migratedBookmarks = database.bookmarks().all().first()
        assertEquals(2, migratedBookmarks.size)
        assertTrue(migratedBookmarks.any { it.url == "https://vedic.netlify.app" })

        val migratedHistory = database.history().recent(50).first()
        assertEquals(1, migratedHistory.size)
        assertEquals("https://sa.wikisource.org/wiki/भगवद्गीता", migratedHistory.first().url)

        val migratedSettings = settingsStore.settings.first()
        assertEquals("brave", migratedSettings.searchEngine.id)
        assertTrue(migratedSettings.darkenPages)
        assertTrue(migratedSettings.customEngines.any { it.name == "Wisdom Library" && it.searchUrl.contains("%s") })

        // Legacy data must remain untouched (non-destructive migration).
        assertNotNull(legacyPrefs.getString(VedicBrowserDataMigrator.KEY_LEGACY_BOOKMARKS, null))
        assertNotNull(legacyPrefs.getString(VedicBrowserDataMigrator.KEY_LEGACY_HISTORY, null))
        assertNotNull(legacyPrefs.getString(VedicBrowserDataMigrator.KEY_LEGACY_PREFS, null))

        // Running migration a second time is strictly idempotent.
        val secondReport = VedicBrowserDataMigrator.migrateIfNeeded(context, database, settingsStore)
        assertTrue(secondReport.alreadyMigrated)
        assertEquals(2, database.bookmarks().all().first().size)
        assertEquals(1, database.history().recent(50).first().size)
    }
}
