package com.vedic.app.feature.reader

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.outlined.VolumeUp
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.BookmarkAdd
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Repeat
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.SkipNext
import androidx.compose.material.icons.outlined.SkipPrevious
import androidx.compose.material.icons.outlined.Stop
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vedic.app.core.artwork.SacredArtworkBanner
import com.vedic.app.core.audio.VedicAudioUiState
import com.vedic.app.core.designsystem.VedicScriptFonts
import com.vedic.app.core.model.ExplanationClassification
import com.vedic.app.core.model.ReaderMode
import com.vedic.app.core.model.ReaderSectionType
import com.vedic.app.core.model.ReadingSurfaceTheme
import com.vedic.app.core.model.ScriptOption
import com.vedic.app.core.model.hierarchyProfile
import com.vedic.app.core.ui.AudioSourceBadge
import com.vedic.app.core.ui.OdiaMandalaBackground
import com.vedic.app.core.ui.ProvenanceBadge
import com.vedic.app.core.ui.VedicEmptyState
import com.vedic.app.core.ui.VedicLoadingState
import com.vedic.app.core.ui.VedicSurfaceCard
import com.vedic.app.data.learning.GrammarProvenance
import com.vedic.app.data.learning.SanskritGrammarAnalyzer
import com.vedic.app.data.scripture.ExplanationSectionKind
import com.vedic.app.data.scripture.LanguageCoverageResolver
import com.vedic.app.data.scripture.OfflineScriptureRepository
import com.vedic.app.data.scripture.OfflineWordMeaningResolver
import com.vedic.app.data.scripture.PassageStudyModel
import com.vedic.app.data.scripture.ScriptureDetailModel
import com.vedic.app.data.scripture.SectionSummaryModel
import com.vedic.app.data.scripture.WordMeaningSource
import com.vedic.app.data.scripture.WordMeaningToken
import kotlinx.coroutines.delay

private data class ReaderSurfaceColors(
    val background: Color,
    val cardBackground: Color,
    val accentBorder: Color,
    val primaryText: Color,
    val mutedText: Color,
    val sanskritHighlight: Color,
)

