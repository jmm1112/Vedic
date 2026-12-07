package com.vedic.app.core.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import com.vedic.app.core.designsystem.LocalVedicThemeConfig
import com.vedic.app.core.model.DecorativeMandalaStyle
import com.vedic.app.core.model.DesignStyle
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/**
 * Reusable lightweight Odia-inspired sacred geometry & mandala Canvas background.
 *
 * When [style] is `null` (the default across all screens), automatically reflects the user's
 * selected [DecorativeMandalaStyle] in Settings → Appearance. Adapts automatically to Light,
 * Dark, AMOLED Dark, Material 3 Expressive, Liquid Glass, Frosted Glass, Reduced Transparency,
 * and the global decorative motif toggle so text legibility and WCAG AA contrast remain pristine.
 */
@Composable
fun OdiaMandalaBackground(
    modifier: Modifier = Modifier,
    style: DecorativeMandalaStyle? = null,
    tint: Color = MaterialTheme.colorScheme.primary,
    secondaryTint: Color = MaterialTheme.colorScheme.tertiary,
    intensity: Float = 1f,
    centerOffsetFraction: Offset = Offset(0.86f, 0.24f),
) {
    val themeConfig = LocalVedicThemeConfig.current
    if (!themeConfig.decorativeMandalaEnabled) return

    val resolvedStyle = style ?: themeConfig.decorativeMandalaStyle
    val systemDark = isSystemInDarkTheme()
    val isDark = themeConfig.isDarkEffective(systemDark)
    val isAmoled = themeConfig.isAmoledEffective(systemDark)

    val baseAlpha = when {
        themeConfig.reduceTransparency -> 0.045f
        isAmoled -> 0.09f
        themeConfig.designStyle == DesignStyle.LIQUID_GLASS || themeConfig.designStyle == DesignStyle.FROSTED_GLASS -> {
            if (isDark) 0.105f else 0.082f
        }
        isDark -> 0.105f
        else -> 0.085f
    } * intensity.coerceIn(0.3f, 1.5f)

    Canvas(modifier = modifier.fillMaxSize()) {
        if (size.minDimension <= 0f) return@Canvas
        val center = Offset(
            x = size.width * centerOffsetFraction.x,
            y = size.height * centerOffsetFraction.y,
        )
        val radius = min(size.width, size.height) * 0.66f
        val strokePrimary = tint.copy(alpha = baseAlpha)
        val strokeSecondary = secondaryTint.copy(alpha = baseAlpha * 0.88f)
        val strokeSoft = tint.copy(alpha = baseAlpha * 0.45f)
        val strokeWidth = (size.minDimension * 0.0042f).coerceIn(1f, 2.0f)

        when (resolvedStyle) {
            DecorativeMandalaStyle.ODIA_JHOTI -> drawOdiaJhoti(center, radius, strokePrimary, strokeSecondary, strokeSoft, strokeWidth)
            DecorativeMandalaStyle.LOTUS_MANDALA -> drawLotusMandala(center, radius, strokePrimary, strokeSecondary, strokeSoft, strokeWidth)
            DecorativeMandalaStyle.MINIMAL_SACRED_GEOMETRY -> drawMinimalSacredGeometry(center, radius, strokePrimary, strokeSecondary, strokeSoft, strokeWidth)
            DecorativeMandalaStyle.TEMPLE_GEOMETRY -> drawTempleGeometry(center, radius, strokePrimary, strokeSecondary, strokeSoft, strokeWidth)
            DecorativeMandalaStyle.MANUSCRIPT_BORDER -> drawManuscriptBorder(strokePrimary, strokeSecondary, strokeSoft, strokeWidth)
            DecorativeMandalaStyle.OM_HALO -> drawOmHalo(center, radius, strokePrimary, strokeSecondary, strokeSoft, strokeWidth)
        }
    }
}

