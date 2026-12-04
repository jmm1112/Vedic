package com.vedic.app

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.common.truth.Truth.assertThat
import com.vedic.app.core.database.VedicCorpusDatabase
import com.vedic.app.core.database.VedicUserDatabase
import com.vedic.app.data.scripture.ContentPackInstaller
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class CorpusAssetIntegrationTest {

    private lateinit var db: VedicCorpusDatabase

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        context.deleteDatabase("vedic_asset_verify.db")
        db = Room.databaseBuilder(
            context,
            VedicCorpusDatabase::class.java,
            "vedic_asset_verify.db",
        )
            .createFromAsset("vedic_corpus.db")
            .allowMainThreadQueries()
            .build()
    }

    @After
    fun tearDown() {
        db.close()
        ApplicationProvider.getApplicationContext<Context>().deleteDatabase("vedic_asset_verify.db")
    }

    @Test
    fun bundledSqliteAssetOpensInRoomWithAll701GitaVersesAndFts() = runTest {
        val dao = db.corpusDao()
        val scriptures = dao.observeAllScriptures().first()
        assertThat(scriptures.map { it.id }).containsExactly("bhagavad-gita")

        val gita = scriptures.single()
        assertThat(gita.totalVerses).isEqualTo(701)

        val sections = dao.observeSections("bg-701").first()
        assertThat(sections).hasSize(18)

        val bg247 = dao.getVerseByUrn("vedic:bg:2.47")
        assertThat(bg247).isNotNull()
        assertThat(bg247!!.originalText).contains("कर्मण्येवाधिकारस्ते")

        val translations = dao.getTranslationsForVerse("vedic:bg:2.47")
        assertThat(translations.map { it.translatorId }).containsExactly("purohit-swami", "sivananda")

        val ftsHits = dao.searchVersesFts("inaction")
        assertThat(ftsHits.map { it.passageUrn }).contains("vedic:bg:2.47")
    }

    @Test
    fun phase10AssetPacksInstallCleanlyAndEnableCrossScriptureFts() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val userDb = Room.inMemoryDatabaseBuilder(context, VedicUserDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val installer = ContentPackInstaller(
                context = context,
                corpusDb = db,
                corpusDao = db.corpusDao(),
                userDao = userDb.userKnowledgeDao(),
                ioDispatcher = Dispatchers.Unconfined,
            )
            val catalog = installer.loadCatalog()
            assertThat(catalog.map { it.packId }).containsAtLeast(
                "samaveda-griffith",
                "odia-bhagabata",
                "ramcharitmanas",
                "principal-upanishads",
                "ashtavakra-gita",
                "vivekachudamani",
                "mahabharata-bhishma",
            )

            val upRes = installer.installBundledAssetPack("principal-upanishads").getOrThrow()
            assertThat(upRes.verseCount).isEqualTo(172)

            val agRes = installer.installBundledAssetPack("ashtavakra-gita").getOrThrow()
            assertThat(agRes.verseCount).isEqualTo(298)

            val svRes = installer.installBundledAssetPack("samaveda-griffith").getOrThrow()
            assertThat(svRes.verseCount).isEqualTo(1794)

            val installedIds = db.corpusDao().observeAllScriptures().first().map { it.id }
            assertThat(installedIds).containsAtLeast(
                "bhagavad-gita",
                "principal-upanishads",
                "ashtavakra-gita",
                "samaveda-griffith",
            )

            val svHits = db.corpusDao().searchVersesFtsInScripture("Agni", "samaveda-griffith", 10)
            assertThat(svHits).isNotEmpty()
        } finally {
            userDb.close()
        }
    }
}
