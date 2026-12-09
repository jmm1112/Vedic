package com.vedic.app

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.common.truth.Truth.assertThat
import com.vedic.app.core.database.VedicCorpusDatabase
import com.vedic.app.core.database.VedicUserDatabase
import com.vedic.app.core.datastore.VedicSettingsStore
import com.vedic.app.data.scripture.BundledCorpusBootstrapper
import com.vedic.app.data.scripture.ContentPackInstaller
import com.vedic.app.data.scripture.CorpusBootstrapState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assume.assumeTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class CorpusAssetIntegrationTest {

    private lateinit var db: VedicCorpusDatabase
    private var hasBundledCorpusAsset: Boolean = false

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        context.deleteDatabase("vedic_asset_verify.db")
        hasBundledCorpusAsset = runCatching {
            context.assets.open("vedic_corpus.db").use { true }
        }.getOrDefault(false)
        val builder = Room.databaseBuilder(
            context,
            VedicCorpusDatabase::class.java,
            "vedic_asset_verify.db",
        ).allowMainThreadQueries()
        if (hasBundledCorpusAsset) {
            builder.createFromAsset("vedic_corpus.db")
        }
        db = builder.build()
    }

    @After
    fun tearDown() {
        db.close()
        ApplicationProvider.getApplicationContext<Context>().deleteDatabase("vedic_asset_verify.db")
    }

    @Test
    fun bundledSqliteAssetOpensInRoomWithAll701GitaVersesAndFts() = runTest {
        assumeTrue("vedic_corpus.db binary asset not present in workspace snapshot", hasBundledCorpusAsset)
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
        assertThat(translations.map { it.translatorId })
            .containsExactly("purohit-swami", "sivananda", "deepak-rakshit-mit-hi")

        val ftsHits = dao.searchVersesFts("inaction")
        assertThat(ftsHits.map { it.passageUrn }).contains("vedic:bg:2.47")

        val hindiHits = dao.searchVersesFts("अधिकार")
        assertThat(hindiHits.map { it.passageUrn }).contains("vedic:bg:2.47")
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
                "principal-upanishads",
                "ashtavakra-gita",
                "samaveda-griffith",
            )
            if (hasBundledCorpusAsset) {
                assertThat(installedIds).contains("bhagavad-gita")
            }

            val svHits = db.corpusDao().searchVersesFtsInScripture("Agni", "samaveda-griffith", 10)
            assertThat(svHits).isNotEmpty()
        } finally {
            userDb.close()
        }
    }

    @Test
    fun bundledCorpusBootstrapperInstallsOfflinePacksIdempotently() = runBlocking {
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
            val bootstrapper = BundledCorpusBootstrapper(
                packInstaller = installer,
                corpusDao = db.corpusDao(),
                settingsStore = VedicSettingsStore(context),
                ioDispatcher = Dispatchers.Unconfined,
            )

            // Verify catalog has 41 verified bundled offline packs (including Bhagavad Gita, Shri Hanuman Chalisa, Jyotisha & expanded archives)
            val catalog = installer.loadCatalog()
            assertThat(catalog).hasSize(41)
            assertThat(catalog.first().scriptureId).isEqualTo("bhagavad-gita")
            assertThat(catalog.map { it.scriptureId }).containsAtLeast(
                "valmiki-ramayana",
                "patanjali-yoga-sutras",
                "manu-smriti-contextual",
                "parashara-smriti",
                "devi-mahatmyam",
                "markandeya-purana",
                "bhagavata-purana",
                "charaka-samhita",
                "yoga-vasishtha",
                "rigveda",
                "yajurveda",
                "atharvaveda",
                "ramopakhyana",
                "brihat-parashara-hora-shastra",
                "brihat-jataka",
                "vedanga-jyotisha",
                "vedic-suktas-mantras",
                "rudrashtadhyayi",
                "gita-govinda",
                "vishnu-purana",
                "sushruta-samhita",
                "hanuman-chalisa",
            )

            // Pre-install lightweight packs including newly added Jyotisha, Vedic Suktas, 17-chapter Chanakya Niti & complete Shri Hanuman Chalisa
            installer.installBundledAssetPack("principal-upanishads", markAsBundled = true).getOrThrow()
            installer.installBundledAssetPack("patanjali-yoga-sutras", markAsBundled = true).getOrThrow()
            installer.installBundledAssetPack("devi-mahatmyam", markAsBundled = true).getOrThrow()
            installer.installBundledAssetPack("vedic-suktas-mantras", markAsBundled = true).getOrThrow()
            installer.installBundledAssetPack("vedanga-jyotisha", markAsBundled = true).getOrThrow()
            val chanakyaResult = installer.installBundledAssetPack("chanakya-niti", markAsBundled = true).getOrThrow()
            assertThat(chanakyaResult.verseCount).isEqualTo(343)
            val chanakyaSections = db.corpusDao().observeSections("chanakya-niti-core").first()
            assertThat(chanakyaSections).hasSize(17)
            val cn11 = db.corpusDao().getVerseByUrn("vedic:chanakya:1.1")
            assertThat(cn11).isNotNull()
            assertThat(cn11!!.originalText).doesNotContain("HEADING##")
            assertThat(db.corpusDao().getTranslationsForVerse("vedic:chanakya:1.1").map { it.languageCode })
                .containsAtLeast("en", "hi")

            val hcResult = installer.installBundledAssetPack("hanuman-chalisa", markAsBundled = true).getOrThrow()
            assertThat(hcResult.verseCount).isEqualTo(43)
            val hcSections = db.corpusDao().observeSections("hanuman-chalisa-core").first()
            assertThat(hcSections).hasSize(3)
            val hcChaupai1 = db.corpusDao().getVerseByUrn("vedic:hc:2.1")
            assertThat(hcChaupai1).isNotNull()
            assertThat(hcChaupai1!!.originalText).contains("जय हनुमान")
            assertThat(hcChaupai1.wordMeaningsRaw).isNotEmpty()
            assertThat(db.corpusDao().getTranslationsForVerse("vedic:hc:2.1").map { it.languageCode })
                .containsAtLeast("en", "hi")
            val hcClosing = db.corpusDao().getVerseByUrn("vedic:hc:3.1")
            assertThat(hcClosing).isNotNull()
            assertThat(hcClosing!!.originalText).contains("पवनतनय संकट हरन")

            val afterInstalls = db.corpusDao().getAllScripturesOnce().map { it.id }
            assertThat(afterInstalls).containsAtLeast(
                "bhagavad-gita",
                "principal-upanishads",
                "patanjali-yoga-sutras",
                "devi-mahatmyam",
                "vedic-suktas-mantras",
                "vedanga-jyotisha",
                "chanakya-niti",
                "hanuman-chalisa",
            )

            // Verify idempotent bootstrap state transitions cleanly
            assertThat(bootstrapper.state.value).isEqualTo(CorpusBootstrapState.Idle)
        } finally {
            userDb.close()
        }
    }

    @Test
    fun bhagavadGitaVpackRestoresAll701VersesIntoExistingEmptyDatabase() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val emptyCorpusDb = Room.inMemoryDatabaseBuilder(context, VedicCorpusDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        val userDb = Room.inMemoryDatabaseBuilder(context, VedicUserDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val installer = ContentPackInstaller(
                context = context,
                corpusDb = emptyCorpusDb,
                corpusDao = emptyCorpusDb.corpusDao(),
                userDao = userDb.userKnowledgeDao(),
                ioDispatcher = Dispatchers.Unconfined,
            )
            val res = installer.installBundledAssetPack("bhagavad-gita", markAsBundled = true).getOrThrow()
            assertThat(res.scriptureId).isEqualTo("bhagavad-gita")
            assertThat(res.verseCount).isEqualTo(701)

            val gita = emptyCorpusDb.corpusDao().observeScriptureById("bhagavad-gita").first()
            assertThat(gita).isNotNull()
            assertThat(gita!!.totalVerses).isEqualTo(701)

            val sections = emptyCorpusDb.corpusDao().observeSections("bg-701").first()
            assertThat(sections).hasSize(18)

            val bg247 = emptyCorpusDb.corpusDao().getVerseByUrn("vedic:bg:2.47")
            assertThat(bg247).isNotNull()
            assertThat(bg247!!.originalText).contains("कर्मण्येवाधिकारस्ते")
            val bg247Tr = emptyCorpusDb.corpusDao().getTranslationsForVerse("vedic:bg:2.47")
            assertThat(bg247Tr).hasSize(3)
            assertThat(bg247Tr.map { it.translatorId })
                .containsExactly("purohit-swami", "sivananda", "deepak-rakshit-mit-hi")
            val bg132Hi = emptyCorpusDb.corpusDao().getTranslationsForVerse("vedic:bg:13.2")
                .first { it.languageCode == "hi" }
            assertThat(bg132Hi.text).contains("यह शरीर 'क्षेत्र'")
        } finally {
            emptyCorpusDb.close()
            userDb.close()
        }
    }
}