@Composable
private fun rememberReaderSurfaceColors(theme: ReadingSurfaceTheme?): ReaderSurfaceColors =
    when (theme ?: ReadingSurfaceTheme.MATCH_APP) {
        ReadingSurfaceTheme.MATCH_APP -> ReaderSurfaceColors(
            background = MaterialTheme.colorScheme.background,
            cardBackground = MaterialTheme.colorScheme.surfaceContainerLow,
            accentBorder = MaterialTheme.colorScheme.outlineVariant,
            primaryText = MaterialTheme.colorScheme.onBackground,
            mutedText = MaterialTheme.colorScheme.onSurfaceVariant,
            sanskritHighlight = MaterialTheme.colorScheme.primary,
        )
        ReadingSurfaceTheme.PAPER_WHITE -> ReaderSurfaceColors(
            background = Color(0xFFFCFCFA),
            cardBackground = Color(0xFFF3F1EA),
            accentBorder = Color(0xFFE0DDD2),
            primaryText = Color(0xFF1F1B16),
            mutedText = Color(0xFF5D534A),
            sanskritHighlight = Color(0xFF8C3B0C),
        )
        ReadingSurfaceTheme.WARM_PARCHMENT -> ReaderSurfaceColors(
            background = Color(0xFFFBF6EA),
            cardBackground = Color(0xFFE9E2C8),
            accentBorder = Color(0xFFD8CEA8),
            primaryText = Color(0xFF2D1E10),
            mutedText = Color(0xFF6B5B4A),
            sanskritHighlight = Color(0xFF7A3512),
        )
        ReadingSurfaceTheme.SEPIA_MANUSCRIPT -> ReaderSurfaceColors(
            background = Color(0xFFF2E6CE),
            cardBackground = Color(0xFFE6D5B3),
            accentBorder = Color(0xFFCBB48A),
            primaryText = Color(0xFF33210D),
            mutedText = Color(0xFF674F35),
            sanskritHighlight = Color(0xFF6B2D0B),
        )
        ReadingSurfaceTheme.SOFT_SLATE -> ReaderSurfaceColors(
            background = Color(0xFF161920),
            cardBackground = Color(0xFF212631),
            accentBorder = Color(0xFF353D4D),
            primaryText = Color(0xFFECEEF3),
            mutedText = Color(0xFFA7B0C0),
            sanskritHighlight = Color(0xFFF2B679),
        )
        ReadingSurfaceTheme.AMOLED_INK -> ReaderSurfaceColors(
            background = Color(0xFF000000),
            cardBackground = Color(0xFF111216),
            accentBorder = Color(0xFF282B33),
            primaryText = Color(0xFFF1ECE1),
            mutedText = Color(0xFF9F9A90),
            sanskritHighlight = Color(0xFFF5BC73),
        )
    }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReaderRouteScreen(
    scriptureId: String,
    passageUrn: String?,
    onBack: () -> Unit,
    onAskAiForPassage: (String) -> Unit,
    onCreateNoteForPassage: (String) -> Unit,
    modifier: Modifier = Modifier,
    onAskAiWithPrompt: ((prompt: String, modeName: String?, passageUrn: String) -> Unit)? = null,
    onOpenNotesForPassage: ((String) -> Unit)? = null,
    onOpenLanguageSettings: (() -> Unit)? = null,
    viewModel: ReaderViewModel = hiltViewModel(),
) {
    LaunchedEffect(scriptureId, passageUrn) {
        viewModel.openPassage(scriptureId, passageUrn)
    }

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val audioState by viewModel.audioState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val view = LocalView.current
    var showSettingsSheet by remember { mutableStateOf(false) }
    var showQuickAiSheet by remember { mutableStateOf(false) }
    var audioDockDismissed by remember { mutableStateOf(false) }

    val activePassage = uiState.currentPassage
    val scriptureTitle = uiState.scripture?.romanTitle ?: scriptureId
    val dispatchAiPrompt: (String, String?, String) -> Unit = { prompt, modeName, urn ->
        if (onAskAiWithPrompt != null) {
            onAskAiWithPrompt(prompt, modeName, urn)
        } else {
            onAskAiForPassage(urn)
        }
    }

    LaunchedEffect(activePassage?.passageUrn) {
        val current = activePassage ?: return@LaunchedEffect
        delay(OfflineScriptureRepository.MIN_VERIFIED_DWELL_MS)
        viewModel.onDwellVerified(current, OfflineScriptureRepository.MIN_VERIFIED_DWELL_MS)
    }

    val keepScreenAwake = uiState.preferences.keepScreenAwake
    DisposableEffect(keepScreenAwake) {
        view.keepScreenOn = keepScreenAwake
        onDispose { view.keepScreenOn = false }
    }

    val colors = rememberReaderSurfaceColors(uiState.preferences.readingSurfaceTheme)
    val isImmersive = uiState.preferences.readerMode == ReaderMode.FULLSCREEN_IMMERSIVE ||
        uiState.preferences.readerMode == ReaderMode.FOCUS_CALM
    val hideChrome = isImmersive && uiState.chromeHiddenInImmersive

    Scaffold(
        modifier = modifier,
        containerColor = colors.background,
        contentColor = colors.primaryText,
        topBar = {
            if (!hideChrome) {
                TopAppBar(
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = colors.primaryText,
                            )
                        }
                    },
                    title = {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            val headerPrefix = shortHeaderPrefix(uiState.scripture, scriptureId)
                            Text(
                                text = "$headerPrefix ${activePassage?.canonicalRef ?: ""}".trim(),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = colors.sanskritHighlight,
                            )
                            Text(
                                text = scriptureTitle,
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.mutedText,
                            )
                        }
                    },
                    actions = {
                        Surface(
                            shape = CircleShape,
                            color = colors.cardBackground,
                            border = BorderStroke(1.dp, colors.accentBorder),
                            modifier = Modifier
                                .padding(end = 4.dp)
                                .clickable { showSettingsSheet = true },
                        ) {
                            Text(
                                text = "AA",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = colors.primaryText,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                            )
                        }
                        if (activePassage != null) {
                            IconButton(onClick = { viewModel.toggleExplicitCompleted(activePassage) }) {
                                Icon(
                                    imageVector = if (activePassage.isCompleted) {
                                        Icons.Filled.CheckCircle
                                    } else {
                                        Icons.Outlined.CheckCircle
                                    },
                                    contentDescription = "Mark passage complete",
                                    tint = if (activePassage.isCompleted) colors.sanskritHighlight else colors.mutedText,
                                )
                            }
                            IconButton(
                                onClick = {
                                    val shareBody = buildString {
                                        appendLine("$scriptureTitle ${activePassage.canonicalRef}")
                                        appendLine(activePassage.originalText)
                                        activePassage.translations.firstOrNull()?.let {
                                            appendLine()
                                            appendLine("${it.text} — ${it.translatorName}")
                                        }
                                    }
                                    val intent = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(Intent.EXTRA_TEXT, shareBody)
                                    }
                                    context.startActivity(Intent.createChooser(intent, "Share Passage"))
                                },
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Share,
                                    contentDescription = "Share Passage",
                                    tint = colors.primaryText,
                                )
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = colors.background),
                )
            }
        },
        bottomBar = {
            if (!hideChrome && uiState.passages.isNotEmpty()) {
                val showAudioBar = (!audioDockDismissed && audioState.currentUrn != null) ||
                    (uiState.preferences.readerMode == ReaderMode.AUDIO_ASSISTED && !audioDockDismissed)
                Column(modifier = Modifier.fillMaxWidth()) {
                    if (showAudioBar) {
                        ReaderAudioControlBar(
                            audioState = audioState,
                            colors = colors,
                            onPlayOrStop = {
                                if (audioState.isPlaying) {
                                    viewModel.stopAudio()
                                } else {
                                    activePassage?.let(viewModel::playPassage)
                                }
                            },
                            onPrevious = viewModel::previousAudioTrack,
                            onNext = viewModel::nextAudioTrack,
                            onCycleSpeed = {
                                val nextSpeed = when {
                                    audioState.playbackSpeed < 0.9f -> 1.0f
                                    audioState.playbackSpeed < 1.15f -> 1.25f
                                    audioState.playbackSpeed < 1.4f -> 1.5f
                                    else -> 0.75f
                                }
                                viewModel.setAudioSpeed(nextSpeed)
                            },
                            onCycleRepeat = viewModel::cycleAudioRepeatMode,
                            onCycleSleepTimer = {
                                val remaining = audioState.sleepTimerRemainingSec
                                val nextMinutes = when {
                                    remaining == null -> 15
                                    remaining > 15 * 60 -> null
                                    else -> 30
                                }
                                viewModel.setSleepTimerMinutes(nextMinutes)
                            },
                            onDismiss = {
                                viewModel.stopAudio()
                                audioDockDismissed = true
                            },
                        )
                    }
                    BottomAppBar(
                        containerColor = colors.background,
                        tonalElevation = 0.dp,
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            IconButton(
                                onClick = viewModel::previousPassage,
                                enabled = uiState.currentIndex > 0,
                            ) {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Previous verse", tint = colors.primaryText)
                            }
                            Text(
                                text = "${uiState.currentIndex + 1} / ${uiState.passages.size} · ${uiState.preferences.readerMode.shortLabel}",
                                style = MaterialTheme.typography.labelLarge,
                                color = colors.mutedText,
                                modifier = Modifier.clickable { showSettingsSheet = true },
                            )
                            IconButton(
                                onClick = viewModel::nextPassage,
                                enabled = uiState.currentIndex < uiState.passages.lastIndex,
                            ) {
                                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "Next verse", tint = colors.primaryText)
                            }
                        }
                    }
                }
            }
        },
    ) { padding ->
        if (uiState.isLoading) {
            VedicLoadingState("Opening sacred text…", Modifier.padding(padding))
            return@Scaffold
        }
        if (uiState.passages.isEmpty() || activePassage == null) {
            VedicEmptyState(
                title = "No passages available",
                description = "Ensure the scripture pack is installed.",
                icon = Icons.Outlined.EditNote,
                modifier = Modifier.padding(padding),
            )
            return@Scaffold
        }

        val sectionsById = remember(uiState.sections) {
            uiState.sections.associateBy { it.id }
        }

        val containerModifier = Modifier
            .fillMaxSize()
            .padding(padding)
            .let { mod ->
                if (isImmersive) mod.clickable { viewModel.toggleImmersiveChrome() } else mod
            }

        Box(
            modifier = containerModifier,
            contentAlignment = Alignment.TopCenter,
        ) {
            if (isImmersive) {
                OdiaMandalaBackground(
                    tint = colors.sanskritHighlight,
                    secondaryTint = colors.accentBorder,
                    intensity = 0.65f,
                )
            }

            when (uiState.preferences.readerMode) {
                ReaderMode.PAGED_EBOOK -> {
                    val pagerState = rememberPagerState(
                        initialPage = uiState.currentIndex,
                        pageCount = { uiState.passages.size },
                    )
                    LaunchedEffect(uiState.currentIndex) {
                        if (pagerState.currentPage != uiState.currentIndex) {
                            pagerState.scrollToPage(uiState.currentIndex)
                        }
                    }
                    LaunchedEffect(pagerState.currentPage) {
                        if (pagerState.currentPage != uiState.currentIndex) {
                            viewModel.selectIndex(pagerState.currentPage)
                        }
                    }
                    HorizontalPager(
                        state = pagerState,
                        modifier = Modifier.fillMaxSize(),
                    ) { pageIdx ->
                        val passage = uiState.passages[pageIdx]
                        SingleVerseStudyScroll(
                            passage = passage,
                            sectionMeta = sectionsById[passage.sectionId],
                            uiState = uiState,
                            colors = colors,
                            onSelectChapter = viewModel::jumpToChapter,
                            onSelectCommentary = viewModel::selectCommentaryAuthor,
                            onWordClick = viewModel::openWordToken,
                            onBookmark = { viewModel.toggleBookmark(passage) },
                            onAskAi = { showQuickAiSheet = true },
                            onAskAiWithPrompt = { prompt, modeName ->
                                dispatchAiPrompt(prompt, modeName, passage.passageUrn)
                            },
                            onCreateNote = { onCreateNoteForPassage(passage.passageUrn) },
                            onOpenLinkedNotes = {
                                onOpenNotesForPassage?.invoke(passage.passageUrn)
                                    ?: onCreateNoteForPassage(passage.passageUrn)
                            },
                            onOpenLanguageSettings = onOpenLanguageSettings,
                            onRetryNativeEnrichment = viewModel::retryNativeEnrichment,
                            onListen = {
                                audioDockDismissed = false
                                viewModel.playPassage(passage)
                            },
                        )
                    }
                }

                ReaderMode.CONTINUOUS_SCROLL,
                ReaderMode.CHAPTER_FLOW,
                ReaderMode.COMPACT_REFERENCE,
                -> {
                    val activeChapter = activePassage.canonicalRef.substringBefore('.')
                    val scopePassages = remember(uiState.passages, uiState.preferences.readerMode, activeChapter) {
                        if (uiState.preferences.readerMode == ReaderMode.CHAPTER_FLOW) {
                            uiState.passages.filter { it.canonicalRef.substringBefore('.') == activeChapter }
                        } else {
                            uiState.passages
                        }
                    }
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        items(
                            items = scopePassages,
                            key = { it.passageUrn },
                            contentType = { "continuous_passage" },
                        ) { passage ->
                            CompactContinuousPassageCard(
                                passage = passage,
                                sectionSummary = sectionsById[passage.sectionId],
                                uiState = uiState,
                                colors = colors,
                                isCompact = uiState.preferences.readerMode == ReaderMode.COMPACT_REFERENCE,
                                onSelect = {
                                    val fullIndex = uiState.passages.indexOfFirst { it.passageUrn == passage.passageUrn }
                                    if (fullIndex >= 0) viewModel.selectIndex(fullIndex)
                                },
                                onWordClick = viewModel::openWordToken,
                            )
                        }
                    }
                }

                else -> {
                    SingleVerseStudyScroll(
                        passage = activePassage,
                        sectionMeta = sectionsById[activePassage.sectionId],
                        uiState = uiState,
                        colors = colors,
                        modifier = Modifier.fillMaxSize(),
                        onSelectChapter = viewModel::jumpToChapter,
                        onSelectCommentary = viewModel::selectCommentaryAuthor,
                        onWordClick = viewModel::openWordToken,
                        onBookmark = { viewModel.toggleBookmark(activePassage) },
                        onAskAi = { showQuickAiSheet = true },
                        onAskAiWithPrompt = { prompt, modeName ->
                            dispatchAiPrompt(prompt, modeName, activePassage.passageUrn)
                        },
                        onCreateNote = { onCreateNoteForPassage(activePassage.passageUrn) },
                        onOpenLinkedNotes = {
                            onOpenNotesForPassage?.invoke(activePassage.passageUrn)
                                ?: onCreateNoteForPassage(activePassage.passageUrn)
                        },
                        onOpenLanguageSettings = onOpenLanguageSettings,
                        onRetryNativeEnrichment = viewModel::retryNativeEnrichment,
                        onListen = {
                            audioDockDismissed = false
                            viewModel.playPassage(activePassage)
                        },
                    )
                }
            }
        }
    }

    if (showSettingsSheet) {
        ReaderSettingsSheet(
            uiState = uiState,
            onDismiss = { showSettingsSheet = false },
            onSetEditScriptureSpecific = viewModel::setEditScriptureSpecific,
            onSelectReaderMode = viewModel::setReaderMode,
            onSelectSurfaceTheme = viewModel::setReadingSurfaceTheme,
            onSelectScript = viewModel::setDisplayScript,
            onChangeSanskritSize = viewModel::setSanskritFontSize,
            onChangeTranslationSize = viewModel::setTranslationFontSize,
            onChangeLineHeight = viewModel::setLineHeight,
            onToggleSerifSanskrit = viewModel::toggleSerifSanskrit,
            onToggleSerifTranslation = viewModel::toggleSerifTranslation,
            onToggleSectionVisible = viewModel::toggleSectionVisibility,
            onMoveSection = viewModel::moveSectionOrder,
        )
    }

    if (showQuickAiSheet && activePassage != null) {
        ReaderQuickAiActionsSheet(
            scriptureTitle = scriptureTitle,
            passage = activePassage,
            onDismiss = { showQuickAiSheet = false },
            onRunAction = { prompt, modeName ->
                showQuickAiSheet = false
                dispatchAiPrompt(prompt, modeName, activePassage.passageUrn)
            },
            onOpenFreeformChat = {
                showQuickAiSheet = false
                onAskAiForPassage(activePassage.passageUrn)
            },
        )
    }

    val tappedToken = uiState.selectedWordToken
    if (tappedToken != null) {
        WordStudyPreviewSheet(
            token = tappedToken,
            onDismiss = { viewModel.openWordToken(null) },
            onSaveToVocabulary = {
                viewModel.saveWordTokenToVocabulary(
                    token = tappedToken,
                    passageUrn = uiState.currentPassage?.passageUrn,
                )
                viewModel.openWordToken(null)
            },
            onAskAi = {
                val urn = uiState.currentPassage?.passageUrn.orEmpty()
                viewModel.openWordToken(null)
                if (urn.isNotBlank()) {
                    dispatchAiPrompt(
                        "Explain the Sanskrit term '${tappedToken.sanskritTerm}' (meaning: ${tappedToken.meaning}) in the context of $scriptureTitle ${uiState.currentPassage?.canonicalRef ?: ""} ($urn).",
                        "WORD_GRAMMAR",
                        urn,
                    )
                } else {
                    onAskAiForPassage(urn)
                }
            },
        )
    }
}

