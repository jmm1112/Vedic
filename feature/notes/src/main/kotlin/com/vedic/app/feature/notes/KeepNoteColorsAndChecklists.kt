package com.vedic.app.feature.notes

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.FormatColorReset
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

/**
 * Harmonious Material 3 Google Keep-inspired note color palette tailored for both
 * light and dark/AMOLED themes with WCAG-AA contrast against standard text tokens.
 */
enum class KeepNoteColor(
    val token: String,
    val label: String,
    val lightBg: Color,
    val darkBg: Color,
    val lightBorder: Color,
    val darkBorder: Color,
) {
    DEFAULT(
        token = "DEFAULT",
        label = "Default",
        lightBg = Color.Unspecified,
        darkBg = Color.Unspecified,
        lightBorder = Color.Unspecified,
        darkBorder = Color.Unspecified,
    ),
    CORAL(
        token = "CORAL",
        label = "Coral",
        lightBg = Color(0xFFFAAFA8),
        darkBg = Color(0xFF5C2B29),
        lightBorder = Color(0xFFE68E86),
        darkBorder = Color(0xFF7A3D3A),
    ),
    PEACH(
        token = "PEACH",
        label = "Peach",
        lightBg = Color(0xFFF39F76),
        darkBg = Color(0xFF614A19),
        lightBorder = Color(0xFFDF875D),
        darkBorder = Color(0xFF816426),
    ),
    SAND(
        token = "SAND",
        label = "Sand",
        lightBg = Color(0xFFFFF8B8),
        darkBg = Color(0xFF53481E),
        lightBorder = Color(0xFFE3D88E),
        darkBorder = Color(0xFF72642D),
    ),
    MINT(
        token = "MINT",
        label = "Mint",
        lightBg = Color(0xFFE2F6D3),
        darkBg = Color(0xFF284830),
        lightBorder = Color(0xFFC3DFB0),
        darkBorder = Color(0xFF3A6746),
    ),
    SAGE(
        token = "SAGE",
        label = "Sage",
        lightBg = Color(0xFFB4DDD3),
        darkBg = Color(0xFF1F4B47),
        lightBorder = Color(0xFF93C4B8),
        darkBorder = Color(0xFF2F6B66),
    ),
    FOG(
        token = "FOG",
        label = "Fog",
        lightBg = Color(0xFFD4E4ED),
        darkBg = Color(0xFF224253),
        lightBorder = Color(0xFFB3CBD9),
        darkBorder = Color(0xFF325E76),
    ),
    STORM(
        token = "STORM",
        label = "Storm",
        lightBg = Color(0xFFAECCDC),
        darkBg = Color(0xFF2B3A55),
        lightBorder = Color(0xFF8EB1C4),
        darkBorder = Color(0xFF3E5278),
    ),
    DUSK(
        token = "DUSK",
        label = "Dusk",
        lightBg = Color(0xFFD3BFDB),
        darkBg = Color(0xFF422E4D),
        lightBorder = Color(0xFFB99EC4),
        darkBorder = Color(0xFF5E426D),
    ),
    BLOSSOM(
        token = "BLOSSOM",
        label = "Blossom",
        lightBg = Color(0xFFF6E2DD),
        darkBg = Color(0xFF5B2C3E),
        lightBorder = Color(0xFFDFC2BA),
        darkBorder = Color(0xFF7A3E55),
    ),
    ;

    @Composable
    fun resolveCardBackground(fallback: Color = MaterialTheme.colorScheme.surfaceContainerLow): Color {
        if (this == DEFAULT) return fallback
        val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
        return if (isDark) darkBg else lightBg
    }

    @Composable
    fun resolveEditorBackground(fallback: Color = MaterialTheme.colorScheme.background): Color {
        if (this == DEFAULT) return fallback
        val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
        return if (isDark) darkBg else lightBg
    }

    @Composable
    fun resolveCardBorder(fallback: Color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)): Color {
        if (this == DEFAULT) return fallback
        val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
        return if (isDark) darkBorder else lightBorder
    }

    companion object {
        fun fromToken(token: String?): KeepNoteColor =
            entries.firstOrNull { it.token.equals(token, ignoreCase = true) } ?: DEFAULT
    }
}