private fun DrawScope.drawOdiaJhoti(
    center: Offset,
    radius: Float,
    primary: Color,
    secondary: Color,
    soft: Color,
    strokeWidth: Float,
) {
    val stroke = Stroke(width = strokeWidth, cap = StrokeCap.Round)
    val fineStroke = Stroke(width = strokeWidth * 0.68f, cap = StrokeCap.Round)

    // Soft radial aura behind the Jhoti chita center
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(soft, Color.Transparent),
            center = center,
            radius = radius * 1.05f,
        ),
        radius = radius * 1.05f,
        center = center,
    )

    // Concentric Jhoti rings (outer chita ring, lotus collar, inner bindu collar)
    drawCircle(color = soft, radius = radius * 1.02f, center = center, style = fineStroke)
    drawCircle(color = primary, radius = radius * 0.94f, center = center, style = fineStroke)
    drawCircle(color = secondary, radius = radius * 0.78f, center = center, style = stroke)
    drawCircle(color = primary, radius = radius * 0.42f, center = center, style = stroke)
    drawCircle(color = secondary, radius = radius * 0.22f, center = center, style = fineStroke)
    drawCircle(color = primary, radius = radius * 0.08f, center = center)

    // 12 Traditional Odia Jhoti Chita double-contoured lotus petals + flanking bindu dots
    val petalCount = 12
    for (i in 0 until petalCount) {
        val angleDeg = i * (360f / petalCount)
        rotate(degrees = angleDeg, pivot = center) {
            val outerPetal = Path().apply {
                moveTo(center.x, center.y - radius * 0.23f)
                cubicTo(
                    center.x + radius * 0.17f,
                    center.y - radius * 0.44f,
                    center.x + radius * 0.13f,
                    center.y - radius * 0.69f,
                    center.x,
                    center.y - radius * 0.77f,
                )
                cubicTo(
                    center.x - radius * 0.13f,
                    center.y - radius * 0.69f,
                    center.x - radius * 0.17f,
                    center.y - radius * 0.44f,
                    center.x,
                    center.y - radius * 0.23f,
                )
                close()
            }
            drawPath(path = outerPetal, color = primary, style = stroke)

            // Inner chita echo contour
            val innerPetal = Path().apply {
                moveTo(center.x, center.y - radius * 0.30f)
                cubicTo(
                    center.x + radius * 0.09f,
                    center.y - radius * 0.46f,
                    center.x + radius * 0.07f,
                    center.y - radius * 0.61f,
                    center.x,
                    center.y - radius * 0.68f,
                )
                cubicTo(
                    center.x - radius * 0.07f,
                    center.y - radius * 0.61f,
                    center.x - radius * 0.09f,
                    center.y - radius * 0.46f,
                    center.x,
                    center.y - radius * 0.30f,
                )
                close()
            }
            drawPath(path = innerPetal, color = secondary, style = fineStroke)

            // Triple Jhoti rice-paste dot cluster (chita bindu) along outer arc
            val tipDotY = center.y - radius * 0.86f
            drawCircle(color = primary, radius = strokeWidth * 2.0f, center = Offset(center.x, tipDotY))
            drawCircle(color = secondary, radius = strokeWidth * 1.2f, center = Offset(center.x - radius * 0.065f, tipDotY + radius * 0.02f))
            drawCircle(color = secondary, radius = strokeWidth * 1.2f, center = Offset(center.x + radius * 0.065f, tipDotY + radius * 0.02f))
        }
    }
}

