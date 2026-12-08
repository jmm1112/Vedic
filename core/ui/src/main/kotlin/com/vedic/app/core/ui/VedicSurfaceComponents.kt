package com.vedic.app.core.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.contentColorFor
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.vedic.app.core.designsystem.LocalVedicEffectiveDesignStyle
import com.vedic.app.core.designsystem.LocalVedicGlassPalette
import com.vedic.app.core.designsystem.LocalVedicThemeConfig
import com.vedic.app.core.designsystem.VedicPalettes
import com.vedic.app.core.model.AudioSourceClassification
import com.vedic.app.core.model.DesignStyle
import com.vedic.app.core.model.ExplanationClassification

/**
 * Design-engine-aware surface container that renders consistently across Material 3 Expressive,
 * Liquid Glass, and Frosted Glass without allocating per-card offscreen GPU RenderTargets.
 *
 * Expensive real-time backdrop sampling is reserved strictly for floating/docked chrome bars in
 * `VedicAppShell`, while surfaces use GPU-lightweight multi-stop sheen, specular rims, and
 * contrast-verified palette tokens.
 */
@Composable
fun VedicSurfaceCard(
    modifier: Modifier = Modifier,
    shape: Shape = MaterialTheme.shapes.large,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainer,
    content: @Composable ColumnScope.() -> Unit,
) {
    val style = LocalVedicEffectiveDesignStyle.current
    val glassPalette = LocalVedicGlassPalette.current
    val themeConfig = LocalVedicThemeConfig.current
    val systemDark = isSystemInDarkTheme()
    val isDark = themeConfig.isDarkEffective(systemDark)
    val isAmoled = themeConfig.isAmoledEffective(systemDark)

    val defaultCardContainer = MaterialTheme.colorScheme.surfaceContainer
    val isCustomTint = containerColor != defaultCardContainer
    val resolvedGlassContainer = if (isCustomTint) {
        containerColor.copy(alpha = if (style == DesignStyle.MATERIAL_EXPRESSIVE) 1f else 0.88f)
    } else {
        glassPalette?.cardContainer ?: defaultCardContainer
    }
    val effectiveBackdropBg = if (isAmoled) Color.Black else MaterialTheme.colorScheme.background
    val resolvedContentColor = if (isCustomTint) {
        val semantic = contentColorFor(containerColor).takeOrElse { MaterialTheme.colorScheme.onSurface }
        val composited = VedicPalettes.compositeOver(resolvedGlassContainer, effectiveBackdropBg)
        VedicPalettes.ensureContrastOn(
            bg = composited,
            candidate = semantic,
            preferDark = !isDark && VedicPalettes.relativeLuminance(composited) > 0.35,
            minRatio = 4.5,
        )
    } else {
        glassPalette?.cardContent ?: MaterialTheme.colorScheme.onSurface
    }

    val specularHighlight = Brush.verticalGradient(
        colors = listOf(
            glassPalette?.cardTopRim ?: Color.White.copy(alpha = if (isDark) 0.18f else 0.65f),
            glassPalette?.cardBottomRim ?: MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f),
        ),
    )

    if (style == DesignStyle.LIQUID_GLASS || style == DesignStyle.FROSTED_GLASS) {
        val topSheenAlpha = when {
            style == DesignStyle.LIQUID_GLASS && isDark -> 0.08f
            style == DesignStyle.LIQUID_GLASS -> 0.16f
            isDark -> 0.05f
            else -> 0.10f
        }
        val glassSheen = Brush.verticalGradient(
            colors = listOf(
                Color.White.copy(alpha = topSheenAlpha),
                Color.Transparent,
            ),
        )
        Surface(
            modifier = modifier
                .clip(shape)
                .border(
                    width = if (style == DesignStyle.LIQUID_GLASS) 1.dp else 0.9.dp,
                    brush = specularHighlight,
                    shape = shape,
                ),
            shape = shape,
            color = resolvedGlassContainer,
            contentColor = resolvedContentColor,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(glassSheen)
                    .padding(contentPadding),
                content = content,
            )
        }
    } else {
        ElevatedCard(
            modifier = modifier,
            shape = shape,
            colors = CardDefaults.elevatedCardColors(
                containerColor = if (isCustomTint) containerColor else (glassPalette?.cardContainer ?: containerColor),
                contentColor = resolvedContentColor,
            ),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(contentPadding),
                content = content,
            )
        }
    }
}

