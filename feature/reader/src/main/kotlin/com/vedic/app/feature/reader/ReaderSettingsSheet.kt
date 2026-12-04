package com.vedic.app.feature.reader

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowDownward
import androidx.compose.material.icons.outlined.ArrowUpward
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.material3.rememberSliderState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.vedic.app.core.model.ReaderMode
import com.vedic.app.core.model.ReaderSectionType
import com.vedic.app.core.model.ReadingSurfaceTheme
import com.vedic.app.core.model.ScriptOption
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ReaderSettingsSheet(
    uiState: ReaderUiState,
    onDismiss: () -> Unit,
    onSetEditScriptureSpecific: (Boolean) -> Unit,
    onSelectReaderMode: (ReaderMode) -> Unit,
    onSelectSurfaceTheme: (ReadingSurfaceTheme?) -> Unit,
    onSelectScript: (ScriptOption) -> Unit,
    onChangeSanskritSize: (Float) -> Unit,
    onChangeTranslationSize: (Float) -> Unit,
    onChangeLineHeight: (Float) -> Unit,
    onToggleSerifSanskrit: () -> Unit,
    onToggleSerifTranslation: () -> Unit,
    onToggleSectionVisible: (ReaderSectionType) -> Unit,
    onMoveSection: (ReaderSectionType, Int) -> Unit,
) {
    val sheetState = rememberBottomSheetState(
        initialValue = SheetValue.Hidden,
        enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded),
    )
    val orderedSections = ReaderViewModel.effectiveSectionOrder(uiState.preferences)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item(key = "sheet_title") {
                Text(
                    text = "Reading & Display Settings",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                )
            }

            item(key = "scope_toggle") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Customise This Scripture Only",
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Text(
                            text = if (uiState.editScriptureSpecific) {
                                "Saving overrides specifically for ${uiState.scripture?.romanTitle ?: "this scripture"}"
                            } else {
                                "Editing global reading defaults"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Switch(
                        checked = uiState.editScriptureSpecific,
                        onCheckedChange = onSetEditScriptureSpecific,
                    )
                }
            }

            item(key = "reader_modes") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Reading Mode (13 Modes)",
                        style = MaterialTheme.typography.titleMedium,
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(ReaderMode.entries) { mode ->
                            FilterChip(
                                selected = uiState.preferences.readerMode == mode,
                                onClick = { onSelectReaderMode(mode) },
                                label = { Text(mode.displayName) },
                            )
                        }
                    }
                }
            }

            item(key = "display_scripts") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Original Display Script",
                        style = MaterialTheme.typography.titleMedium,
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        ScriptOption.entries.forEach { script ->
                            FilterChip(
                                selected = uiState.displayScript == script,
                                onClick = { onSelectScript(script) },
                                label = { Text("${script.displayName} (${script.nativeLabel})") },
                            )
                        }
                    }
                }
            }

            item(key = "reading_surface") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Reading Surface & Paper Tone",
                        style = MaterialTheme.typography.titleMedium,
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(ReadingSurfaceTheme.entries) { surface ->
                            FilterChip(
                                selected = (uiState.preferences.readingSurfaceTheme ?: ReadingSurfaceTheme.WARM_PARCHMENT) == surface,
                                onClick = { onSelectSurfaceTheme(surface) },
                                label = { Text(surface.displayName) },
                            )
                        }
                    }
                }
            }

            item(key = "typography_sliders") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Typography",
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Text("Sanskrit size: ${uiState.preferences.sanskritFontSizeSp.roundToInt()} sp")
                    Slider(
                        state = rememberSliderState(
                            value = uiState.preferences.sanskritFontSizeSp,
                            trackRange = 18f..38f,
                        ),
                        onValueChange = onChangeSanskritSize,
                    )
                    Text("Translation size: ${uiState.preferences.translationFontSizeSp.roundToInt()} sp")
                    Slider(
                        state = rememberSliderState(
                            value = uiState.preferences.translationFontSizeSp,
                            trackRange = 14f..26f,
                        ),
                        onValueChange = onChangeTranslationSize,
                    )
                    Text("Line spacing: ${"%.1f".format(uiState.preferences.lineHeightMultiplier)}x")
                    Slider(
                        state = rememberSliderState(
                            value = uiState.preferences.lineHeightMultiplier,
                            trackRange = 1.2f..2.2f,
                        ),
                        onValueChange = onChangeLineHeight,
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        FilterChip(
                            selected = uiState.preferences.useSerifForSanskrit,
                            onClick = onToggleSerifSanskrit,
                            label = { Text("Serif Sanskrit") },
                        )
                        FilterChip(
                            selected = uiState.preferences.useSerifForTranslation,
                            onClick = onToggleSerifTranslation,
                            label = { Text("Serif Translation") },
                        )
                    }
                }
            }

            item(key = "sections_header") {
                Column {
                    HorizontalDivider()
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "Reorder & Show/Hide Sections (${orderedSections.size})",
                        style = MaterialTheme.typography.titleMedium,
                    )
                }
            }

            items(orderedSections, key = { it.name }) { section ->
                val isHidden = section in uiState.preferences.hiddenSections
                val idx = orderedSections.indexOf(section)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = section.displayName,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.weight(1f),
                    )
                    Row {
                        IconButton(
                            onClick = { onMoveSection(section, -1) },
                            enabled = idx > 0,
                        ) {
                            Icon(Icons.Outlined.ArrowUpward, contentDescription = "Move up")
                        }
                        IconButton(
                            onClick = { onMoveSection(section, 1) },
                            enabled = idx < orderedSections.lastIndex,
                        ) {
                            Icon(Icons.Outlined.ArrowDownward, contentDescription = "Move down")
                        }
                        IconButton(onClick = { onToggleSectionVisible(section) }) {
                            Icon(
                                imageVector = if (isHidden) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                                contentDescription = if (isHidden) "Show section" else "Hide section",
                            )
                        }
                    }
                }
            }

            item(key = "bottom_spacer") {
                Spacer(Modifier.height(24.dp))
            }
        }
    }
}
