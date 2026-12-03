package com.vedic.app.core.ui

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.lens
import com.kyant.backdrop.effects.vibrancy
import com.vedic.app.core.designsystem.LocalVedicEffectiveDesignStyle
import com.vedic.app.core.designsystem.LocalVedicHazeState
import com.vedic.app.core.designsystem.LocalVedicLayerBackdrop
import com.vedic.app.core.model.DesignStyle
import com.vedic.app.core.model.ExplanationClassification
import dev.chrisbanes.haze.HazeInput
import dev.chrisbanes.haze.blur.HazeBlurStyle
import dev.chrisbanes.haze.blur.hazeBlur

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

    when {
        style == DesignStyle.LIQUID_GLASS && backdrop != null -> {
            val tint = containerColor.copy(alpha = 0.48f)
            Box(
                modifier = modifier
                    .clip(shape)
                    .drawBackdrop(
                        backdrop = backdrop,
                        shape = { shape },
                        effects = {
                            vibrancy()
                            blur(10.dp.toPx())
                            lens(12.dp.toPx(), 20.dp.toPx())
                        },
                        onDrawSurface = { drawRect(tint) },
                    )
                    .padding(contentPadding),
            ) {
                Column(content = content)
            }
        }
        style == DesignStyle.FROSTED_GLASS && hazeState != null -> {
            val hazeStyle = remember(containerColor) {
                HazeBlurStyle {
                    blurRadius(20.dp)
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

@Composable
fun GlassSourceBackdropContainer(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    Box(modifier = modifier, content = content)
}
