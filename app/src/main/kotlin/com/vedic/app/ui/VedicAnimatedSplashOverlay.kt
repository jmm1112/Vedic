package com.vedic.app.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.SelfImprovement
import androidx.compose.material.icons.outlined.Spa
import androidx.compose.material.icons.outlined.Translate
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vedic.app.core.model.AnimationIntensity
import com.vedic.app.core.ui.VedicDynamicAppLogo
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private data class SplashOrbitBadge(
    val icon: ImageVector,
    val contentDescription: String,
    val baseAngleDeg: Float,
    val containerSelector: (androidx.compose.material3.ColorScheme) -> Color,
    val contentSelector: (androidx.compose.material3.ColorScheme) -> Color,
    val cornerRadiusDp: Int,
)

/**
 * Theme-aware (Light / Dark / AMOLED) animated cold-start splash overlay inspired by
 * Google AI Edge Gallery: all sacred feature icons bloom outward in a spring-animated orbital
 * constellation around the live [VedicDynamicAppLogo], paired with a gentle mandala aura and
 * wordmark reveal before smoothly cross-fading into the loaded app.
 */
@Composable
fun VedicAnimatedSplashOverlay(
    visible: Boolean,
    animationIntensity: AnimationIntensity,
    onFinished: () -> Unit,
    modifier: Modifier = Modifier,
) {
    LaunchedEffect(visible, animationIntensity) {
        if (visible && animationIntensity == AnimationIntensity.REDUCED) {
            onFinished()
        }
    }

    if (animationIntensity == AnimationIntensity.REDUCED) return

    val cs = MaterialTheme.colorScheme
    val badges = remember {
        listOf(
            SplashOrbitBadge(
                icon = Icons.AutoMirrored.Outlined.MenuBook,
                contentDescription = "Sacred Library",
                baseAngleDeg = -90f,
                containerSelector = { it.primaryContainer },
                contentSelector = { it.onPrimaryContainer },
                cornerRadiusDp = 16,
            ),
            SplashOrbitBadge(
                icon = Icons.Outlined.AutoAwesome,
                contentDescription = "Vedic AI",
                baseAngleDeg = -30f,
                containerSelector = { it.tertiaryContainer },
                contentSelector = { it.onTertiaryContainer },
                cornerRadiusDp = 24,
            ),
            SplashOrbitBadge(
                icon = Icons.Outlined.Translate,
                contentDescription = "Sanskrit & Scripts",
                baseAngleDeg = 30f,
                containerSelector = { it.secondaryContainer },
                contentSelector = { it.onSecondaryContainer },
                cornerRadiusDp = 14,
            ),
            SplashOrbitBadge(
                icon = Icons.Outlined.SelfImprovement,
                contentDescription = "Contemplation",
                baseAngleDeg = 90f,
                containerSelector = { it.primaryContainer },
                contentSelector = { it.onPrimaryContainer },
                cornerRadiusDp = 24,
            ),
            SplashOrbitBadge(
                icon = Icons.Outlined.EditNote,
                contentDescription = "Knowledge Hub",
                baseAngleDeg = 150f,
                containerSelector = { it.tertiaryContainer },
                contentSelector = { it.onTertiaryContainer },
                cornerRadiusDp = 16,
            ),
            SplashOrbitBadge(
                icon = Icons.Outlined.Spa,
                contentDescription = "Daily Study",
                baseAngleDeg = 210f,
                containerSelector = { it.secondaryContainer },
                contentSelector = { it.onSecondaryContainer },
                cornerRadiusDp = 22,
            ),
        )
    }

    val centerLogoScale = remember { Animatable(0.42f) }
    val centerLogoAlpha = remember { Animatable(0f) }
    val orbitSpinDeg = remember { Animatable(-24f) }
    val ringScale = remember { Animatable(0.55f) }
    val ringAlpha = remember { Animatable(0f) }
    val textAlpha = remember { Animatable(0f) }
    val textOffsetY = remember { Animatable(24f) }
    val iconProgresses = remember { List(badges.size) { Animatable(0f) } }

    LaunchedEffect(visible) {
        if (!visible) return@LaunchedEffect
        val isSubtle = animationIntensity == AnimationIntensity.SUBTLE

        // Central dynamic logo expressive spring reveal
        launch {
            centerLogoAlpha.animateTo(1f, tween(durationMillis = 240, easing = FastOutSlowInEasing))
        }
        launch {
            centerLogoScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = if (isSubtle) Spring.DampingRatioNoBouncy else Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMediumLow,
                ),
            )
        }

        // Sacred halo ring bloom
        launch {
            ringAlpha.animateTo(1f, tween(durationMillis = 420))
        }
        launch {
            ringScale.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 680, easing = FastOutSlowInEasing),
            )
        }

        // Gentle constellation orbital rotation
        launch {
            orbitSpinDeg.animateTo(
                targetValue = if (isSubtle) 0f else 18f,
                animationSpec = tween(durationMillis = 1050, easing = LinearEasing),
            )
        }

        // Staggered spring bloom of all 6 orbiting icons
        iconProgresses.forEachIndexed { idx, anim ->
            launch {
                delay(70L + idx * 55L)
                anim.animateTo(
                    targetValue = 1f,
                    animationSpec = spring(
                        dampingRatio = if (isSubtle) 0.85f else 0.58f,
                        stiffness = Spring.StiffnessLow,
                    ),
                )
            }
        }

        // Wordmark fade & slide up
        launch {
            delay(220L)
            launch { textAlpha.animateTo(1f, tween(durationMillis = 360, easing = FastOutSlowInEasing)) }
            launch { textOffsetY.animateTo(0f, tween(durationMillis = 400, easing = FastOutSlowInEasing)) }
        }

        delay(if (isSubtle) 820L else 1120L)
        onFinished()
    }

    AnimatedVisibility(
        visible = visible,
        exit = fadeOut(animationSpec = tween(durationMillis = 340, easing = FastOutSlowInEasing)) +
            scaleOut(targetScale = 1.04f, animationSpec = tween(durationMillis = 340)),
        modifier = modifier
            .fillMaxSize()
            .testTag("vedic_animated_splash_overlay"),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            cs.primaryContainer.copy(alpha = 0.24f),
                            cs.background,
                            cs.background,
                        ),
                    ),
                ),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.padding(horizontal = 24.dp),
            ) {
                Box(
                    modifier = Modifier.size(260.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    // Subtle sacred concentric rings
                    Canvas(
                        modifier = Modifier
                            .fillMaxSize()
                            .scale(ringScale.value)
                            .alpha(ringAlpha.value),
                    ) {
                        val center = Offset(size.width / 2f, size.height / 2f)
                        val outerRadius = size.minDimension * 0.44f
                        val innerRadius = size.minDimension * 0.30f
                        drawCircle(
                            color = cs.primary.copy(alpha = 0.14f),
                            radius = outerRadius,
                            center = center,
                            style = Stroke(width = 1.5.dp.toPx()),
                        )
                        drawCircle(
                            color = cs.tertiary.copy(alpha = 0.12f),
                            radius = innerRadius,
                            center = center,
                            style = Stroke(width = 1.dp.toPx()),
                        )
                    }

                    // 6 blooming animated orbital icon badges
                    val orbitRadiusDp = 96.dp
                    badges.forEachIndexed { idx, badge ->
                        val p = iconProgresses[idx].value
                        val clampedAlpha = p.coerceIn(0f, 1f)
                        val angleRad = ((badge.baseAngleDeg + orbitSpinDeg.value) * PI / 180.0)
                        val radiusFactor = p
                        val offsetX = (cos(angleRad) * orbitRadiusDp.value * radiusFactor)
                        val offsetY = (sin(angleRad) * orbitRadiusDp.value * radiusFactor)
                        val iconSpin = (1f - p) * -28f

                        Surface(
                            shape = RoundedCornerShape(badge.cornerRadiusDp.dp),
                            color = badge.containerSelector(cs),
                            border = BorderStroke(
                                width = 1.dp,
                                color = badge.contentSelector(cs).copy(alpha = 0.16f),
                            ),
                            tonalElevation = 4.dp,
                            shadowElevation = 3.dp,
                            modifier = Modifier
                                .offset {
                                    IntOffset(
                                        x = (offsetX * density).roundToInt(),
                                        y = (offsetY * density).roundToInt(),
                                    )
                                }
                                .size(44.dp)
                                .scale(0.35f + 0.65f * p.coerceAtLeast(0f))
                                .rotate(iconSpin)
                                .alpha(clampedAlpha),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = badge.icon,
                                    contentDescription = badge.contentDescription,
                                    tint = badge.contentSelector(cs),
                                    modifier = Modifier.size(22.dp),
                                )
                            }
                        }
                    }

                    // Soft luminous center aura
                    Box(
                        modifier = Modifier
                            .size(116.dp)
                            .scale(centerLogoScale.value)
                            .alpha(centerLogoAlpha.value * 0.25f)
                            .background(
                                Brush.radialGradient(
                                    colors = listOf(cs.primary, Color.Transparent),
                                ),
                                shape = CircleShape,
                            ),
                    )

                    // Central live dynamic app icon
                    VedicDynamicAppLogo(
                        size = 86.dp,
                        shape = RoundedCornerShape(26.dp),
                        borderColor = cs.primary.copy(alpha = 0.35f),
                        borderWidth = 1.5.dp,
                        contentDescription = "Vedic",
                        modifier = Modifier
                            .scale(centerLogoScale.value)
                            .alpha(centerLogoAlpha.value),
                    )
                }

                Spacer(Modifier.height(16.dp))

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier
                        .alpha(textAlpha.value)
                        .offset { IntOffset(0, (textOffsetY.value * density).roundToInt()) },
                ) {
                    Text(
                        text = "VEDIC",
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontFamily = FontFamily.Serif,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 4.sp,
                        ),
                        color = cs.onBackground,
                    )
                    Text(
                        text = "Ancient Wisdom · Modern Understanding",
                        style = MaterialTheme.typography.labelMedium,
                        color = cs.onSurfaceVariant,
                    )
                }
            }
        }
    }
}
