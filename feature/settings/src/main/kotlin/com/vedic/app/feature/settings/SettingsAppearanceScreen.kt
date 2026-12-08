package com.vedic.app.feature.settings

import android.os.Build
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Brightness2
import androidx.compose.material.icons.outlined.Colorize
import androidx.compose.material.icons.outlined.Contrast
import androidx.compose.material3.Button
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material3.FilterChip
import com.vedic.app.core.designsystem.VedicPalettes
import com.vedic.app.core.model.AppearanceMode
import com.vedic.app.core.model.DecorativeMandalaStyle
import com.vedic.app.core.model.ThemePreset
import com.vedic.app.core.ui.OdiaMandalaBackground
import com.vedic.app.core.ui.VedicSettingsDivider
import com.vedic.app.core.ui.VedicSettingsGroup
import com.vedic.app.core.ui.VedicSettingsSectionHeader
import com.vedic.app.core.ui.VedicSettingsSwitchRow
import com.vedic.app.core.ui.VedicSettingsTopAppBar
import com.vedic.app.core.ui.VedicSurfaceCard

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SettingsAppearanceScreen(
    uiState: SettingsUiState,
    onBack: () -> Unit,
    onSelectAppearanceMode: (AppearanceMode) -> Unit,
    onToggleAmoledDark: (Boolean) -> Unit,
    onSelectThemePreset: (ThemePreset) -> Unit,
    onSelectCustomSeedArgb: (Long) -> Unit,
    onApplyCustomHex: (String) -> Boolean,
    onToggleDecorativeMandala: (Boolean) -> Unit = {},
    onSelectDecorativeMandalaStyle: (DecorativeMandalaStyle) -> Unit = {},
    onToggleSyncThemeAndAppIcon: (Boolean) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    val context = LocalContext.current
    val systemDark = isSystemInDarkTheme()
    val isDarkEffective = uiState.themeConfig.isDarkEffective(systemDark)
    val isAmoledEffective = uiState.themeConfig.isAmoledEffective(systemDark)

    var customHexInput by remember(uiState.themeConfig.customSeedArgb) {
        mutableStateOf("#%06X".format(uiState.themeConfig.customSeedArgb and 0xFFFFFF))
    }
    var hexError by remember { mutableStateOf(false) }

    val customSwatches = remember {
        listOf(
            0xFFD97706L,
            0xFF0F766EL,
            0xFF4338CAL,
            0xFFBE185DL,
            0xFF15803DL,
            0xFFB91C1CL,
            0xFF0369A1L,
            0xFF7C3AEDL,
        )
    }

    Scaffold(
        modifier = modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        containerColor = Color.Transparent,
        contentColor = MaterialTheme.colorScheme.onBackground,
        topBar = {
            VedicSettingsTopAppBar(
                title = "Appearance",
                subtitle = "${uiState.themeConfig.appearanceMode.displayName}${if (uiState.themeConfig.amoledDarkEnabled) " · AMOLED" else ""} · ${uiState.themeConfig.themePreset.displayName}",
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
            item(key = "theme_mode_header") {
                VedicSettingsSectionHeader("Theme Mode")
            }

            item(key = "theme_mode_cards") {
                VedicSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        AppearanceMode.entries.forEach { mode ->
                            val selected = uiState.themeConfig.appearanceMode == mode
                            ThemeModePreviewTile(
                                mode = mode,
                                selected = selected,
                                accent = MaterialTheme.colorScheme.primary,
                                amoledDarkEnabled = uiState.themeConfig.amoledDarkEnabled,
                                onClick = { onSelectAppearanceMode(mode) },
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }

            item(key = "amoled_group") {
                VedicSettingsGroup {
                    VedicSettingsSwitchRow(
                        icon = Icons.Outlined.Brightness2,
                        title = "AMOLED Dark",
                        subtitle = if (uiState.themeConfig.appearanceMode == AppearanceMode.LIGHT) {
                            "Pure #000000 black surfaces (takes effect when Dark or System Dark is active)"
                        } else {
                            "Use pure #000000 black backgrounds and high-contrast containers"
                        },
                        checked = uiState.themeConfig.amoledDarkEnabled,
                        onCheckedChange = onToggleAmoledDark,
                    )
                    VedicSettingsDivider()
                    VedicSettingsSwitchRow(
                        icon = Icons.Outlined.Apps,
                        title = "Sync App Icon with Theme Colour",
                        subtitle = if (uiState.themeConfig.syncThemeAndAppIcon) {
                            "Active · Changing Theme Palette or App Icon automatically aligns the other"
                        } else {
                            "Off · Keep Theme Palette and App Icon independently configurable"
                        },
                        checked = uiState.themeConfig.syncThemeAndAppIcon,
                        onCheckedChange = onToggleSyncThemeAndAppIcon,
                    )
                }
            }

            item(key = "palettes_header") {
                VedicSettingsSectionHeader("Colour Palettes")
            }

            item(key = "palettes_grid") {
                val standardPresets = remember {
                    ThemePreset.entries.filter { it != ThemePreset.CUSTOM && it != ThemePreset.MATERIAL_YOU }
                }
                val supportsDynamic = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S

                VedicSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        if (supportsDynamic) {
                            val dynamicSelected = uiState.themeConfig.themePreset == ThemePreset.MATERIAL_YOU
                            val liveColorScheme = MaterialTheme.colorScheme
                            val dynamicScheme = if (dynamicSelected) {
                                liveColorScheme
                            } else {
                                remember(isDarkEffective, isAmoledEffective, liveColorScheme.primary) {
                                    VedicPalettes.resolveColorScheme(
                                        context = context,
                                        preset = ThemePreset.MATERIAL_YOU,
                                        appearanceMode = uiState.themeConfig.appearanceMode,
                                        systemDark = systemDark,
                                        customSeedArgb = uiState.themeConfig.customSeedArgb,
                                        amoledDarkEnabled = uiState.themeConfig.amoledDarkEnabled,
                                    )
                                }
                            }
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = if (dynamicSelected) {
                                    dynamicScheme.primaryContainer.copy(alpha = 0.55f)
                                } else {
                                    MaterialTheme.colorScheme.surfaceContainerLow
                                },
                                border = BorderStroke(
                                    width = if (dynamicSelected) 2.dp else 1.dp,
                                    color = if (dynamicSelected) dynamicScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .selectable(
                                        selected = dynamicSelected,
                                        role = Role.RadioButton,
                                        onClick = { onSelectThemePreset(ThemePreset.MATERIAL_YOU) },
                                    ),
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    MiniSchemeBadge(scheme = dynamicScheme)
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        ) {
                                            Text(
                                                text = "Material You (Dynamic)",
                                                style = MaterialTheme.typography.titleMedium,
                                            )
                                            Icon(
                                                imageVector = Icons.Outlined.AutoAwesome,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(16.dp),
                                            )
                                        }
                                        Text(
                                            text = "Adapts automatically to your system wallpaper tones",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                    if (dynamicSelected) {
                                        Icon(
                                            imageVector = Icons.Filled.CheckCircle,
                                            contentDescription = "Selected",
                                            tint = MaterialTheme.colorScheme.primary,
                                        )
                                    }
                                }
                            }
                        }

                        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                            val columns = if (maxWidth >= 520.dp) 4 else 3
                            val rows = standardPresets.chunked(columns)
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                rows.forEach { rowPresets ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    ) {
                                        rowPresets.forEach { preset ->
                                            val scheme = remember(preset, isDarkEffective, isAmoledEffective) {
                                                VedicPalettes.schemeForPreset(
                                                    preset = preset,
                                                    isDark = isDarkEffective,
                                                    isAmoled = isAmoledEffective,
                                                )
                                            }
                                            PalettePreviewCard(
                                                title = preset.displayName,
                                                scheme = scheme,
                                                selected = uiState.themeConfig.themePreset == preset,
                                                onClick = { onSelectThemePreset(preset) },
                                                modifier = Modifier.weight(1f),
                                            )
                                        }
                                        repeat(columns - rowPresets.size) {
                                            Spacer(Modifier.weight(1f))
                                        }
                                    }
                                }
                            }
                        }

                        val customSelected = uiState.themeConfig.themePreset == ThemePreset.CUSTOM
                        val customScheme = remember(uiState.themeConfig.customSeedArgb, isDarkEffective, isAmoledEffective) {
                            VedicPalettes.schemeForPreset(
                                preset = ThemePreset.CUSTOM,
                                isDark = isDarkEffective,
                                customSeedArgb = uiState.themeConfig.customSeedArgb,
                                isAmoled = isAmoledEffective,
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = if (customSelected) {
                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                            } else {
                                MaterialTheme.colorScheme.surfaceContainerLow
                            },
                            border = BorderStroke(
                                width = if (customSelected) 2.dp else 1.dp,
                                color = if (customSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onSelectThemePreset(ThemePreset.CUSTOM) },
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                MiniSchemeBadge(scheme = customScheme)
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Custom Accent Seed", style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        text = "Generate an accessible tonal palette from any hex colour",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                if (customSelected) {
                                    Icon(
                                        imageVector = Icons.Filled.CheckCircle,
                                        contentDescription = "Selected",
                                        tint = MaterialTheme.colorScheme.primary,
                                    )
                                }
                            }
                        }

                        AnimatedVisibility(visible = customSelected) {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    customSwatches.forEach { swatch ->
                                        val selected = (uiState.themeConfig.customSeedArgb and 0xFFFFFFL) == (swatch and 0xFFFFFFL)
                                        Box(
                                            modifier = Modifier
                                                .size(36.dp)
                                                .clip(CircleShape)
                                                .background(Color((0xFF000000L or swatch).toInt()))
                                                .border(
                                                    width = if (selected) 3.dp else 1.dp,
                                                    color = if (selected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.outlineVariant,
                                                    shape = CircleShape,
                                                )
                                                .clickable {
                                                    onSelectCustomSeedArgb(0xFF000000L or swatch)
                                                },
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            if (selected) {
                                                Icon(
                                                    imageVector = Icons.Filled.Check,
                                                    contentDescription = null,
                                                    tint = Color.White,
                                                    modifier = Modifier.size(16.dp),
                                                )
                                            }
                                        }
                                    }
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    OutlinedTextField(
                                        value = customHexInput,
                                        onValueChange = {
                                            customHexInput = it
                                            hexError = false
                                        },
                                        label = { Text("Hex (#RRGGBB)") },
                                        leadingIcon = { Icon(Icons.Outlined.Colorize, contentDescription = null) },
                                        isError = hexError,
                                        supportingText = if (hexError) {
                                            { Text("Enter valid 6-digit hex, e.g. #C85A17") }
                                        } else {
                                            null
                                        },
                                        singleLine = true,
                                        modifier = Modifier.weight(1f),
                                    )
                                    Button(
                                        onClick = { hexError = !onApplyCustomHex(customHexInput) },
                                    ) {
                                        Text("Apply")
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item(key = "mandala_header") {
                VedicSettingsSectionHeader("Cultural Sacred Geometry (Odia Mandala)")
            }

            item(key = "mandala_controls") {
                VedicSettingsGroup {
                    VedicSettingsSwitchRow(
                        icon = Icons.Outlined.AutoAwesome,
                        title = "Odia Mandala & Sacred Geometry Motifs",
                        subtitle = "Show subtle low-contrast Odishan Jhoti, lotus, and manuscript textures behind hero cards and headers",
                        checked = uiState.themeConfig.decorativeMandalaEnabled,
                        onCheckedChange = onToggleDecorativeMandala,
                    )
                }
            }

            if (uiState.themeConfig.decorativeMandalaEnabled) {
                item(key = "mandala_styles") {
                    VedicSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(92.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.28f))
                                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(14.dp)),
                            ) {
                                OdiaMandalaBackground(
                                    style = uiState.themeConfig.decorativeMandalaStyle,
                                    intensity = 1.25f,
                                    modifier = Modifier.fillMaxSize(),
                                )
                                Column(
                                    modifier = Modifier
                                        .align(Alignment.CenterStart)
                                        .padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(2.dp),
                                ) {
                                    Text(
                                        text = "ॐ  ${uiState.themeConfig.decorativeMandalaStyle.displayName}",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                    Text(
                                        text = uiState.themeConfig.decorativeMandalaStyle.description,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                DecorativeMandalaStyle.entries.forEach { style ->
                                    FilterChip(
                                        selected = uiState.themeConfig.decorativeMandalaStyle == style,
                                        onClick = { onSelectDecorativeMandalaStyle(style) },
                                        label = { Text(style.displayName) },
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item(key = "appearance_spacer") {
                Spacer(Modifier.navigationBarsPadding().height(8.dp))
            }
        }
    }
}

@Composable
private fun ThemeModePreviewTile(
    mode: AppearanceMode,
    selected: Boolean,
    accent: Color,
    amoledDarkEnabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val lightBg = Color(0xFFFAF6F0)
    val lightCard = Color(0xFFEDE6DC)
    val darkBg = if (amoledDarkEnabled) Color.Black else Color(0xFF171311)
    val darkCard = if (amoledDarkEnabled) Color(0xFF141418) else Color(0xFF28221E)

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (selected) accent.copy(alpha = 0.12f) else MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(
            width = if (selected) 2.dp else 1.dp,
            color = if (selected) accent else MaterialTheme.colorScheme.outlineVariant,
        ),
        modifier = modifier.selectable(
            selected = selected,
            role = Role.RadioButton,
            onClick = onClick,
        ),
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f), RoundedCornerShape(12.dp)),
            ) {
                when (mode) {
                    AppearanceMode.FOLLOW_SYSTEM -> {
                        Row(Modifier.fillMaxSize()) {
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .background(lightBg)
                                    .padding(6.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Box(Modifier.fillMaxWidth().height(8.dp).clip(CircleShape).background(accent))
                                Box(Modifier.fillMaxWidth().height(16.dp).clip(RoundedCornerShape(4.dp)).background(lightCard))
                            }
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .background(darkBg)
                                    .padding(6.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Box(Modifier.fillMaxWidth().height(8.dp).clip(CircleShape).background(accent))
                                Box(Modifier.fillMaxWidth().height(16.dp).clip(RoundedCornerShape(4.dp)).background(darkCard))
                            }
                        }
                    }
                    AppearanceMode.LIGHT -> {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(lightBg)
                                .padding(7.dp),
                            verticalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            Box(Modifier.width(24.dp).height(7.dp).clip(CircleShape).background(accent))
                            Box(Modifier.fillMaxWidth().height(16.dp).clip(RoundedCornerShape(5.dp)).background(lightCard))
                            Box(Modifier.fillMaxWidth(0.65f).height(8.dp).clip(CircleShape).background(lightCard))
                        }
                    }
                    AppearanceMode.DARK -> {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(darkBg)
                                .padding(7.dp),
                            verticalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            Box(Modifier.width(24.dp).height(7.dp).clip(CircleShape).background(accent))
                            Box(Modifier.fillMaxWidth().height(16.dp).clip(RoundedCornerShape(5.dp)).background(darkCard))
                            Box(Modifier.fillMaxWidth(0.65f).height(8.dp).clip(CircleShape).background(darkCard))
                        }
                    }
                }
                if (selected) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(4.dp)
                            .size(18.dp)
                            .clip(CircleShape)
                            .background(accent),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Check,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(12.dp),
                        )
                    }
                }
            }
            Text(
                text = when (mode) {
                    AppearanceMode.FOLLOW_SYSTEM -> "System"
                    AppearanceMode.LIGHT -> "Light"
                    AppearanceMode.DARK -> "Dark"
                },
                style = MaterialTheme.typography.labelLarge,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun PalettePreviewCard(
    title: String,
    scheme: ColorScheme,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (selected) {
            scheme.primaryContainer.copy(alpha = 0.55f)
        } else {
            MaterialTheme.colorScheme.surfaceContainerLow
        },
        border = BorderStroke(
            width = if (selected) 2.dp else 1.dp,
            color = if (selected) scheme.primary else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f),
        ),
        modifier = modifier.selectable(
            selected = selected,
            role = Role.RadioButton,
            onClick = onClick,
        ),
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(scheme.background)
                    .border(0.8.dp, scheme.outlineVariant, RoundedCornerShape(12.dp))
                    .padding(6.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1.2f)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(7.dp))
                            .background(scheme.primary),
                    )
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(5.dp))
                                .background(scheme.secondary),
                        )
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(5.dp))
                                .background(scheme.tertiary),
                        )
                    }
                }
                if (selected) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .size(18.dp)
                            .clip(CircleShape)
                            .background(scheme.primary),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Check,
                            contentDescription = "Selected",
                            tint = scheme.onPrimary,
                            modifier = Modifier.size(11.dp),
                        )
                    }
                }
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(30.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp, lineHeight = 14.sp),
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun MiniSchemeBadge(scheme: ColorScheme) {
    Row(
        modifier = Modifier
            .size(40.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(scheme.surfaceContainerHigh)
            .border(0.8.dp, scheme.outlineVariant, RoundedCornerShape(12.dp))
            .padding(5.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .clip(RoundedCornerShape(4.dp))
                .background(scheme.primary),
        )
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .clip(RoundedCornerShape(4.dp))
                .background(scheme.secondary),
        )
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .clip(RoundedCornerShape(4.dp))
                .background(scheme.tertiary),
        )
    }
}
