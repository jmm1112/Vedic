package com.vedic.app.feature.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vedic.app.core.designsystem.LocalVedicFloatingNavBottomPadding
import com.vedic.app.core.designsystem.LocalVedicNavBarIsDocked
import com.vedic.app.core.designsystem.VedicScriptFonts
import com.vedic.app.core.model.hierarchyProfile
import com.vedic.app.core.ui.OdiaMandalaBackground
import com.vedic.app.core.ui.ScriptureArtworkThumbnail
import com.vedic.app.core.ui.VedicDynamicAppLogo
import com.vedic.app.core.ui.VedicLoadingState
import com.vedic.app.core.ui.VedicMetricItem
import com.vedic.app.core.ui.VedicMetricsStrip
import com.vedic.app.core.ui.VedicOmHeroCard
import com.vedic.app.core.ui.VedicSectionHeader
import com.vedic.app.core.ui.VedicSurfaceCard
import com.vedic.app.core.ui.VedicTopBarActions
import com.vedic.app.data.scripture.CorpusBootstrapState
import com.vedic.app.data.scripture.DailyVerseSnapshot
import com.vedic.app.data.scripture.ScriptureDetailModel
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeRouteScreen(
    onOpenReader: (scriptureId: String, passageUrn: String?) -> Unit,
    onOpenScriptureDetails: (scriptureId: String) -> Unit,
    onOpenLibrary: () -> Unit,
    onOpenStudy: () -> Unit,
    onOpenSearch: () -> Unit,
    onOpenAi: (passageUrn: String?) -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()

    Scaffold(
        modifier = modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        containerColor = Color.Transparent,
        contentColor = MaterialTheme.colorScheme.onBackground,
        contentWindowInsets = WindowInsets.statusBars,
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        VedicDynamicAppLogo(
                            size = 36.dp,
                            shape = RoundedCornerShape(10.dp),
                            borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.30f),
                            contentDescription = "Vedic logo",
                        )
                        Column {
                            Text(
                                text = "Vedic",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = "Sanatan Dharma Library",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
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
        if (uiState.isLoading) {
            VedicLoadingState("Preparing your sacred library…", Modifier.padding(padding))
            return@Scaffold
        }

        val floatingBottomPadding = LocalVedicFloatingNavBottomPadding.current
        val isDockedNavBar = LocalVedicNavBarIsDocked.current
        val systemNavBarBottom = if (isDockedNavBar) {
            0.dp
        } else {
            WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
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
                    .widthIn(max = 840.dp),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    top = 6.dp,
                    end = 16.dp,
                    bottom = 20.dp + systemNavBarBottom + floatingBottomPadding,
                ),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                val bootstrap = uiState.bootstrapState
                if (bootstrap is CorpusBootstrapState.Bootstrapping) {
                    item(key = "bootstrap_progress") {
                        CorpusPreloadBanner(
                            completed = bootstrap.completedPacks,
                            total = bootstrap.totalPacks,
                            currentTitle = bootstrap.currentTitle,
                        )
                    }
                }

                // 1. Universal Om Hero Card — inherits user's chosen Odia sacred geometry style
                item(key = "om_hero_card") {
                    val active = uiState.activeScripture
                    val installedCount = uiState.installedScriptures.size
                    val totalPassages = uiState.installedScriptures.sumOf { it.totalVerses }
                    val badges = buildList {
                        if (installedCount > 0) add("$installedCount Scriptures Offline")
                        if (totalPassages > 0) add("%,d Passages".format(totalPassages))
                        if (uiState.stats.currentStreakDays > 0) {
                            add("${uiState.stats.currentStreakDays}-Day Streak")
                        }
                    }
                    VedicOmHeroCard(
                        eyebrow = "Swadhyaya · Offline Sanctuary",
                        title = "Ancient Wisdom, Modern Clarity",
                        subtitle = if (active != null) {
                            "Continue ${active.romanTitle} or explore your installed Sanatan Dharma corpus."
                        } else {
                            "Explore authentic Hindu scriptures, Sanskrit learning, and personal reflections offline."
                        },
                        badges = badges,
                        modifier = Modifier.testTag("home_om_hero_card"),
                        footerContent = if (active != null) {
                            {
                                val progress = if (active.totalVerses > 0) {
                                    (active.completedVersesCount.toFloat() / active.totalVerses.toFloat()).coerceIn(0f, 1f)
                                } else {
                                    0f
                                }
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    if (active.completedVersesCount > 0) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Text(
                                                text = "In Progress · ${active.romanTitle}",
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.SemiBold,
                                                color = MaterialTheme.colorScheme.onSurface,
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
                                            onClick = { onOpenReader(active.id, active.lastPassageUrn) },
                                            modifier = Modifier
                                                .weight(1f)
                                                .testTag("home_continue_reading_button"),
                                        ) {
                                            Icon(Icons.Outlined.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                                            Spacer(Modifier.width(6.dp))
                                            Text(
                                                text = if (active.lastPassageUrn != null) "Resume" else "Start Reading",
                                                maxLines = 1,
                                            )
                                        }
                                        OutlinedButton(
                                            onClick = { onOpenScriptureDetails(active.id) },
                                            modifier = Modifier.weight(1f),
                                        ) {
                                            Text("Overview", maxLines = 1)
                                        }
                                    }
                                }
                            }
                        } else {
                            null
                        },
                    )
                }

                // 2. Unified Editorial Reading Metrics Strip
                item(key = "reading_metrics_strip") {
                    VedicMetricsStrip(
                        items = listOf(
                            VedicMetricItem("${uiState.stats.currentStreakDays}d", "Streak"),
                            VedicMetricItem("${uiState.stats.totalVersesCompleted}", "Read"),
                            VedicMetricItem("${uiState.stats.versesCompletedToday}", "Today"),
                            VedicMetricItem("${uiState.stats.bookmarksCount}", "Bookmarks"),
                        ),
                    )
                }

                // 3. Today's Verse Editorial Card
                uiState.dailyVerse?.let { daily ->
                    item(key = "daily_verse_header") {
                        VedicSectionHeader(
                            title = "Today's Verse",
                            subtitle = "${daily.scriptureTitle} · ${daily.canonicalRef}",
                        )
                    }
                    item(key = "daily_verse_card") {
                        DailyVerseEditorialCard(
                            daily = daily,
                            onReadVerse = { onOpenReader(daily.scriptureId, daily.passageUrn) },
                            onReflectWithAi = { onOpenAi(daily.passageUrn) },
                        )
                    }
                }

                // 4. Recently Opened / Offline Library Shelf
                if (uiState.recentlyOpenedScriptures.isNotEmpty()) {
                    item(key = "recent_shelf_header") {
                        VedicSectionHeader(
                            title = "Your Offline Library",
                            subtitle = "${uiState.installedScriptures.size} texts ready without internet",
                            actionLabel = "View all",
                            onActionClick = onOpenLibrary,
                        )
                    }
                    item(key = "recent_shelf_row") {
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            items(uiState.recentlyOpenedScriptures, key = { it.id }) { sc ->
                                CompactLibraryShelfCard(
                                    scripture = sc,
                                    onClick = { onOpenScriptureDetails(sc.id) },
                                )
                            }
                        }
                    }
                }

                // 5. Recommended Next Scripture (only if distinct from active)
                val rec = uiState.recommendedScripture
                if (rec != null && rec.id != uiState.activeScripture?.id) {
                    item(key = "recommended_header") {
                        VedicSectionHeader(
                            title = "Suggested Next Study",
                            subtitle = rec.category.displayName,
                        )
                    }
                    item(key = "recommended_card") {
                        RecommendedScriptureCard(
                            scripture = rec,
                            onOpenOverview = { onOpenScriptureDetails(rec.id) },
                            onStartReading = { onOpenReader(rec.id, null) },
                        )
                    }
                }

                // 6. Quiet Daily Practice Strip (only shown when user has due flashcards or active study plans)
                if (uiState.dueFlashcardsCount > 0 || uiState.activePlansCount > 0) {
                    item(key = "study_rhythm_card") {
                        VedicSurfaceCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(onClick = onOpenStudy)
                                .testTag("home_study_rhythm_card"),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(2.dp),
                                ) {
                                    Text(
                                        text = "Daily Sanskrit & Reading Rhythm",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                    Text(
                                        text = buildString {
                                            if (uiState.dueFlashcardsCount > 0) {
                                                append("${uiState.dueFlashcardsCount} flashcards due")
                                            } else {
                                                append("${uiState.totalVocabularyWords} saved words")
                                            }
                                            if (uiState.activePlansCount > 0) {
                                                append(" · ${uiState.activePlansCount} active study plans")
                                            }
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                    contentDescription = "Open Study tab",
                                    tint = MaterialTheme.colorScheme.primary,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CorpusPreloadBanner(
    completed: Int,
    total: Int,
    currentTitle: String,
) {
    VedicSurfaceCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("home_corpus_preload_banner"),
        containerColor = MaterialTheme.colorScheme.secondaryContainer,
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Preparing Offline Library",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = "$completed / $total",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            Text(
                text = "Installing $currentTitle locally…",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
            )
            LinearProgressIndicator(
                progress = {
                    if (total > 0) (completed.toFloat() / total.toFloat()).coerceIn(0f, 1f) else 0f
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(999.dp)),
            )
        }
    }
}

@Composable
private fun DailyVerseEditorialCard(
    daily: DailyVerseSnapshot,
    onReadVerse: () -> Unit,
    onReflectWithAi: () -> Unit,
) {
    val shape = RoundedCornerShape(24.dp)
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("home_daily_verse_card"),
        shape = shape,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(shape)
                .background(
                    Brush.verticalGradient(
                        listOf(
                            MaterialTheme.colorScheme.surfaceContainerLow,
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.16f),
                        ),
                    ),
                ),
        ) {
            OdiaMandalaBackground(
                modifier = Modifier.matchParentSize(),
                intensity = 0.65f,
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "${daily.scriptureTitle} ${daily.canonicalRef}",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    if (daily.sectionTitle.isNotBlank()) {
                        Text(
                            text = daily.sectionTitle,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 2.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        text = daily.originalText.replace(Regex("\\n{2,}"), "\n").trim(),
                        fontFamily = VedicScriptFonts.DevanagariSerif,
                        fontSize = 20.sp,
                        lineHeight = 27.sp,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth(),
                    )

                    daily.transliterationIast?.takeIf { it.isNotBlank() }?.let { iast ->
                        Text(
                            text = iast.replace(Regex("\\n{2,}"), "\n").trim(),
                            style = MaterialTheme.typography.bodySmall,
                            lineHeight = 17.sp,
                            fontFamily = FontFamily.Serif,
                            fontStyle = FontStyle.Italic,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }

                daily.primaryTranslation?.takeIf { it.isNotBlank() }?.let { tr ->
                    Text(
                        text = "“$tr”",
                        style = MaterialTheme.typography.bodyMedium,
                        fontFamily = FontFamily.Serif,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }

                daily.translatorName?.takeIf { it.isNotBlank() }?.let { translator ->
                    Text(
                        text = "— $translator",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    FilledTonalButton(
                        onClick = onReadVerse,
                        modifier = Modifier.weight(1f),
                    ) {
                        Icon(Icons.AutoMirrored.Outlined.MenuBook, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Read Verse", maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = onReflectWithAi,
                        modifier = Modifier.weight(1f),
                    ) {
                        Icon(Icons.Outlined.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Reflect", maxLines = 1)
                    }
                }
            }
        }
    }
}

@Composable
private fun CompactLibraryShelfCard(
    scripture: ScriptureDetailModel,
    onClick: () -> Unit,
) {
    val profile = scripture.hierarchyTemplate.hierarchyProfile()
    val progress = if (scripture.totalVerses > 0) {
        (scripture.completedVersesCount.toFloat() / scripture.totalVerses.toFloat()).coerceIn(0f, 1f)
    } else {
        0f
    }

    VedicSurfaceCard(
        modifier = Modifier
            .width(210.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        contentPadding = PaddingValues(14.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                ScriptureArtworkThumbnail(
                    scriptureId = scripture.id,
                    category = scripture.category.displayName,
                    romanTitle = scripture.romanTitle,
                    fallbackGlyph = scripture.originalTitle.take(2).ifBlank { "ॐ" },
                    size = 44.dp,
                    shape = RoundedCornerShape(12.dp),
                )
                Text(
                    text = scripture.category.displayName,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = scripture.romanTitle,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "${profile.formatLeafCount(scripture.totalVerses)} · ${scripture.primaryLanguageCode.uppercase()}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(RoundedCornerShape(999.dp)),
            )
        }
    }
}

@Composable
private fun RecommendedScriptureCard(
    scripture: ScriptureDetailModel,
    onOpenOverview: () -> Unit,
    onStartReading: () -> Unit,
) {
    val profile = scripture.hierarchyTemplate.hierarchyProfile()
    VedicSurfaceCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpenOverview),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ScriptureArtworkThumbnail(
                scriptureId = scripture.id,
                category = scripture.category.displayName,
                romanTitle = scripture.romanTitle,
                fallbackGlyph = scripture.originalTitle.take(2).ifBlank { "ॐ" },
                size = 56.dp,
                shape = RoundedCornerShape(16.dp),
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                Text(
                    text = scripture.romanTitle,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = scripture.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "${profile.formatLeafCount(scripture.totalVerses)} · ${profile.hierarchyDescription}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            FilledTonalButton(onClick = onStartReading) {
                Text("Read")
            }
        }
    }
}