private fun DrawScope.drawLotusMandala(
    center: Offset,
    radius: Float,
    primary: Color,
    secondary: Color,
    soft: Color,
    strokeWidth: Float,
) {
    val stroke = Stroke(width = strokeWidth, cap = StrokeCap.Round)
    val fineStroke = Stroke(width = strokeWidth * 0.65f, cap = StrokeCap.Round)

    drawCircle(color = soft, radius = radius * 0.98f, center = center, style = fineStroke)
    drawCircle(color = primary, radius = radius * 0.92f, center = center, style = stroke)
    drawCircle(color = secondary, radius = radius * 0.60f, center = center, style = fineStroke)
    drawCircle(color = primary, radius = radius * 0.14f, center = center, style = stroke)

    val outerPetals = 16
    for (i in 0 until outerPetals) {
        rotate(degrees = i * (360f / outerPetals), pivot = center) {
            val p = Path().apply {
                moveTo(center.x, center.y - radius * 0.38f)
                cubicTo(
                    center.x + radius * 0.13f,
                    center.y - radius * 0.58f,
                    center.x + radius * 0.11f,
                    center.y - radius * 0.78f,
                    center.x,
                    center.y - radius * 0.90f,
                )
                cubicTo(
                    center.x - radius * 0.11f,
                    center.y - radius * 0.78f,
                    center.x - radius * 0.13f,
                    center.y - radius * 0.58f,
                    center.x,
                    center.y - radius * 0.38f,
                )
            }
            drawPath(p, color = if (i % 2 == 0) primary else secondary, style = stroke)
            // Delicate central lotus vein
            drawLine(
                color = soft,
                start = Offset(center.x, center.y - radius * 0.44f),
                end = Offset(center.x, center.y - radius * 0.80f),
                strokeWidth = strokeWidth * 0.55f,
            )
        }
    }

    val innerPetals = 8
    for (i in 0 until innerPetals) {
        rotate(degrees = i * (360f / innerPetals) + 22.5f, pivot = center) {
            val p = Path().apply {
                moveTo(center.x, center.y - radius * 0.14f)
                quadraticTo(
                    center.x + radius * 0.15f,
                    center.y - radius * 0.36f,
                    center.x,
                    center.y - radius * 0.57f,
                )
                quadraticTo(
                    center.x - radius * 0.15f,
                    center.y - radius * 0.36f,
                    center.x,
                    center.y - radius * 0.14f,
                )
            }
            drawPath(p, color = primary, style = stroke)
            drawCircle(color = secondary, radius = strokeWidth * 1.4f, center = Offset(center.x, center.y - radius * 0.65f))
        }
    }
}

private fun DrawScope.drawMinimalSacredGeometry(
    center: Offset,
    radius: Float,
    primary: Color,
    secondary: Color,
    soft: Color,
    strokeWidth: Float,
) {
    val stroke = Stroke(width = strokeWidth)
    val fineStroke = Stroke(width = strokeWidth * 0.65f)
    listOf(0.96f, 0.76f, 0.54f, 0.32f, 0.12f).forEachIndexed { idx, factor ->
        drawCircle(
            color = when {
                idx == 0 -> soft
                idx % 2 == 1 -> primary
                else -> secondary
            },
            radius = radius * factor,
            center = center,
            style = if (idx == 0 || idx == 3) fineStroke else stroke,
        )
    }
    // Inscribed sacred octagon & 8 radial meditation axes
    for (i in 0 until 8) {
        val rad = i * PI / 4.0
        val nextRad = (i + 1) * PI / 4.0
        val innerPt = Offset(
            center.x + (radius * 0.32f * cos(rad)).toFloat(),
            center.y + (radius * 0.32f * sin(rad)).toFloat(),
        )
        val outerPt = Offset(
            center.x + (radius * 0.96f * cos(rad)).toFloat(),
            center.y + (radius * 0.96f * sin(rad)).toFloat(),
        )
        val chordA = Offset(
            center.x + (radius * 0.76f * cos(rad)).toFloat(),
            center.y + (radius * 0.76f * sin(rad)).toFloat(),
        )
        val chordB = Offset(
            center.x + (radius * 0.76f * cos(nextRad)).toFloat(),
            center.y + (radius * 0.76f * sin(nextRad)).toFloat(),
        )
        drawLine(color = soft, start = innerPt, end = outerPt, strokeWidth = strokeWidth * 0.7f)
        drawLine(color = secondary, start = chordA, end = chordB, strokeWidth = strokeWidth * 0.75f)
        drawCircle(color = primary, radius = strokeWidth * 1.5f, center = chordA)
    }
}