data class ChecklistRow(
    val id: String,
    val text: String,
    val checked: Boolean,
    val sourceLineIndex: Int,
)

data class ParsedChecklistContent(
    val items: List<ChecklistRow>,
    val nonChecklistLines: List<String>,
) {
    val hasChecklists: Boolean get() = items.isNotEmpty()
    val uncheckedItems: List<ChecklistRow> get() = items.filter { !it.checked }
    val checkedItems: List<ChecklistRow> get() = items.filter { it.checked }
}

object KeepChecklistCodec {
    private val checklistRegex = Regex("^\\s*[-*]\\s+\\[([ xX])\\]\\s?(.*)$")

    fun parse(markdownBody: String): ParsedChecklistContent {
        if (markdownBody.isBlank()) {
            return ParsedChecklistContent(emptyList(), emptyList())
        }
        val items = mutableListOf<ChecklistRow>()
        val other = mutableListOf<String>()
        markdownBody.split("\n").forEachIndexed { idx, line ->
            val match = checklistRegex.matchEntire(line)
            if (match != null) {
                val mark = match.groupValues[1]
                val text = match.groupValues[2]
                items.add(
                    ChecklistRow(
                        id = "chk-$idx",
                        text = text,
                        checked = mark.equals("x", ignoreCase = true),
                        sourceLineIndex = idx,
                    ),
                )
            } else if (line.isNotBlank()) {
                other.add(line)
            }
        }
        return ParsedChecklistContent(items = items, nonChecklistLines = other)
    }

    fun isPureChecklist(markdownBody: String): Boolean {
        val parsed = parse(markdownBody)
        return parsed.items.isNotEmpty() && parsed.nonChecklistLines.isEmpty()
    }

    fun convertPlainBodyToChecklist(markdownBody: String): String {
        val trimmed = markdownBody.trim()
        if (trimmed.isEmpty()) return "- [ ] "
        return markdownBody.split("\n")
            .map { line ->
                val match = checklistRegex.matchEntire(line)
                when {
                    match != null -> line
                    line.isBlank() -> null
                    else -> "- [ ] ${line.trimStart('-', '*', ' ')}"
                }
            }
            .filterNotNull()
            .ifEmpty { listOf("- [ ] ") }
            .joinToString("\n")
    }

    fun stripCheckboxesToPlainText(markdownBody: String): String {
        return markdownBody.split("\n").joinToString("\n") { line ->
            val match = checklistRegex.matchEntire(line)
            if (match != null) match.groupValues[2] else line
        }
    }

    fun serialize(items: List<ChecklistRow>, trailingNonChecklistLines: List<String> = emptyList()): String {
        val checklistLines = items.map { row ->
            val box = if (row.checked) "[x]" else "[ ]"
            "- $box ${row.text}"
        }
        return (checklistLines + trailingNonChecklistLines.filter { it.isNotBlank() }).joinToString("\n")
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun KeepColorPickerSheet(
    selectedToken: String,
    title: String = "Note colour",
    onSelectColor: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val selected = KeepNoteColor.fromToken(selectedToken)
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
            )
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                KeepNoteColor.entries.forEach { palette ->
                    val isSelected = palette == selected
                    val swatchFill = palette.resolveCardBackground(MaterialTheme.colorScheme.surface)
                    val swatchBorder = if (isSelected) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        palette.resolveCardBorder(MaterialTheme.colorScheme.outline)
                    }
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .width(56.dp)
                            .clickable {
                                onSelectColor(palette.token)
                                onDismiss()
                            }
                            .testTag("keep_color_${palette.token.lowercase()}"),
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = swatchFill,
                            border = BorderStroke(if (isSelected) 2.5.dp else 1.2.dp, swatchBorder),
                            modifier = Modifier.size(44.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                when {
                                    isSelected -> Icon(
                                        imageVector = Icons.Filled.Check,
                                        contentDescription = "${palette.label} selected",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(20.dp),
                                    )
                                    palette == KeepNoteColor.DEFAULT -> Icon(
                                        imageVector = Icons.Outlined.FormatColorReset,
                                        contentDescription = "Default color",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                            }
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = palette.label,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}
