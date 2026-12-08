package com.vedic.app.feature.learning

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.automirrored.outlined.Send
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.LibraryAdd
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material.icons.outlined.School
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.vedic.app.core.ui.VedicMarkdownContent
import com.vedic.app.core.ui.VedicSectionHeader
import com.vedic.app.core.ui.VedicSurfaceCard
import com.vedic.app.data.learning.GrammarParadigmTable
import com.vedic.app.data.learning.SanskritCurriculumCatalog
import com.vedic.app.data.learning.SanskritLetterItem
import com.vedic.app.data.learning.SanskritLessonModule
import com.vedic.app.data.learning.ThematicVocabPack

@Composable
internal fun SanskritLessonsSection(
    completedLessonIds: Set<String>,
    onToggleCompleted: (String) -> Unit,
    onPracticeWithInlineAi: (prompt: String, tag: String) -> Unit,
) {
    val lessons = SanskritCurriculumCatalog.lessons
    val progress = completedLessonIds.size.toFloat() / lessons.size.coerceAtLeast(1)

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        VedicSurfaceCard(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "Guided Sanskrit Path",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "${completedLessonIds.size} of ${lessons.size} foundational modules completed",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer,
                ) {
                    Text(
                        text = "${(progress * 100).toInt()}%",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(999.dp)),
            )
        }

        lessons.forEach { lesson ->
            SanskritLessonCard(
                lesson = lesson,
                isCompleted = lesson.id in completedLessonIds,
                onToggleCompleted = { onToggleCompleted(lesson.id) },
                onPracticeWithInlineAi = {
                    onPracticeWithInlineAi(lesson.aiPracticePrompt, "Lesson ${lesson.number}")
                },
            )
        }
    }
}