private fun DrawScope.drawTempleGeometry(
    center: Offset,
    radius: Float,
    primary: Color,
    secondary: Color,
    soft: Color,
    strokeWidth: Float,
) {
    val stroke = Stroke(width = strokeWidth)
    val fineStroke = Stroke(width = strokeWidth * 0.65f)

    // Stepped Kalinga Rekha-Deula yantra squares (bhupura & gateway symmetry)
    listOf(0f, 15f, 30f, 45f, 60f, 75f).forEachIndexed { idx, deg ->
        val side = radius * (1.30f - idx * 0.11f)
        rotate(degrees = deg, pivot = center) {
            drawRect(
                color = if (idx % 2 == 0) primary else secondary,
                topLeft = Offset(center.x - side / 2f, center.y - side / 2f),
                size = Size(side, side),
                style = if (idx >= 4) fineStroke else stroke,
            )
        }
    }
    drawCircle(color = primary, radius = radius * 0.32f, center = center, style = stroke)
    drawCircle(color = soft, radius = radius * 0.22f, center = center, style = fineStroke)
    drawCircle(color = secondary, radius = strokeWidth * 2.2f, center = center)
}

private fun DrawScope.drawManuscriptBorder(
    primary: Color,
    secondary: Color,
    soft: Color,
    strokeWidth: Float,
) {
    val stroke = Stroke(width = strokeWidth)
    val fineStroke = Stroke(width = strokeWidth * 0.65f)
    val outerInset = (size.minDimension * 0.036f).coerceIn(7f, 15f)
    val innerInset = outerInset + (size.minDimension * 0.022f).coerceIn(4f, 9f)

    // Double palm-leaf (Talapatra Pothi) ruling frame
    drawRect(
        color = primary,
        topLeft = Offset(outerInset, outerInset),
        size = Size((size.width - outerInset * 2).coerceAtLeast(0f), (size.height - outerInset * 2).coerceAtLeast(0f)),
        style = stroke,
    )
    drawRect(
        color = soft,
        topLeft = Offset(innerInset, innerInset),
        size = Size((size.width - innerInset * 2).coerceAtLeast(0f), (size.height - innerInset * 2).coerceAtLeast(0f)),
        style = fineStroke,
    )

    // Four Odishan pothi corner rosettes + center binding medallion accent
    val cornerRadius = (size.minDimension * 0.085f).coerceIn(12f, 28f)
    val corners = listOf(
        Offset(outerInset, outerInset),
        Offset(size.width - outerInset, outerInset),
        Offset(outerInset, size.height - outerInset),
        Offset(size.width - outerInset, size.height - outerInset),
    )
    corners.forEach { corner ->
        drawCircle(color = secondary, radius = cornerRadius, center = corner, style = fineStroke)
        drawCircle(color = primary, radius = cornerRadius * 0.55f, center = corner, style = stroke)
        drawCircle(color = secondary, radius = strokeWidth * 1.8f, center = corner)
    }
}

private fun DrawScope.drawOmHalo(
    center: Offset,
    radius: Float,
    primary: Color,
    secondary: Color,
    soft: Color,
    strokeWidth: Float,
) {
    val stroke = Stroke(width = strokeWidth, cap = StrokeCap.Round)
    val fineStroke = Stroke(width = strokeWidth * 0.68f, cap = StrokeCap.Round)

    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(primary.copy(alpha = primary.alpha * 0.65f), Color.Transparent),
            center = center,
            radius = radius * 1.02f,
        ),
        radius = radius * 1.02f,
        center = center,
    )
    drawCircle(color = primary, radius = radius * 0.92f, center = center, style = stroke)
    drawCircle(color = secondary, radius = radius * 0.66f, center = center, style = stroke)
    drawCircle(color = soft, radius = radius * 0.42f, center = center, style = fineStroke)

    // Konark-inspired 24-spoke sun radiance
    for (i in 0 until 24) {
        val rad = i * PI / 12.0
        val isMajor = i % 3 == 0
        val inner = radius * if (isMajor) 0.42f else 0.70f
        val outer = radius * if (isMajor) 0.99f else 0.86f
        val endPt = Offset(center.x + (outer * cos(rad)).toFloat(), center.y + (outer * sin(rad)).toFloat())
        drawLine(
            color = if (isMajor) primary else secondary,
            start = Offset(center.x + (inner * cos(rad)).toFloat(), center.y + (inner * sin(rad)).toFloat()),
            end = endPt,
            strokeWidth = strokeWidth * if (isMajor) 0.95f else 0.6f,
        )
        if (isMajor) {
            drawCircle(color = primary, radius = strokeWidth * 1.8f, center = endPt)
        }
    }
}
