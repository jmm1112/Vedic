package com.vedic.app.feature.settings

import android.content.Context
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.work.Configuration
import androidx.work.testing.WorkManagerTestInitHelper
import com.google.common.truth.Truth.assertThat
import com.vedic.app.core.datastore.VedicSettingsStore
import com.vedic.app.core.model.AnimationIntensity
import com.vedic.app.core.model.AppearanceMode
import com.vedic.app.core.model.AvailabilityStatus
import com.vedic.app.core.model.DecorativeMandalaStyle
import com.vedic.app.core.model.DesignStyle
import com.vedic.app.core.model.HierarchyTemplate
import com.vedic.app.core.model.LanguageCoverageStatus
import com.vedic.app.core.model.NavigationBarStyle
import com.vedic.app.core.model.ScriptOption
import com.vedic.app.core.model.ScriptureCategory
import com.vedic.app.core.model.ThemePreset
import com.vedic.app.core.model.VedicAppIcon
import com.vedic.app.data.scripture.CorpusSearchHit
import com.vedic.app.data.scripture.DailyVerseSnapshot
import com.vedic.app.data.scripture.LibraryRoadmapCatalogItem
import com.vedic.app.data.scripture.PassageStudyModel
import com.vedic.app.data.scripture.ReadingStatsSummary
import com.vedic.app.data.scripture.ScriptureDetailModel
import com.vedic.app.data.scripture.ScriptureRepository
import com.vedic.app.data.scripture.SectionSummaryModel
import com.vedic.app.feature.widgets.WidgetAndReminderCoordinator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kotlinx.coroutines.withTimeout
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Shadows

@RunWith(AndroidJUnit4::class)
@OptIn(ExperimentalCoroutinesApi::class)
class SettingsViewModelTest {

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun updatingDesignStylePaletteMandalaIconAndSecurityPersistsCleanly() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        WorkManagerTestInitHelper.initializeTestWorkManager(context, Configuration.Builder().build())
        val store = VedicSettingsStore(context)
        val iconManager = AndroidAppIconManager(context)
        val widgetCoordinator = WidgetAndReminderCoordinator(context)
        val vm = SettingsViewModel(store, iconManager, widgetCoordinator, FakeSettingsScriptureRepository())

        vm.selectDesignStyle(DesignStyle.LIQUID_GLASS)
        vm.selectNavigationBarStyle(NavigationBarStyle.MODERN)
        vm.setNavBarHideOnScroll(false)
        vm.setNavBarSelectedLabelBesideIcon(true)
        vm.selectAppearanceMode(AppearanceMode.DARK)
        vm.setAmoledDarkEnabled(true)
        vm.setDecorativeMandalaEnabled(false)
        vm.setDecorativeMandalaStyle(DecorativeMandalaStyle.TEMPLE_GEOMETRY)
        assertThat(vm.setCustomSeedHex("#3B82F6")).isTrue()
        assertThat(vm.setCustomSeedHex("invalid")).isFalse()
        vm.setAnimationIntensity(AnimationIntensity.REDUCED)
        vm.setLocalOnlyAiMode(true)
        vm.setDailyVerseReminderEnabled(true)
        vm.setScreenCaptureLockEnabled(true)
        vm.selectAppIcon(VedicAppIcon.LOTUS_GEOMETRY)
        Shadows.shadowOf(Looper.getMainLooper()).idle()

