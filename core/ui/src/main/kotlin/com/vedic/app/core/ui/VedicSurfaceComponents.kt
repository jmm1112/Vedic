package com.vedic.app.core.ui

import android.os.Build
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
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.contentColorFor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.lens
import com.kyant.backdrop.effects.vibrancy
import com.vedic.app.core.designsystem.LocalVedicAmbientBackdrop
import com.vedic.app.core.designsystem.LocalVedicAmbientHazeState
import com.vedic.app.core.designsystem.LocalVedicEffectiveDesignStyle
import com.vedic.app.core.designsystem.LocalVedicGlassPalette
import com.vedic.app.core.designsystem.LocalVedicRenderCapabilities
import com.vedic.app.core.designsystem.LocalVedicThemeConfig
import com.vedic.app.core.designsystem.VedicPalettes
import com.vedic.app.core.model.AudioSourceClassification
import com.vedic.app.core.model.DesignStyle
import com.vedic.app.core.model.ExplanationClassification
import dev.chrisbanes.haze.HazeInput
import dev.chrisbanes.haze.blur.HazeBlurStyle
import dev.chrisbanes.haze.blur.hazeBlur
import dev.chrisbanes.haze.hazeSource

/**
 * Design-engine-aware surface container that renders identically across Material 3 Expressive,
 * Liquid Glass (`backdrop`), and Frosted Glass (`haze`) without duplicating caller logic.
 *
 * Acyclic layer guarantee: cards read ONLY the sibling ambient background layer
 * ([LocalVedicAmbientBackdrop] / [LocalVedicAmbientHazeState]), never an ancestor backdrop
 * wrapping scrolling screen content, preventing RenderNode cycles and dark-mode contrast loss.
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
    val capabilities = LocalVedicRenderCapabilities.current
    val glassPalette = LocalVedicGlassPalette.current
    val ambientBackdrop = LocalVedicAmbientBackdrop.current
    val ambientHazeState = LocalVedicAmbientHazeState.current
    val themeConfig = LocalVedicThemeConfig.current
    val systemDark = isSystemInDarkTheme()
    val isDark = themeConfig.isDarkEffective(systemDark)
    val isAmoled = themeConfig.isAmoledEffective(systemDark)

    val defaultCardContainer = MaterialTheme.colorScheme.surfaceContainer
    val isCustomTint = containerColor != defaultCardContainer
    val resolvedGlassContainer = if (isCustomTint) {
        containerColor.copy(alpha = if (style == DesignStyle.MATERIAL_EXPRESSIVE) 1f else 0.84f)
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

    val isRobolectricHost = remember {
        Build.FINGERPRINT.contains("robolectric", ignoreCase = true)
    }
    val supportsCornerLens = shape is CornerBasedShape && capabilities.supportsLiquidGlass

    when {
        style == DesignStyle.LIQUID_GLASS && ambientBackdrop != null && !isRobolectricHost && capabilities.supportsLiquidGlass -> {
            Box(
                modifier = modifier
                    .clip(shape)
                    .drawBackdrop(
                        backdrop = ambientBackdrop,
                        shape = { shape },
                        effects = {
                            vibrancy()
                            blur(10.dp.toPx())
                            if (supportsCornerLens) {
                                lens(12.dp.toPx(), 18.dp.toPx())
                            }
                        },
                        onDrawSurface = { drawRect(resolvedGlassContainer) },
                    )
                    .border(width = 0.9.dp, brush = specularHighlight, shape = shape)
                    .padding(contentPadding),
            ) {
                CompositionLocalProvider(LocalContentColor provides resolvedContentColor) {
                    Column(modifier = Modifier.fillMaxWidth(), content = content)
                }
            }
        }
        style == DesignStyle.LIQUID_GLASS -> {
            Surface(
                modifier = modifier
                    .clip(shape)
                    .border(width = 1.dp, brush = specularHighlight, shape = shape),
                shape = shape,
                color = resolvedGlassContainer,
                contentColor = resolvedContentColor,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(contentPadding),
                    content = content,
                )
            }
        }
        style == DesignStyle.FROSTED_GLASS && ambientHazeState != null && !isRobolectricHost && capabilities.supportsFrostedGlass -> {
            val hazeStyle = remember(resolvedGlassContainer) {
                HazeBlurStyle {
                    blurRadius(20.dp)
                    backgroundColor(resolvedGlassContainer)
                }
            }
            Surface(
                modifier = modifier
                    .clip(shape)
                    .hazeBlur(
                        input = HazeInput.Sources(ambientHazeState),
                        style = hazeStyle,
                    )
                    .border(width = 0.9.dp, brush = specularHighlight, shape = shape),
                shape = shape,
                color = resolvedGlassContainer,
                contentColor = resolvedContentColor,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(contentPadding),
                    content = content,
                )
            }
        }
        style == DesignStyle.FROSTED_GLASS -> {
            Surface(
                modifier = modifier
                    .clip(shape)
                    .border(width = 0.9.dp, brush = specularHighlight, shape = shape),
                shape = shape,
                color = resolvedGlassContainer,
                contentColor = resolvedContentColor,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(contentPadding),
                    content = content,
                )
            }
        }
        else -> {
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
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
        )
    }
}

/**
 * Provides a clean full-bleed ambient gradient + Liquid Glass / Frosted Glass backdrop source
 * for standalone screens, modal overlays, and deterministic screenshot previews.
 */
@Composable
fun GlassSourceBackdropContainer(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val ambientBackdrop = LocalVedicAmbientBackdrop.current
    val ambientHazeState = LocalVedicAmbientHazeState.current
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

    val isRobolectricHost = remember {
        Build.FINGERPRINT.contains("robolectric", ignoreCase = true)
    }

    Box(modifier = modifier.background(baseBg)) {
        val bgModifier = Modifier
            .matchParentSize()
            .background(baseBg)
            .background(ambientBrush)
            .let { base ->
                if (!isRobolectricHost && ambientBackdrop != null) base.layerBackdrop(ambientBackdrop) else base
            }
            .let { base ->
                if (!isRobolectricHost && ambientHazeState != null) base.hazeSource(ambientHazeState) else base
            }
        Box(modifier = bgModifier)
        content()
    }
}
