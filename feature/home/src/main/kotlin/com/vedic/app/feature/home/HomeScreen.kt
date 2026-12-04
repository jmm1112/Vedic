package com.vedic.app.feature.home

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Bookmark
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vedic.app.core.designsystem.LocalVedicFloatingNavBottomPadding
import com.vedic.app.core.designsystem.VedicEditorialTypography
import com.vedic.app.core.designsystem.VedicScriptFonts
import com.vedic.app.core.ui.VedicLoadingState
import com.vedic.app.core.ui.VedicSurfaceCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeRouteScreen(
    onOpenReader: (scriptureId: String, passageUrn: String?) -> Unit,
    onOpenScriptureDetails: (scriptureId: String) -> Unit,
    onOpenLibrary: () -> Unit,
    onOpenAi: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenLearning: () -> Unit = {},
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()

    Scaffold(
        modifier = modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        containerColor = Color.Transparent,
        topBar = {
            TopAppBar(
                title = { Text("Vedic") },
                scrollBehavior = scrollBehavior,
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
                actions = {
                    IconButton(onClick = onOpenSettings) {
                        Icon(
                            imageVector = Icons.Outlined.Settings,
                            contentDescription = "Settings",
                        )
                    }
                },
            )
        },
    ) { padding ->
        if (uiState.isLoading) {
            VedicLoadingState(
                message = "Preparing sacred library…",
                modifier = Modifier.padding(padding),
            )
            return@Scaffold
        }

        val scripture = uiState.primaryScripture
        val floatingBottomPadding = LocalVedicFloatingNavBottomPadding.current
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(
                start = 16.dp,
                top = 16.dp,
                end = 16.dp,
                bottom = 16.dp + floatingBottomPadding,
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Sacred Hero Header inspired by dark amber manuscript motif
            item(key = "hero_banner") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color(0xFF5D2607),
                                    Color(0xFF8C3B0C),
                                    Color(0xFFB35315),
                                ),
                            ),
                        )
                        .clickable {
                            scripture?.let { onOpenScriptureDetails(it.id) } ?: onOpenLibrary()
                        }
                        .padding(horizontal = 24.dp, vertical = 28.dp),
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            text = "ॐ",
                            fontFamily = VedicScriptFonts.DevanagariSerif,
                            fontSize = 36.sp,
                            color = Color(0xFFF6C27D),
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = scripture?.originalTitle ?: "श्रीमद्भगवद्गीता",
                            fontFamily = VedicScriptFonts.DevanagariSerif,
                            fontSize = 18.sp,
                            color = Color(0xFFFDE6C4),
                        )
                        Text(
                            text = scripture?.romanTitle ?: "Bhagavad Gita",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "ANCIENT WISDOM · MODERN UNDERSTANDING",
                            style = MaterialTheme.typography.labelSmall,
                            letterSpacing = 1.4.sp,
                            color = Color(0xFFF6D5AC),
                        )
                    }
                }
            }

            // Summary Stat Bar
            item(key = "stats_strip") {
                VedicSurfaceCard(contentPadding = PaddingValues(vertical = 14.dp, horizontal = 8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                    ) {
                        HomeStatColumn("${scripture?.totalVerses ?: 701}", "Verses")
                        HomeStatColumn("${uiState.sections.size}", "Chapters")
                        HomeStatColumn("${uiState.stats.totalVersesCompleted}", "Read")
                        HomeStatColumn("${uiState.stats.currentStreakDays}d", "Streak")
                    }
                }
            }

            // Continue Reading Action Card
            item(key = "continue_reading") {
                val targetUrn = scripture?.lastPassageUrn ?: "vedic:bg:1.1"
                val refLabel = targetUrn.substringAfterLast(':')
                VedicSurfaceCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (scripture?.lastPassageUrn != null) "Continue Reading" else "Begin Study",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "${scripture?.romanTitle ?: "Bhagavad Gita"} · Verse $refLabel",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Button(
                            onClick = {
                                onOpenReader(scripture?.id ?: "bhagavad-gita", targetUrn)
                            },
                        ) {
                            Icon(Icons.AutoMirrored.Outlined.MenuBook, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text("Read")
                        }
                    }
                }
            }

            // Today's Verse Card (Editorial Archival Layout)
            val daily = uiState.dailyVerse
            if (daily != null) {
                item(key = "todays_verse") {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Today's Verse",
                            style = VedicEditorialTypography.sectionTitle,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(
                            text = "Your daily wisdom",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        VedicSurfaceCard(contentPadding = PaddingValues(18.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = daily.sectionTitle.uppercase(),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.SemiBold,
                                )
                                Icon(
                                    imageVector = if (daily.isBookmarked) {
                                        Icons.Outlined.Bookmark
                                    } else {
                                        Icons.Outlined.BookmarkBorder
                                    },
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                )
                            }
                            Spacer(Modifier.height(10.dp))
                            Text(
                                text = daily.originalText,
                                fontFamily = VedicScriptFonts.DevanagariSerif,
                                fontSize = 19.sp,
                                lineHeight = 30.sp,
                            )
                            daily.primaryTranslation?.let { tr ->
                                Spacer(Modifier.height(10.dp))
                                Text(
                                    text = "${daily.canonicalRef}  $tr",
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontStyle = FontStyle.Italic,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Spacer(Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End,
                            ) {
                                FilledTonalButton(
                                    onClick = { onOpenReader(daily.scriptureId, daily.passageUrn) },
                                ) {
                                    Text("Read full verse")
                                    Spacer(Modifier.width(4.dp))
                                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null)
                                }
                            }
                        }
                    }
                }
            }

            // Chapters Quick Strip
            if (uiState.sections.isNotEmpty()) {
                item(key = "chapters_overview") {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "Chapters Overview",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Text(
                                text = "${uiState.sections.size} Chapters",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.clickable {
                                    onOpenScriptureDetails(scripture?.id ?: "bhagavad-gita")
                                },
                            )
                        }
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            items(
                                items = uiState.sections,
                                key = { it.id },
                            ) { sec ->
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                                    tonalElevation = 1.dp,
                                    modifier = Modifier
                                        .width(156.dp)
                                        .clickable {
                                            onOpenReader(
                                                "bhagavad-gita",
                                                "vedic:bg:${sec.sectionNumber}.1",
                                            )
                                        },
                                ) {
                                    Column(
                                        modifier = Modifier.padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp),
                                    ) {
                                        Text(
                                            text = "Chapter ${sec.sectionNumber}",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.primary,
                                        )
                                        Text(
                                            text = sec.titleEn,
                                            style = MaterialTheme.typography.titleSmall,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        Text(
                                            text = "${sec.verseCount} verses",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Quick Vedic AI & Personalisation Links
            item(key = "quick_actions") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    VedicSurfaceCard(
                        modifier = Modifier
                            .weight(1f)
                            .clickable(onClick = onOpenAi),
                    ) {
                        Icon(Icons.Outlined.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.height(6.dp))
                        Text("Vedic AI", style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "Ask grounded questions across passages",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    VedicSurfaceCard(
                        modifier = Modifier
                            .weight(1f)
                            .clickable(onClick = onOpenSettings),
                    ) {
                        Icon(Icons.Outlined.Settings, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.height(6.dp))
                        Text("Settings", style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "${uiState.currentDesignStyle.displayName} · Appearance & Controls",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            item(key = "learning_entry_card") {
                VedicSurfaceCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onOpenLearning),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Sanskrit Learning & Study Plans",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "SM-2 flashcards, Word & Sandhi lab, and guided daily Bhagavad Gita tracks",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Icon(
                            imageVector = Icons.Outlined.School,
                            contentDescription = "Open Sanskrit Learning Suite",
                            tint = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeStatColumn(value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