@Composable
private fun SanskritLessonCard(
    lesson: SanskritLessonModule,
    isCompleted: Boolean,
    onToggleCompleted: () -> Unit,
    onPracticeWithInlineAi: () -> Unit,
) {
    var expanded by remember(lesson.id) { mutableStateOf(lesson.number == 1) }

    VedicSurfaceCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { expanded = !expanded },
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top,
        ) {
            Surface(
                shape = CircleShape,
                color = if (isCompleted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.size(36.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    if (isCompleted) {
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = "Completed",
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(20.dp),
                        )
                    } else {
                        Text(
                            text = "${lesson.number}",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                    }
                }
            }

            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "${lesson.level} · ${lesson.durationMinutes} min",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = lesson.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = lesson.sanskritSubtitle,
                    style = MaterialTheme.typography.bodySmall,
                    fontFamily = FontFamily.Serif,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Icon(
                imageVector = if (expanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                contentDescription = if (expanded) "Collapse lesson" else "Expand lesson",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        if (expanded) {
            Spacer(Modifier.height(10.dp))
            Text(
                text = lesson.summary,
                style = MaterialTheme.typography.bodyMedium,
            )
            Spacer(Modifier.height(10.dp))
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                lesson.keyTakeaways.forEach { point ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("•", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                        Text(point, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = lesson.exampleDeva,
                        style = MaterialTheme.typography.titleMedium,
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = lesson.exampleIast,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        text = lesson.exampleBreakdown,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                FilledTonalButton(
                    onClick = onPracticeWithInlineAi,
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(Icons.Outlined.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Practice with AI Guru")
                }
                OutlinedButton(onClick = onToggleCompleted) {
                    Icon(
                        imageVector = if (isCompleted) Icons.Outlined.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(if (isCompleted) "Done" else "Mark Done")
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun SanskritAlphabetSection(
    onAskAiPronunciation: (letter: SanskritLetterItem) -> Unit,
) {
    var selectedLetter by remember { mutableStateOf(SanskritCurriculumCatalog.vowels.first()) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Spotlight card for selected letter
        VedicSurfaceCard(
            modifier = Modifier.fillMaxWidth(),
            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.36f),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(64.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = selectedLetter.devanagari,
                            style = MaterialTheme.typography.headlineMedium,
                            fontFamily = FontFamily.Serif,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimary,
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        text = "${selectedLetter.iast}  ·  ${selectedLetter.group}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "Articulation: ${selectedLetter.articulation}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        text = selectedLetter.pronunciationTip,
                        style = MaterialTheme.typography.bodySmall,
                    )
                    Text(
                        text = "Example: ${selectedLetter.exampleWord} (${selectedLetter.exampleMeaning})",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            TextButton(onClick = { onAskAiPronunciation(selectedLetter) }) {
                Icon(Icons.Outlined.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("Ask AI Guru for pronunciation drills & mātrā examples")
            }
        }

        VedicSectionHeader(
            title = "Svaras (Vowels, Anusvāra & Visarga)",
            subtitle = "Tap any letter to inspect articulation and scripture example",
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            SanskritCurriculumCatalog.vowels.forEach { item ->
                LetterTile(
                    item = item,
                    selected = selectedLetter.devanagari == item.devanagari,
                    onClick = { selectedLetter = item },
                )
            }
        }

        SanskritCurriculumCatalog.consonantGroups.forEach { (groupTitle, letters) ->
            VedicSectionHeader(title = groupTitle)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                letters.forEach { item ->
                    LetterTile(
                        item = item,
                        selected = selectedLetter.devanagari == item.devanagari,
                        onClick = { selectedLetter = item },
                    )
                }
            }
        }
    }
}

@Composable
private fun LetterTile(
    item: SanskritLetterItem,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f),
        ),
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = item.devanagari,
                style = MaterialTheme.typography.titleLarge,
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Bold,
                color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = item.iast,
                style = MaterialTheme.typography.labelSmall,
                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
internal fun SanskritGrammarReferenceSection(
    onAskAiAboutRule: (prompt: String, tag: String) -> Unit,
) {
    var mode by rememberSaveable { mutableStateOf("SANDHI") }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = mode == "SANDHI",
                onClick = { mode = "SANDHI" },
                label = { Text("Sandhi Rules (${SanskritCurriculumCatalog.sandhiRules.size})") },
            )
            FilterChip(
                selected = mode == "TABLES",
                onClick = { mode = "TABLES" },
                label = { Text("Vibhakti & Lakāra (${SanskritCurriculumCatalog.grammarTables.size})") },
            )
        }

        if (mode == "SANDHI") {
            SanskritCurriculumCatalog.sandhiRules.forEach { rule ->
                VedicSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "${rule.category} · ${rule.sanskritName}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        text = rule.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    Spacer(Modifier.height(4.dp))
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.65f),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = rule.formula,
                            style = MaterialTheme.typography.labelMedium,
                            fontFamily = FontFamily.Monospace,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "${rule.splitExample}  →  ${rule.joinedExample}",
                        style = MaterialTheme.typography.titleSmall,
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = rule.iastExample,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = rule.explanation,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = rule.scriptureRef,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.tertiary,
                        )
                        TextButton(
                            onClick = {
                                onAskAiAboutRule(
                                    "Explain ${rule.name} (${rule.sanskritName}) with 4 real Bhagavad Gita / Upanishad examples and give me 2 interactive Sandhi splitting exercises.",
                                    rule.name,
                                )
                            },
                        ) {
                            Icon(Icons.Outlined.AutoAwesome, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Drill with AI")
                        }
                    }
                }
            }
        } else {
            SanskritCurriculumCatalog.grammarTables.forEach { table ->
                GrammarTableCard(
                    table = table,
                    onDrillWithAi = {
                        onAskAiAboutRule(
                            "Help me memorize the Sanskrit ${table.title} table (${table.kind}) using quick memory patterns and 3 Bhagavad Gita sentences showing these forms.",
                            table.kind,
                        )
                    },
                )
            }
        }
    }
}

@Composable
private fun GrammarTableCard(
    table: GrammarParadigmTable,
    onDrillWithAi: () -> Unit,
) {
    VedicSurfaceCard(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = table.kind.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold,
        )
        Text(
            text = table.title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
        )
        Text(
            text = table.subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(10.dp))

        Surface(
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.7f))
                        .padding(horizontal = 10.dp, vertical = 7.dp),
                ) {
                    Text("Case / Form", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1.35f))
                    Text(table.col1Header, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    Text(table.col2Header, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    Text(table.col3Header, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                }
                table.rows.forEach { row ->
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 7.dp),
                    ) {
                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = row.label,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.weight(1.35f),
                            )
                            Text(row.singular, style = MaterialTheme.typography.bodySmall, fontFamily = FontFamily.Serif, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                            Text(row.dual, style = MaterialTheme.typography.bodySmall, fontFamily = FontFamily.Serif, modifier = Modifier.weight(1f))
                            Text(row.plural, style = MaterialTheme.typography.bodySmall, fontFamily = FontFamily.Serif, modifier = Modifier.weight(1f))
                        }
                        Text(
                            text = row.meaningHint,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
        Spacer(Modifier.height(6.dp))
        TextButton(onClick = onDrillWithAi) {
            Icon(Icons.Outlined.AutoAwesome, contentDescription = null, modifier = Modifier.size(15.dp))
            Spacer(Modifier.width(6.dp))
            Text("Practice this paradigm with AI Guru")
        }
    }
}

@Composable
internal fun ThematicVocabPacksRow(
    onSeedPack: (ThematicVocabPack) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        VedicSectionHeader(
            title = "Curated Scripture Vocabulary Decks (50 Terms)",
            subtitle = "Add any thematic pack into your SM-2 spaced-repetition bank",
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            items(SanskritCurriculumCatalog.vocabularyPacks, key = { it.id }) { pack ->
                VedicSurfaceCard(
                    modifier = Modifier.width(248.dp),
                    shape = RoundedCornerShape(18.dp),
                ) {
                    Text(
                        text = "${pack.level} · ${pack.words.size} words",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        text = pack.title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = pack.sanskritTitle,
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = FontFamily.Serif,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = pack.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(10.dp))
                    FilledTonalButton(
                        onClick = { onSeedPack(pack) },
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    ) {
                        Icon(Icons.Outlined.LibraryAdd, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Add to Flashcards")
                    }
                }
            }
        }
    }
}

@Composable
internal fun CuratedSanskritQuizCard(
    uiState: LearningUiState,
    onSelectOption: (Int) -> Unit,
    onNextQuestion: () -> Unit,
    onGenerateAiQuiz: () -> Unit,
) {
    val q = uiState.currentCuratedQuiz
    val selected = uiState.curatedQuizSelectedOption
    val totalCount = SanskritCurriculumCatalog.quizQuestions.size
    val displayNumber = (uiState.curatedQuizIndex % totalCount) + 1

    VedicSurfaceCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "${q.category} · Question $displayNumber / $totalCount",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = "Score: ${uiState.curatedQuizCorrectCount}/${uiState.curatedQuizAttemptCount}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = q.sanskritCue,
            style = MaterialTheme.typography.titleLarge,
            fontFamily = FontFamily.Serif,
            fontWeight = FontWeight.Bold,
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = q.prompt,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Medium,
        )
        Spacer(Modifier.height(10.dp))
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            q.options.forEachIndexed { idx, option ->
                val isSelected = selected == idx
                val isCorrect = idx == q.correctIndex
                val containerColor = when {
                    selected == null -> MaterialTheme.colorScheme.surfaceContainerLow
                    isCorrect -> MaterialTheme.colorScheme.primaryContainer
                    isSelected -> MaterialTheme.colorScheme.errorContainer
                    else -> MaterialTheme.colorScheme.surfaceContainerLow
                }
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = containerColor,
                    border = BorderStroke(
                        1.dp,
                        if (selected != null && isCorrect) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f),
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable(enabled = selected == null) { onSelectOption(idx) },
                ) {
                    Text(
                        text = option,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = if (isSelected || (selected != null && isCorrect)) FontWeight.SemiBold else FontWeight.Normal,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    )
                }
            }
        }

        if (selected != null) {
            Spacer(Modifier.height(10.dp))
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = q.explanation,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.padding(12.dp),
                )
            }
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = onNextQuestion) {
                    Text("Next Question")
                }
                OutlinedButton(onClick = onGenerateAiQuiz) {
                    Icon(Icons.Outlined.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Custom AI Quiz")
                }
            }
        }
    }
}

