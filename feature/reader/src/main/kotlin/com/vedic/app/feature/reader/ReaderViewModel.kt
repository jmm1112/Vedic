package com.vedic.app.feature.reader

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vedic.app.core.audio.VedicAudioController
import com.vedic.app.core.audio.VedicAudioTrack
import com.vedic.app.core.audio.VedicAudioUiState
import com.vedic.app.core.datastore.VedicSettingsStore
import com.vedic.app.core.model.LanguagePreferences
import com.vedic.app.core.model.ReaderMode
import com.vedic.app.core.model.ReaderPreferences
import com.vedic.app.core.model.ReaderSectionType
import com.vedic.app.core.model.ReadingSurfaceTheme
import com.vedic.app.core.model.ScriptOption
import com.vedic.app.data.learning.LearningRepository
import com.vedic.app.data.scripture.PassageStudyModel
import com.vedic.app.data.scripture.ScriptureDetailModel
import com.vedic.app.data.scripture.ScriptureRepository
import com.vedic.app.data.scripture.SectionSummaryModel
import com.vedic.app.data.scripture.WordMeaningToken
import com.vedic.app.feature.widgets.WidgetAndReminderCoordinator
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ReaderUiState(
    val isLoading: Boolean = true,
    val scripture: ScriptureDetailModel? = null,
    val sections: List<SectionSummaryModel> = emptyList(),
    val passages: List<PassageStudyModel> = emptyList(),
    val currentIndex: Int = 0,
    val displayScript: ScriptOption = ScriptOption.DEVANAGARI,
    val preferences: ReaderPreferences = ReaderPreferences(),
    val languagePreferences: LanguagePreferences = LanguagePreferences(),
    val hasScriptureOverride: Boolean = false,
    val editScriptureSpecific: Boolean = false,
    val chromeHiddenInImmersive: Boolean = false,
    val selectedCommentaryId: String? = null,
    val selectedWordToken: WordMeaningToken? = null,
) {
    val currentPassage: PassageStudyModel?
        get() = passages.getOrNull(currentIndex)
}

