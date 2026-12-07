package com.vedic.app.feature.library

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vedic.app.core.model.AvailabilityStatus
import com.vedic.app.core.model.ScriptureHierarchyProfile
import com.vedic.app.core.model.hierarchyProfile
import com.vedic.app.core.ui.VedicEmptyState
import com.vedic.app.core.ui.VedicLoadingState
import com.vedic.app.core.ui.VedicMetricItem
import com.vedic.app.core.ui.VedicMetricsStrip
import com.vedic.app.core.ui.VedicOmHeroCard
import com.vedic.app.core.ui.VedicSectionHeader
import com.vedic.app.core.ui.VedicSurfaceCard
import com.vedic.app.core.ui.VedicTopBarActions
import com.vedic.app.data.scripture.ScriptureDetailModel
import com.vedic.app.data.scripture.SectionSummaryModel
import kotlin.math.max
import kotlin.math.roundToInt

/**
 * Universal metadata-driven Scripture Overview & Chapter/Section Overview screen supporting
 * every Hindu scripture hierarchy (Kanda/Sarga, Parva/Adhyaya, Mandala/Sukta, Skandha/Adhyaya,
 * Pada/Sutra, Sthana/Adhyaya, Chapter/Verse).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScriptureDetailsRouteScreen(
    scriptureId: String,
    initialSectionId: String? = null,
    onBack: () -> Unit,
    onOpenReader: (String, String?) -> Unit,
    onOpenSearch: () -> Unit = {},
    onOpenSettings: () -> Unit = {},
    modifier: Modifier = Modifier,
    viewModel: ScriptureDetailsViewModel = hiltViewModel(),
) {
    LaunchedEffect(scriptureId, initialSectionId) {
        viewModel.loadScripture(scriptureId, initialSectionId)
    }
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()

    Scaffold(
        modifier = modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        containerColor = Color.Transparent,
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.sizeIn(minWidth = 48.dp, minHeight = 48.dp),
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                title = {
                    Text(
                        text = uiState.scripture?.romanTitle ?: "Scripture Overview",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
                actions = {
                    VedicTopBarActions(
                        onOpenSearch = onOpenSearch,
                        onOpenSettings = onOpenSettings,
                        extraActions = {
                            uiState.scripture?.let { sc ->
                                IconButton(
                                    onClick = viewModel::toggleFavorite,
                                    modifier = Modifier.sizeIn(minWidth = 48.dp, minHeight = 48.dp),
                                ) {
                                    Icon(
                                        imageVector = if (sc.isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                                        contentDescription = if (sc.isFavorite) "Remove favorite" else "Add favorite",
                                        tint = if (sc.isFavorite) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        },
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
        if (uiState.isLoading) {
            VedicLoadingState("Opening scripture details…", Modifier.padding(padding))
            return@Scaffold
        }
        val sc = uiState.scripture
        if (sc == null) {
            VedicEmptyState(
                title = "Scripture not found",
                description = "This text is not currently installed in the local corpus.",
                modifier = Modifier.padding(padding),
            )
            return@Scaffold
        }

        val profile = sc.hierarchyTemplate.hierarchyProfile()
        val progress = if (sc.totalVerses > 0) {
            (sc.completedVersesCount.toFloat() / sc.totalVerses.toFloat()).coerceIn(0f, 1f)
        } else {
            0f
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentAlignment = Alignment.TopCenter,
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 840.dp)
                    .testTag("scripture_details_list"),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                // 1. Universal Om Hero Card (inherits user's selected Odia sacred geometry style)
                item(key = "universal_om_hero") {
                    VedicOmHeroCard(
                        eyebrow = "${sc.category.displayName} · ${profile.hierarchyDescription}",
                        originalScriptTitle = sc.originalTitle,
                        title = sc.romanTitle,
                        subtitle = sc.subtitle,
                        badges = listOfNotNull(
                            sc.sourceName?.takeIf { it.isNotBlank() },
                            sc.primaryLanguageCode.uppercase(),
                            if (sc.availability == AvailabilityStatus.BUNDLED) "Offline Verified" else null,
                        ),
                        modifier = Modifier.testTag("scripture_overview_om_hero"),
                        footerContent = {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                if (sc.completedVersesCount > 0) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                    ) {
                                        Text(
                                            text = "Progress · ${sc.completedVersesCount} / ${sc.totalVerses} ${profile.leafUnitType.pluralLabel}",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.SemiBold,
                                        )
                                        Text(
                                            text = "${(progress * 100).roundToInt()}%",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary,
                                        )
                                    }
                                    LinearProgressIndicator(
                                        progress = { progress },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(6.dp)
                                            .clip(RoundedCornerShape(999.dp)),
                                    )
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    Button(
                                        onClick = { onOpenReader(sc.id, sc.lastPassageUrn) },
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("scripture_start_or_continue_button"),
                                    ) {
                                        Icon(Icons.Outlined.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text(if (sc.lastPassageUrn != null) "Continue Reading" else "Start Reading")
                                    }
                                    if (sc.lastPassageUrn != null) {
                                        OutlinedButton(
                                            onClick = { onOpenReader(sc.id, uiState.sections.firstOrNull()?.firstPassageUrn) },
                                        ) {
                                            Text("Beginning")
                                        }
                                    }
                                }
                            }
                        },
                    )
                }

                // 2. Unified Scripture Structure Metrics
                item(key = "scripture_metrics") {
                    val estMinutes = max(5, (sc.totalVerses * 0.45f).roundToInt())
                    val readTimeLabel = if (estMinutes >= 60) "${estMinutes / 60}h ${estMinutes % 60}m" else "${estMinutes}m"
                    VedicMetricsStrip(
                        items = listOf(
                            VedicMetricItem("${uiState.sections.size}", profile.primaryDivisionType.pluralLabel),
                            VedicMetricItem("${sc.totalVerses}", profile.leafUnitType.pluralLabel),
                            VedicMetricItem(readTimeLabel, "Est. Study"),
                            VedicMetricItem("${(progress * 100).roundToInt()}%", "Completed"),
                        ),
                    )
                }

                // 3. Textual Provenance & Edition Context
                item(key = "provenance_card") {
                    VedicSurfaceCard(
                        modifier = Modifier.fillMaxWidth(),
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "Edition & Textual Provenance",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Text(
                                text = "Recension: ${sc.editionTitle} · Hierarchy: ${profile.hierarchyDescription}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }

                // 4. Hierarchy-Aware Divisions List
                item(key = "sections_header") {
                    VedicSectionHeader(
                        title = "${profile.primaryDivisionType.pluralLabel} Overview",
                        subtitle = "Tap any ${profile.primaryDivisionType.singularLabel.lowercase()} to read, or tap the info icon for its detailed overview",
                    )
                }

                items(
                    items = uiState.sections,
                    key = { it.id },
                    contentType = { "section_row" },
                ) { sec ->
                    ScriptureSectionRow(
                        section = sec,
                        profile = profile,
                        onOpenSectionOverview = { viewModel.openSectionOverview(sec.id) },
                        onOpenReader = { onOpenReader(sc.id, sec.firstPassageUrn) },
                    )
                }
            }
        }
    }

    // Universal Chapter / Section Overview Sheet
    val overviewSection = uiState.selectedSectionForOverview
    val overviewScripture = uiState.scripture
    if (overviewSection != null && overviewScripture != null) {
        val profile = overviewScripture.hierarchyTemplate.hierarchyProfile()
        SectionOverviewBottomSheet(
            scripture = overviewScripture,
            section = overviewSection,
            profile = profile,
            onDismiss = { viewModel.openSectionOverview(null) },
            onStartReading = {
                viewModel.openSectionOverview(null)
                onOpenReader(overviewScripture.id, overviewSection.firstPassageUrn)
            },
        )
    }
}

@Composable
private fun ScriptureSectionRow(
    section: SectionSummaryModel,
    profile: ScriptureHierarchyProfile,
    onOpenSectionOverview: () -> Unit,
    onOpenReader: () -> Unit,
) {
    val heading = profile.formatSectionHeading(section.sectionNumber, section.levelName)
    val estMinutes = max(2, (section.verseCount * 0.45f).roundToInt())

    VedicSurfaceCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpenReader)
            .testTag("section_row_${section.sectionNumber}"),
        shape = RoundedCornerShape(18.dp),
        contentPadding = PaddingValues(14.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.78f),
                modifier = Modifier.size(40.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = section.sectionNumber.toString(),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = section.titleEn.ifBlank { heading },
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                section.titleOriginal?.takeIf { it.isNotBlank() }?.let { orig ->
                    Text(
                        text = orig,
                        style = MaterialTheme.typography.bodySmall,
                        fontFamily = FontFamily.Serif,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Text(
                    text = "$heading · ${profile.formatLeafCount(section.verseCount)} · ~$estMinutes min",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            IconButton(
                onClick = onOpenSectionOverview,
                modifier = Modifier.sizeIn(minWidth = 44.dp, minHeight = 44.dp),
            ) {
                Icon(
                    imageVector = Icons.Outlined.Info,
                    contentDescription = "Overview of $heading",
                    tint = MaterialTheme.colorScheme.primary,
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SectionOverviewBottomSheet(
    scripture: ScriptureDetailModel,
    section: SectionSummaryModel,
    profile: ScriptureHierarchyProfile,
    onDismiss: () -> Unit,
    onStartReading: () -> Unit,
) {
    val heading = profile.formatSectionHeading(section.sectionNumber, section.levelName)
    val estMinutes = max(2, (section.verseCount * 0.45f).roundToInt())

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            VedicOmHeroCard(
                eyebrow = "${scripture.romanTitle} · $heading",
                originalScriptTitle = section.titleOriginal,
                title = section.titleEn.ifBlank { heading },
                subtitle = section.summary?.takeIf { it.isNotBlank() }
                    ?: "Part of ${scripture.romanTitle} (${profile.hierarchyDescription}). Open in the Reader for original script, translations, word-by-word analysis, and multi-layered explanations.",
                badges = listOf(
                    profile.formatLeafCount(section.verseCount),
                    "~$estMinutes min read",
                    scripture.primaryLanguageCode.uppercase(),
                ),
            )

            Button(
                onClick = onStartReading,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("section_overview_read_button"),
            ) {
                Text("Read $heading")
                Spacer(Modifier.width(6.dp))
                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
            }
            Spacer(Modifier.height(14.dp))
        }
    }
}