private fun shortHeaderPrefix(scripture: ScriptureDetailModel?, fallbackId: String): String {
    if (scripture == null) return fallbackId.uppercase()
    return when (scripture.id) {
        "bhagavad-gita" -> "BG"
        "ramcharitmanas" -> "RCM"
        "hanuman-chalisa" -> "Hanuman Chalisa"
        "odia-bhagabata" -> "Bhagabata"
        "ashtavakra-gita" -> "Ashtavakra"
        "vivekachudamani" -> "Vivekachudamani"
        else -> scripture.romanTitle.substringBefore(':').trim()
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SingleVerseStudyScroll(
    passage: PassageStudyModel,
    sectionMeta: SectionSummaryModel?,
    uiState: ReaderUiState,
    colors: ReaderSurfaceColors,
    modifier: Modifier = Modifier,
    onSelectChapter: (Int) -> Unit,
    onSelectCommentary: (String) -> Unit,
    onWordClick: (WordMeaningToken) -> Unit,
    onBookmark: () -> Unit,
    onAskAi: () -> Unit,
    onAskAiWithPrompt: (prompt: String, modeName: String) -> Unit,
    onCreateNote: () -> Unit,
    onOpenLinkedNotes: () -> Unit,
    onOpenLanguageSettings: (() -> Unit)?,
    onRetryNativeEnrichment: () -> Unit,
    onListen: () -> Unit,
) {
    val visibleSections = remember(uiState.preferences) {
        ReaderViewModel.visibleSectionsForMode(uiState.preferences)
    }
    val sanskritFont = rememberReaderSanskritFont(
        scriptCode = passage.displayScriptCode,
        useSerif = uiState.preferences.useSerifForSanskrit,
    )
    val translationFont = if (uiState.preferences.useSerifForTranslation) {
        FontFamily.Serif
    } else {
        FontFamily.SansSerif
    }

    val profile = remember(uiState.scripture?.hierarchyTemplate) {
        uiState.scripture?.hierarchyTemplate?.hierarchyProfile()
    }

    val isCurrentPassage = uiState.currentPassage?.passageUrn == passage.passageUrn
    val (effectiveWordTokens, effectiveWordSource) = remember(
        passage.passageUrn,
        passage.wordTokens,
        isCurrentPassage,
        uiState.resolvedWordTokens,
        uiState.wordMeaningSource,
        uiState.scripture?.id,
    ) {
        when {
            isCurrentPassage && uiState.resolvedWordTokens.isNotEmpty() ->
                uiState.resolvedWordTokens to uiState.wordMeaningSource
            passage.wordTokens.isNotEmpty() ->
                passage.wordTokens to WordMeaningSource.BUNDLED
            else -> {
                val fallback = OfflineWordMeaningResolver.extractForPassage(passage, uiState.scripture)
                if (fallback.isNotEmpty()) {
                    fallback to WordMeaningSource.OFFLINE_LEXICON
                } else {
                    emptyList<WordMeaningToken>() to WordMeaningSource.NONE
                }
            }
        }
    }

    val renderedSections = remember(
        visibleSections,
        passage,
        effectiveWordTokens,
        isCurrentPassage,
        uiState.isAutoEnriching,
        uiState.preferences.showArtwork,
        uiState.resolvedExplanations,
    ) {
        visibleSections.filter { sectionType ->
            when (sectionType) {
                ReaderSectionType.CONTEXTUAL_ARTWORK -> uiState.preferences.showArtwork
                ReaderSectionType.TRANSLITERATION -> !passage.transliterationIast.isNullOrBlank()
                ReaderSectionType.WORD_BY_WORD ->
                    effectiveWordTokens.isNotEmpty() || (isCurrentPassage && uiState.isAutoEnriching)
                ReaderSectionType.SIMPLE_MEANING ->
                    uiState.resolvedExplanations[ExplanationSectionKind.SIMPLE_EXPLANATION] != null
                ReaderSectionType.PRACTICAL_EXAMPLES ->
                    uiState.resolvedExplanations[ExplanationSectionKind.REAL_LIFE_APPLICATION] != null
                ReaderSectionType.DETAILED_EXPLANATION ->
                    uiState.resolvedExplanations[ExplanationSectionKind.KEY_PHILOSOPHICAL_THEMES] != null
                ReaderSectionType.CHAPTER_CONTEXT ->
                    uiState.resolvedExplanations[ExplanationSectionKind.CHAPTER_CONTEXT] != null
                ReaderSectionType.HISTORICAL_CONTEXT ->
                    uiState.resolvedExplanations[ExplanationSectionKind.HISTORICAL_TEXTUAL_CONTEXT] != null
                ReaderSectionType.TRADITIONAL_COMMENTARIES -> passage.commentaries.isNotEmpty()
                ReaderSectionType.CROSS_REFERENCES -> passage.crossReferences.isNotEmpty()
                ReaderSectionType.PERSONAL_NOTES -> false
                else -> true
            }
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .widthIn(max = 780.dp),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        if (uiState.sections.isNotEmpty() &&
            uiState.preferences.readerMode != ReaderMode.FOCUS_CALM &&
            uiState.preferences.readerMode != ReaderMode.FULLSCREEN_IMMERSIVE
        ) {
            item(key = "chapter_strip") {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(uiState.sections, key = { it.id }) { sec ->
                        val selected = passage.sectionId == sec.id
                        val heading = profile?.formatSectionHeading(sec.sectionNumber, sec.levelName)
                            ?: "${sec.levelName.ifBlank { "Section" }.replaceFirstChar { it.uppercaseChar() }} ${sec.sectionNumber}"
                        val chipLabel = when {
                            sec.titleEn.isBlank() -> heading
                            sec.titleEn.equals(heading, ignoreCase = true) -> heading
                            sec.titleEn.startsWith(heading, ignoreCase = true) -> sec.titleEn
                            else -> "${sec.sectionNumber}. ${sec.titleEn}"
                        }
                        FilterChip(
                            selected = selected,
                            onClick = { onSelectChapter(sec.sectionNumber) },
                            label = { Text(chipLabel) },
                        )
                    }
                }
            }
        }

        itemsIndexed(
            items = renderedSections,
            key = { _, sectionType -> "${passage.passageUrn}:${sectionType.name}" },
            contentType = { _, sectionType -> sectionType.name },
        ) { index, sectionType ->
            val showOrnamentalDividerAfter = index < renderedSections.lastIndex &&
                sectionType != ReaderSectionType.VERSE_HEADER &&
                sectionType != ReaderSectionType.CONTEXTUAL_ARTWORK &&
                renderedSections[index + 1] != ReaderSectionType.VERSE_HEADER &&
                renderedSections[index + 1] != ReaderSectionType.CONTEXTUAL_ARTWORK

            Column(modifier = Modifier.fillMaxWidth()) {
            when (sectionType) {
                ReaderSectionType.VERSE_HEADER -> {
                    val divisionHeading = sectionMeta?.titleEn?.takeIf { it.isNotBlank() }
                        ?: sectionMeta?.let { profile?.formatSectionHeading(it.sectionNumber, it.levelName) }
                        ?: "${profile?.primaryDivisionType?.singularLabel ?: "Section"} ${passage.canonicalRef.substringBefore('.')}"
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = divisionHeading.uppercase(),
                            style = MaterialTheme.typography.titleMedium,
                            fontFamily = FontFamily.Serif,
                            fontWeight = FontWeight.Bold,
                            color = colors.primaryText,
                            textAlign = TextAlign.Center,
                        )
                        if (passage.linkedNoteCount > 0) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = colors.cardBackground,
                                border = BorderStroke(1.dp, colors.accentBorder),
                                modifier = Modifier.clickable(onClick = onOpenLinkedNotes),
                            ) {
                                Text(
                                    text = "${passage.linkedNoteCount} linked ${if (passage.linkedNoteCount == 1) "note" else "notes"} · Tap to view",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.sanskritHighlight,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                )
                            }
                        }
                        if (passage.isVariantRecension) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.tertiaryContainer,
                            ) {
                                Text(
                                    text = "Variant Recension Passage (Preserved in critical edition)",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                )
                            }
                        }
                    }
                }

                ReaderSectionType.CONTEXTUAL_ARTWORK -> {
                    if (uiState.preferences.showArtwork) {
                        SacredArtworkBanner(
                            chapterNumber = passage.canonicalRef.substringBefore('.').toIntOrNull(),
                            sectionTitle = sectionMeta?.titleEn ?: uiState.scripture?.romanTitle ?: "Scripture Study",
                            borderColor = colors.accentBorder,
                            scriptureId = uiState.scripture?.id,
                            scriptureCategory = uiState.scripture?.category?.name.orEmpty(),
                            scriptureTitle = uiState.scripture?.romanTitle.orEmpty(),
                        )
                    }
                }

                ReaderSectionType.ORIGINAL_TEXT -> {
                    val cleanDisplayText = remember(passage.displayScriptText) {
                        normalizeVerseLinesForDisplay(passage.displayScriptText)
                    }
                    val sanskritLineHeight = (
                        uiState.preferences.sanskritFontSizeSp *
                            (uiState.preferences.lineHeightMultiplier * 0.84f).coerceIn(1.18f, 1.46f)
                        ).sp
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = colors.cardBackground,
                        border = BorderStroke(1.dp, colors.accentBorder),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 18.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            if (passage.displayScriptIsTransliterated) {
                                Text(
                                    text = "TRANSLITERATION (${ScriptOption.fromCode(passage.displayScriptCode).displayName.uppercase()} SCRIPT CONVERSION)",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.mutedText,
                                    textAlign = TextAlign.Center,
                                )
                            }
                            Text(
                                text = cleanDisplayText,
                                style = TextStyle(
                                    fontFamily = sanskritFont,
                                    fontSize = uiState.preferences.sanskritFontSizeSp.sp,
                                    lineHeight = sanskritLineHeight,
                                    color = colors.sanskritHighlight,
                                    textAlign = TextAlign.Center,
                                    platformStyle = PlatformTextStyle(includeFontPadding = false),
                                    lineHeightStyle = LineHeightStyle(
                                        alignment = LineHeightStyle.Alignment.Center,
                                        trim = LineHeightStyle.Trim.Both,
                                    ),
                                ),
                                modifier = Modifier.fillMaxWidth(),
                            )
                            if (uiState.preferences.readerMode == ReaderMode.PARALLEL_COMPARISON &&
                                passage.displayScriptIsTransliterated
                            ) {
                                val cleanOriginal = remember(passage.originalText) {
                                    normalizeVerseLinesForDisplay(passage.originalText)
                                }
                                HorizontalDivider(color = colors.accentBorder)
                                Text(
                                    text = cleanOriginal,
                                    style = TextStyle(
                                        fontFamily = VedicScriptFonts.DevanagariSerif,
                                        fontSize = (uiState.preferences.sanskritFontSizeSp * 0.85f).sp,
                                        lineHeight = (uiState.preferences.sanskritFontSizeSp * 0.85f * 1.32f).sp,
                                        color = colors.primaryText,
                                        textAlign = TextAlign.Center,
                                        platformStyle = PlatformTextStyle(includeFontPadding = false),
                                        lineHeightStyle = LineHeightStyle(
                                            alignment = LineHeightStyle.Alignment.Center,
                                            trim = LineHeightStyle.Trim.Both,
                                        ),
                                    ),
                                    modifier = Modifier.fillMaxWidth(),
                                )
                            }
                        }
                    }
                }

                ReaderSectionType.TRANSLITERATION -> {
                    val iast = passage.transliterationIast
                    if (!iast.isNullOrBlank()) {
                        val cleanIast = remember(iast) { normalizeVerseLinesForDisplay(iast) }
                        val translitLineHeight = (
                            uiState.preferences.translationFontSizeSp *
                                (uiState.preferences.lineHeightMultiplier * 0.86f).coerceIn(1.22f, 1.44f)
                            ).sp
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = colors.cardBackground,
                            border = BorderStroke(1.dp, colors.accentBorder),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("reader_transliteration_card"),
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 20.dp, vertical = 18.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Text(
                                    text = "Transliteration",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.mutedText,
                                    textAlign = TextAlign.Center,
                                )
                                Text(
                                    text = cleanIast,
                                    style = TextStyle(
                                        fontFamily = translationFont,
                                        fontSize = uiState.preferences.translationFontSizeSp.sp,
                                        lineHeight = translitLineHeight,
                                        color = colors.primaryText,
                                        textAlign = TextAlign.Center,
                                        platformStyle = PlatformTextStyle(includeFontPadding = false),
                                        lineHeightStyle = LineHeightStyle(
                                            alignment = LineHeightStyle.Alignment.Center,
                                            trim = LineHeightStyle.Trim.Both,
                                        ),
                                    ),
                                    modifier = Modifier.fillMaxWidth(),
                                )
                            }
                        }
                    }
                }

                ReaderSectionType.WORD_BY_WORD -> {
                    val showWordSection = effectiveWordTokens.isNotEmpty() || (isCurrentPassage && uiState.isAutoEnriching)
                    if (showWordSection) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .testTag("word_meaning_section"),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(
                                text = "Word Meaning",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Medium,
                                color = colors.mutedText,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(bottom = if (effectiveWordSource == WordMeaningSource.BUNDLED) 8.dp else 2.dp),
                            )
                            val sourceCaption = when (effectiveWordSource) {
                                WordMeaningSource.AI_CACHED -> "AI Word-by-Word · Cached offline"
                                WordMeaningSource.OFFLINE_LEXICON -> "Offline Sanskrit Lexicon"
                                else -> null
                            }
                            if (sourceCaption != null) {
                                Text(
                                    text = sourceCaption,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.mutedText.copy(alpha = 0.78f),
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(bottom = 6.dp),
                                )
                            }
                            if (effectiveWordTokens.isEmpty() && isCurrentPassage && uiState.isAutoEnriching) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.padding(vertical = 8.dp),
                                ) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(16.dp),
                                        strokeWidth = 2.dp,
                                        color = colors.sanskritHighlight,
                                    )
                                    Text(
                                        text = "Generating word-by-word meanings…",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.mutedText,
                                    )
                                }
                            }
                            effectiveWordTokens.forEachIndexed { tokenIndex, token ->
                                val cleanMeaning = token.meaning.trim().trimEnd(';')
                                val annotatedLine = buildAnnotatedString {
                                    withStyle(
                                        SpanStyle(
                                            color = colors.sanskritHighlight,
                                            fontWeight = FontWeight.Medium,
                                        ),
                                    ) {
                                        append(token.sanskritTerm.trim())
                                    }
                                    withStyle(SpanStyle(color = colors.primaryText)) {
                                        append(" — ")
                                        append(cleanMeaning)
                                        if (cleanMeaning.isNotEmpty()) {
                                            append(";")
                                        }
                                    }
                                }
                                Text(
                                    text = annotatedLine,
                                    fontFamily = translationFont,
                                    fontSize = uiState.preferences.translationFontSizeSp.sp,
                                    lineHeight = (uiState.preferences.translationFontSizeSp * 1.48f).sp,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable { onWordClick(token) }
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                        .testTag("word_meaning_row_$tokenIndex"),
                                )
                            }
                        }
                    }
                }

                ReaderSectionType.PRIMARY_TRANSLATION -> {
                    val primaryLang = uiState.languagePreferences.primaryTranslationLanguageCode.lowercase()
                    val exactOfflinePrimary = remember(passage.translations, primaryLang) {
                        passage.translations.filter { it.languageCode.equals(primaryLang, ignoreCase = true) }
                    }
                    val fallbackOffline = remember(passage.translations, exactOfflinePrimary) {
                        if (exactOfflinePrimary.isEmpty()) passage.translations else emptyList()
                    }
                    val primaryLangName = remember(primaryLang) {
                        LanguageCoverageResolver.languageDisplayName(primaryLang)
                    }
                    val isCurrentPassage = uiState.currentPassage?.passageUrn == passage.passageUrn
                    val nativeTranslation = if (isCurrentPassage) uiState.nativeCachedTranslation else null
                    val loadingNative = isCurrentPassage && uiState.isAutoEnriching
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "PRIMARY TRANSLATION · ${primaryLangName.uppercase()}",
                            style = MaterialTheme.typography.labelLarge,
                            color = colors.sanskritHighlight,
                            fontWeight = FontWeight.SemiBold,
                        )
                        if (exactOfflinePrimary.isNotEmpty()) {
                            exactOfflinePrimary.forEach { tr ->
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Text(
                                            text = tr.translatorName,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = colors.mutedText,
                                            fontWeight = FontWeight.SemiBold,
                                            modifier = Modifier.weight(1f),
                                        )
                                        ProvenanceBadge(classification = tr.classification)
                                    }
                                    Text(
                                        text = tr.text,
                                        fontFamily = translationFont,
                                        fontSize = uiState.preferences.translationFontSizeSp.sp,
                                        lineHeight = (uiState.preferences.translationFontSizeSp * uiState.preferences.lineHeightMultiplier).sp,
                                        color = colors.primaryText,
                                    )
                                }
                            }
                        } else {
                            when {
                                !nativeTranslation.isNullOrBlank() -> {
                                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Text(
                                                text = "Vedic Native Translation · Cached offline",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = colors.mutedText,
                                                fontWeight = FontWeight.SemiBold,
                                                modifier = Modifier.weight(1f),
                                            )
                                            ProvenanceBadge(classification = ExplanationClassification.AI_GENERATED)
                                        }
                                        Text(
                                            text = nativeTranslation,
                                            fontFamily = translationFont,
                                            fontSize = uiState.preferences.translationFontSizeSp.sp,
                                            lineHeight = (uiState.preferences.translationFontSizeSp * uiState.preferences.lineHeightMultiplier).sp,
                                            color = colors.primaryText,
                                        )
                                    }
                                }
                                loadingNative -> {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        modifier = Modifier.padding(vertical = 4.dp),
                                    ) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(16.dp),
                                            strokeWidth = 2.dp,
                                            color = colors.sanskritHighlight,
                                        )
                                        Text(
                                            text = "Translating natively into $primaryLangName…",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = colors.mutedText,
                                        )
                                    }
                                }
                                else -> {
                                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Text(
                                            text = uiState.autoEnrichmentError
                                                ?: "No bundled offline $primaryLangName translation is stored for this passage yet.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = colors.mutedText,
                                        )
                                        OutlinedButton(
                                            onClick = onRetryNativeEnrichment,
                                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                                        ) {
                                            Text("Translate into $primaryLangName")
                                        }
                                    }
                                }
                            }

                            if (fallbackOffline.isNotEmpty()) {
                                HorizontalDivider(
                                    modifier = Modifier.padding(vertical = 4.dp),
                                    color = colors.accentBorder.copy(alpha = 0.6f),
                                )
                                fallbackOffline.forEach { tr ->
                                    val fbLang = LanguageCoverageResolver.languageDisplayName(tr.languageCode)
                                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Text(
                                                text = "${tr.translatorName} ($fbLang)",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = colors.mutedText,
                                                fontWeight = FontWeight.Medium,
                                                modifier = Modifier.weight(1f),
                                            )
                                            ProvenanceBadge(classification = tr.classification)
                                        }
                                        Text(
                                            text = tr.text,
                                            fontFamily = translationFont,
                                            fontSize = (uiState.preferences.translationFontSizeSp * 0.94f).sp,
                                            lineHeight = (uiState.preferences.translationFontSizeSp * 0.94f * uiState.preferences.lineHeightMultiplier).sp,
                                            color = colors.primaryText.copy(alpha = 0.9f),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                ReaderSectionType.SECONDARY_TRANSLATIONS -> {
                    LanguageAndScriptSupportCard(
                        scripture = uiState.scripture,
                        passage = passage,
                        coverage = uiState.languageCoverage,
                        secondaryLanguageCodes = uiState.languagePreferences.secondaryTranslationLanguageCodes,
                        primaryLanguageCode = uiState.languagePreferences.primaryTranslationLanguageCode,
                        fontSizeSp = uiState.preferences.translationFontSizeSp,
                        lineHeightMultiplier = uiState.preferences.lineHeightMultiplier,
                        translationFont = translationFont,
                        cardBackground = colors.cardBackground,
                        accentBorder = colors.accentBorder,
                        primaryText = colors.primaryText,
                        mutedText = colors.mutedText,
                        highlightColor = colors.sanskritHighlight,
                        onOpenLanguageSettings = onOpenLanguageSettings,
                    )
                }

                ReaderSectionType.SIMPLE_MEANING,
                ReaderSectionType.PRACTICAL_EXAMPLES,
                ReaderSectionType.DETAILED_EXPLANATION,
                ReaderSectionType.CHAPTER_CONTEXT,
                ReaderSectionType.HISTORICAL_CONTEXT,
                -> {
                    val explanationKind = when (sectionType) {
                        ReaderSectionType.SIMPLE_MEANING -> ExplanationSectionKind.SIMPLE_EXPLANATION
                        ReaderSectionType.PRACTICAL_EXAMPLES -> ExplanationSectionKind.REAL_LIFE_APPLICATION
                        ReaderSectionType.DETAILED_EXPLANATION -> ExplanationSectionKind.KEY_PHILOSOPHICAL_THEMES
                        ReaderSectionType.CHAPTER_CONTEXT -> ExplanationSectionKind.CHAPTER_CONTEXT
                        else -> ExplanationSectionKind.HISTORICAL_TEXTUAL_CONTEXT
                    }
                    uiState.resolvedExplanations[explanationKind]?.let { resolved ->
                        RealExplanationCard(
                            section = resolved,
                            cardBackground = colors.cardBackground,
                            accentBorder = colors.accentBorder,
                            primaryText = colors.primaryText,
                            mutedText = colors.mutedText,
                            highlightColor = colors.sanskritHighlight,
                            isAutoEnriching = uiState.isAutoEnriching,
                            autoEnrichmentError = uiState.autoEnrichmentError,
                            onRetryNativeFetch = onRetryNativeEnrichment,
                            onAskAi = onAskAiWithPrompt,
                            onAddPersonalNote = onCreateNote,
                        )
                    }
                }

                ReaderSectionType.TRADITIONAL_COMMENTARIES -> {
                    if (passage.commentaries.isNotEmpty()) {
                        val activeComment = passage.commentaries.firstOrNull {
                            it.authorId == uiState.selectedCommentaryId
                        } ?: passage.commentaries.first()

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "TRADITIONAL COMMENTARIES (${passage.commentaries.size})",
                                style = MaterialTheme.typography.labelLarge,
                                color = colors.sanskritHighlight,
                                fontWeight = FontWeight.SemiBold,
                            )
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(passage.commentaries, key = { it.id }) { cm ->
                                    FilterChip(
                                        selected = cm.id == activeComment.id,
                                        onClick = { onSelectCommentary(cm.authorId) },
                                        label = {
                                            Text(
                                                text = if (cm.tradition != null) {
                                                    "${cm.authorName} (${cm.tradition})"
                                                } else {
                                                    cm.authorName
                                                },
                                            )
                                        },
                                    )
                                }
                            }
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = colors.cardBackground,
                                border = BorderStroke(1.dp, colors.accentBorder),
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Text(
                                        text = "${activeComment.authorName} · ${activeComment.languageCode.uppercase()}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = colors.sanskritHighlight,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                    Text(
                                        text = activeComment.text,
                                        fontFamily = if (activeComment.languageCode == "sa") {
                                            VedicScriptFonts.DevanagariSerif
                                        } else {
                                            translationFont
                                        },
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = colors.primaryText,
                                    )
                                }
                            }
                        }
                    }
                }

                ReaderSectionType.CROSS_REFERENCES -> {
                    if (passage.crossReferences.isNotEmpty()) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "CROSS REFERENCES & RECENSION LINKS",
                                style = MaterialTheme.typography.labelLarge,
                                color = colors.sanskritHighlight,
                                fontWeight = FontWeight.SemiBold,
                            )
                            passage.crossReferences.forEach { xref ->
                                Text(
                                    text = "• ${xref.relationType}: ${xref.targetUrn} — ${xref.note.orEmpty()}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.mutedText,
                                )
                            }
                        }
                    }
                }

                ReaderSectionType.PERSONAL_NOTES,
                ReaderSectionType.AUDIO_AI_ACTIONS,
                -> {
                    if (sectionType == ReaderSectionType.AUDIO_AI_ACTIONS) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                        ) {
                            ActionChipButton(
                                icon = if (passage.isBookmarked) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                                label = if (passage.isBookmarked) "Bookmarked" else "Bookmark",
                                textColor = colors.primaryText,
                                onClick = onBookmark,
                            )
                            ActionChipButton(
                                icon = Icons.Outlined.EditNote,
                                label = "Note",
                                textColor = colors.primaryText,
                                onClick = onCreateNote,
                            )
                            ActionChipButton(
                                icon = Icons.Outlined.AutoAwesome,
                                label = "Ask AI",
                                textColor = colors.sanskritHighlight,
                                onClick = onAskAi,
                            )
                            ActionChipButton(
                                icon = Icons.AutoMirrored.Outlined.VolumeUp,
                                label = "Listen",
                                textColor = colors.primaryText,
                                onClick = onListen,
                            )
                        }
                    }
                }
            }
            if (showOrnamentalDividerAfter) {
                VedicOrnamentalDivider(
                    color = colors.sanskritHighlight.copy(alpha = 0.88f),
                    modifier = Modifier.padding(top = 18.dp, bottom = 2.dp),
                )
            }
            }
        }

        item(key = "reader_bottom_pad") {
            Spacer(Modifier.height(16.dp))
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CompactContinuousPassageCard(
    passage: PassageStudyModel,
    sectionSummary: SectionSummaryModel?,
    uiState: ReaderUiState,
    colors: ReaderSurfaceColors,
    isCompact: Boolean,
    onSelect: () -> Unit,
    onWordClick: (WordMeaningToken) -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(if (isCompact) 12.dp else 18.dp),
        color = colors.cardBackground,
        border = BorderStroke(1.dp, colors.accentBorder),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onSelect),
    ) {
        Column(
            modifier = Modifier.padding(if (isCompact) 12.dp else 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = "${passage.canonicalRef} · ${sectionSummary?.titleEn ?: ""}",
                style = MaterialTheme.typography.labelLarge,
                color = colors.sanskritHighlight,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = passage.displayScriptText,
                fontFamily = rememberReaderSanskritFont(
                    scriptCode = passage.displayScriptCode,
                    useSerif = uiState.preferences.useSerifForSanskrit,
                ),
                fontSize = if (isCompact) 18.sp else uiState.preferences.sanskritFontSizeSp.sp,
                color = colors.primaryText,
            )
            if (!isCompact && passage.translations.isNotEmpty()) {
                Text(
                    text = passage.translations.first().text,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.mutedText,
                )
            }
            val primaryLang = uiState.languagePreferences.primaryTranslationLanguageCode.lowercase()
            val cardWordTokens = remember(passage.passageUrn, passage.wordTokens, uiState.scripture?.id, primaryLang) {
                OfflineWordMeaningResolver.extractForPassage(
                    passage = passage,
                    scripture = uiState.scripture,
                    targetLanguageCode = primaryLang,
                )
            }
            if (!isCompact && cardWordTokens.isNotEmpty()) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    cardWordTokens.take(6).forEach { token ->
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, colors.accentBorder),
                            color = Color.Transparent,
                            modifier = Modifier.clickable { onWordClick(token) },
                        ) {
                            Text(
                                text = token.sanskritTerm,
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.sanskritHighlight,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ActionChipButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    textColor: Color,
    onClick: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = Color.Transparent,
        modifier = Modifier
            .sizeIn(minWidth = 56.dp, minHeight = 48.dp)
            .clickable(onClick = onClick),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
        ) {
            Icon(imageVector = icon, contentDescription = label, tint = textColor)
            Spacer(Modifier.height(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = textColor,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun WordStudyPreviewSheet(
    token: WordMeaningToken,
    onDismiss: () -> Unit,
    onSaveToVocabulary: () -> Unit,
    onAskAi: () -> Unit,
) {
    val analysis = remember(token.sanskritTerm) {
        SanskritGrammarAnalyzer.analyze(token.sanskritTerm, token.meaning)
    }
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = token.sanskritTerm,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f),
                )
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (analysis.provenance == GrammarProvenance.CURATED_LEXICON) {
                        MaterialTheme.colorScheme.tertiaryContainer
                    } else {
                        MaterialTheme.colorScheme.secondaryContainer
                    },
                ) {
                    Text(
                        text = analysis.provenance.badgeLabel,
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
            }
            Text(
                text = "देवनागरी: ${analysis.normalizedDeva} · IAST: ${analysis.iast} · ଓଡ଼ିଆ: ${analysis.odiaScript}",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
            )
            Text(
                text = token.meaning,
                style = MaterialTheme.typography.bodyLarge,
            )
            analysis.meaningHi?.takeIf { it.isNotBlank() && it !in token.meaning }?.let { hiGloss ->
                Text(
                    text = "हिन्दी: $hiGloss",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.secondary,
                )
            }
            analysis.meaningOr?.takeIf { it.isNotBlank() && it !in token.meaning }?.let { orGloss ->
                Text(
                    text = "ଓଡ଼ିଆ: $orGloss",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.tertiary,
                )
            }
            VedicSurfaceCard {
                Text(
                    text = "${analysis.partOfSpeech} · Stem: ${analysis.rootOrStem}",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = analysis.morphologicalNotes,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                ActionChipButton(
                    icon = Icons.Outlined.BookmarkAdd,
                    label = "Save to Flashcards",
                    textColor = MaterialTheme.colorScheme.tertiary,
                    onClick = onSaveToVocabulary,
                )
                ActionChipButton(
                    icon = Icons.Outlined.AutoAwesome,
                    label = "Ask Vedic AI",
                    textColor = MaterialTheme.colorScheme.primary,
                    onClick = onAskAi,
                )
            }
            Spacer(Modifier.height(18.dp))
        }
    }
}

@Composable
private fun rememberReaderSanskritFont(
    scriptCode: String,
    useSerif: Boolean,
): FontFamily = when (ScriptOption.fromCode(scriptCode)) {
    ScriptOption.ODIA -> if (useSerif) VedicScriptFonts.OdiaSerif else VedicScriptFonts.OdiaSans
    ScriptOption.DEVANAGARI -> if (useSerif) VedicScriptFonts.DevanagariSerif else VedicScriptFonts.DevanagariSans
    else -> if (useSerif) FontFamily.Serif else FontFamily.SansSerif
}

@Composable
private fun ReaderAudioControlBar(
    audioState: VedicAudioUiState,
    colors: ReaderSurfaceColors,
    onPlayOrStop: () -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onCycleSpeed: () -> Unit,
    onCycleRepeat: () -> Unit,
    onCycleSleepTimer: () -> Unit,
    onDismiss: () -> Unit,
) {
    Surface(
        color = colors.cardBackground,
        border = BorderStroke(1.dp, colors.accentBorder),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 4.dp),
        shape = RoundedCornerShape(18.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                    Text(
                        text = audioState.currentTitle ?: "Ready to Recite",
                        style = MaterialTheme.typography.titleSmall,
                        color = colors.primaryText,
                        fontWeight = FontWeight.SemiBold,
                    )
                    audioState.statusNote?.let { note ->
                        Text(
                            text = note,
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.mutedText,
                        )
                    }
                }
                AudioSourceBadge(classification = audioState.sourceClassification)
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Outlined.Close, contentDescription = "Close audio player", tint = colors.mutedText)
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onPrevious) {
                        Icon(Icons.Outlined.SkipPrevious, contentDescription = "Previous audio verse", tint = colors.primaryText)
                    }
                    IconButton(onClick = onPlayOrStop) {
                        Icon(
                            imageVector = if (audioState.isPlaying) Icons.Outlined.Stop else Icons.Outlined.PlayArrow,
                            contentDescription = if (audioState.isPlaying) "Stop playback" else "Play verse",
                            tint = colors.sanskritHighlight,
                        )
                    }
                    IconButton(onClick = onNext) {
                        Icon(Icons.Outlined.SkipNext, contentDescription = "Next audio verse", tint = colors.primaryText)
                    }
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, colors.accentBorder),
                        color = Color.Transparent,
                        modifier = Modifier.clickable(onClick = onCycleSpeed),
                    ) {
                        Text(
                            text = "${audioState.playbackSpeed}x",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.primaryText,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, colors.accentBorder),
                        color = Color.Transparent,
                        modifier = Modifier.clickable(onClick = onCycleRepeat),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp),
                        ) {
                            Icon(Icons.Outlined.Repeat, contentDescription = null, tint = colors.primaryText, modifier = Modifier.width(12.dp))
                            Text(audioState.repeatMode.label, style = MaterialTheme.typography.labelSmall, color = colors.primaryText)
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, colors.accentBorder),
                        color = Color.Transparent,
                        modifier = Modifier.clickable(onClick = onCycleSleepTimer),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp),
                        ) {
                            Icon(Icons.Outlined.Timer, contentDescription = null, tint = colors.primaryText, modifier = Modifier.width(12.dp))
                            val sec = audioState.sleepTimerRemainingSec
                            val label = if (sec == null) "Sleep" else "${(sec + 59) / 60}m"
                            Text(label, style = MaterialTheme.typography.labelSmall, color = colors.primaryText)
                        }
                    }
                }
            }
        }
    }
}