        val theme = withTimeout(5_000) {
            store.themeConfig.first {
                it.designStyle == DesignStyle.LIQUID_GLASS &&
                    it.navigationBarStyle == NavigationBarStyle.MODERN &&
                    !it.navBarHideOnScroll &&
                    it.appearanceMode == AppearanceMode.DARK &&
                    it.amoledDarkEnabled &&
                    !it.decorativeMandalaEnabled &&
                    it.decorativeMandalaStyle == DecorativeMandalaStyle.TEMPLE_GEOMETRY &&
                    it.themePreset == ThemePreset.CUSTOM &&
                    it.customSeedArgb == 0xFF3B82F6L &&
                    it.animationIntensity == AnimationIntensity.REDUCED &&
                    it.selectedAppIcon == VedicAppIcon.LOTUS_GEOMETRY
            }
        }
        // Switching engine must NOT reset navigationBarStyle, amoledDarkEnabled, or mandala style!
        vm.selectDesignStyle(DesignStyle.MATERIAL_EXPRESSIVE)
        Shadows.shadowOf(Looper.getMainLooper()).idle()
        val decoupledTheme = withTimeout(5_000) {
            store.themeConfig.first { it.designStyle == DesignStyle.MATERIAL_EXPRESSIVE }
        }
        assertThat(decoupledTheme.navigationBarStyle).isEqualTo(NavigationBarStyle.MODERN)
        assertThat(decoupledTheme.amoledDarkEnabled).isTrue()
        assertThat(decoupledTheme.decorativeMandalaStyle).isEqualTo(DecorativeMandalaStyle.TEMPLE_GEOMETRY)

        val security = withTimeout(5_000) {
            store.securityConfig.first { it.screenCaptureLockEnabled }
        }
        val localAi = withTimeout(5_000) {
            store.localOnlyAiMode.first { it }
        }
        val dailyReminder = withTimeout(5_000) {
            store.dailyVerseReminderEnabled.first { it }
        }

        assertThat(theme.selectedAppIcon).isEqualTo(VedicAppIcon.LOTUS_GEOMETRY)
        assertThat(iconManager.currentEnabledIcon()).isEqualTo(VedicAppIcon.LOTUS_GEOMETRY)
        assertThat(security.screenCaptureLockEnabled).isTrue()
        assertThat(localAi).isTrue()
        assertThat(dailyReminder).isTrue()

        val navHits = SettingsSearchIndex.filterEntries("floating pill")
        assertThat(navHits.map { it.category }).contains(SettingsCategory.DESIGN_NAVIGATION)

        val browserHits = SettingsSearchIndex.filterEntries("browser")
        assertThat(browserHits.map { it.category }).containsAtLeast(
            SettingsCategory.DESIGN_NAVIGATION,
            SettingsCategory.BROWSER_SETTINGS,
        )

        val backupHits = SettingsSearchIndex.filterEntries("Encrypted Vault")
        assertThat(backupHits.map { it.category }).contains(SettingsCategory.BACKUP_RESTORE)

        val aiHits = SettingsSearchIndex.filterEntries("LiteRT-LM")
        assertThat(aiHits.map { it.category }).contains(SettingsCategory.VEDIC_AI)

        val keylessHits = SettingsSearchIndex.filterEntries("Pollinations")
        assertThat(keylessHits.map { it.category }).contains(SettingsCategory.VEDIC_AI)
        val hordeHits = SettingsSearchIndex.filterEntries("AI Horde")
        assertThat(hordeHits.map { it.category }).contains(SettingsCategory.VEDIC_AI)

        val mandalaHits = SettingsSearchIndex.filterEntries("Odia")
        assertThat(mandalaHits.map { it.category }).contains(SettingsCategory.APPEARANCE)

        val changelogHits = SettingsSearchIndex.filterEntries("Changelog")
        assertThat(changelogHits.map { it.category }).contains(SettingsCategory.ABOUT_VEDIC)

        val licenceHits = SettingsSearchIndex.filterEntries("Licences")
        assertThat(licenceHits.map { it.category }).contains(SettingsCategory.ABOUT_VEDIC)
        assertThat(SettingsCategory.entries.map { it.name }).doesNotContain("LICENCES_PROVENANCE")

