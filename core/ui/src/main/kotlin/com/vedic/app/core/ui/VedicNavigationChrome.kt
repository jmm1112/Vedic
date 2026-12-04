package com.vedic.app.core.ui

import android.os.Build
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.lens
import com.kyant.backdrop.effects.vibrancy
import com.vedic.app.core.designsystem.LocalVedicEffectiveDesignStyle
import com.vedic.app.core.designsystem.LocalVedicHazeState
import com.vedic.app.core.designsystem.LocalVedicLayerBackdrop
import com.vedic.app.core.model.DesignStyle
import dev.chrisbanes.haze.HazeInput
import dev.chrisbanes.haze.blur.HazeBlurStyle
import dev.chrisbanes.haze.blur.hazeBlur

data class VedicNavItem(
    val id: String,
    val label: String,
    val icon: ImageVector,
)

/**
 * Floating translucent capsule navigation bar used for Liquid Glass and Frosted Glass modes
 * (plus deterministic glass previews). Draws over the backdrop/haze source so scrolled content
 * smoothly refracts and blurs underneath.
 */
@Composable
fun VedicFloatingGlassBottomBar(
    items: List<VedicNavItem>,
    selectedId: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val style = LocalVedicEffectiveDesignStyle.current
    val backdrop = LocalVedicLayerBackdrop.current
    val hazeState = LocalVedicHazeState.current
    val isRobolectricHost = remember {
        Build.FINGERPRINT.equals("robolectric", ignoreCase = true)
    }
    val capsuleShape = RoundedCornerShape(32.dp)
    val baseSurface = MaterialTheme.colorScheme.surfaceContainerHigh
    val rimBrush = Brush.verticalGradient(
        colors = listOf(
            Color.White.copy(alpha = 0.42f),
            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f),
        ),
    )

    val containerModifier = modifier
        .navigationBarsPadding()
        .padding(horizontal = 16.dp, vertical = 10.dp)
        .fillMaxWidth()
        .clip(capsuleShape)
        .let { base ->
            when {
                style == DesignStyle.LIQUID_GLASS && backdrop != null && !isRobolectricHost -> {
                    val tint = baseSurface.copy(alpha = 0.50f)
                    base.drawBackdrop(
                        backdrop = backdrop,
                        shape = { capsuleShape },
                        effects = {
                            vibrancy()
                            blur(18.dp.toPx())
                            lens(18.dp.toPx(), 28.dp.toPx())
                        },
                        onDrawSurface = { drawRect(tint) },
                    ).border(1.dp, rimBrush, capsuleShape)
                }
                style == DesignStyle.LIQUID_GLASS && isRobolectricHost -> {
                    base.background(baseSurface.copy(alpha = 0.72f), capsuleShape)
                        .border(1.dp, rimBrush, capsuleShape)
                }
                style == DesignStyle.FROSTED_GLASS && hazeState != null -> {
                    val hazeStyle = remember(baseSurface) {
                        HazeBlurStyle {
                            blurRadius(26.dp)
                        }
                    }
                    base.hazeBlur(
                        input = HazeInput.Sources(hazeState),
                        style = hazeStyle,
                    )
                        .background(baseSurface.copy(alpha = 0.68f), capsuleShape)
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f), capsuleShape)
                }
                else -> {
                    base.background(baseSurface.copy(alpha = 0.94f), capsuleShape)
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f), capsuleShape)
                }
            }
        }

    Row(
        modifier = containerModifier.padding(horizontal = 8.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        items.forEach { item ->
            val isSelected = item.id == selectedId
            val pillColor by animateColorAsState(
                targetValue = if (isSelected) {
                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.85f)
                } else {
                    Color.Transparent
                },
                label = "glass-nav-pill",
            )
            val contentColor by animateColorAsState(
                targetValue = if (isSelected) {
                    MaterialTheme.colorScheme.onPrimaryContainer
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
                label = "glass-nav-content",
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(24.dp))
                    .background(pillColor, RoundedCornerShape(24.dp))
                    .clickable(
                        role = Role.Tab,
                        onClick = { onSelect(item.id) },
                    )
                    .semantics { selected = isSelected }
                    .padding(horizontal = 4.dp, vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Icon(
                    imageVector = item.icon,
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(22.dp),
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = item.label,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                    color = contentColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

/**
 * Floating translucent side capsule rail for Medium/Expanded windows (tablets, foldables, desktop)
 * when Liquid Glass or Frosted Glass is active.
 */
@Composable
fun VedicFloatingGlassSideRail(
    items: List<VedicNavItem>,
    selectedId: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val style = LocalVedicEffectiveDesignStyle.current
    val backdrop = LocalVedicLayerBackdrop.current
    val hazeState = LocalVedicHazeState.current
    val isRobolectricHost = remember {
        Build.FINGERPRINT.equals("robolectric", ignoreCase = true)
    }
    val railShape = RoundedCornerShape(28.dp)
    val baseSurface = MaterialTheme.colorScheme.surfaceContainerHigh

    val surfaceModifier = modifier
        .statusBarsPadding()
        .navigationBarsPadding()
        .padding(start = 12.dp, top = 12.dp, bottom = 12.dp)
        .width(88.dp)
        .fillMaxHeight()
        .shadow(elevation = 12.dp, shape = railShape, clip = false)
        .clip(railShape)
        .let { base ->
            when {
                style == DesignStyle.LIQUID_GLASS && backdrop != null && !isRobolectricHost -> {
                    val tint = baseSurface.copy(alpha = 0.50f)
                    base.drawBackdrop(
                        backdrop = backdrop,
                        shape = { railShape },
                        effects = {
                            vibrancy()
                            blur(18.dp.toPx())
                            lens(16.dp.toPx(), 26.dp.toPx())
                        },
                        onDrawSurface = { drawRect(tint) },
                    ).border(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f), railShape)
                }
                style == DesignStyle.FROSTED_GLASS && hazeState != null -> {
                    base.hazeBlur(
                        input = HazeInput.Sources(hazeState),
                        style = HazeBlurStyle { blurRadius(24.dp) },
                    )
                        .background(baseSurface.copy(alpha = 0.70f), railShape)
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f), railShape)
                }
                else -> {
                    base.background(baseSurface, railShape)
                }
            }
        }

    Column(
        modifier = surfaceModifier.padding(vertical = 16.dp, horizontal = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        items.forEach { item ->
            val isSelected = item.id == selectedId
            Surface(
                shape = CircleShape,
                color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
                border = if (isSelected) BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)) else null,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .clickable(role = Role.Tab) { onSelect(item.id) }
                    .semantics { selected = isSelected },
            ) {
                Column(
                    modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = null,
                        tint = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = item.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}
