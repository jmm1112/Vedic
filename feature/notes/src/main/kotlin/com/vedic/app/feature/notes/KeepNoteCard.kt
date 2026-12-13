package com.vedic.app.feature.notes

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckBox
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.outlined.Archive
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CheckBoxOutlineBlank
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import com.vedic.app.core.ui.compactMarkdownPreview
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.vedic.app.data.notes.NoteModel

/**
 * Google Keep-inspired note card supporting:
 * - Harmonious pastel/dark note colours
 * - Long-press multi-select with crisp M3 selection outline & check badge
 * - Live interactive checkboxes directly on the card
 * - Compact labels (`#tags`), scripture anchor badges, and quick actions
 */
@OptIn(ExperimentalFoundationApi::class, ExperimentalLayoutApi::class)
@Composable
fun KeepNoteCard(
    note: NoteModel,
    isSelected: Boolean,
    isSelectionMode: Boolean,
    isCompactGrid: Boolean,
    onOpen: () -> Unit,
    onToggleSelect: () -> Unit,
    onToggleChecklistLine: (lineIndex: Int) -> Unit,
    onOpenColorPicker: () -> Unit,
    onTogglePin: () -> Unit,
    onDuplicate: () -> Unit,
    onToggleArchive: () -> Unit,
    onMoveToTrash: () -> Unit,
    onOpenAiActions: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    var showMenu by remember(note.id) { mutableStateOf(false) }
    val palette = remember(note.colorToken) { KeepNoteColor.fromToken(note.colorToken) }
    val cardBg = palette.resolveCardBackground()
    val cardBorder = if (isSelected) {
        MaterialTheme.colorScheme.primary
    } else {
        palette.resolveCardBorder()
    }
    val embeddedImages = remember(note.markdownBody) { NoteImageStorage.extractImages(note.markdownBody) }
    val textWithoutImages = remember(note.markdownBody) { NoteImageStorage.stripImageMarkdownForPreview(note.markdownBody) }
    val formattedPreview = remember(textWithoutImages) { compactMarkdownPreview(textWithoutImages) }
    val parsedChecklist = remember(textWithoutImages) { KeepChecklistCodec.parse(textWithoutImages) }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = cardBg,
        border = BorderStroke(if (isSelected) 2.5.dp else 1.dp, cardBorder),
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .combinedClickable(
                onClick = {
                    if (isSelectionMode) onToggleSelect() else onOpen()
                },
                onLongClick = onToggleSelect,
            )
            .testTag("keep_note_card_${note.id}"),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            if (embeddedImages.isNotEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(if (isCompactGrid) 118.dp else 156.dp),
                ) {
                    AsyncImage(
                        model = embeddedImages.first().uri,
                        contentDescription = embeddedImages.first().alt,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxWidth().height(if (isCompactGrid) 118.dp else 156.dp),
                    )
                    if (embeddedImages.size > 1) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Color.Black.copy(alpha = 0.65f),
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(8.dp),
                        ) {
                            Text(
                                text = "+${embeddedImages.size - 1} photos",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                            )
                        }
                    }
                }
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
            // Header row: title + pin/selected badge + subtle overflow menu
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    if (isSelected) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Filled.Check,
                                    contentDescription = "Selected",
                                    tint = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.size(12.dp),
                                )
                            }
                        }
                    } else if (note.isPinned) {
                        Icon(
                            imageVector = Icons.Filled.PushPin,
                            contentDescription = "Pinned",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(14.dp),
                        )
                    }
                    Text(
                        text = note.title.ifBlank { "Untitled Note" },
                        style = if (isCompactGrid) MaterialTheme.typography.titleSmall else MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                if (!isSelectionMode) {
                    Box {
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable { showMenu = true }
                                .padding(4.dp)
                                .testTag("keep_note_more_${note.id}"),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.MoreVert,
                                contentDescription = "Note options",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                        DropdownMenu(
                            expanded = showMenu,
                            onDismissRequest = { showMenu = false },
                        ) {
                            DropdownMenuItem(
                                text = { Text("Change Colour") },
                                leadingIcon = { Icon(Icons.Outlined.Palette, contentDescription = null) },
                                onClick = {
                                    showMenu = false
                                    onOpenColorPicker()
                                },
                            )
                            DropdownMenuItem(
                                text = { Text(if (note.isPinned) "Unpin" else "Pin") },
                                leadingIcon = {
                                    Icon(
                                        imageVector = if (note.isPinned) Icons.Filled.PushPin else Icons.Outlined.PushPin,
                                        contentDescription = null,
                                    )
                                },
                                onClick = {
                                    showMenu = false
                                    onTogglePin()
                                },
                            )
                            DropdownMenuItem(
                                text = { Text("Make a Copy") },
                                leadingIcon = { Icon(Icons.Outlined.ContentCopy, contentDescription = null) },
                                onClick = {
                                    showMenu = false
                                    onDuplicate()
                                },
                            )
                            if (onOpenAiActions != null) {
                                DropdownMenuItem(
                                    text = { Text("Ask Vedic AI") },
                                    leadingIcon = { Icon(Icons.Outlined.AutoAwesome, contentDescription = null) },
                                    onClick = {
                                        showMenu = false
                                        onOpenAiActions()
                                    },
                                )
                            }
                            DropdownMenuItem(
                                text = { Text("Archive") },
                                leadingIcon = { Icon(Icons.Outlined.Archive, contentDescription = null) },
                                onClick = {
                                    showMenu = false
                                    onToggleArchive()
                                },
                            )
                            DropdownMenuItem(
                                text = { Text("Delete") },
                                leadingIcon = { Icon(Icons.Outlined.DeleteOutline, contentDescription = null) },
                                onClick = {
                                    showMenu = false
                                    onMoveToTrash()
                                },
                            )
                        }
                    }
                }
            }

            // Optional TL;DR summary line
            note.aiAssistedSummary?.takeIf { it.isNotBlank() }?.let { tldr ->
                Text(
                    text = remember(tldr) { compactMarkdownPreview(tldr) },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            // Body: Interactive Keep Checklist OR clean Markdown prose preview
            if (parsedChecklist.hasChecklists) {
                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    val visibleUnchecked = parsedChecklist.uncheckedItems.take(if (isCompactGrid) 5 else 6)
                    visibleUnchecked.forEach { row ->
                        Row(
                            verticalAlignment = Alignment.Top,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .clickable(enabled = !isSelectionMode) {
                                    onToggleChecklistLine(row.sourceLineIndex)
                                }
                                .padding(vertical = 2.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.CheckBoxOutlineBlank,
                                contentDescription = "Tick item",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier
                                    .padding(top = 1.dp)
                                    .size(16.dp),
                            )
                            Spacer(Modifier.width(7.dp))
                            Text(
                                text = row.text.ifBlank { "List item" },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }

                    val hiddenUnchecked = (parsedChecklist.uncheckedItems.size - visibleUnchecked.size).coerceAtLeast(0)
                    if (hiddenUnchecked > 0) {
                        Text(
                            text = "+ $hiddenUnchecked more item${if (hiddenUnchecked == 1) "" else "s"}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }

                    if (parsedChecklist.checkedItems.isNotEmpty()) {
                        if (parsedChecklist.uncheckedItems.isEmpty()) {
                            parsedChecklist.checkedItems.take(3).forEach { row ->
                                Row(
                                    verticalAlignment = Alignment.Top,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable(enabled = !isSelectionMode) {
                                            onToggleChecklistLine(row.sourceLineIndex)
                                        }
                                        .padding(vertical = 2.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.CheckBox,
                                        contentDescription = "Untick item",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                                        modifier = Modifier
                                            .padding(top = 1.dp)
                                            .size(16.dp),
                                    )
                                    Spacer(Modifier.width(7.dp))
                                    Text(
                                        text = row.text,
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            textDecoration = TextDecoration.LineThrough,
                                        ),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                            }
                        } else {
                            Text(
                                text = "+ ${parsedChecklist.checkedItems.size} ticked item${if (parsedChecklist.checkedItems.size == 1) "" else "s"}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            } else if (formattedPreview.isNotBlank()) {
                Text(
                    text = formattedPreview,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f),
                    maxLines = if (isCompactGrid) 7 else 4,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            // Compact Keep Labels (#tags) & Anchored Scripture Pill
            if (note.tags.isNotEmpty() || note.linkedAnchors.isNotEmpty()) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    verticalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    note.linkedAnchors.take(1).forEach { anc ->
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.MenuBook,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(12.dp),
                                )
                                Text(
                                    text = anc.passageUrn.removePrefix("vedic:"),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                    note.tags.take(if (isCompactGrid) 3 else 5).forEach { tag ->
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f),
                        ) {
                            Text(
                                text = "#${tag.name}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                            )
                        }
                    }
                    if (note.tags.size > (if (isCompactGrid) 3 else 5)) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.06f),
                        ) {
                            Text(
                                text = "+${note.tags.size - (if (isCompactGrid) 3 else 5)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                            )
                        }
                    }
                }
            }
            }
        }
    }
}

/**
 * Estimates relative card height weight so our 2-column Keep staggered masonry layout
 * distributes short and tall cards evenly between left and right columns.
 */
fun estimateKeepCardWeight(note: NoteModel): Int {
    val hasPhotos = NoteImageStorage.hasImages(note.markdownBody)
    val parsed = KeepChecklistCodec.parse(note.markdownBody)
    val bodyScore = if (parsed.hasChecklists) {
        (parsed.uncheckedItems.size.coerceAtMost(5) * 32) + (if (parsed.checkedItems.isNotEmpty()) 24 else 0)
    } else {
        (note.markdownBody.length.coerceAtMost(260) / 3)
    }
    val titleScore = if (note.title.length > 24) 44 else 26
    val chipsScore = if (note.tags.isNotEmpty() || note.linkedAnchors.isNotEmpty()) 28 else 0
    return titleScore + bodyScore + chipsScore + (if (hasPhotos) 96 else 0) + 30
}