/**
 * Ornamental classical horizontal flourish divider placed between reading sections
 * (Original Sanskrit, Transliteration, Word Meaning, Translation, Explanations, Commentary).
 * Draws a slender horizontal bar with curled scroll finials, a symmetrical central knot,
 * and delicate accent dots above the center.
 */
@Composable
private fun VedicOrnamentalDivider(
    color: Color,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .testTag("vedic_ornamental_divider"),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth(0.76f)
                .widthIn(max = 320.dp)
                .height(26.dp),
        ) {
            val w = size.width
            val h = size.height
            val cx = w / 2f
            val lineY = h * 0.32f
            val strokePx = 1.4.dp.toPx()
            val stroke = Stroke(
                width = strokePx,
                cap = StrokeCap.Round,
                join = StrokeJoin.Round,
            )

            val endCurlR = 3.2.dp.toPx()
            val leftStart = endCurlR * 1.4f
            val rightEnd = w - endCurlR * 1.4f

            // Primary slender horizontal line
            drawLine(
                color = color,
                start = Offset(leftStart, lineY),
                end = Offset(rightEnd, lineY),
                strokeWidth = strokePx,
                cap = StrokeCap.Round,
            )

            // Left curled finial
            val leftCurl = Path().apply {
                moveTo(leftStart, lineY)
                cubicTo(
                    leftStart - endCurlR * 1.45f, lineY,
                    leftStart - endCurlR * 1.45f, lineY - endCurlR * 1.55f,
                    leftStart - endCurlR * 0.15f, lineY - endCurlR * 1.45f,
                )
                cubicTo(
                    leftStart + endCurlR * 0.45f, lineY - endCurlR * 1.35f,
                    leftStart + endCurlR * 0.35f, lineY - endCurlR * 0.65f,
                    leftStart - endCurlR * 0.25f, lineY - endCurlR * 0.72f,
                )
            }
            drawPath(leftCurl, color = color, style = stroke)

            // Right mirrored curled finial
            val rightCurl = Path().apply {
                moveTo(rightEnd, lineY)
                cubicTo(
                    rightEnd + endCurlR * 1.45f, lineY,
                    rightEnd + endCurlR * 1.45f, lineY - endCurlR * 1.55f,
                    rightEnd + endCurlR * 0.15f, lineY - endCurlR * 1.45f,
                )
                cubicTo(
                    rightEnd - endCurlR * 0.45f, lineY - endCurlR * 1.35f,
                    rightEnd - endCurlR * 0.35f, lineY - endCurlR * 0.65f,
                    rightEnd + endCurlR * 0.25f, lineY - endCurlR * 0.72f,
                )
            }
            drawPath(rightCurl, color = color, style = stroke)

            // Symmetrical central infinity / lotus scroll ornament
            val halfSpan = 26.dp.toPx().coerceAtMost(w * 0.20f)
            val drop = (h - lineY) * 0.78f

            val leftToRightKnot = Path().apply {
                moveTo(cx - halfSpan, lineY)
                cubicTo(
                    cx - halfSpan * 0.55f, lineY,
                    cx - halfSpan * 0.32f, lineY + drop * 0.92f,
                    cx, lineY + drop * 0.52f,
                )
                cubicTo(
                    cx + halfSpan * 0.34f, lineY + drop * 0.08f,
                    cx + halfSpan * 0.62f, lineY + drop * 0.98f,
                    cx + halfSpan * 0.92f, lineY + drop * 0.62f,
                )
                cubicTo(
                    cx + halfSpan * 1.06f, lineY + drop * 0.42f,
                    cx + halfSpan * 0.86f, lineY + drop * 0.14f,
                    cx + halfSpan * 0.72f, lineY + drop * 0.36f,
                )
            }
            drawPath(leftToRightKnot, color = color, style = stroke)

            val rightToLeftKnot = Path().apply {
                moveTo(cx + halfSpan, lineY)
                cubicTo(
                    cx + halfSpan * 0.55f, lineY,
                    cx + halfSpan * 0.32f, lineY + drop * 0.92f,
                    cx, lineY + drop * 0.52f,
                )
                cubicTo(
                    cx - halfSpan * 0.34f, lineY + drop * 0.08f,
                    cx - halfSpan * 0.62f, lineY + drop * 0.98f,
                    cx - halfSpan * 0.92f, lineY + drop * 0.62f,
                )
                cubicTo(
                    cx - halfSpan * 1.06f, lineY + drop * 0.42f,
                    cx - halfSpan * 0.86f, lineY + drop * 0.14f,
                    cx - halfSpan * 0.72f, lineY + drop * 0.36f,
                )
            }
            drawPath(rightToLeftKnot, color = color, style = stroke)

            // Delicate bottom lotus center cusp
            val centerPetal = Path().apply {
                moveTo(cx - 5.dp.toPx(), lineY + drop * 0.78f)
                cubicTo(
                    cx - 2.dp.toPx(), lineY + drop * 1.02f,
                    cx + 2.dp.toPx(), lineY + drop * 1.02f,
                    cx + 5.dp.toPx(), lineY + drop * 0.78f,
                )
            }
            drawPath(centerPetal, color = color.copy(alpha = 0.8f), style = stroke)

            // 5 micro accent dots forming a gentle arc above the center crossover
            val dotRadius = 0.85.dp.toPx()
            val dotOffsets = listOf(
                Offset(cx - 10.dp.toPx(), lineY - 2.6.dp.toPx()),
                Offset(cx - 5.dp.toPx(), lineY - 3.8.dp.toPx()),
                Offset(cx, lineY - 4.3.dp.toPx()),
                Offset(cx + 5.dp.toPx(), lineY - 3.8.dp.toPx()),
                Offset(cx + 10.dp.toPx(), lineY - 2.6.dp.toPx()),
            )
            dotOffsets.forEach { dot ->
                drawCircle(
                    color = color.copy(alpha = 0.85f),
                    radius = dotRadius,
                    center = dot,
                )
            }
        }
    }
}