        val creditIds = VEDIC_DATA_CREDITS.map { it.id }
        assertThat(creditIds).containsAtLeast(
            "sa-wikisource",
            "or-wikisource",
            "dharmic-data",
            "gita-corpus",
            "gita-hindi-mit",
            "chanakya-niti-mit",
            "hanuman-chalisa-apache",
            "noto-indic-fonts",
            "eddy-browser",
            "met-smithsonian",
            "wikimedia-commons",
            "core-oss-engines",
        )
        assertThat(VEDIC_DATA_CREDITS.all { it.url.startsWith("https://") && it.licenseBadge.isNotBlank() }).isTrue()
    }

    @Test
    fun hindiSecondaryLanguageReportsAvailableOfflineWhenBundledInScriptures() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        WorkManagerTestInitHelper.initializeTestWorkManager(context, Configuration.Builder().build())
        val store = VedicSettingsStore(context)
        val iconManager = AndroidAppIconManager(context)
        val widgetCoordinator = WidgetAndReminderCoordinator(context)
        val sampleGita = ScriptureDetailModel(
            id = "bhagavad-gita",
            category = ScriptureCategory.ITIHASA_EPICS,
            originalTitle = "श्रीमद्भगवद्गीता",
            romanTitle = "Bhagavad Gita",
            subtitle = "Song of the Lord",
            primaryLanguageCode = "sa",
            primaryScriptCode = "Deva",
            hierarchyTemplate = HierarchyTemplate.CHAPTER_VERSE,
            totalVerses = 701,
            availability = AvailabilityStatus.BUNDLED,
            recensionNote = "",
            isFavorite = false,
            editionId = "bg-ed-1",
            editionTitle = "Standard Edition",
            editionRecension = "Vulgate",
            sourceName = "Wikisource",
            sourceRepositoryUrl = null,
            sourceCommitHash = null,
            licenseName = "MIT",
            licenseSpdxId = "MIT",
            availableTranslationLanguages = listOf("en", "hi"),
        )
        val vm = SettingsViewModel(
            settingsStore = store,
            appIconManager = iconManager,
            widgetCoordinator = widgetCoordinator,
            scriptureRepository = FakeSettingsScriptureRepository(listOf(sampleGita)),
        )
        Shadows.shadowOf(Looper.getMainLooper()).idle()
        val readyState = withTimeout(5_000) {
            vm.uiState.first { state ->
                state.languagePreferences.secondaryTranslationLanguageCodes.contains("hi") &&
                    state.languageCoverageMatrix.any { it.languageCode == "hi" }
            }
        }
        val hindiEntry = readyState.languageCoverageMatrix.first { it.languageCode == "hi" }
        assertThat(hindiEntry.status).isEqualTo(LanguageCoverageStatus.AVAILABLE_OFFLINE)
        assertThat(hindiEntry.detail).contains("Hindi")
    }

    private class FakeSettingsScriptureRepository(
        private val scriptures: List<ScriptureDetailModel> = emptyList(),
    ) : ScriptureRepository {
        override fun observeBundledScriptures(): Flow<List<ScriptureDetailModel>> = flowOf(scriptures)
        override fun observePlannedCatalog(): Flow<List<LibraryRoadmapCatalogItem>> = flowOf(emptyList())
        override fun observeScriptureDetails(scriptureId: String): Flow<ScriptureDetailModel?> = flowOf(null)
        override fun observeSections(editionId: String): Flow<List<SectionSummaryModel>> = flowOf(emptyList())
        override fun observeReadingStats(): Flow<ReadingStatsSummary> = flowOf(ReadingStatsSummary(0, 0, 0, 0))
        override fun observeDailyVerse(): Flow<DailyVerseSnapshot?> = flowOf(null)
        override fun observePassagesForScripture(
            scriptureId: String,
            editionId: String,
            displayScript: ScriptOption,
        ): Flow<List<PassageStudyModel>> = flowOf(emptyList())
        override fun observePassagesInSection(
            scriptureId: String,
            sectionId: String,
            displayScript: ScriptOption,
        ): Flow<List<PassageStudyModel>> = flowOf(emptyList())
        override suspend fun getPrimaryEditionId(scriptureId: String): String = ""
        override suspend fun toggleScriptureFavorite(scriptureId: String) = Unit
        override suspend fun updateCurrentPosition(
            scriptureId: String,
            editionId: String,
            passageUrn: String,
            sectionId: String,
        ) = Unit
        override suspend fun recordVerifiedVerseRead(
            scriptureId: String,
            editionId: String,
            passageUrn: String,
            sectionId: String,
            dwellMs: Long,
            explicitComplete: Boolean?,
        ) = Unit
        override suspend fun toggleVerseBookmark(passage: PassageStudyModel) = Unit
        override suspend fun searchCorpus(
            rawQuery: String,
            scriptureFilter: String?,
            limit: Int,
        ): List<CorpusSearchHit> = emptyList()
    }
}
