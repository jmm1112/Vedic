package com.vedic.app.core.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vedic.app.core.designsystem.LocalVedicGlassPalette
import com.vedic.app.core.designsystem.LocalVedicThemeConfig
import com.vedic.app.core.model.DecorativeMandalaStyle
import com.vedic.app.core.model.DesignStyle

/**
 * Standardized universal top-right header action group across principal Vedic screens:
 * Search immediately to the left of Settings, with >= 48dp accessible touch targets.
 */
@Composable
fun VedicTopBarActions(
    onOpenSearch: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
    extraActions: @Composable RowScope.() -> Unit = {},
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        extraActions()
        IconButton(
            onClick = onOpenSearch,
            modifier = Modifier
                .sizeIn(minWidth = 48.dp, minHeight = 48.dp)
                .testTag("header_search_button"),
        ) {
            Icon(
                imageVector = Icons.Outlined.Search,
                contentDescription = "Search scriptures, verses, and notes",
            )
        }
        IconButton(
            onClick = onOpenSettings,
            modifier = Modifier
                .sizeIn(minWidth = 48.dp, minHeight = 48.dp)
                .testTag("header_settings_button"),
        ) {
            Icon(
                imageVector = Icons.Outlined.Settings,
                contentDescription = "Open Settings",
            )
        }
    }
}

/**
 * Editorial section heading with clean typographic contrast and optional right-aligned action.
 */
@Composable
fun VedicSectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        if (!actionLabel.isNullOrBlank() && onActionClick != null) {
            TextButton(onClick = onActionClick) {
                Text(
                    text = actionLabel,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
    }
}

data class VedicMetricItem(
    val value: String,
    val label: String,
)

/**
 * Unified elevated horizontal editorial metrics strip with hairline vertical dividers.
 * Prevents cramped multi-card wrapping on compact screens while maintaining crisp scannability.
 */
@Composable
fun VedicMetricsStrip(
    items: List<VedicMetricItem>,
    modifier: Modifier = Modifier,
) {
    if (items.isEmpty()) return
    VedicSurfaceCard(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            items.forEachIndexed { idx, item ->
                if (idx > 0) {
                    VerticalDivider(
                        modifier = Modifier
                            .fillMaxHeight()
                            .padding(vertical = 4.dp),
                        thickness = 0.8.dp,
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f),
                    )
                }
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 4.dp, vertical = 2.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    Text(
                        text = item.value,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = item.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

/**
 * Universal Om Hero Card displaying the sacred ॐ medallion, user-selected Odia sacred geometry,
 * and refined editorial headline/subtitle/metadata for Home, Scripture Overview, and Study.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun VedicOmHeroCard(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    eyebrow: String? = null,
    originalScriptTitle: String? = null,
    badges: List<String> = emptyList(),
    mandalaStyle: DecorativeMandalaStyle? = null,
    footerContent: (@Composable ColumnScope.() -> Unit)? = null,
) {
    val themeConfig = LocalVedicThemeConfig.current
    val glassPalette = LocalVedicGlassPalette.current
    val shape = RoundedCornerShape(28.dp)

    val gradientColors = when (themeConfig.designStyle) {
        DesignStyle.MATERIAL_EXPRESSIVE -> listOf(
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.90f),
            MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.92f),
        )
        DesignStyle.LIQUID_GLASS, DesignStyle.FROSTED_GLASS -> listOf(
            (glassPalette?.cardContainer ?: MaterialTheme.colorScheme.surfaceContainerHigh).copy(alpha = 0.92f),
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.50f),
        )
    }

    val borderStroke = when (themeConfig.designStyle) {
        DesignStyle.MATERIAL_EXPRESSIVE -> BorderStroke(
            width = 1.dp,
            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.20f),
        )
        DesignStyle.LIQUID_GLASS, DesignStyle.FROSTED_GLASS -> BorderStroke(
            width = 1.dp,
            color = glassPalette?.cardTopRim ?: MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
        )
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = shape,
        color = Color.Transparent,
        border = borderStroke,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(shape)
                .background(Brush.linearGradient(gradientColors)),
        ) {
            OdiaMandalaBackground(
                modifier = Modifier.matchParentSize(),
                style = mandalaStyle,
                tint = MaterialTheme.colorScheme.primary,
                secondaryTint = MaterialTheme.colorScheme.tertiary,
                intensity = 1.15f,
                centerOffsetFraction = Offset(0.88f, 0.24f),
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    // Concentric Dynamic App Logo Medallion (syncs live with Settings -> App Icon)
                    Box(
                        modifier = Modifier.size(64.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                            border = BorderStroke(
                                width = 1.dp,
                                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.24f),
                            ),
                            modifier = Modifier.size(64.dp),
                        ) {}
                        VedicDynamicAppLogo(
                            size = 52.dp,
                            shape = CircleShape,
                            borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.38f),
                            borderWidth = 1.2.dp,
                            contentDescription = "Vedic app logo",
                        )
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(3.dp),
                    ) {
                        if (!eyebrow.isNullOrBlank()) {
                            Text(
                                text = eyebrow.uppercase(),
                                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.9.sp),
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        if (!originalScriptTitle.isNullOrBlank()) {
                            Text(
                                text = originalScriptTitle,
                                style = MaterialTheme.typography.titleMedium,
                                fontFamily = FontFamily.Serif,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Text(
                            text = title,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }

                if (subtitle.isNotBlank()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                if (badges.isNotEmpty()) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        badges.forEach { badge ->
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.68f),
                                border = BorderStroke(
                                    0.75.dp,
                                    MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.50f),
                                ),
                            ) {
                                Text(
                                    text = badge,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                )
                            }
                        }
                    }
                }

                if (footerContent != null) {
                    Spacer(Modifier.height(2.dp))
                    footerContent()
                }
            }
        }
    }
}
