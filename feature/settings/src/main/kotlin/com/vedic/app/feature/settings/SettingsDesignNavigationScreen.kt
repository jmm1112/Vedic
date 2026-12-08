package com.vedic.app.feature.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Label
import androidx.compose.material.icons.automirrored.outlined.LibraryBooks
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.BlurOn
import androidx.compose.material.icons.outlined.Book
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.SwipeVertical
import androidx.compose.material.icons.outlined.ViewCarousel
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vedic.app.core.designsystem.LocalVedicEffectiveDesignStyle
import com.vedic.app.core.designsystem.LocalVedicGlassPalette
import com.vedic.app.core.designsystem.LocalVedicRenderCapabilities
import com.vedic.app.core.model.DesignStyle
import com.vedic.app.core.model.NavigationBarStyle
import com.vedic.app.core.ui.VedicSettingsDivider
import com.vedic.app.core.ui.VedicSettingsGroup
import com.vedic.app.core.ui.VedicSettingsRadioRow
import com.vedic.app.core.ui.VedicSettingsSectionHeader
import com.vedic.app.core.ui.VedicSettingsSwitchRow
import com.vedic.app.core.ui.VedicSettingsTopAppBar
import com.vedic.app.core.ui.VedicSurfaceCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsDesignNavigationScreen(
    uiState: SettingsUiState,
    onBack: () -> Unit,
    onSelectDesignStyle: (DesignStyle) -> Unit,
    onSelectNavigationBarStyle: (NavigationBarStyle) -> Unit,
    onToggleNavBarHideOnScroll: (Boolean) -> Unit,
    onToggleNavBarSelectedLabelBesideIcon: (Boolean) -> Unit,
    onToggleShowResearchBrowserInNavBar: (Boolean) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    val effectiveStyle = LocalVedicEffectiveDesignStyle.current
    val capabilities = LocalVedicRenderCapabilities.current
    val fallbackNote = capabilities.describeFallback(
        requested = uiState.themeConfig.designStyle,
        effective = effectiveStyle,
        reduceTransparency = uiState.themeConfig.reduceTransparency,
    )

    Scaffold(
        modifier = modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        containerColor = Color.Transparent,
        contentColor = MaterialTheme.colorScheme.onBackground,
        topBar = {
            VedicSettingsTopAppBar(
                title = "Design & Navigation",
                subtitle = "${uiState.themeConfig.designStyle.displayName} · ${uiState.themeConfig.navigationBarStyle.displayName}",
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
            item(key = "live_preview") {
                LiveEngineNavigationPreview(
                    effectiveStyle = effectiveStyle,
                    navStyle = uiState.themeConfig.navigationBarStyle,
                    labelBeside = uiState.themeConfig.navBarSelectedLabelBesideIcon,
                )
            }

            if (fallbackNote != null) {
                item(key = "fallback_notice") {
                    VedicSurfaceCard(containerColor = MaterialTheme.colorScheme.secondaryContainer) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(Icons.Outlined.Info, contentDescription = null)
                            Text(
                                text = fallbackNote,
                                style = MaterialTheme.typography.bodySmall,
                            )
                        }
                    }
                }
            }

            item(key = "engine_header") {
                VedicSettingsSectionHeader("Design Engine")
            }

            item(key = "engine_group") {
                VedicSettingsGroup {
                    DesignStyle.entries.forEachIndexed { idx, style ->
                        if (idx > 0) VedicSettingsDivider()
                        val badge = when {
                            style == DesignStyle.LIQUID_GLASS && !capabilities.supportsLiquidGlass -> "Fallback active"
                            style == DesignStyle.FROSTED_GLASS && !capabilities.supportsFrostedGlass -> "Fallback active"
                            else -> null
                        }
                        VedicSettingsRadioRow(
                            title = style.displayName,
                            subtitle = style.subtitle,
                            selected = uiState.themeConfig.designStyle == style,
                            badge = badge,
                            onClick = { onSelectDesignStyle(style) },
                        )
                    }
                }
            }

            item(key = "nav_header") {
                VedicSettingsSectionHeader("Navigation Bar")
            }

            item(key = "nav_style_cards") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    NavigationStyleMiniCard(
                        title = "Classic",
                        subtitle = "Docked bar",
                        isModern = false,
                        selected = uiState.themeConfig.navigationBarStyle == NavigationBarStyle.CLASSIC,
                        onClick = { onSelectNavigationBarStyle(NavigationBarStyle.CLASSIC) },
                        modifier = Modifier.weight(1f),
                    )
                    NavigationStyleMiniCard(
                        title = "Modern",
                        subtitle = "Floating pill",
                        isModern = true,
                        selected = uiState.themeConfig.navigationBarStyle == NavigationBarStyle.MODERN,
                        onClick = { onSelectNavigationBarStyle(NavigationBarStyle.MODERN) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            item(key = "nav_controls_group") {
                val isModern = uiState.themeConfig.navigationBarStyle == NavigationBarStyle.MODERN
                VedicSettingsGroup {
                    VedicSettingsSwitchRow(
                        icon = Icons.Outlined.ViewCarousel,
                        title = "Modern Navigation Bar",
                        subtitle = "Use a floating pill-shaped navigation bar with fluid animations.",
                        checked = isModern,
                        onCheckedChange = { enabled ->
                            onSelectNavigationBarStyle(
                                if (enabled) NavigationBarStyle.MODERN else NavigationBarStyle.CLASSIC,
                            )
                        },
                    )
                    VedicSettingsDivider()
                    VedicSettingsSwitchRow(
                        icon = Icons.Outlined.SwipeVertical,
                        title = "Hide Bar When Scrolling",
                        subtitle = "Smoothly glides the navigation bar away while scrolling feeds across all tabs",
                        checked = uiState.themeConfig.navBarHideOnScroll,
                        onCheckedChange = onToggleNavBarHideOnScroll,
                    )
                    VedicSettingsDivider()
                    VedicSettingsSwitchRow(
                        icon = Icons.AutoMirrored.Outlined.Label,
                        title = "Label Next to Selected Icon",
                        subtitle = "Expand the active pill capsule to display its title beside the icon",
                        checked = uiState.themeConfig.navBarSelectedLabelBesideIcon,
                        enabled = isModern,
                        onCheckedChange = onToggleNavBarSelectedLabelBesideIcon,
                    )
                    VedicSettingsDivider()
                    VedicSettingsSwitchRow(
                        icon = Icons.Outlined.Public,
                        title = "Vedic Research Browser Tab",
                        subtitle = "Pin the built-in Vedic Research Browser directly inside the main navigation bar",
                        checked = uiState.themeConfig.showResearchBrowserInNavBar,
                        onCheckedChange = onToggleShowResearchBrowserInNavBar,
                    )
                }
            }

            item(key = "nav_footer") {
                Spacer(Modifier.navigationBarsPadding().height(8.dp))
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun LiveEngineNavigationPreview(
    effectiveStyle: DesignStyle,
    navStyle: NavigationBarStyle,
    labelBeside: Boolean,
) {
    val isDark = isSystemInDarkTheme()
    val glassPalette = LocalVedicGlassPalette.current
    val cs = MaterialTheme.colorScheme
    val icons = listOf(
        Icons.Outlined.Home to "Home",
        Icons.AutoMirrored.Outlined.LibraryBooks to "Library",
        Icons.Outlined.School to "Study",
        Icons.Outlined.Book to "Notes",
        Icons.Outlined.AutoAwesome to "AI",
    )

    VedicSurfaceCard(modifier = Modifier.fillMaxWidth()) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = "Live Combination Preview",
                    style = MaterialTheme.typography.titleMedium,
                )
                Surface(
                    shape = RoundedCornerShape(50),
                    color = cs.primaryContainer,
                    contentColor = cs.onPrimaryContainer,
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = when (effectiveStyle) {
                                DesignStyle.LIQUID_GLASS -> Icons.Outlined.WaterDrop
                                DesignStyle.FROSTED_GLASS -> Icons.Outlined.BlurOn
                                DesignStyle.MATERIAL_EXPRESSIVE -> Icons.Outlined.AutoAwesome
                            },
                            contentDescription = null,
                            modifier = Modifier.size(14.dp),
                        )
                        Text(
                            text = effectiveStyle.displayName,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(104.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                cs.primary.copy(alpha = if (isDark) 0.24f else 0.16f),
                                cs.tertiary.copy(alpha = if (isDark) 0.18f else 0.12f),
                                cs.surfaceContainer,
                            ),
                        ),
                    )
                    .border(0.8.dp, cs.outlineVariant.copy(alpha = 0.45f), RoundedCornerShape(18.dp)),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(22.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(cs.surfaceContainerHighest.copy(alpha = 0.7f)),
                    )
                    Box(
                        modifier = Modifier
                            .width(68.dp)
                            .height(22.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(cs.primary.copy(alpha = 0.25f)),
                    )
                }

                val barColor = glassPalette?.navContainer ?: cs.surfaceContainerHigh
                val indColor = glassPalette?.navIndicator ?: cs.primaryContainer
                val selFg = glassPalette?.navSelectedContent ?: cs.onPrimaryContainer
                val unselFg = glassPalette?.navUnselectedContent ?: cs.onSurfaceVariant
                val rim = glassPalette?.navBorderTop ?: cs.outlineVariant

                if (navStyle == NavigationBarStyle.CLASSIC) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .align(Alignment.BottomCenter)
                            .background(barColor)
                            .border(0.8.dp, rim, RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp))
                            .padding(horizontal = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceEvenly,
                    ) {
                        icons.forEachIndexed { idx, (icon, label) ->
                            val selected = idx == 0
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .background(if (selected) indColor else Color.Transparent)
                                        .padding(horizontal = 10.dp, vertical = 2.dp),
                                ) {
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = null,
                                        tint = if (selected) selFg else unselFg,
                                        modifier = Modifier.size(16.dp),
                                    )
                                }
                                Text(
                                    text = label,
                                    fontSize = 9.sp,
                                    color = if (selected) cs.primary else unselFg,
                                    maxLines = 1,
                                )
                            }
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp)
                            .height(44.dp)
                            .align(Alignment.BottomCenter)
                            .clip(RoundedCornerShape(50))
                            .background(barColor)
                            .border(1.dp, rim, RoundedCornerShape(50))
                            .padding(horizontal = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        icons.forEachIndexed { idx, (icon, label) ->
                            val selected = idx == 0
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(if (selected) indColor else Color.Transparent)
                                    .padding(horizontal = if (selected && labelBeside) 12.dp else 8.dp, vertical = 6.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = null,
                                        tint = if (selected) selFg else unselFg,
                                        modifier = Modifier.size(16.dp),
                                    )
                                    if (selected && labelBeside) {
                                        Text(
                                            text = label,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = selFg,
                                            maxLines = 1,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NavigationStyleMiniCard(
    title: String,
    subtitle: String,
    isModern: Boolean,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val cs = MaterialTheme.colorScheme
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (selected) cs.primaryContainer.copy(alpha = 0.45f) else cs.surfaceContainerLow,
        border = BorderStroke(
            width = if (selected) 2.dp else 1.dp,
            color = if (selected) cs.primary else cs.outlineVariant,
        ),
        modifier = modifier.clickable(onClick = onClick),
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(cs.background)
                    .border(0.8.dp, cs.outlineVariant.copy(alpha = 0.5f), RoundedCornerShape(10.dp)),
            ) {
                if (!isModern) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(18.dp)
                            .align(Alignment.BottomCenter)
                            .background(cs.surfaceContainerHighest)
                            .padding(horizontal = 8.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        repeat(4) { i ->
                            Box(
                                modifier = Modifier
                                    .size(width = if (i == 0) 14.dp else 6.dp, height = 6.dp)
                                    .clip(CircleShape)
                                    .background(if (i == 0) cs.primary else cs.onSurfaceVariant.copy(alpha = 0.45f)),
                            )
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                            .height(20.dp)
                            .align(Alignment.BottomCenter)
                            .clip(CircleShape)
                            .background(cs.surfaceContainerHighest)
                            .border(0.8.dp, cs.primary.copy(alpha = 0.35f), CircleShape)
                            .padding(horizontal = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .width(24.dp)
                                .height(10.dp)
                                .clip(CircleShape)
                                .background(cs.primary),
                        )
                        repeat(3) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(cs.onSurfaceVariant.copy(alpha = 0.45f)),
                            )
                        }
                    }
                }
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = cs.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
