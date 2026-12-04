package com.vedic.app.core.ui

import android.os.Build
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.lens
import com.kyant.backdrop.effects.vibrancy
import com.vedic.app.core.designsystem.LocalVedicEffectiveDesignStyle
import com.vedic.app.core.designsystem.LocalVedicHazeState
import com.vedic.app.core.designsystem.LocalVedicLayerBackdrop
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
    val backdrop = LocalVedicLayerBackdrop.current
    val hazeState = LocalVedicHazeState.current
    val borderColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
    val specularHighlight = Brush.verticalGradient(
        colors = listOf(
            Color.White.copy(alpha = 0.28f),
            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.22f),
        ),
    )

    val isRobolectricHost = remember {
        Build.FINGERPRINT.equals("robolectric", ignoreCase = true)
    }

    when {
        style == DesignStyle.LIQUID_GLASS && backdrop != null && !isRobolectricHost -> {
            val tint = containerColor.copy(alpha = 0.44f)
            Box(
                modifier = modifier
                    .clip(shape)
                    .drawBackdrop(
                        backdrop = backdrop,
                        shape = { shape },
                        effects = {
                            vibrancy()
                            blur(12.dp.toPx())
                            lens(14.dp.toPx(), 24.dp.toPx())
                        },
                        onDrawSurface = { drawRect(tint) },
                    )
                    .border(width = 0.85.dp, brush = specularHighlight, shape = shape)
                    .padding(contentPadding),
            ) {
                Column(content = content)
            }
        }
        style == DesignStyle.LIQUID_GLASS && isRobolectricHost -> {
            Surface(
                modifier = modifier
                    .clip(shape)
                    .border(width = 1.dp, brush = specularHighlight, shape = shape),
                shape = shape,
                color = containerColor.copy(alpha = 0.60f),
            ) {
                Column(
                    modifier = Modifier.padding(contentPadding),
                    content = content,
                )
            }
        }
        style == DesignStyle.FROSTED_GLASS && hazeState != null -> {
            val hazeStyle = remember(containerColor) {
                HazeBlurStyle {
                    blurRadius(22.dp)
                }
            }
            Surface(
                modifier = modifier
                    .clip(shape)
                    .hazeBlur(
                        input = HazeInput.Sources(hazeState),
                        style = hazeStyle,
                    ),
                shape = shape,
                color = containerColor.copy(alpha = 0.62f),
                border = BorderStroke(1.dp, borderColor),
            ) {
                Column(
                    modifier = Modifier.padding(contentPadding),
                    content = content,
                )
            }
        }
        else -> {
            ElevatedCard(
                modifier = modifier,
                shape = shape,
                colors = CardDefaults.elevatedCardColors(
                    containerColor = containerColor,
                    contentColor = MaterialTheme.colorScheme.onSurface,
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
    val backdrop = LocalVedicLayerBackdrop.current
    val hazeState = LocalVedicHazeState.current
    val ambientBrush = Brush.verticalGradient(
        colors = listOf(
            MaterialTheme.colorScheme.background,
            MaterialTheme.colorScheme.surfaceContainerLowest,
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.20f),
        ),
    )

    val isRobolectricHost = remember {
        Build.FINGERPRINT.equals("robolectric", ignoreCase = true)
    }

    val sourceModifier = modifier
        .background(MaterialTheme.colorScheme.background)
        .background(ambientBrush)
        .let { base -> if (backdrop != null && !isRobolectricHost) base.layerBackdrop(backdrop) else base }
        .let { base -> if (hazeState != null) base.hazeSource(hazeState) else base }

    Box(modifier = sourceModifier, content = content)
}
