package com.vedic.app.core.ui

import android.os.Build
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.lens
import com.kyant.backdrop.effects.vibrancy
import com.vedic.app.core.designsystem.LocalVedicEffectiveDesignStyle
import com.vedic.app.core.designsystem.LocalVedicGlassPalette
import com.vedic.app.core.designsystem.LocalVedicHazeState
import com.vedic.app.core.designsystem.LocalVedicLayerBackdrop
import com.vedic.app.core.designsystem.LocalVedicRenderCapabilities
import com.vedic.app.core.designsystem.LocalVedicThemeConfig
import com.vedic.app.core.designsystem.VedicPalettes
import com.vedic.app.core.model.AnimationIntensity
import com.vedic.app.core.model.DesignStyle
import com.vedic.app.core.model.NavigationBarStyle
import dev.chrisbanes.haze.HazeInput
import dev.chrisbanes.haze.blur.HazeBlurStyle
import dev.chrisbanes.haze.blur.hazeBlur
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlinx.coroutines.launch

@Immutable
data class VedicNavItem(
    val id: String,
    val label: String,
    val icon: ImageVector,
    val selectedIcon: ImageVector = icon,
)

/**
 * Coordinates scroll-to-hide/shrink behavior for both Modern and Classic navigation bars
 * across all 5 top-level screens (Home, Library, Study, Notes, Vedic AI) with smooth
 * post-fling snapping so the bar never stops awkwardly halfway hidden.
 */
@Stable
class VedicNavigationScrollState(
    initialHiddenFraction: Float = 0f,
) {
    var hiddenFraction by mutableFloatStateOf(initialHiddenFraction.coerceIn(0f, 1f))
        private set

    val visibleFraction: Float
        get() = (1f - hiddenFraction).coerceIn(0f, 1f)

    val isHidden: Boolean
        get() = hiddenFraction >= 0.85f

    var enabled by mutableStateOf(true)

    fun reveal() {
        hiddenFraction = 0f
    }

    fun hide() {
        if (enabled) hiddenFraction = 1f
    }

    val nestedScrollConnection = object : NestedScrollConnection {
        override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
            if (!enabled) {
                if (hiddenFraction != 0f) hiddenFraction = 0f
                return Offset.Zero
            }
            val dy = available.y
            // Scrolling down (dy < 0) hides the bar; scrolling up (dy > 0) reveals it slightly faster for instant reachability.
            val thresholdPx = if (dy > 0f) 130f else 175f
            if (abs(dy) > 0.5f) {
                hiddenFraction = (hiddenFraction - dy / thresholdPx).coerceIn(0f, 1f)
            }
            return Offset.Zero
        }

        override suspend fun onPostFling(consumed: Velocity, available: Velocity): Velocity {
            if (!enabled) {
                if (hiddenFraction != 0f) hiddenFraction = 0f
                return Velocity.Zero
            }
            hiddenFraction = when {
                consumed.y < -350f -> 1f
                consumed.y > 350f -> 0f
                hiddenFraction >= 0.45f -> 1f
                else -> 0f
            }
            return Velocity.Zero
        }
    }
}

val LocalVedicNavigationScrollState = staticCompositionLocalOf<VedicNavigationScrollState?> { null }

@Composable
fun rememberVedicNavigationScrollState(enabled: Boolean = true): VedicNavigationScrollState {
    val state = remember { VedicNavigationScrollState() }
    state.enabled = enabled
    LaunchedEffect(enabled) {
        if (!enabled) state.reveal()
    }
    return state
}

/**
 * Unified top-level bottom navigation component supporting all 6 combinations of:
 * - Design Engine ([DesignStyle.MATERIAL_EXPRESSIVE] Vedic Silk, [DesignStyle.LIQUID_GLASS] Aether Prism, [DesignStyle.FROSTED_GLASS] Himalayan Mist)
 * - Navigation Bar Style ([NavigationBarStyle.CLASSIC], [NavigationBarStyle.MODERN])
 */
