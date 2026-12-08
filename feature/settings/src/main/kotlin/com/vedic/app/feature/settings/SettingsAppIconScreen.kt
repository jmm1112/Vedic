package com.vedic.app.feature.settings

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas as AndroidCanvas
import androidx.core.content.ContextCompat
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Book
import androidx.compose.material.icons.outlined.ColorLens
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.LocalFlorist
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.SelfImprovement
import androidx.compose.material.icons.outlined.Spa
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.vedic.app.core.model.VedicAppIcon
import com.vedic.app.core.ui.VedicDynamicAppLogo
import com.vedic.app.core.ui.VedicSettingsGroup
import com.vedic.app.core.ui.VedicSettingsSectionHeader
import com.vedic.app.core.ui.VedicSettingsSwitchRow
import com.vedic.app.core.ui.VedicSettingsTopAppBar
import com.vedic.app.core.ui.VedicSurfaceCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsAppIconScreen(
    uiState: SettingsUiState,
    onBack: () -> Unit,
    onSelectAppIcon: (VedicAppIcon) -> Unit,
    onToggleSyncThemeAndAppIcon: (Boolean) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    val icons = VedicAppIcon.entries

    Scaffold(
        modifier = modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        containerColor = Color.Transparent,
        contentColor = MaterialTheme.colorScheme.onBackground,
        topBar = {
            VedicSettingsTopAppBar(
                title = "App Icon",
                subtitle = if (uiState.themeConfig.syncThemeAndAppIcon) {
                    "${uiState.themeConfig.selectedAppIcon.displayName} · Synced with Theme"
                } else {
                    uiState.themeConfig.selectedAppIcon.displayName
                },
                onBack = onBack,
                scrollBehavior = scrollBehavior,
            )
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item(key = "sync_theme_icon_group") {
                VedicSettingsGroup {
                    VedicSettingsSwitchRow(
                        icon = Icons.Outlined.ColorLens,
                        title = "Sync Theme & App Icon Colour",
                        subtitle = if (uiState.themeConfig.syncThemeAndAppIcon) {
                            "Choosing an App Icon updates the App Theme colour automatically, and vice versa"
                        } else {
                            "Off · App Icon and Theme Palette can be customised independently"
                        },
                        checked = uiState.themeConfig.syncThemeAndAppIcon,
                        onCheckedChange = onToggleSyncThemeAndAppIcon,
                    )
                }
            }

            item(key = "intro") {
                VedicSettingsSectionHeader("Choose Launcher Emblem")
            }

            item(key = "icon_grid") {
                VedicSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                        val columns = if (maxWidth >= 520.dp) 4 else 3
                        val rows = icons.chunked(columns)
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            rows.forEach { rowIcons ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    rowIcons.forEach { iconSpec ->
                                        AppIconGridTile(
                                            iconSpec = iconSpec,
                                            selected = uiState.themeConfig.selectedAppIcon == iconSpec,
                                            onClick = { onSelectAppIcon(iconSpec) },
                                            modifier = Modifier.weight(1f),
                                        )
                                    }
                                    repeat(columns - rowIcons.size) {
                                        Spacer(Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item(key = "icon_note") {
                VedicSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Android updates launcher icons immediately through activity aliases; a few launchers take a couple of seconds to refresh.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            item(key = "icon_spacer") {
                Spacer(Modifier.navigationBarsPadding().height(8.dp))
            }
        }
    }
}

@Composable
private fun AppIconGridTile(
    iconSpec: VedicAppIcon,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val cs = MaterialTheme.colorScheme
    val mipmapBitmap = remember(iconSpec, context.packageName) {
        loadAdaptiveLauncherPreviewBitmap(context, iconSpec)
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = if (selected) cs.primaryContainer.copy(alpha = 0.45f) else cs.surfaceContainerLow,
        border = BorderStroke(
            width = if (selected) 2.dp else 1.dp,
            color = if (selected) cs.primary else cs.outlineVariant.copy(alpha = 0.65f),
        ),
        modifier = modifier
            .aspectRatio(0.92f)
            .selectable(
                selected = selected,
                role = Role.RadioButton,
                onClick = onClick,
            ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center,
            ) {
                if (iconSpec == VedicAppIcon.MATERIAL_YOU) {
                    VedicDynamicAppLogo(
                        size = 62.dp,
                        appIcon = VedicAppIcon.MATERIAL_YOU,
                        shape = RoundedCornerShape(16.dp),
                        borderColor = null,
                        contentDescription = iconSpec.displayName,
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .size(62.dp)
                            .clip(RoundedCornerShape(16.dp)),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (mipmapBitmap != null) {
                            Image(
                                bitmap = mipmapBitmap,
                                contentDescription = iconSpec.displayName,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize(),
                            )
                        } else {
                            FallbackAppIconVisual(iconSpec)
                        }
                    }
                }
                if (selected) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .size(20.dp)
                            .clip(CircleShape)
                            .background(cs.primary),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Check,
                            contentDescription = "Selected",
                            tint = cs.onPrimary,
                            modifier = Modifier.size(12.dp),
                        )
                    }
                }
            }
            Spacer(Modifier.height(4.dp))
            Text(
                text = iconSpec.displayName,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun FallbackAppIconVisual(iconSpec: VedicAppIcon) {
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
        VedicAppIcon.MATERIAL_YOU -> Triple(Color(0xFF1B6B4F), Icons.Outlined.Palette, Color.White)
    }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(bg),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = glyph,
            contentDescription = iconSpec.displayName,
            tint = tint,
            modifier = Modifier.size(30.dp),
        )
    }
}

private fun VedicAppIcon.mipmapResourceName(): String = when (this) {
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

private fun loadAdaptiveLauncherPreviewBitmap(
    context: Context,
    iconSpec: VedicAppIcon,
): ImageBitmap? = runCatching {
    val resId = context.resources.getIdentifier(
        iconSpec.mipmapResourceName(),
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
