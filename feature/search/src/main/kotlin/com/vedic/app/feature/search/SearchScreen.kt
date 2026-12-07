package com.vedic.app.feature.search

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
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.AssistChip
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vedic.app.core.ui.VedicSurfaceCard
import com.vedic.app.data.scripture.CorpusSearchHit
import com.vedic.app.data.scripture.SearchMatchKind

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SearchRouteScreen(
    initialQuery: String? = null,
    initialScriptureId: String? = null,
    onBack: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenVerse: (scriptureId: String, passageUrn: String) -> Unit,
    onOpenNote: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SearchViewModel = hiltViewModel(),
) {
    LaunchedEffect(initialQuery, initialScriptureId) {
        viewModel.applyInitialParams(initialQuery, initialScriptureId)
    }

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        modifier = modifier,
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
                        text = "Search",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                    )
                },
                actions = {
                    IconButton(
                        onClick = onOpenSettings,
                        modifier = Modifier.sizeIn(minWidth = 48.dp, minHeight = 48.dp),
                    ) {
                        Icon(Icons.Outlined.Settings, contentDescription = "Open Settings")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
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
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item(key = "search_bar") {
                    OutlinedTextField(
                        value = uiState.query,
                        onValueChange = viewModel::onQueryChanged,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("unified_search_input"),
                        placeholder = { Text("Search scriptures, Sanskrit, IAST, refs (2.47), or notes…") },
                        leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                        trailingIcon = {
                            if (uiState.query.isNotEmpty()) {
                                IconButton(onClick = { viewModel.onQueryChanged("") }) {
                                    Icon(Icons.Outlined.Close, contentDescription = "Clear search")
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(20.dp),
                    )
                }

                item(key = "scope_chips") {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(SearchScopeFilter.entries) { scope ->
                            FilterChip(
                                selected = uiState.scope == scope,
                                onClick = { viewModel.selectScope(scope) },
                                label = { Text(scope.label) },
                            )
                        }
                    }
                }

                if (uiState.scope != SearchScopeFilter.NOTES && uiState.installedScriptures.size > 1) {
                    item(key = "scripture_filter_chips") {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            item {
                                FilterChip(
                                    selected = uiState.selectedScriptureId == null,
                                    onClick = { viewModel.selectScriptureFilter(null) },
                                    label = { Text("All Scriptures (${uiState.installedScriptures.size})") },
                                )
                            }
                            items(uiState.installedScriptures, key = { it.id }) { sc ->
                                FilterChip(
                                    selected = uiState.selectedScriptureId == sc.id,
                                    onClick = { viewModel.selectScriptureFilter(sc.id) },
                                    label = { Text(sc.romanTitle) },
                                )
                            }
                        }
                    }
                }

                if (uiState.query.isBlank()) {
                    if (uiState.recentQueries.isNotEmpty()) {
                        item(key = "recent_queries") {
                            VedicSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                                Text(
                                    text = "Recent Searches",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                )
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    uiState.recentQueries.forEach { prev ->
                                        AssistChip(
                                            onClick = { viewModel.onQueryChanged(prev) },
                                            label = { Text(prev) },
                                        )
                                    }
                                }
                            }
                        }
                    }

                    item(key = "suggestions") {
                        VedicSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = "Instant Offline Search",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Text(
                                text = "Search across ${uiState.installedScriptures.size} installed scripture(s), Indic scripts, IAST transliteration, translations, canonical references, and your personal Vedic Notes.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Spacer(Modifier.height(4.dp))
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                SearchViewModel.suggestedQueries.forEach { suggestion ->
                                    AssistChip(
                                        onClick = {
                                            viewModel.onQueryChanged(suggestion)
                                            viewModel.commitSearchToHistory(suggestion)
                                        },
                                        label = { Text(suggestion) },
                                    )
                                }
                            }
                        }
                    }
                } else {
                    if (uiState.scope != SearchScopeFilter.NOTES) {
                        item(key = "match_kind_chips") {
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                item {
                                    FilterChip(
                                        selected = uiState.selectedMatchKind == null,
                                        onClick = { viewModel.selectMatchKind(null) },
                                        label = { Text("All Matches (${uiState.results.size})") },
                                    )
                                }
                                items(SearchMatchKind.entries) { kind ->
                                    FilterChip(
                                        selected = uiState.selectedMatchKind == kind,
                                        onClick = { viewModel.selectMatchKind(kind) },
                                        label = { Text(kind.label) },
                                    )
                                }
                            }
                        }
                    }

                    if (uiState.isSearching) {
                        item(key = "loading") {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 18.dp),
                                horizontalArrangement = Arrangement.Center,
                            ) {
                                CircularProgressIndicator()
                            }
                        }
                    } else if (uiState.results.isEmpty() && uiState.noteResults.isEmpty()) {
                        item(key = "empty_results") {
                            VedicSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                                Text(
                                    text = "No matches found for \"${uiState.query}\"",
                                    style = MaterialTheme.typography.titleMedium,
                                )
                                Text(
                                    text = "Try a canonical reference (e.g. 2.47), Devanagari/Odia script term, IAST transliteration, or an English keyword.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    } else {
                        if (uiState.noteResults.isNotEmpty()) {
                            item(key = "notes_hits_header") {
                                Text(
                                    text = "PERSONAL NOTES (${uiState.noteResults.size})",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.SemiBold,
                                )
                            }
                            items(uiState.noteResults, key = { "note_${it.id}" }) { note ->
                                VedicSurfaceCard(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            viewModel.commitSearchToHistory(uiState.query)
                                            onOpenNote(note.id)
                                        },
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        Icon(
                                            Icons.Outlined.Description,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                        )
                                        Text(
                                            text = note.title,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                    Text(
                                        text = note.markdownBody,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }

                        if (uiState.results.isNotEmpty()) {
                            item(key = "scripture_hits_header") {
                                Text(
                                    text = "SCRIPTURE PASSAGES (${uiState.results.size})",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.SemiBold,
                                )
                            }
                            items(uiState.results, key = { it.passageUrn }) { hit ->
                                SearchResultCard(
                                    hit = hit,
                                    onClick = {
                                        viewModel.commitSearchToHistory(uiState.query)
                                        onOpenVerse(hit.scriptureId, hit.passageUrn)
                                    },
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
private fun SearchResultCard(
    hit: CorpusSearchHit,
    onClick: () -> Unit,
) {
    VedicSurfaceCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "${hit.scriptureTitle.ifBlank { hit.scriptureId }} · ${hit.canonicalRef}",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = MaterialTheme.colorScheme.secondaryContainer,
            ) {
                Text(
                    text = hit.matchKind.label,
                    style = MaterialTheme.typography.labelSmall,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                )
            }
        }
        Text(
            text = hit.originalSnippet,
            style = MaterialTheme.typography.bodyLarge,
            fontFamily = FontFamily.Serif,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        hit.transliterationSnippet?.takeIf { it.isNotBlank() }?.let { iast ->
            Text(
                text = iast,
                style = MaterialTheme.typography.bodySmall,
                fontStyle = FontStyle.Italic,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        hit.translationSnippet?.takeIf { it.isNotBlank() }?.let { tr ->
            Text(
                text = tr,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