/**
 * Transparent badge classifying scripture explanations, translations, and AI outputs
 * so authenticated texts are never confused with editorial or AI-generated content.
 */
@Composable
fun ProvenanceBadge(
    classification: ExplanationClassification,
    modifier: Modifier = Modifier,
) {
    val (label, containerColor, contentColor) = when (classification) {
        ExplanationClassification.VERIFIED_PUBLISHED_COMMENTARY -> Triple(
            "Verified Source",
            MaterialTheme.colorScheme.tertiaryContainer,
            MaterialTheme.colorScheme.onTertiaryContainer,
        )
        ExplanationClassification.SCHOLAR_REVIEWED -> Triple(
            "Scholar Reviewed",
            MaterialTheme.colorScheme.primaryContainer,
            MaterialTheme.colorScheme.onPrimaryContainer,
        )
        ExplanationClassification.EDITORIAL -> Triple(
            "Editorial Study Guide",
            MaterialTheme.colorScheme.secondaryContainer,
            MaterialTheme.colorScheme.onSecondaryContainer,
        )
        ExplanationClassification.AI_GENERATED -> Triple(
            "AI Generated",
            MaterialTheme.colorScheme.errorContainer,
            MaterialTheme.colorScheme.onErrorContainer,
        )
        ExplanationClassification.USER_CREATED -> Triple(
            "Personal Note",
            MaterialTheme.colorScheme.surfaceContainerHigh,
            MaterialTheme.colorScheme.onSurface,
        )
    }

    Surface(
        modifier = modifier.semantics(mergeDescendants = true) {},
        shape = RoundedCornerShape(50),
        color = containerColor,
        contentColor = contentColor,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            maxLines = 1,
            softWrap = false,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
        )
    }
}

/**
 * Transparent badge classifying recitation audio between authentic human chant recordings
 * and device synthetic text-to-speech fallback.
 */
@Composable
fun AudioSourceBadge(
    classification: AudioSourceClassification,
    modifier: Modifier = Modifier,
) {
    val (label, containerColor, contentColor) = when (classification) {
        AudioSourceClassification.AUTHENTIC_CHANT -> Triple(
            classification.displayLabel,
            MaterialTheme.colorScheme.tertiaryContainer,
            MaterialTheme.colorScheme.onTertiaryContainer,
        )
        AudioSourceClassification.SYNTHETIC_TTS -> Triple(
            classification.displayLabel,
            MaterialTheme.colorScheme.secondaryContainer,
            MaterialTheme.colorScheme.onSecondaryContainer,
        )
    }

    Surface(
        modifier = modifier.semantics(mergeDescendants = true) {},
        shape = RoundedCornerShape(50),
        color = containerColor,
        contentColor = contentColor,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            maxLines = 1,
            softWrap = false,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
        )
    }
}

/**
 * Provides a clean full-bleed ambient gradient + AMOLED backdrop container
 * for standalone screens, modal overlays, and deterministic screenshot previews.
 */
@Composable
fun GlassSourceBackdropContainer(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val themeConfig = LocalVedicThemeConfig.current
    val systemDark = isSystemInDarkTheme()
    val isDark = themeConfig.isDarkEffective(systemDark)
    val isAmoled = themeConfig.isAmoledEffective(systemDark)
    val baseBg = if (isAmoled) Color.Black else MaterialTheme.colorScheme.background
    val ambientBrush = if (isAmoled) {
        Brush.verticalGradient(colors = listOf(Color.Black, Color.Black))
    } else {
        Brush.verticalGradient(
            colors = listOf(
                MaterialTheme.colorScheme.background,
                MaterialTheme.colorScheme.surfaceContainerLowest,
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = if (isDark) 0.16f else 0.18f),
            ),
        )
    }

    Box(modifier = modifier.background(baseBg)) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(baseBg)
                .background(ambientBrush),
        )
        content()
    }
}