@Composable
internal fun InlineSanskritAiTutorSection(
    uiState: LearningUiState,
    onAskTutor: (prompt: String, tag: String?) -> Unit,
    onStopStreaming: () -> Unit,
    onClearSession: () -> Unit,
    onOpenMainVedicAi: (prompt: String) -> Unit,
) {
    var input by rememberSaveable { mutableStateOf("") }

    val quickPresets = listOf(
        "Break Down BG 2.47" to "Do a complete Sanskrit word-by-word Padaccheda, Sandhi split, Vibhakti case table, and Anvaya for Bhagavad Gita 2.47 (कर्मण्येवाधिकारस्ते मा फलेषु कदाचन).",
        "5-Question Sandhi Drill" to "Create an interactive 5-question Sanskrit Sandhi & Vibhakti quiz for an intermediate learner, hiding the answer key at the bottom.",
        "Speak Sanskrit Dialogue" to "Start a simple 4-line everyday Sanskrit conversation (with Devanagari, IAST, and English meaning) and ask me to reply in Sanskrit.",
        "English → Sanskrit" to "Translate these 3 thoughts into authentic classical Sanskrit with grammar notes: 'Peace comes from steadiness', 'I study every morning', and 'Truth protects dharma'.",
    )

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        VedicSurfaceCard(
            modifier = Modifier.fillMaxWidth(),
            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.30f),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.School,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                    )
                    Column {
                        Text(
                            text = "Ācārya · Inline Sanskrit AI Guru",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = uiState.activeAiProvider?.let {
                                "Using ${it.displayName} · ${it.defaultModel}"
                            } ?: "Configure your AI provider in Settings → Vedic AI",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
                if (uiState.aiTutorMessages.isNotEmpty()) {
                    IconButton(onClick = onClearSession) {
                        Icon(Icons.Outlined.DeleteOutline, contentDescription = "Clear Sanskrit AI session")
                    }
                }
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Analyze any Sanskrit verse, practice Sandhi splits, drill Vibhakti cases, or compose sentences right inside the Study tab.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        // Quick 1-tap Sanskrit AI drills
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(quickPresets) { (label, prompt) ->
                FilterChip(
                    selected = false,
                    onClick = { onAskTutor(prompt, label) },
                    label = { Text(label) },
                    leadingIcon = { Icon(Icons.Outlined.AutoAwesome, contentDescription = null, modifier = Modifier.size(15.dp)) },
                )
            }
        }

        // Inline composer
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.Bottom,
        ) {
            OutlinedTextField(
                value = input,
                onValueChange = { input = it },
                label = { Text("Ask Sanskrit Guru (Devanāgarī, IAST, or English)") },
                placeholder = { Text("e.g. Split 'धर्मक्षेत्रे कुरुक्षेत्रे' or explain लट् लकार…") },
                shape = RoundedCornerShape(16.dp),
                maxLines = 4,
                modifier = Modifier
                    .weight(1f)
                    .testTag("learning_ai_tutor_input"),
            )
            if (uiState.isAiTutorStreaming) {
                IconButton(
                    onClick = onStopStreaming,
                    modifier = Modifier
                        .size(50.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.errorContainer),
                ) {
                    Icon(Icons.Filled.Stop, contentDescription = "Stop generating", tint = MaterialTheme.colorScheme.onErrorContainer)
                }
            } else {
                IconButton(
                    onClick = {
                        val q = input.trim()
                        if (q.isNotEmpty()) {
                            onAskTutor(q, "Sanskrit Study")
                            input = ""
                        }
                    },
                    enabled = input.isNotBlank(),
                    modifier = Modifier
                        .size(50.dp)
                        .clip(CircleShape)
                        .background(
                            if (input.isNotBlank()) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHighest,
                        )
                        .testTag("learning_ai_tutor_send"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.Send,
                        contentDescription = "Ask Sanskrit Guru",
                        tint = if (input.isNotBlank()) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        uiState.aiTutorError?.let { err ->
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.errorContainer,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = err,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onErrorContainer,
                    modifier = Modifier.padding(12.dp),
                )
            }
        }

        // Conversation messages rendered cleanly inline
        uiState.aiTutorMessages.forEach { msg ->
            if (msg.isUser) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.72f),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        msg.tagLabel?.let {
                            Text(it, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                        }
                        Text(msg.text, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            } else {
                VedicSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                    msg.tagLabel?.let {
                        Text(it, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(6.dp))
                    }
                    VedicMarkdownContent(markdown = msg.text)
                }
            }
        }

        if (uiState.isAiTutorStreaming) {
            VedicSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = if (uiState.aiTutorStreamingBuffer.isBlank()) "Ācārya is preparing your Sanskrit breakdown…" else "Ācārya (Live)",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold,
                )
                if (uiState.aiTutorStreamingBuffer.isNotBlank()) {
                    Spacer(Modifier.height(6.dp))
                    VedicMarkdownContent(markdown = uiState.aiTutorStreamingBuffer, isStreaming = true)
                }
            }
        }

        // Secondary handoff to main Vedic AI workspace
        OutlinedButton(
            onClick = {
                val handoffPrompt = input.trim().ifBlank {
                    uiState.aiTutorMessages.lastOrNull { it.isUser }?.text
                        ?: "Continue my Sanskrit grammar and Bhagavad Gita study session."
                }
                onOpenMainVedicAi(handoffPrompt)
            },
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("Continue full conversation in Vedic AI")
            Spacer(Modifier.width(6.dp))
            Icon(Icons.AutoMirrored.Outlined.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
        }
    }
}
