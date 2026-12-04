package com.vedic.app.feature.learning

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.BookmarkAdd
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Flip
import androidx.compose.material.icons.outlined.School
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vedic.app.core.designsystem.VedicScriptFonts
import com.vedic.app.core.localisation.IndicTransliterator
import com.vedic.app.core.model.ScriptOption
import com.vedic.app.core.ui.VedicEmptyState
import com.vedic.app.core.ui.VedicSurfaceCard
import com.vedic.app.data.learning.GrammarProvenance
import com.vedic.app.data.learning.ReviewQuality

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun LearningRouteScreen(
    onBack: () -> Unit,
    onOpenReader: (scriptureId: String, passageUrn: String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: LearningViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        modifier = modifier,
        containerColor = Color.Transparent,
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                title = {
                    Column {
                        Text("Sanskrit Learning Suite", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Text(
                            text = "${uiState.dueVocabulary.size} flashcards due · ${uiState.vocabulary.size} saved",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
            )
        },
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item(key = "learning_tabs") {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    LearningTabSection.entries.forEach { tab ->
                        FilterChip(
                            selected = uiState.activeTab == tab,
                            onClick = { viewModel.selectTab(tab) },
                            label = { Text(tab.label) },
                        )
                    }
                }
            }

            uiState.statusMessage?.let { msg ->
                item(key = "learning_banner") {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer,
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(msg, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                            TextButton(onClick = viewModel::dismissStatus) { Text("OK") }
                        }
                    }
                }
            }

            when (uiState.activeTab) {
                LearningTabSection.FLASHCARDS -> {
                    item(key = "seed_cta") {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "SM-2 Spaced Repetition",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                            )
                            OutlinedButton(onClick = viewModel::seedStarterVocabulary) {
                                Text("Seed Starter Gita Deck")
                            }
                        }
                    }

                    val activeDue = uiState.dueVocabulary.firstOrNull()
                    if (activeDue != null) {
                        item(key = "active_flashcard") {
                            val renderedScript = IndicTransliterator.transliterateFromDevanagari(
                                activeDue.wordDeva,
                                uiState.displayScript,
                            )
                            VedicSurfaceCard(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { viewModel.flipCurrentCard() },
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = "Repetition #${activeDue.repetitions + 1} · Interval ${activeDue.intervalDays}d",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.primary,
                                    )
                                    Icon(Icons.Outlined.Flip, contentDescription = "Flip flashcard")
                                }
                                Spacer(Modifier.height(14.dp))
                                Text(
                                    text = renderedScript,
                                    fontFamily = if (uiState.displayScript == ScriptOption.ODIA) {
                                        VedicScriptFonts.OdiaSerif
                                    } else {
                                        VedicScriptFonts.DevanagariSerif
                                    },
                                    fontSize = 30.sp,
                                    fontWeight = FontWeight.Bold,
                                )
                                if (uiState.displayScript != ScriptOption.ODIA) {
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = activeDue.odiaScript,
                                        fontFamily = VedicScriptFonts.OdiaSans,
                                        fontSize = 16.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = activeDue.iast,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                )

                                if (uiState.cardFlipped) {
                                    Spacer(Modifier.height(12.dp))
                                    HorizontalDivider()
                                    Spacer(Modifier.height(12.dp))
                                    Text(
                                        text = "Meaning: ${activeDue.meaningEn}",
                                        style = MaterialTheme.typography.titleMedium,
                                    )
                                    activeDue.meaningOr?.let { orText ->
                                        Spacer(Modifier.height(4.dp))
                                        Text(
                                            text = "ଓଡ଼ିଆ: $orText",
                                            fontFamily = VedicScriptFonts.OdiaSans,
                                            style = MaterialTheme.typography.bodyMedium,
                                        )
                                    }
                                    activeDue.meaningHi?.let { hiText ->
                                        Spacer(Modifier.height(2.dp))
                                        Text(
                                            text = "हिन्दी: $hiText",
                                            fontFamily = VedicScriptFonts.DevanagariSans,
                                            style = MaterialTheme.typography.bodyMedium,
                                        )
                                    }
                                    Spacer(Modifier.height(14.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        ReviewQuality.entries.forEach { quality ->
                                            Button(
                                                onClick = { viewModel.reviewDueWord(activeDue.id, quality) },
                                                modifier = Modifier.weight(1f),
                                                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 8.dp),
                                            ) {
                                                Text(quality.displayName, style = MaterialTheme.typography.labelMedium)
                                            }
                                        }
                                    }
                                } else {
                                    Spacer(Modifier.height(14.dp))
                                    Text(
                                        text = "Tap card to reveal English, Odia & Hindi glosses",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                    } else {
                        item(key = "flashcard_empty") {
                            VedicEmptyState(
                                title = if (uiState.vocabulary.isEmpty()) {
                                    "Your Vocabulary Bank is Empty"
                                } else {
                                    "All Reviews Complete for Now"
                                },
                                description = if (uiState.vocabulary.isEmpty()) {
                                    "Tap 'Seed Starter Gita Deck' above or tap any Sanskrit word inside the Reader to save vocabulary flashcards."
                                } else {
                                    "Great discipline! ${uiState.vocabulary.size} saved word(s) are scheduled for upcoming SM-2 intervals."
                                },
                            )
                        }
                    }

                    if (uiState.vocabulary.isNotEmpty()) {
                        item(key = "vocab_header") {
                            Text("Personal Vocabulary Bank (${uiState.vocabulary.size})", style = MaterialTheme.typography.titleMedium)
                        }
                        items(uiState.vocabulary, key = { it.id }) { word ->
                            VedicSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("${word.wordDeva} · ${word.iast}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                        Text("${word.meaningEn}  |  ${word.odiaScript}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    Row {
                                        word.passageUrn?.let { urn ->
                                            IconButton(onClick = { onOpenReader("bhagavad-gita", urn) }) {
                                                Icon(Icons.Outlined.AutoStories, contentDescription = "Open verse")
                                            }
                                        }
                                        IconButton(onClick = { viewModel.deleteWord(word.id) }) {
                                            Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete word")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                LearningTabSection.WORD_LAB -> {
                    item(key = "word_lab_input") {
                        VedicSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                            Text("Interactive Word & Sandhi Breakdown", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(8.dp))
                            OutlinedTextField(
                                value = uiState.wordLabQuery,
                                onValueChange = viewModel::updateWordLabQuery,
                                label = { Text("Enter Sanskrit Devanagari or IAST term") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                            )
                            Spacer(Modifier.height(8.dp))
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf("कर्मण्येवाधिकारस्ते", "फलेषु", "स्थितप्रज्ञः", "बुद्धिः", "समत्वम्").forEach { sample ->
                                    AssistChip(
                                        onClick = { viewModel.updateWordLabQuery(sample) },
                                        label = { Text(sample) },
                                    )
                                }
                            }
                        }
                    }

                    item(key = "word_analysis_result") {
                        val analysis = uiState.wordAnalysis
                        VedicSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(analysis.normalizedDeva, fontFamily = VedicScriptFonts.DevanagariSerif, fontSize = 26.sp, fontWeight = FontWeight.Bold)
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
                            Spacer(Modifier.height(4.dp))
                            Text("IAST: ${analysis.iast}  ·  ଓଡ଼ିଆ: ${analysis.odiaScript}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.height(8.dp))
                            Text("Grammar: ${analysis.partOfSpeech}", style = MaterialTheme.typography.labelLarge)
                            Text("Stem / Root: ${analysis.rootOrStem}", style = MaterialTheme.typography.bodySmall)
                            Spacer(Modifier.height(6.dp))
                            Text(analysis.morphologicalNotes, style = MaterialTheme.typography.bodyMedium)
                            Spacer(Modifier.height(8.dp))
                            Text("Meaning: ${analysis.meaningEn}", style = MaterialTheme.typography.titleSmall)
                            analysis.meaningOr?.let {
                                Text("ଓଡ଼ିଆ ଅର୍ଥ: $it", fontFamily = VedicScriptFonts.OdiaSans, style = MaterialTheme.typography.bodySmall)
                            }
                            Spacer(Modifier.height(12.dp))
                            Button(onClick = { viewModel.saveAnalyzedWordToDeck() }) {
                                Icon(Icons.Outlined.BookmarkAdd, contentDescription = null)
                                Spacer(Modifier.width(6.dp))
                                Text("Save to Vocabulary Bank")
                            }
                        }
                    }
                }

                LearningTabSection.READING_PLANS -> {
                    items(uiState.readingPlans, key = { it.id }) { plan ->
                        VedicSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Outlined.School, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Spacer(Modifier.width(8.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(plan.title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                                    Text("${plan.level} · ${plan.completedCount}/${plan.steps.size} completed", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                                }
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(plan.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(Modifier.height(8.dp))
                            LinearProgressIndicator(
                                progress = { plan.progressFraction },
                                modifier = Modifier.fillMaxWidth(),
                            )
                            Spacer(Modifier.height(10.dp))
                            plan.steps.forEach { step ->
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp)
                                        .clickable { onOpenReader(step.scriptureId, step.passageUrn) },
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (step.isCompleted) {
                                        MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.55f)
                                    } else {
                                        MaterialTheme.colorScheme.surfaceContainerLow
                                    },
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        if (step.isCompleted) {
                                            Icon(Icons.Outlined.CheckCircle, contentDescription = "Completed", tint = MaterialTheme.colorScheme.tertiary)
                                            Spacer(Modifier.width(8.dp))
                                        }
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text("Day ${step.dayNumber} · BG ${step.canonicalRef}: ${step.title}", style = MaterialTheme.typography.titleSmall)
                                            Text(step.focusSummary, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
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
