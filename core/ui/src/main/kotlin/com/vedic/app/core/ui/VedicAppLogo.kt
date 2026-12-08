package com.vedic.app.core.ui

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas as AndroidCanvas
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Book
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.LocalFlorist
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.SelfImprovement
import androidx.compose.material.icons.outlined.Spa
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.vedic.app.core.designsystem.LocalVedicThemeConfig
import com.vedic.app.core.model.VedicAppIcon

/**
 * Dynamically renders the currently selected Vedic App Launcher Icon (`LocalVedicThemeConfig.current.selectedAppIcon`)
 * so that changing the launcher icon in Settings -> App Icon immediately updates the Hero Card,
 * Top Header, and Vedic AI logos everywhere in the application.
 *
 * When [VedicAppIcon.MATERIAL_YOU] is rendered, it dynamically adapts to the active
 * [MaterialTheme.colorScheme] (including Android 12+ wallpaper-derived dynamic tones) rather than
 * using a hardcoded static color.
 */
@Composable
fun VedicDynamicAppLogo(
    size: Dp,
    modifier: Modifier = Modifier,
    appIcon: VedicAppIcon = LocalVedicThemeConfig.current.selectedAppIcon,
    shape: Shape = CircleShape,
    borderColor: Color? = MaterialTheme.colorScheme.primary.copy(alpha = 0.28f),
    borderWidth: Dp = 1.dp,
    contentDescription: String? = "Vedic app logo",
) {
    val context = LocalContext.current

    Surface(
        modifier = modifier.size(size),
        shape = shape,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = borderColor?.let { BorderStroke(borderWidth, it) },
    ) {
        Crossfade(
            targetState = appIcon,
            animationSpec = tween(durationMillis = 220),
            label = "vedic_dynamic_app_logo",
        ) { iconSpec ->
            if (iconSpec == VedicAppIcon.MATERIAL_YOU) {
                VedicMaterialYouDynamicLogoVisual(
                    context = context,
                    shape = shape,
                    glyphSize = (size * 0.54f).coerceAtLeast(14.dp),
                    contentDescription = contentDescription,
                )
            } else {
                val mipmapBitmap = remember(iconSpec, context.packageName) {
                    loadVedicAdaptiveLauncherBitmap(context, iconSpec)
                }
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(shape),
                    contentAlignment = Alignment.Center,
                ) {
                    if (mipmapBitmap != null) {
                        Image(
                            bitmap = mipmapBitmap,
                            contentDescription = contentDescription,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                    } else {
                        VedicFallbackAppIconVisual(
                            iconSpec = iconSpec,
                            glyphSize = (size * 0.52f).coerceAtLeast(14.dp),
                            contentDescription = contentDescription,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun VedicMaterialYouDynamicLogoVisual(
    context: Context,
    shape: Shape,
    glyphSize: Dp,
    contentDescription: String?,
) {
    val cs = MaterialTheme.colorScheme
    val foregroundBitmap = remember(context.packageName) {
        loadVedicForegroundEmblemBitmap(context)
    }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .clip(shape)
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        cs.primary,
                        cs.tertiary,
                    ),
                ),
            ),
        contentAlignment = Alignment.Center,
    ) {
        if (foregroundBitmap != null) {
            Image(
                bitmap = foregroundBitmap,
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                colorFilter = ColorFilter.tint(cs.onPrimary),
                modifier = Modifier.fillMaxSize(),
            )
        } else {
            Icon(
                imageVector = Icons.Outlined.Spa,
                contentDescription = contentDescription,
                tint = cs.onPrimary,
                modifier = Modifier.size(glyphSize),
            )
        }
    }
}

@Composable
private fun VedicFallbackAppIconVisual(
    iconSpec: VedicAppIcon,
    glyphSize: Dp,
    contentDescription: String?,
) {
    val cs = MaterialTheme.colorScheme
    val (bg, glyph, tint) = when (iconSpec) {
        VedicAppIcon.MINIMAL_VEDIC -> Triple(Color(0xFFAC4A12), Icons.Outlined.Spa, Color.White)
        VedicAppIcon.SACRED_MANUSCRIPT -> Triple(Color(0xFF6E4427), Icons.Outlined.Book, Color(0xFFFFF8EE))
        VedicAppIcon.LOTUS_GEOMETRY -> Triple(Color(0xFF9E2A5B), Icons.Outlined.LocalFlorist, Color.White)
        VedicAppIcon.OM_MOTIF -> Triple(Color(0xFF312E81), Icons.Outlined.SelfImprovement, Color(0xFFFFF7E6))
        VedicAppIcon.PREMIUM_GOLD -> Triple(Color(0xFF8F5E06), Icons.Outlined.AutoAwesome, Color(0xFFFCE29A))
        VedicAppIcon.SAFFRON -> Triple(Color(0xFFC85A17), Icons.Outlined.LocalFireDepartment, Color(0xFFFFF8EE))
        VedicAppIcon.MAROON -> Triple(Color(0xFF6D1924), Icons.Outlined.Spa, Color(0xFFFFE5EE))
        VedicAppIcon.AMOLED -> Triple(Color(0xFF000000), Icons.Outlined.AutoAwesome, Color(0xFFFCE29A))
        VedicAppIcon.MONOCHROME -> Triple(Color(0xFF262626), Icons.Outlined.Spa, Color(0xFFE5E5E5))
        VedicAppIcon.MATERIAL_YOU -> Triple(cs.primary, Icons.Outlined.Palette, cs.onPrimary)
    }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(bg),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = glyph,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(glyphSize),
        )
    }
}

fun VedicAppIcon.adaptiveMipmapResourceName(): String = when (this) {
    VedicAppIcon.MINIMAL_VEDIC -> "ic_launcher"
    VedicAppIcon.SACRED_MANUSCRIPT -> "ic_launcher_manuscript"
    VedicAppIcon.LOTUS_GEOMETRY -> "ic_launcher_lotus"
    VedicAppIcon.OM_MOTIF -> "ic_launcher_om"
    VedicAppIcon.PREMIUM_GOLD -> "ic_launcher_gold"
    VedicAppIcon.SAFFRON -> "ic_launcher_saffron"
    VedicAppIcon.MAROON -> "ic_launcher_maroon"
    VedicAppIcon.AMOLED -> "ic_launcher_amoled"
    VedicAppIcon.MONOCHROME -> "ic_launcher_monochrome"
    VedicAppIcon.MATERIAL_YOU -> "ic_launcher_material_you"
}

fun loadVedicAdaptiveLauncherBitmap(
    context: Context,
    iconSpec: VedicAppIcon,
): ImageBitmap? = runCatching {
    val resId = context.resources.getIdentifier(
        iconSpec.adaptiveMipmapResourceName(),
        "mipmap",
        context.packageName,
    )
    if (resId == 0) return null
    val drawable = ContextCompat.getDrawable(context, resId) ?: return null
    val sizePx = 192
    val bmp = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
    val canvas = AndroidCanvas(bmp)
    drawable.setBounds(0, 0, sizePx, sizePx)
    drawable.draw(canvas)
    bmp.asImageBitmap()
}.getOrNull()

fun loadVedicForegroundEmblemBitmap(
    context: Context,
): ImageBitmap? = runCatching {
    val resId = context.resources.getIdentifier(
        "ic_vedic_launcher_foreground",
        "drawable",
        context.packageName,
    )
    if (resId == 0) return null
    val drawable = ContextCompat.getDrawable(context, resId) ?: return null
    val sizePx = 192
    val bmp = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
    val canvas = AndroidCanvas(bmp)
    drawable.setBounds(0, 0, sizePx, sizePx)
    drawable.draw(canvas)
    bmp.asImageBitmap()
}.getOrNull()