@Composable
fun VedicFloatingGlassBottomBar(
    items: List<VedicNavItem>,
    selectedId: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
    navBarStyle: NavigationBarStyle? = null,
    selectedLabelBesideIcon: Boolean? = null,
    hideFraction: Float = 0f,
) {
    val themeConfig = LocalVedicThemeConfig.current
    val resolvedNavBarStyle = navBarStyle ?: themeConfig.navigationBarStyle
    val resolvedLabelBeside = selectedLabelBesideIcon ?: themeConfig.navBarSelectedLabelBesideIcon

    when (resolvedNavBarStyle) {
        NavigationBarStyle.CLASSIC -> VedicClassicBottomNavigationBar(
            items = items,
            selectedId = selectedId,
            onSelect = onSelect,
            hideFraction = hideFraction,
            modifier = modifier,
        )
        NavigationBarStyle.MODERN -> VedicModernFloatingPillBar(
            items = items,
            selectedId = selectedId,
            onSelect = onSelect,
            selectedLabelBesideIcon = resolvedLabelBeside,
            hideFraction = hideFraction,
            modifier = modifier,
        )
    }
}

@Composable
private fun VedicClassicBottomNavigationBar(
    items: List<VedicNavItem>,
    selectedId: String,
    onSelect: (String) -> Unit,
    hideFraction: Float = 0f,
    modifier: Modifier = Modifier,
) {
    val style = LocalVedicEffectiveDesignStyle.current
    val glassPalette = LocalVedicGlassPalette.current
    val backdrop = LocalVedicLayerBackdrop.current
    val hazeState = LocalVedicHazeState.current
    val capabilities = LocalVedicRenderCapabilities.current
    val themeConfig = LocalVedicThemeConfig.current
    val isDark = themeConfig.isDarkEffective(isSystemInDarkTheme())
    val isAmoled = themeConfig.isAmoledEffective(isSystemInDarkTheme())
    val haptics = LocalHapticFeedback.current
    val density = LocalDensity.current
    val isRobolectricHost = remember { Build.FINGERPRINT.contains("robolectric", ignoreCase = true) }

    val animatedHide by animateFloatAsState(
        targetValue = hideFraction.coerceIn(0f, 1f),
        animationSpec = spring(dampingRatio = 0.88f, stiffness = 460f),
        label = "classicBarHide",
    )
    val hideModifier = if (animatedHide > 0.001f) {
        Modifier.graphicsLayer {
            translationY = animatedHide * with(density) { 116.dp.toPx() }
            alpha = (1f - animatedHide * 1.15f).coerceIn(0f, 1f)
        }
    } else {
        Modifier
    }

    if (style == DesignStyle.MATERIAL_EXPRESSIVE) {
        val barContainer = if (isAmoled) Color.Black else MaterialTheme.colorScheme.surfaceContainer
        Column(modifier = modifier.then(hideModifier).fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(0.8.dp)
                    .background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = if (isAmoled) 0.7f else 0.35f)),
            )
            NavigationBar(
                modifier = Modifier.fillMaxWidth(),
                containerColor = barContainer,
                contentColor = MaterialTheme.colorScheme.onSurface,
            ) {
                items.forEach { item ->
                    val selected = item.id == selectedId
                    NavigationBarItem(
                        selected = selected,
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onSelect(item.id)
                        },
                        icon = {
                            Icon(
                                imageVector = if (selected) item.selectedIcon else item.icon,
                                contentDescription = item.label,
                            )
                        },
                        label = {
                            Text(
                                text = item.label,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis,
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        ),
                    )
                }
            }
        }
        return
    }

    // Docked Liquid Glass / Frosted Glass Classic Navigation Bar sampling chrome layer below it.
    val barTint = glassPalette?.navContainer ?: MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.85f)
    val rimTop = glassPalette?.navBorderTop ?: Color.White.copy(alpha = if (isDark) 0.18f else 0.72f)
    val dockShape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
    val barModifier = when {
        style == DesignStyle.LIQUID_GLASS && backdrop != null && !isRobolectricHost && capabilities.supportsLiquidGlass -> {
            modifier
                .then(hideModifier)
                .fillMaxWidth()
                .clip(dockShape)
                .drawBackdrop(
                    backdrop = backdrop,
                    shape = { dockShape },
                    effects = {
                        vibrancy()
                        blur(10.dp.toPx())
                        lens(8.dp.toPx(), 14.dp.toPx())
                    },
                    onDrawSurface = { drawRect(barTint) },
                )
        }
        style == DesignStyle.FROSTED_GLASS && hazeState != null && !isRobolectricHost && capabilities.supportsFrostedGlass -> {
            val hazeStyle = remember(barTint) {
                HazeBlurStyle {
                    blurRadius(10.dp)
                    backgroundColor(barTint)
                }
            }
            modifier
                .then(hideModifier)
                .fillMaxWidth()
                .clip(dockShape)
                .hazeBlur(input = HazeInput.Sources(hazeState), style = hazeStyle)
                .background(barTint)
        }
        else -> {
            modifier
                .then(hideModifier)
                .fillMaxWidth()
                .clip(dockShape)
                .background(barTint)
        }
    }

    Box(modifier = barModifier) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(rimTop),
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .height(70.dp)
                .padding(horizontal = 8.dp)
                .selectableGroup(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceEvenly,
        ) {
            val selectedIndex = items.indexOfFirst { it.id == selectedId }.coerceAtLeast(0)
            items.forEachIndexed { index, item ->
                val isSelected = index == selectedIndex
                val itemColor by animateColorAsState(
                    targetValue = if (isSelected) {
                        glassPalette?.navSelectedContent ?: MaterialTheme.colorScheme.onPrimaryContainer
                    } else {
                        glassPalette?.navUnselectedContent ?: MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    label = "classicGlassItemColor",
                )
                val pillColor by animateColorAsState(
                    targetValue = if (isSelected) {
                        glassPalette?.navIndicator ?: MaterialTheme.colorScheme.primaryContainer
                    } else {
                        Color.Transparent
                    },
                    label = "classicGlassPillColor",
                )
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 52.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .selectable(
                            selected = isSelected,
                            role = Role.Tab,
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onSelect(item.id)
                            },
                        )
                        .padding(vertical = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(pillColor)
                            .padding(horizontal = 16.dp, vertical = 4.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = if (isSelected) item.selectedIcon else item.icon,
                            contentDescription = item.label,
                            tint = itemColor,
                            modifier = Modifier.size(21.dp),
                        )
                    }
                    Spacer(Modifier.height(3.dp))
                    Text(
                        text = item.label,
                        fontSize = 11.sp,
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                        color = if (isSelected) {
                            glassPalette?.navContent ?: MaterialTheme.colorScheme.onSurface
                        } else {
                            glassPalette?.navUnselectedContent ?: MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

/**
 * Floating pill navigation bar inspired by JM Tube's floating capsule + selected-label-beside-icon
 * geometry and Meetube's Apple-inspired Liquid Glide refraction and spring-stretch indicator physics.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun VedicModernFloatingPillBar(
    items: List<VedicNavItem>,
    selectedId: String,
    onSelect: (String) -> Unit,
    selectedLabelBesideIcon: Boolean,
    hideFraction: Float,
    modifier: Modifier = Modifier,
) {
    if (items.isEmpty()) return
    val style = LocalVedicEffectiveDesignStyle.current
    val glassPalette = LocalVedicGlassPalette.current
    val backdrop = LocalVedicLayerBackdrop.current
    val hazeState = LocalVedicHazeState.current
    val capabilities = LocalVedicRenderCapabilities.current
    val themeConfig = LocalVedicThemeConfig.current
    val isDark = themeConfig.isDarkEffective(isSystemInDarkTheme())
    val haptics = LocalHapticFeedback.current
    val density = LocalDensity.current
    val isRobolectricHost = remember { Build.FINGERPRINT.contains("robolectric", ignoreCase = true) }
    val scope = rememberCoroutineScope()

    val selectedIndex = items.indexOfFirst { it.id == selectedId }.coerceAtLeast(0)
    val count = items.size

    val indicatorSpec: AnimationSpec<Float> = when (themeConfig.animationIntensity) {
        AnimationIntensity.REDUCED -> snap()
        AnimationIntensity.SUBTLE -> spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMediumLow)
        AnimationIntensity.FULL -> if (style == DesignStyle.MATERIAL_EXPRESSIVE) {
            MaterialTheme.motionScheme.defaultSpatialSpec()
        } else {
            spring(dampingRatio = 0.76f, stiffness = 580f)
        }
    }

    val indicatorPos = remember { Animatable(selectedIndex.toFloat()) }
    var isScrubbing by remember { mutableStateOf(false) }
    var lastHapticSlot by remember { mutableIntStateOf(selectedIndex) }
    var barPressActive by remember { mutableStateOf(false) }

    LaunchedEffect(selectedIndex, isScrubbing) {
        if (!isScrubbing) {
            indicatorPos.animateTo(selectedIndex.toFloat(), indicatorSpec)
        }
    }

    // Smooth scroll-to-hide / shrink without recomposing inside layout reads where possible.
    val clampedHide = hideFraction.coerceIn(0f, 1f)
    val animatedHide by animateFloatAsState(
        targetValue = clampedHide,
        animationSpec = spring(dampingRatio = 0.88f, stiffness = 460f),
        label = "floatingPillHide",
    )

    val capsuleShape = RoundedCornerShape(50)
    val barTint = glassPalette?.navContainer ?: MaterialTheme.colorScheme.surfaceContainerHigh
    val scrimTint = glassPalette?.navScrimOverlay ?: barTint
    val indicatorColor = glassPalette?.navIndicator ?: MaterialTheme.colorScheme.primaryContainer
    val glowColor = glassPalette?.navGlow ?: MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)
    val rimBrush = Brush.verticalGradient(
        colors = listOf(
            glassPalette?.navBorderTop ?: Color.White.copy(alpha = if (isDark) 0.24f else 0.85f),
            glassPalette?.navBorderBottom ?: MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f),
        ),
    )

    val pressScale by animateFloatAsState(
        targetValue = when {
            isScrubbing -> 1.02f
            barPressActive -> 0.985f
            else -> 1f
        },
        animationSpec = spring(dampingRatio = 0.7f, stiffness = 700f),
        label = "floatingPillPressScale",
    )

    val largeFontMode = density.fontScale >= 1.45f
    val denseTabMode = items.size >= 6
    val pillHeight = when {
        largeFontMode -> 64.dp
        selectedLabelBesideIcon -> 58.dp
        else -> 64.dp
    }
    val outerHorizontalPadding = when {
        largeFontMode || denseTabMode -> 10.dp
        else -> 16.dp
    }

    val containerModifier = modifier
        .fillMaxWidth()
        .navigationBarsPadding()
        .padding(horizontal = outerHorizontalPadding, vertical = 10.dp)
        .graphicsLayer {
            val scaleHide = 1f - animatedHide * 0.14f
            scaleX = pressScale * scaleHide
            scaleY = pressScale * scaleHide
            alpha = (1f - animatedHide * 1.15f).coerceIn(0f, 1f)
            translationY = animatedHide * 92.dp.toPx()
        }
        .shadow(
            elevation = if (style == DesignStyle.MATERIAL_EXPRESSIVE) 8.dp else 12.dp,
            shape = capsuleShape,
            clip = false,
            ambientColor = glowColor,
            spotColor = glowColor,
        )
        .clip(capsuleShape)
        .let { base ->
            when {
                style == DesignStyle.LIQUID_GLASS && backdrop != null && !isRobolectricHost && capabilities.supportsLiquidGlass -> {
                    base.drawBackdrop(
                        backdrop = backdrop,
                        shape = { capsuleShape },
                        effects = {
                            vibrancy()
                            blur(10.dp.toPx())
                            lens(
                                refractionHeight = 10.dp.toPx(),
                                refractionAmount = 16.dp.toPx(),
                                depthEffect = true,
                            )
                        },
                        onDrawSurface = { drawRect(scrimTint) },
                    )
                }
                style == DesignStyle.FROSTED_GLASS && hazeState != null && !isRobolectricHost && capabilities.supportsFrostedGlass -> {
                    val hazeStyle = remember(barTint) {
                        HazeBlurStyle {
                            blurRadius(10.dp)
                            backgroundColor(barTint)
                        }
                    }
                    base
                        .hazeBlur(
                            input = HazeInput.Sources(hazeState),
                            style = hazeStyle,
                        )
                        .background(scrimTint)
                }
                else -> base.background(barTint)
            }
        }
        .border(width = 1.dp, brush = rimBrush, shape = capsuleShape)

    BoxWithConstraints(
        modifier = containerModifier
            .widthIn(max = 540.dp)
            .height(pillHeight)
            .pointerInput(count, items) {
                var dragX = 0f
                detectHorizontalDragGestures(
                    onDragStart = { offset ->
                        isScrubbing = true
                        barPressActive = true
                        dragX = offset.x
                        val w = size.width.coerceAtLeast(1)
                        val normalized = ((dragX / w) * (count - 1)).coerceIn(0f, (count - 1).toFloat())
                        lastHapticSlot = normalized.roundToInt().coerceIn(0, count - 1)
                        scope.launch { indicatorPos.snapTo(normalized) }
                    },
                    onHorizontalDrag = { change, dragAmount ->
                        change.consume()
                        dragX = (dragX + dragAmount).coerceIn(0f, size.width.toFloat())
                        val w = size.width.coerceAtLeast(1)
                        val normalized = ((dragX / w) * (count - 1)).coerceIn(0f, (count - 1).toFloat())
                        scope.launch { indicatorPos.snapTo(normalized) }
                        val slot = normalized.roundToInt().coerceIn(0, count - 1)
                        if (slot != lastHapticSlot) {
                            lastHapticSlot = slot
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onSelect(items[slot].id)
                        }
                    },
                    onDragEnd = {
                        isScrubbing = false
                        barPressActive = false
                        val target = indicatorPos.value.roundToInt().coerceIn(0, count - 1)
                        onSelect(items[target].id)
                    },
                    onDragCancel = {
                        isScrubbing = false
                        barPressActive = false
                    },
                )
            },
    ) {
        val barWidthDp = maxWidth
        // Compute item slot fractions matching selected-beside-icon expansion (JM Tube style) vs equal widths.
        val slotWeights = items.mapIndexed { idx, _ ->
            val targetWeight = when {
                !selectedLabelBesideIcon -> 1f
                idx == selectedIndex -> if (largeFontMode) 1.85f else 1.72f
                else -> 1f
            }
            val animatedWeight by animateFloatAsState(
                targetValue = targetWeight,
                animationSpec = indicatorSpec,
                label = "slotWeight_$idx",
            )
            animatedWeight
        }
        val totalWeight = slotWeights.sum().coerceAtLeast(1f)

        // Compute normalized prefix centers/bounds for smooth continuous Liquid Glide pill across variable-width slots!
        val slotStartFractions = FloatArray(count)
        val slotWidthFractions = FloatArray(count)
        var acc = 0f
        for (i in 0 until count) {
            slotStartFractions[i] = acc / totalWeight
            slotWidthFractions[i] = slotWeights[i] / totalWeight
            acc += slotWeights[i]
        }

        // Gliding Optical Lens Track drawn strictly in draw phase (zero recomposition per frame!).
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight()
                .padding(horizontal = 6.dp, vertical = 6.dp)
                .drawBehind {
                    val pos = indicatorPos.value.coerceIn(0f, (count - 1).toFloat())
                    val low = pos.toInt().coerceIn(0, count - 1)
                    val high = (low + 1).coerceIn(0, count - 1)
                    val t = pos - low

                    val leftFrac = slotStartFractions[low] * (1f - t) + slotStartFractions[high] * t
                    val widthFrac = slotWidthFractions[low] * (1f - t) + slotWidthFractions[high] * t

                    val rawWidth = size.width * widthFrac
                    val rawLeft = size.width * leftFrac

                    // Liquid stretch proportional to instantaneous velocity/motion distance.
                    val motionDelta = abs(selectedIndex - pos).coerceAtMost(1.5f)
                    val velocityStretch = if (style == DesignStyle.LIQUID_GLASS) {
                        (motionDelta * 0.14f + if (isScrubbing) 0.08f else 0f).coerceAtMost(0.20f)
                    } else {
                        (motionDelta * 0.06f).coerceAtMost(0.08f)
                    }
                    val pillW = (rawWidth * (1f + velocityStretch)).coerceAtMost(size.width)
                    val pillH = size.height * (1f - velocityStretch * 0.24f)
                    val pillLeft = (rawLeft - (pillW - rawWidth) * 0.5f).coerceIn(0f, size.width - pillW)
                    val pillTop = (size.height - pillH) * 0.5f
                    val radius = CornerRadius(pillH * 0.5f, pillH * 0.5f)

                    if (style == DesignStyle.LIQUID_GLASS) {
                        // Subtle outer bloom halo beneath liquid lens (Meetube NavBloom technique)
                        drawRoundRect(
                            color = glowColor,
                            topLeft = Offset(pillLeft - 4f, pillTop - 2f),
                            size = Size(pillW + 8f, pillH + 4f),
                            cornerRadius = radius,
                        )
                    }

                    drawRoundRect(
                        color = indicatorColor,
                        topLeft = Offset(pillLeft, pillTop),
                        size = Size(pillW, pillH),
                        cornerRadius = radius,
                    )

                    if (style == DesignStyle.LIQUID_GLASS || style == DesignStyle.FROSTED_GLASS) {
                        drawRoundRect(
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    Color.White.copy(alpha = if (isDark) 0.30f else 0.85f),
                                    Color.Transparent,
                                ),
                            ),
                            topLeft = Offset(pillLeft, pillTop),
                            size = Size(pillW, pillH),
                            cornerRadius = radius,
                            style = Stroke(width = 1.dp.toPx()),
                        )
                    }
                },
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight()
                    .selectableGroup(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                items.forEachIndexed { idx, item ->
                    val isSelected = idx == selectedIndex
                    val interactionSource = remember { MutableInteractionSource() }
                    val isPressed by interactionSource.collectIsPressedAsState()
                    val iconPopScale by animateFloatAsState(
                        targetValue = when {
                            themeConfig.animationIntensity == AnimationIntensity.REDUCED -> 1f
                            isPressed -> 0.90f
                            isSelected -> 1.06f
                            else -> 1f
                        },
                        animationSpec = spring(dampingRatio = 0.65f, stiffness = 650f),
                        label = "navIconPop_$idx",
                    )

                    val activeTint = glassPalette?.navSelectedContent ?: MaterialTheme.colorScheme.onPrimaryContainer
                    val inactiveTint = glassPalette?.navUnselectedContent ?: MaterialTheme.colorScheme.onSurfaceVariant
                    val tint by animateColorAsState(
                        targetValue = if (isSelected) activeTint else inactiveTint,
                        label = "navItemTint_$idx",
                    )

                    val slotWidth: Dp = barWidthDp * slotWidthFractions[idx]
                    val paddingH = if (isSelected && selectedLabelBesideIcon) 6.dp else 2.dp

                    Box(
                        modifier = Modifier
                            .width(slotWidth)
                            .fillMaxHeight()
                            .clip(capsuleShape)
                            .semantics { contentDescription = item.label }
                            .selectable(
                                selected = isSelected,
                                interactionSource = interactionSource,
                                indication = null,
                                role = Role.Tab,
                                onClick = {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onSelect(item.id)
                                },
                            )
                            .padding(horizontal = paddingH),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (selectedLabelBesideIcon) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                            ) {
                                Icon(
                                    imageVector = if (isSelected) item.selectedIcon else item.icon,
                                    contentDescription = null,
                                    tint = tint,
                                    modifier = Modifier
                                        .size(20.dp)
                                        .graphicsLayer {
                                            scaleX = iconPopScale
                                            scaleY = iconPopScale
                                        },
                                )
                                AnimatedVisibility(
                                    visible = isSelected,
                                    enter = fadeIn() + expandHorizontally(),
                                    exit = fadeOut() + shrinkHorizontally(),
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Spacer(Modifier.width(5.dp))
                                        Text(
                                            text = item.label,
                                            fontSize = if (largeFontMode) 11.sp else 12.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = tint,
                                            maxLines = 1,
                                            softWrap = false,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                }
                            }
                        } else {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center,
                            ) {
                                Icon(
                                    imageVector = if (isSelected) item.selectedIcon else item.icon,
                                    contentDescription = null,
                                    tint = tint,
                                    modifier = Modifier
                                        .size(19.dp)
                                        .graphicsLayer {
                                            scaleX = iconPopScale
                                            scaleY = iconPopScale
                                        },
                                )
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = item.label,
                                    fontSize = 10.sp,
                                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                                    color = tint,
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis,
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
 * Adaptive navigation rail used on tablets, landscape, and unfolded large screens across
 * all 3 design engines cleanly.
 */
@Composable
fun VedicFloatingGlassSideRail(
    items: List<VedicNavItem>,
    selectedId: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val style = LocalVedicEffectiveDesignStyle.current
    val glassPalette = LocalVedicGlassPalette.current
    val backdrop = LocalVedicLayerBackdrop.current
    val hazeState = LocalVedicHazeState.current
    val capabilities = LocalVedicRenderCapabilities.current
    val themeConfig = LocalVedicThemeConfig.current
    val isDark = themeConfig.isDarkEffective(isSystemInDarkTheme())
    val isAmoled = themeConfig.isAmoledEffective(isSystemInDarkTheme())
    val haptics = LocalHapticFeedback.current
    val isRobolectricHost = remember { Build.FINGERPRINT.contains("robolectric", ignoreCase = true) }

    if (style == DesignStyle.MATERIAL_EXPRESSIVE) {
        NavigationRail(
            modifier = modifier,
            containerColor = if (isAmoled) Color.Black else MaterialTheme.colorScheme.surfaceContainerLow,
            contentColor = glassPalette?.navContent ?: MaterialTheme.colorScheme.onSurface,
        ) {
            Spacer(Modifier.weight(1f))
            items.forEach { item ->
                val isSelected = item.id == selectedId
                NavigationRailItem(
                    selected = isSelected,
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onSelect(item.id)
                    },
                    icon = {
                        Icon(
                            imageVector = if (isSelected) item.selectedIcon else item.icon,
                            contentDescription = item.label,
                        )
                    },
                    label = {
                        Text(
                            text = item.label,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    },
                    colors = NavigationRailItemDefaults.colors(
                        selectedIconColor = glassPalette?.navSelectedContent ?: MaterialTheme.colorScheme.onPrimaryContainer,
                        selectedTextColor = MaterialTheme.colorScheme.primary,
                        indicatorColor = glassPalette?.navIndicator ?: MaterialTheme.colorScheme.primaryContainer,
                        unselectedIconColor = glassPalette?.navUnselectedContent ?: MaterialTheme.colorScheme.onSurfaceVariant,
                        unselectedTextColor = glassPalette?.navUnselectedContent ?: MaterialTheme.colorScheme.onSurfaceVariant,
                    ),
                )
            }
            Spacer(Modifier.weight(1f))
        }
        return
    }

    val railShape = RoundedCornerShape(28.dp)
    val baseTint = glassPalette?.navContainer ?: MaterialTheme.colorScheme.surfaceContainerHigh
    val scrimTint = glassPalette?.navScrimOverlay ?: baseTint
    val rimBrush = Brush.verticalGradient(
        colors = listOf(
            glassPalette?.navBorderTop ?: Color.White.copy(alpha = if (isDark) 0.24f else 0.85f),
            glassPalette?.navBorderBottom ?: MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f),
        ),
    )

    val surfaceModifier = modifier
        .padding(start = 12.dp, top = 24.dp, bottom = 24.dp)
        .clip(railShape)
        .let { base ->
            when {
                style == DesignStyle.LIQUID_GLASS && backdrop != null && !isRobolectricHost && capabilities.supportsLiquidGlass -> {
                    base.drawBackdrop(
                        backdrop = backdrop,
                        shape = { railShape },
                        effects = {
                            vibrancy()
                            blur(10.dp.toPx())
                            lens(10.dp.toPx(), 14.dp.toPx())
                        },
                        onDrawSurface = { drawRect(scrimTint) },
                    )
                }
                style == DesignStyle.FROSTED_GLASS && hazeState != null && !isRobolectricHost && capabilities.supportsFrostedGlass -> {
                    val hazeStyle = remember(baseTint) {
                        HazeBlurStyle {
                            blurRadius(10.dp)
                            backgroundColor(baseTint)
                        }
                    }
                    base
                        .hazeBlur(input = HazeInput.Sources(hazeState), style = hazeStyle)
                        .background(scrimTint)
                }
                else -> base.background(baseTint)
            }
        }
        .border(width = 1.dp, brush = rimBrush, shape = railShape)

    Column(
        modifier = surfaceModifier
            .padding(horizontal = 8.dp, vertical = 14.dp)
            .selectableGroup(),
        verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        items.forEach { item ->
            val isSelected = item.id == selectedId
            val pillColor by animateColorAsState(
                targetValue = if (isSelected) glassPalette?.navIndicator ?: MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
                label = "railPillColor",
            )
            val tint by animateColorAsState(
                targetValue = if (isSelected) {
                    glassPalette?.navSelectedContent ?: MaterialTheme.colorScheme.onPrimaryContainer
                } else {
                    glassPalette?.navUnselectedContent ?: MaterialTheme.colorScheme.onSurfaceVariant
                },
                label = "railTint",
            )
            Surface(
                color = pillColor,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .defaultMinSize(minWidth = 64.dp, minHeight = 52.dp)
                    .selectable(
                        selected = isSelected,
                        role = Role.Tab,
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onSelect(item.id)
                        },
                    ),
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Icon(
                        imageVector = if (isSelected) item.selectedIcon else item.icon,
                        contentDescription = item.label,
                        tint = tint,
                        modifier = Modifier.size(21.dp),
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = item.label,
                        fontSize = 10.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                        color = tint,
                    )
                }
            }
        }
    }
}