@HiltViewModel
@OptIn(ExperimentalCoroutinesApi::class)
class ReaderViewModel @Inject constructor(
    private val repository: ScriptureRepository,
    private val settingsStore: VedicSettingsStore,
    private val learningRepository: LearningRepository,
    private val audioController: VedicAudioController,
    private val widgetCoordinator: WidgetAndReminderCoordinator,
) : ViewModel() {

    val audioState: StateFlow<VedicAudioUiState> = audioController.state

    private val scriptureIdFlow = MutableStateFlow("bhagavad-gita")
    private val requestedUrnFlow = MutableStateFlow<String?>(null)
    private val selectedSectionNumberFlow = MutableStateFlow<Int?>(null)
    private val currentIndexFlow = MutableStateFlow(0)
    private val editScriptureSpecificFlow = MutableStateFlow(false)
    private val chromeHiddenFlow = MutableStateFlow(false)
    private val selectedCommentaryAuthorFlow = MutableStateFlow<String?>("shankaracharya")
    private val selectedWordTokenFlow = MutableStateFlow<WordMeaningToken?>(null)
    private var initialPositionAppliedForScripture: String? = null

    private val repoBundleFlow = scriptureIdFlow.flatMapLatest { id ->
        flow { emit(repository.getPrimaryEditionId(id)) }.flatMapLatest { editionId ->
            combine(
                repository.observeScriptureDetails(id),
                repository.observeSections(editionId),
                settingsStore.observeReaderPreferencesFor(id),
                settingsStore.languagePreferences,
                selectedSectionNumberFlow,
            ) { scripture, sections, prefsPair, langPrefs, forcedSection ->
                val useSectionPaging = (scripture?.totalVerses ?: 0) > 1_000 && sections.isNotEmpty()
                val targetSection = if (useSectionPaging) {
                    val requestedUrn = requestedUrnFlow.value ?: scripture?.lastPassageUrn
                    val parsedSecFromUrn = parseSectionNumberFromUrn(requestedUrn)
                    val resolvedNum = forcedSection ?: parsedSecFromUrn ?: sections.first().sectionNumber
                    sections.firstOrNull { it.sectionNumber == resolvedNum } ?: sections.first()
                } else {
                    null
                }
                val meta = ReaderMetaBundle(scripture, sections, prefsPair.first, prefsPair.second, langPrefs)
                Triple(meta, editionId, targetSection)
            }.flatMapLatest { (meta, editionId, targetSection) ->
                val effectiveScript = ScriptOption.fromCode(
                    meta.prefs.displayScriptCode ?: meta.langPrefs.originalDisplayScriptCode,
                )
                val passagesFlow = if (targetSection != null) {
                    repository.observePassagesInSection(id, targetSection.id, effectiveScript)
                } else {
                    repository.observePassagesForScripture(id, editionId, effectiveScript)
                }
                passagesFlow.combine(MutableStateFlow(meta to effectiveScript)) { passages, pair ->
                    Triple(pair.first, pair.second, passages)
                }
            }
        }
    }

    val uiState: StateFlow<ReaderUiState> = combine(
        repoBundleFlow,
        currentIndexFlow,
        editScriptureSpecificFlow,
        chromeHiddenFlow,
        selectedCommentaryAuthorFlow,
        selectedWordTokenFlow,
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        val bundle = values[0] as Triple<ReaderMetaBundle, ScriptOption, List<PassageStudyModel>>
        val meta = bundle.first
        val script = bundle.second
        val passages = bundle.third
        val index = (values[1] as Int).coerceIn(0, (passages.size - 1).coerceAtLeast(0))
        val editSpecific = values[2] as Boolean
        val chromeHidden = values[3] as Boolean
        val selectedAuthor = values[4] as String?
        val wordToken = values[5] as WordMeaningToken?

        if (passages.isNotEmpty() && initialPositionAppliedForScripture != meta.scripture?.id) {
            val targetUrn = requestedUrnFlow.value ?: meta.scripture?.lastPassageUrn
            val targetIdx = targetUrn?.let { urn -> passages.indexOfFirst { it.passageUrn == urn } }
                ?.takeIf { it >= 0 } ?: 0
            initialPositionAppliedForScripture = meta.scripture?.id
            currentIndexFlow.value = targetIdx
        }

        ReaderUiState(
            isLoading = false,
            scripture = meta.scripture,
            sections = meta.sections,
            passages = passages,
            currentIndex = index,
            displayScript = script,
            preferences = meta.prefs,
            languagePreferences = meta.langPrefs,
            hasScriptureOverride = meta.hasOverride,
            editScriptureSpecific = editSpecific || meta.hasOverride,
            chromeHiddenInImmersive = chromeHidden,
            selectedCommentaryId = selectedAuthor,
            selectedWordToken = wordToken,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ReaderUiState(),
    )

    fun openPassage(scriptureId: String, passageUrn: String?) {
        if (scriptureIdFlow.value != scriptureId || requestedUrnFlow.value != passageUrn) {
            requestedUrnFlow.value = passageUrn
            selectedSectionNumberFlow.value = parseSectionNumberFromUrn(passageUrn)
            initialPositionAppliedForScripture = null
            scriptureIdFlow.value = scriptureId
            val currentPassages = uiState.value.passages
            if (currentPassages.isNotEmpty() && passageUrn != null) {
                val idx = currentPassages.indexOfFirst { it.passageUrn == passageUrn }
                if (idx >= 0) currentIndexFlow.value = idx
            }
        }
    }

    fun selectIndex(index: Int) {
        val list = uiState.value.passages
        if (list.isEmpty()) return
        val clamped = index.coerceIn(0, list.lastIndex)
        currentIndexFlow.value = clamped
        val passage = list[clamped]
        viewModelScope.launch {
            repository.updateCurrentPosition(
                scriptureId = passage.scriptureId,
                editionId = passage.editionId,
                passageUrn = passage.passageUrn,
                sectionId = passage.sectionId,
            )
        }
    }

    fun jumpToChapter(sectionNumber: Int) {
        val snapshot = uiState.value
        if ((snapshot.scripture?.totalVerses ?: 0) > 1_000) {
            selectedSectionNumberFlow.value = sectionNumber
            currentIndexFlow.value = 0
            return
        }
        val target = snapshot.passages.indexOfFirst {
            it.sectionId.endsWith(":ch:$sectionNumber")
        }
        if (target >= 0) selectIndex(target)
    }

    private fun parseSectionNumberFromUrn(urn: String?): Int? {
        if (urn.isNullOrBlank()) return null
        val path = urn.substringAfter(':', "")
        val parts = path.split('.')
        return when {
            urn.startsWith("vedic:mbh") && parts.size >= 2 -> parts[1].toIntOrNull()
            parts.isNotEmpty() -> parts[0].toIntOrNull()
            else -> null
        }
    }

    fun nextPassage() = selectIndex(uiState.value.currentIndex + 1)

    fun previousPassage() = selectIndex(uiState.value.currentIndex - 1)

    fun onDwellVerified(passage: PassageStudyModel, dwellMs: Long) {
        viewModelScope.launch {
            repository.recordVerifiedVerseRead(
                scriptureId = passage.scriptureId,
                editionId = passage.editionId,
                passageUrn = passage.passageUrn,
                sectionId = passage.sectionId,
                dwellMs = dwellMs,
            )
            widgetCoordinator.refreshWidgets()
        }
    }

    fun toggleExplicitCompleted(passage: PassageStudyModel) {
        viewModelScope.launch {
            repository.recordVerifiedVerseRead(
                scriptureId = passage.scriptureId,
                editionId = passage.editionId,
                passageUrn = passage.passageUrn,
                sectionId = passage.sectionId,
                dwellMs = 0L,
                explicitComplete = !passage.isCompleted,
            )
            widgetCoordinator.refreshWidgets()
        }
    }

    fun toggleBookmark(passage: PassageStudyModel) {
        viewModelScope.launch {
            repository.toggleVerseBookmark(passage)
        }
    }

    fun selectCommentaryAuthor(authorId: String) {
        selectedCommentaryAuthorFlow.value = authorId
    }

    fun openWordToken(token: WordMeaningToken?) {
        selectedWordTokenFlow.value = token
    }

    fun toggleImmersiveChrome() {
        chromeHiddenFlow.value = !chromeHiddenFlow.value
    }

    fun setEditScriptureSpecific(enabled: Boolean) {
        editScriptureSpecificFlow.value = enabled
        if (!enabled) {
            viewModelScope.launch {
                settingsStore.clearScriptureOverride(scriptureIdFlow.value)
            }
        }
    }

    fun setDisplayScript(option: ScriptOption) {
        viewModelScope.launch {
            val useOverride = editScriptureSpecificFlow.value
            if (useOverride) {
                settingsStore.updateReaderPreferencesFor(
                    scriptureId = scriptureIdFlow.value,
                    useScriptureOverride = true,
                ) { it.copy(displayScriptCode = option.code) }
            } else {
                settingsStore.updateLanguagePreferences { it.copy(originalDisplayScriptCode = option.code) }
                settingsStore.updateReaderPreferences { it.copy(displayScriptCode = null) }
            }
        }
    }

    fun setReaderMode(mode: ReaderMode) = updatePrefs { it.copy(readerMode = mode) }

    fun setReadingSurfaceTheme(theme: ReadingSurfaceTheme?) = updatePrefs {
        it.copy(readingSurfaceTheme = theme)
    }

    fun setSanskritFontSize(sp: Float) = updatePrefs { it.copy(sanskritFontSizeSp = sp.coerceIn(18f, 40f)) }

    fun setTranslationFontSize(sp: Float) = updatePrefs { it.copy(translationFontSizeSp = sp.coerceIn(14f, 26f)) }

    fun setLineHeight(mult: Float) = updatePrefs { it.copy(lineHeightMultiplier = mult.coerceIn(1.2f, 2.2f)) }

    fun toggleSerifSanskrit() = updatePrefs { it.copy(useSerifForSanskrit = !it.useSerifForSanskrit) }

    fun toggleSerifTranslation() = updatePrefs { it.copy(useSerifForTranslation = !it.useSerifForTranslation) }

    fun toggleSectionVisibility(section: ReaderSectionType) = updatePrefs { prefs ->
        val nextHidden = if (section in prefs.hiddenSections) {
            prefs.hiddenSections - section
        } else {
            prefs.hiddenSections + section
        }
        prefs.copy(hiddenSections = nextHidden)
    }

    fun moveSectionOrder(section: ReaderSectionType, delta: Int) = updatePrefs { prefs ->
        val list = effectiveSectionOrder(prefs).toMutableList()
        val idx = list.indexOf(section)
        if (idx < 0) return@updatePrefs prefs
        val newIdx = (idx + delta).coerceIn(0, list.lastIndex)
        if (newIdx != idx) {
            list.removeAt(idx)
            list.add(newIdx, section)
        }
        prefs.copy(sectionOrder = list)
    }

    fun saveWordTokenToVocabulary(token: WordMeaningToken, passageUrn: String?) {
        viewModelScope.launch {
            learningRepository.saveVocabularyTerm(
                termDevaOrIast = token.sanskritTerm,
                meaningEn = token.meaning,
                passageUrn = passageUrn,
            )
        }
    }

    fun playCurrentPassage() {
        uiState.value.currentPassage?.let(::playPassage)
    }

    fun playPassage(passage: PassageStudyModel) {
        val snapshot = uiState.value
        val audioLang = snapshot.languagePreferences.audioLanguageCode
        val scriptureName = snapshot.scripture?.romanTitle ?: "Bhagavad Gita"
        val sectionQueue = snapshot.passages
            .filter { it.sectionId == passage.sectionId }
            .ifEmpty { listOf(passage) }
            .map { buildAudioTrack(it, scriptureName, audioLang) }
        val target = sectionQueue.firstOrNull { it.passageUrn == passage.passageUrn }
            ?: buildAudioTrack(passage, scriptureName, audioLang)
        audioController.playTrack(track = target, chapterQueue = sectionQueue)
    }

    fun stopAudio() = audioController.stop()

    fun nextAudioTrack() = audioController.nextTrack()

    fun previousAudioTrack() = audioController.previousTrack()

    fun setAudioSpeed(speed: Float) = audioController.setPlaybackSpeed(speed)

    fun cycleAudioRepeatMode() = audioController.cycleRepeatMode()

    fun setSleepTimerMinutes(minutes: Int?) = audioController.setSleepTimerMinutes(minutes)

    private fun buildAudioTrack(
        passage: PassageStudyModel,
        scriptureName: String,
        audioLang: String,
    ): VedicAudioTrack {
        val matchedTranslation = if (!audioLang.equals("sa", ignoreCase = true)) {
            passage.translations.firstOrNull { it.languageCode.equals(audioLang, ignoreCase = true) }
        } else {
            null
        }
        val spokenText = matchedTranslation?.text ?: passage.originalText
        val resolvedLang = matchedTranslation?.languageCode ?: "sa"
        return VedicAudioTrack(
            passageUrn = passage.passageUrn,
            title = "$scriptureName ${passage.canonicalRef}",
            subtitle = if (matchedTranslation != null) {
                "Recitation (${matchedTranslation.languageCode.uppercase()})"
            } else {
                "Sanskrit Recitation"
            },
            spokenText = spokenText,
            languageCode = resolvedLang,
            audioUri = null,
        )
    }

    private fun updatePrefs(transform: (ReaderPreferences) -> ReaderPreferences) {
        viewModelScope.launch {
            settingsStore.updateReaderPreferencesFor(
                scriptureId = scriptureIdFlow.value,
                useScriptureOverride = editScriptureSpecificFlow.value,
                transform = transform,
            )
        }
    }

    private data class ReaderMetaBundle(
        val scripture: ScriptureDetailModel?,
        val sections: List<SectionSummaryModel>,
        val prefs: ReaderPreferences,
        val hasOverride: Boolean,
        val langPrefs: LanguagePreferences,
    )

    companion object {
        fun effectiveSectionOrder(prefs: ReaderPreferences): List<ReaderSectionType> {
            val saved = prefs.sectionOrder.distinct()
            val missing = ReaderSectionType.entries.filter { it !in saved }
            return saved + missing
        }

        fun visibleSectionsForMode(prefs: ReaderPreferences): List<ReaderSectionType> {
            val ordered = effectiveSectionOrder(prefs).filterNot { it in prefs.hiddenSections }
            return when (prefs.readerMode) {
                ReaderMode.ORIGINAL_ONLY -> ordered.filter {
                    it == ReaderSectionType.VERSE_HEADER ||
                        it == ReaderSectionType.ORIGINAL_TEXT ||
                        it == ReaderSectionType.TRANSLITERATION
                }
                ReaderMode.TRANSLATION_ONLY -> ordered.filter {
                    it == ReaderSectionType.VERSE_HEADER ||
                        it == ReaderSectionType.PRIMARY_TRANSLATION ||
                        it == ReaderSectionType.SECONDARY_TRANSLATIONS ||
                        it == ReaderSectionType.SIMPLE_MEANING
                }
                ReaderMode.FOCUS_CALM, ReaderMode.FULLSCREEN_IMMERSIVE -> ordered.filter {
                    it == ReaderSectionType.VERSE_HEADER ||
                        it == ReaderSectionType.ORIGINAL_TEXT ||
                        it == ReaderSectionType.TRANSLITERATION ||
                        it == ReaderSectionType.PRIMARY_TRANSLATION
                }
                ReaderMode.SANSKRIT_STUDY -> ordered.filter {
                    it == ReaderSectionType.VERSE_HEADER ||
                        it == ReaderSectionType.ORIGINAL_TEXT ||
                        it == ReaderSectionType.TRANSLITERATION ||
                        it == ReaderSectionType.WORD_BY_WORD ||
                        it == ReaderSectionType.PRIMARY_TRANSLATION
                }
                ReaderMode.COMMENTARY_COMPARISON -> ordered.filter {
                    it == ReaderSectionType.VERSE_HEADER ||
                        it == ReaderSectionType.ORIGINAL_TEXT ||
                        it == ReaderSectionType.PRIMARY_TRANSLATION ||
                        it == ReaderSectionType.TRADITIONAL_COMMENTARIES ||
                        it == ReaderSectionType.CROSS_REFERENCES
                }
                else -> ordered
            }
        }
    }
}
