package com.vedic.app.feature.learning

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Style
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScaffoldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.material.icons.outlined.Abc
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.TableChart
import androidx.compose.material3.HorizontalDivider
import com.vedic.app.core.localisation.IndicTransliterator
import com.vedic.app.core.model.PassageUrnResolver
import com.vedic.app.core.model.ScriptOption
import com.vedic.app.core.designsystem.LocalVedicFloatingNavBottomPadding
import com.vedic.app.core.designsystem.LocalVedicNavBarIsDocked
import com.vedic.app.core.ui.OdiaMandalaBackground
import com.vedic.app.core.ui.VedicMetricItem
import com.vedic.app.core.ui.VedicMetricsStrip
import com.vedic.app.core.ui.VedicSurfaceCard
import com.vedic.app.core.ui.VedicTopBarActions
import com.vedic.app.data.learning.GrammarProvenance
import com.vedic.app.data.learning.ReviewQuality
import com.vedic.app.data.learning.SanskritCurriculumCatalog

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun LearningRouteScreen(
    onOpenVerseInReader: (scriptureId: String, passageUrn: String) -> Unit,
    onOpenSearch: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenAiStudyPrompt: ((String) -> Unit)? = null,
    onBack: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    viewModel: LearningViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()
    val isDockedNavBar = LocalVedicNavBarIsDocked.current
    val systemNavBarBottom = if (onBack == null && !isDockedNavBar) {
        WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    } else {
        0.dp
    }
    val bottomPadding = if (onBack == null) {
        20.dp + systemNavBarBottom + LocalVedicFloatingNavBottomPadding.current
    } else {
        24.dp
    }

    val isInSubSection = uiState.activeTab != LearningTabSection.OVERVIEW

    BackHandler(enabled = isInSubSection) {
        viewModel.navigateBack()
    }

    Scaffold(
        modifier = modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        containerColor = Color.Transparent,
        contentWindowInsets = if (onBack == null) WindowInsets.statusBars else ScaffoldDefaults.contentWindowInsets,
        topBar = {
            TopAppBar(
                navigationIcon = {
                    if (isInSubSection) {
                        IconButton(
                            onClick = { viewModel.navigateBack() },
                            modifier = Modifier.testTag("study_subsection_back_button"),
                        ) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to Study overview")
                        }
                    } else if (onBack != null) {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                    }
                },
                title = {
                    Column {
                        Text(
                            text = if (isInSubSection) uiState.activeTab.label else "Study",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        if (isInSubSection) {
                            Text(
                                text = "Sanskrit Learning Academy",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                },
                actions = {
                    VedicTopBarActions(
                        onOpenSearch = onOpenSearch,
                        onOpenSettings = onOpenSettings,
                    )
                },
                scrollBehavior = scrollBehavior,
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent,
                    scrolledContainerColor = MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.92f),
                ),
            )
        },
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentAlignment = Alignment.TopCenter,
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 840.dp),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = bottomPadding),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                uiState.statusMessage?.let { msg ->
                    item(key = "learning_status") {
                        VedicSurfaceCard(containerColor = MaterialTheme.colorScheme.secondaryContainer) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(msg, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodySmall)
                                TextButton(onClick = viewModel::dismissStatus) { Text("OK") }
                            }
                        }
                    }
                }

                // Subtle Odia-inspired mandala Study Progress Header
                item(key = "study_hero_banner") {
                    VedicSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                        Box(modifier = Modifier.fillMaxWidth()) {
                            OdiaMandalaBackground(
                                modifier = Modifier.matchParentSize(),
                                intensity = 0.78f,
                                centerOffsetFraction = Offset(0.90f, 0.20f),
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Icon(Icons.Outlined.School, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                    Text(
                                        text = "Sanskrit Learning Academy",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                                Text(
                                    text = "Complete Devanāgarī Varṇamālā, guided grammar lessons, 12 Sandhi rules, Vibhakti & Lakāra tables, 50 curated flashcards, and an embedded AI Sanskrit Guru.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                val goalProgress = (uiState.reviewedTodayCount.toFloat() / uiState.dailyGoalCards.toFloat()).coerceIn(0f, 1f)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Text(
                                        text = "Daily Study Goal: ${uiState.reviewedTodayCount}/${uiState.dailyGoalCards} cards",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                    Text(
                                        text = "${uiState.dueVocabulary.size} due · ${uiState.masteredCount} mastered",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary,
                                    )
                                }
                                LinearProgressIndicator(
                                    progress = { goalProgress },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(999.dp)),
                                )
                            }
                        }
                    }
                }

                // Study Hub Navigation Tabs
                item(key = "study_tabs") {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(LearningTabSection.entries) { section ->
                            val countSuffix = when (section) {
                                LearningTabSection.LESSONS -> " (${uiState.completedLessonIds.size}/${SanskritCurriculumCatalog.lessons.size})"
                                LearningTabSection.FLASHCARDS -> " (${uiState.dueVocabulary.size})"
                                LearningTabSection.READING_PLANS -> " (${uiState.readingPlans.size})"
                                else -> ""
                            }
                            FilterChip(
                                selected = uiState.activeTab == section,
                                onClick = { viewModel.selectTab(section) },
                                label = { Text("${section.label}$countSuffix") },
                                modifier = Modifier.testTag("study_tab_${section.name.lowercase()}"),
                            )
                        }
                    }
                }

                when (uiState.activeTab) {
                    LearningTabSection.OVERVIEW -> {
                        item(key = "overview_metrics") {
                            VedicMetricsStrip(
                                items = listOf(
                                    VedicMetricItem("${uiState.completedLessonIds.size}/${SanskritCurriculumCatalog.lessons.size}", "Lessons"),
                                    VedicMetricItem(uiState.vocabulary.size.toString(), "Saved"),
                                    VedicMetricItem(uiState.dueVocabulary.size.toString(), "Due"),
                                    VedicMetricItem("${SanskritCurriculumCatalog.sandhiRules.size}", "Sandhi"),
                                ),
                            )
                        }

                        item(key = "overview_quick_actions") {
                            val curriculumTiles = listOf(
                                AcademyCurriculumTile(
                                    title = "Guided Lessons",
                                    subtitle = "${uiState.completedLessonIds.size}/${SanskritCurriculumCatalog.lessons.size} modules",
                                    icon = Icons.AutoMirrored.Outlined.MenuBook,
                                    section = LearningTabSection.LESSONS,
                                    featured = true,
                                ),
                                AcademyCurriculumTile(
                                    title = "Varṇamālā",
                                    subtitle = "48 sacred sounds",
                                    icon = Icons.Outlined.Abc,
                                    section = LearningTabSection.ALPHABET,
                                    featured = true,
                                ),
                                AcademyCurriculumTile(
                                    title = "Sandhi & Tables",
                                    subtitle = "${SanskritCurriculumCatalog.sandhiRules.size} rules & forms",
                                    icon = Icons.Outlined.TableChart,
                                    section = LearningTabSection.GRAMMAR_TABLES,
                                    featured = true,
                                ),
                                AcademyCurriculumTile(
                                    title = "Inline AI Guru",
                                    subtitle = "Live Sanskrit tutor",
                                    icon = Icons.Outlined.AutoAwesome,
                                    section = LearningTabSection.AI_TUTOR,
                                    featured = true,
                                ),
                                AcademyCurriculumTile(
                                    title = "Flashcards",
                                    subtitle = "${uiState.dueVocabulary.size} due for review",
                                    icon = Icons.Outlined.Style,
                                    section = LearningTabSection.FLASHCARDS,
                                    featured = false,
                                ),
                                AcademyCurriculumTile(
                                    title = "Take Quiz",
                                    subtitle = "Grammar & meanings",
                                    icon = Icons.Outlined.Quiz,
                                    section = LearningTabSection.QUIZ,
                                    featured = false,
                                ),
                                AcademyCurriculumTile(
                                    title = "Word Lab",
                                    subtitle = "Sandhi & root split",
                                    icon = Icons.Outlined.School,
                                    section = LearningTabSection.WORD_LAB,
                                    featured = false,
                                ),
                                AcademyCurriculumTile(
                                    title = "Study Plans",
                                    subtitle = "${uiState.readingPlans.size} structured paths",
                                    icon = Icons.AutoMirrored.Outlined.MenuBook,
                                    section = LearningTabSection.READING_PLANS,
                                    featured = false,
                                ),
                            )

                            VedicSurfaceCard(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("sanskrit_academy_curriculum_grid"),
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Text(
                                            text = "Sanskrit Academy Curriculum",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                        )
                                        Text(
                                            text = "${curriculumTiles.size} modules",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.primary,
                                            fontWeight = FontWeight.SemiBold,
                                        )
                                    }

                                    Column(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalArrangement = Arrangement.spacedBy(10.dp),
                                    ) {
                                        curriculumTiles.chunked(2).forEach { rowTiles ->
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(IntrinsicSize.Max),
                                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                            ) {
                                                rowTiles.forEach { tile ->
                                                    SanskritCurriculumGridCard(
                                                        tile = tile,
                                                        onClick = { viewModel.selectTab(tile.section) },
                                                        modifier = Modifier
                                                            .weight(1f)
                                                            .fillMaxHeight(),
                                                    )
                                                }
                                                if (rowTiles.size == 1) {
                                                    Spacer(modifier = Modifier.weight(1f))
                                                }
                                            }
                                        }
                                    }

                                    if (uiState.vocabulary.isEmpty()) {
                                        Button(
                                            onClick = viewModel::seedStarterVocabulary,
                                            modifier = Modifier.fillMaxWidth(),
                                        ) {
                                            Icon(Icons.Outlined.Add, contentDescription = null)
                                            Spacer(Modifier.width(6.dp))
                                            Text("Load Foundational Sanskrit Vocabulary Deck")
                                        }
                                    }
                                }
                            }
                        }

                        item(key = "overview_thematic_packs") {
                            ThematicVocabPacksRow(
                                onSeedPack = { pack -> viewModel.seedVocabularyPack(pack.id, pack.title) },
                            )
                        }

                        item(key = "overview_ai_exercises") {
                            VedicSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Icon(Icons.Outlined.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                    Text(
                                        text = "Embedded AI Sanskrit Guru",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                }
                                Text(
                                    text = "Practice Padaccheda, Sandhi splitting, Vibhakti tables, and spoken Sanskrit right inside Study — powered by your configured AI provider.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    AssistChip(
                                        onClick = {
                                            viewModel.askInlineSanskritTutor(
                                                prompt = "Give me a 5-question interactive Sanskrit Sandhi & Vibhakti drill using verses from the Bhagavad Gita, with the answer key at the bottom.",
                                                tagLabel = "Sandhi Drill",
                                            )
                                        },
                                        label = { Text("Inline Sandhi Drill") },
                                    )
                                    AssistChip(
                                        onClick = {
                                            viewModel.askInlineSanskritTutor(
                                                prompt = "Build a 7-day structured beginner Sanskrit study schedule covering Devanāgarī script, Sandhi, present tense verbs, and daily Bhagavad Gita verse reading.",
                                                tagLabel = "7-Day Plan",
                                            )
                                        },
                                        label = { Text("7-Day Sanskrit Plan") },
                                    )
                                    if (onOpenAiStudyPrompt != null) {
                                        AssistChip(
                                            onClick = {
                                                onOpenAiStudyPrompt("Guide me through an interactive Sanskrit study session grounded in my installed scripture library.")
                                            },
                                            label = { Text("Open in Vedic AI") },
                                        )
                                    }
                                }
                            }
                        }
                    }

                    LearningTabSection.LESSONS -> {
                        item(key = "sanskrit_lessons_section") {
                            SanskritLessonsSection(
                                completedLessonIds = uiState.completedLessonIds,
                                onToggleCompleted = viewModel::toggleLessonCompleted,
                                onPracticeWithInlineAi = { prompt, tag ->
                                    viewModel.askInlineSanskritTutor(prompt = prompt, tagLabel = tag)
                                },
                            )
                        }
                    }

                    LearningTabSection.ALPHABET -> {
                        item(key = "sanskrit_alphabet_section") {
                            SanskritAlphabetSection(
                                onAskAiPronunciation = { letter ->
                                    viewModel.askInlineSanskritTutor(
                                        prompt = "Teach me the exact Sanskrit pronunciation, articulation point (${letter.articulation}), mātrā/conjunct examples, and 5 Bhagavad Gita words featuring the letter '${letter.devanagari}' (${letter.iast}).",
                                        tagLabel = "Letter ${letter.devanagari}",
                                    )
                                },
                            )
                        }
                    }

                    LearningTabSection.GRAMMAR_TABLES -> {
                        item(key = "sanskrit_grammar_reference") {
                            SanskritGrammarReferenceSection(
                                onAskAiAboutRule = { prompt, tag ->
                                    viewModel.askInlineSanskritTutor(prompt = prompt, tagLabel = tag)
                                },
                            )
                        }
                    }

                    LearningTabSection.AI_TUTOR -> {
                        item(key = "inline_ai_tutor_section") {
                            InlineSanskritAiTutorSection(
                                uiState = uiState,
                                onAskTutor = { prompt, tag ->
                                    viewModel.askInlineSanskritTutor(prompt = prompt, tagLabel = tag, switchToTutorTab = false)
                                },
                                onStopStreaming = viewModel::stopInlineSanskritTutor,
                                onClearSession = viewModel::clearInlineSanskritTutor,
                                onOpenMainVedicAi = { prompt ->
                                    onOpenAiStudyPrompt?.invoke(prompt)
                                },
                            )
                        }
                    }

                    LearningTabSection.FLASHCARDS -> {
                        val nextDue = uiState.dueVocabulary.firstOrNull()
                        if (nextDue != null) {
                            item(key = "active_flashcard") {
                                val displayedWord = if (uiState.displayScript == ScriptOption.DEVANAGARI) {
                                    nextDue.wordDeva
                                } else {
                                    IndicTransliterator.transliterateFromDevanagari(nextDue.wordDeva, uiState.displayScript)
                                }
                                VedicSurfaceCard(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable(onClick = viewModel::flipCurrentCard),
                                ) {
                                    Text(
                                        text = "DUE FOR REVIEW (${uiState.dueVocabulary.size} remaining) · Tap to flip",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                    Text(
                                        text = displayedWord,
                                        style = MaterialTheme.typography.displaySmall.copy(fontSize = 32.sp),
                                        fontFamily = FontFamily.Serif,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 10.dp),
                                    )
                                    Text(
                                        text = nextDue.iast,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.fillMaxWidth(),
                                    )

                                    AnimatedVisibility(visible = uiState.cardFlipped) {
                                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                            Surface(
                                                shape = RoundedCornerShape(14.dp),
                                                color = MaterialTheme.colorScheme.surfaceContainerLow,
                                                modifier = Modifier.fillMaxWidth(),
                                            ) {
                                                Column(
                                                    modifier = Modifier.padding(14.dp),
                                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                                ) {
                                                    Text(
                                                        text = nextDue.meaningEn,
                                                        style = MaterialTheme.typography.titleMedium,
                                                        fontWeight = FontWeight.SemiBold,
                                                    )
                                                    nextDue.meaningOr?.let {
                                                        Text("ଓଡ଼ିଆ: $it", style = MaterialTheme.typography.bodySmall)
                                                    }
                                                    nextDue.meaningHi?.let {
                                                        Text("हिन्दी: $it", style = MaterialTheme.typography.bodySmall)
                                                    }
                                                    nextDue.passageUrn?.let { urn ->
                                                        TextButton(
                                                            onClick = {
                                                                onOpenVerseInReader(
                                                                    PassageUrnResolver.scriptureIdFromUrn(urn),
                                                                    urn,
                                                                )
                                                            },
                                                        ) {
                                                            Text("Open source passage ($urn)")
                                                        }
                                                    }
                                                }
                                            }
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            ) {
                                                ReviewQuality.entries.forEach { q ->
                                                    FilledTonalButton(
                                                        onClick = { viewModel.reviewDueWord(nextDue.id, q) },
                                                        modifier = Modifier.weight(1f),
                                                        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 8.dp),
                                                    ) {
                                                        Text(q.displayName, style = MaterialTheme.typography.labelMedium)
                                                    }
                                                }
                                            }
                                        }
                                    }
                                    if (!uiState.cardFlipped) {
                                        Button(
                                            onClick = viewModel::flipCurrentCard,
                                            modifier = Modifier.fillMaxWidth(),
                                        ) { Text("Reveal Meaning") }
                                    }
                                }
                            }
                        } else {
                            item(key = "no_due_cards") {
                                VedicSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                                    Text(
                                        text = if (uiState.vocabulary.isEmpty()) {
                                            "Your Sanskrit Vocabulary Bank is empty"
                                        } else {
                                            "All ${uiState.vocabulary.size} flashcards reviewed!"
                                        },
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                    Text(
                                        text = "Tap any word inside the Reader or load the foundational starter deck to practice daily spaced repetition.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    Button(onClick = viewModel::seedStarterVocabulary) {
                                        Icon(Icons.Outlined.Add, contentDescription = null)
                                        Spacer(Modifier.width(6.dp))
                                        Text("Load Foundational Vocabulary Deck")
                                    }
                                }
                            }
                        }

                        item(key = "flashcards_thematic_packs") {
                            ThematicVocabPacksRow(
                                onSeedPack = { pack -> viewModel.seedVocabularyPack(pack.id, pack.title) },
                            )
                        }

                        if (uiState.vocabulary.isNotEmpty()) {
                            item(key = "vocab_bank_header") {
                                Text(
                                    text = "SAVED VOCABULARY BANK (${uiState.vocabulary.size})",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.SemiBold,
                                )
                            }
                            items(uiState.vocabulary, key = { it.id }) { word ->
                                VedicSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "${word.wordDeva} (${word.iast})",
                                                style = MaterialTheme.typography.titleSmall,
                                                fontFamily = FontFamily.Serif,
                                                fontWeight = FontWeight.Bold,
                                            )
                                            Text(word.meaningEn, style = MaterialTheme.typography.bodySmall)
                                            Text(
                                                text = "Interval: ${word.intervalDays}d · Reps: ${word.repetitions} · EF: ${"%.2f".format(word.easeFactor)}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            )
                                        }
                                        IconButton(onClick = { viewModel.deleteWord(word.id) }) {
                                            Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete word")
                                        }
                                    }
                                }
                            }
                        }
                    }

                    LearningTabSection.WORD_LAB -> {
                        item(key = "word_lab_input") {
                            VedicSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                                Text(
                                    text = "Sanskrit Word & Sandhi Analyzer",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                )
                                OutlinedTextField(
                                    value = uiState.wordLabQuery,
                                    onValueChange = viewModel::updateWordLabQuery,
                                    modifier = Modifier.fillMaxWidth(),
                                    label = { Text("Enter Devanagari or IAST term / compound") },
                                    singleLine = true,
                                )
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    listOf("कर्मण्येवाधिकारस्ते", "धर्मक्षेत्रे", "स्थितप्रज्ञः", "समत्वम्", "योगः", "आत्मा").forEach { sample ->
                                        AssistChip(
                                            onClick = { viewModel.updateWordLabQuery(sample) },
                                            label = { Text(sample) },
                                        )
                                    }
                                }
                            }
                        }

                        item(key = "word_lab_result") {
                            val a = uiState.wordAnalysis
                            VedicSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = a.normalizedDeva,
                                        style = MaterialTheme.typography.headlineSmall,
                                        fontFamily = FontFamily.Serif,
                                        fontWeight = FontWeight.Bold,
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(999.dp),
                                        color = if (a.provenance == GrammarProvenance.CURATED_LEXICON) {
                                            MaterialTheme.colorScheme.primaryContainer
                                        } else {
                                            MaterialTheme.colorScheme.tertiaryContainer
                                        },
                                    ) {
                                        Text(
                                            text = a.provenance.badgeLabel,
                                            style = MaterialTheme.typography.labelSmall,
                                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                        )
                                    }
                                }
                                Text(
                                    text = "IAST: ${a.iast}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                                Text(
                                    text = "Root / Stem: ${a.rootOrStem}",
                                    style = MaterialTheme.typography.bodyMedium,
                                )
                                Text(
                                    text = "Grammar: ${a.partOfSpeech} · ${a.morphologicalNotes}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Text(text = "Meaning (EN): ${a.meaningEn}", style = MaterialTheme.typography.bodyLarge)
                                a.meaningOr?.let { Text("Meaning (ଓଡ଼ିଆ): $it", style = MaterialTheme.typography.bodySmall) }
                                a.meaningHi?.let { Text("Meaning (हिन्दी): $it", style = MaterialTheme.typography.bodySmall) }
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    FilledTonalButton(onClick = { viewModel.saveAnalyzedWordToDeck() }) {
                                        Icon(Icons.Outlined.Add, contentDescription = null)
                                        Spacer(Modifier.width(6.dp))
                                        Text("Save to Flashcards")
                                    }
                                    OutlinedButton(
                                        onClick = {
                                            viewModel.askInlineSanskritTutor(
                                                prompt = "Give a deep Sanskrit grammatical breakdown of '${a.normalizedDeva}' (${a.iast}): exact Sandhi / Samāsa compound decomposition, Dhātu root, Vibhakti or Lakāra morphology, philosophical nuance, and 2 real scripture examples.",
                                                tagLabel = "Word Lab · ${a.normalizedDeva}",
                                            )
                                        },
                                    ) {
                                        Icon(Icons.Outlined.AutoAwesome, contentDescription = null)
                                        Spacer(Modifier.width(6.dp))
                                        Text("Deep AI Analysis")
                                    }
                                }
                            }
                        }
                    }

                    LearningTabSection.QUIZ -> {
                        item(key = "curated_sanskrit_quiz") {
                            CuratedSanskritQuizCard(
                                uiState = uiState,
                                onSelectOption = viewModel::answerCuratedQuiz,
                                onNextQuestion = viewModel::nextCuratedQuizQuestion,
                                onGenerateAiQuiz = {
                                    viewModel.askInlineSanskritTutor(
                                        prompt = "Create a fresh 5-question multiple-choice Sanskrit grammar, Sandhi, and Bhagavad Gita vocabulary quiz with explanations at the end.",
                                        tagLabel = "Custom AI Quiz",
                                    )
                                },
                            )
                        }

                        item(key = "personal_quiz_divider") {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
                        }

                        val q = uiState.quizQuestion
                        if (q == null) {
                            item(key = "quiz_empty") {
                                VedicSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                                    Text(
                                        text = "Personal Flashcard Recall Quiz",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                    Text(
                                        text = "Add at least 2 words from the Vocabulary Decks to unlock personalized SM-2 flashcard quizzes.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    Button(onClick = viewModel::seedStarterVocabulary) {
                                        Text("Load Foundational Vocabulary Deck")
                                    }
                                }
                            }
                        } else {
                            item(key = "quiz_card") {
                                VedicSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Text(
                                            text = "ACTIVE RECALL QUIZ",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.primary,
                                            fontWeight = FontWeight.Bold,
                                        )
                                        Text(
                                            text = "Score: ${uiState.quizCorrectCount}/${uiState.quizAttemptCount}",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.SemiBold,
                                        )
                                    }
                                    Text(
                                        text = q.word.wordDeva,
                                        style = MaterialTheme.typography.displaySmall,
                                        fontFamily = FontFamily.Serif,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(top = 8.dp),
                                    )
                                    Text(
                                        text = q.word.iast,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.fillMaxWidth(),
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    q.options.forEach { option ->
                                        val answered = uiState.quizAnsweredOption
                                        val isSelected = answered == option
                                        val isCorrect = option == q.correctMeaning
                                        val bg = when {
                                            answered == null -> MaterialTheme.colorScheme.surfaceContainerLow
                                            isCorrect -> MaterialTheme.colorScheme.primaryContainer
                                            isSelected -> MaterialTheme.colorScheme.errorContainer
                                            else -> MaterialTheme.colorScheme.surfaceContainerLow
                                        }
                                        Surface(
                                            shape = RoundedCornerShape(14.dp),
                                            color = bg,
                                            border = BorderStroke(
                                                1.dp,
                                                if (answered != null && isCorrect) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                                            ),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable(enabled = answered == null) {
                                                    viewModel.answerQuizOption(option)
                                                },
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(14.dp),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically,
                                            ) {
                                                Text(option, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                                                if (answered != null && isCorrect) {
                                                    Icon(Icons.Outlined.CheckCircle, contentDescription = "Correct", tint = MaterialTheme.colorScheme.primary)
                                                }
                                            }
                                        }
                                    }
                                    if (uiState.quizAnsweredOption != null) {
                                        Button(
                                            onClick = viewModel::nextQuizQuestion,
                                            modifier = Modifier.fillMaxWidth(),
                                        ) {
                                            Text("Next Question")
                                        }
                                    }
                                }
                            }
                        }
                    }

                    LearningTabSection.READING_PLANS -> {
                        items(uiState.readingPlans, key = { it.id }) { plan ->
                            VedicSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = plan.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.weight(1f),
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(999.dp),
                                        color = MaterialTheme.colorScheme.secondaryContainer,
                                    ) {
                                        Text(
                                            text = "${plan.steps.size} steps",
                                            style = MaterialTheme.typography.labelSmall,
                                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                        )
                                    }
                                }
                                Text(
                                    text = plan.subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                LinearProgressIndicator(
                                    progress = { plan.progressFraction },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(999.dp)),
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    val nextStep = plan.steps.firstOrNull { !it.isCompleted } ?: plan.steps.firstOrNull()
                                    Text(
                                        text = "${plan.completedCount}/${plan.steps.size} target passages · ${plan.level}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    if (nextStep != null) {
                                        FilledTonalButton(
                                            onClick = { onOpenVerseInReader(nextStep.scriptureId, nextStep.passageUrn) },
                                        ) {
                                            Text("Continue")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private data class AcademyCurriculumTile(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val section: LearningTabSection,
    val featured: Boolean,
)

@Composable
private fun SanskritCurriculumGridCard(
    tile: AcademyCurriculumTile,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val containerColor = if (tile.featured) {
        MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f)
    } else {
        MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.72f)
    }
    val borderColor = if (tile.featured) {
        MaterialTheme.colorScheme.primary.copy(alpha = 0.24f)
    } else {
        MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)
    }
    val iconBadgeBg = if (tile.featured) {
        MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)
    } else {
        MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.72f)
    }
    val iconTint = if (tile.featured) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.onSecondaryContainer
    }

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = containerColor,
        border = BorderStroke(1.dp, borderColor),
        modifier = modifier.testTag("curriculum_tile_${tile.section.name.lowercase()}"),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = iconBadgeBg,
                modifier = Modifier.size(36.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = tile.icon,
                        contentDescription = null,
                        tint = iconTint,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = tile.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = tile.subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

