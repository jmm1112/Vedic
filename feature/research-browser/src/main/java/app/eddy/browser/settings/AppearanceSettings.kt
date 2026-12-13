package app.eddy.browser.settings

import app.eddy.browser.R
import app.eddy.browser.util.str
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.eddy.browser.data.models.HomeDensity
import app.eddy.browser.data.models.MotionPref
import app.eddy.browser.data.models.Settings
import app.eddy.browser.data.models.ShortcutStyle
import app.eddy.browser.data.models.ToolbarPosition
import app.eddy.browser.ui.animation.rememberSystemReducedMotion

/**
 * Browser-specific interface settings.
 *
 * Theme mode (Light / Dark / System), AMOLED Black, Dynamic Color, Colour Palettes,
 * and App Icon have been intentionally removed from here because they are controlled
 * centrally in `Vedic -> Settings -> Appearance` and `Vedic -> Settings -> App Icon`.
 */
@Composable
fun AppearanceSettings(
    vm: EddySettingsController,
    s: Settings,
    onOpenVedicAppearance: (() -> Unit)? = null,
) {
    if (onOpenVedicAppearance != null) {
        SettingsGroup {
            NavRow(
                title = str(R.string.open_vedic_appearance),
                onClick = onOpenVedicAppearance,
                subtitle = str(R.string.appearance_managed_by_vedic),
                icon = Icons.Rounded.Palette,
            )
        }
    } else {
        SettingsFootnote(str(R.string.appearance_managed_by_vedic))
    }

    SettingsGroup(str(R.string.layout)) {
        NavRow(str(R.string.start_page), { vm.settingsStack.add(SettingsPage.START_PAGE) }, str(R.string.title_sections_shortcut_columns))
        GroupDivider()
        ChoiceRow(str(R.string.toolbar_position), ToolbarPosition.entries, s.toolbarPosition, { if (it == ToolbarPosition.BOTTOM) str(R.string.bottom) else str(R.string.top) }, { v -> vm.launchSettings { it.copy(toolbarPosition = v) } })
        GroupDivider()
        SwitchRow(str(R.string.show_back_button), s.showBackButton, { v -> vm.launchSettings { it.copy(showBackButton = v) } })
        GroupDivider()
        SwitchRow(str(R.string.show_new_tab_button), s.showNewTabButton, { v -> vm.launchSettings { it.copy(showNewTabButton = v) } })
        GroupDivider()
        SwitchRow(str(R.string.show_blocking_badge), s.showBlockingBadge, { v -> vm.launchSettings { it.copy(showBlockingBadge = v) } })
        GroupDivider()
        SwitchRow(str(R.string.menu_half_height), s.menuHalfHeight, { v -> vm.launchSettings { it.copy(menuHalfHeight = v) } })
    }
    SettingsGroup(str(R.string.motion_and_feedback)) {
        // System "Remove animations" wins over this setting, so say so instead of showing "Full".
        val systemOff = rememberSystemReducedMotion()
        ChoiceRow(
            str(R.string.animations), MotionPref.entries, s.motion,
            { if (systemOff) str(R.string.off_in_system_settings) else if (it == MotionPref.FULL) str(R.string.full) else str(R.string.reduced) },
            { v -> vm.launchSettings { it.copy(motion = v) } }, enabled = !systemOff,
        )
        GroupDivider()
        SwitchRow(str(R.string.haptic_feedback), s.hapticsEnabled, { v -> vm.launchSettings { it.copy(hapticsEnabled = v) } })
    }
    SettingsFootnote(str(R.string.eddy_also_respects_the_system_remove_ani))
    SettingsGroup(str(R.string.web_content)) {
        SliderRowPct(vm, s)
        GroupDivider()
        SwitchRow(str(R.string.darken_websites), s.darkenPages, { v -> vm.launchSettings { it.copy(darkenPages = v) } }, str(R.string.dark_colors_for_sites_without_a_dark_the))
    }
}

/** Everything on the new-tab page can be switched off or renamed here. */
@Composable
fun StartPageSettings(vm: EddySettingsController, s: Settings) {
    SettingsGroup(str(R.string.sections)) {
        SwitchRow(str(R.string.show_title), s.homeShowTitle, { v -> vm.launchSettings { it.copy(homeShowTitle = v) } })
        GroupDivider()
        SwitchRow(str(R.string.search_box), s.homeShowSearch, { v -> vm.launchSettings { it.copy(homeShowSearch = v) } })
        GroupDivider()
        SwitchRow(str(R.string.shortcuts), s.homeShowShortcuts, { v -> vm.launchSettings { it.copy(homeShowShortcuts = v) } })
        GroupDivider()
        SwitchRow(str(R.string.frequently_visited), s.homeShowFrequent, { v -> vm.launchSettings { it.copy(homeShowFrequent = v) } })
        GroupDivider()
        SwitchRow(str(R.string.recently_visited), s.homeShowRecent, { v -> vm.launchSettings { it.copy(homeShowRecent = v) } })
        GroupDivider()
        WallpaperRow(vm)
        GroupDivider()
        SwitchRow(str(R.string.background_shapes), s.homeShowBackground, { v -> vm.launchSettings { it.copy(homeShowBackground = v) } }, str(R.string.drifting_silhouettes_behind_the_page))
    }
    SettingsGroup(str(R.string.shortcuts)) {
        SliderRow(
            str(R.string.shortcut_columns), if (s.homeColumns == 0) str(R.string.automatic) else "${s.homeColumns}",
            s.homeColumns.toFloat(), 0f..6f, steps = 5,
            // 0 means automatic; one and two columns are not worth offering, so they land on three.
            onChange = { v -> vm.launchSettings { it.copy(homeColumns = v.toInt().let { n -> if (n in 1..2) 3 else n }) } },
        )
        GroupDivider()
        ChoiceRow(
            str(R.string.shortcut_appearance), ShortcutStyle.entries, s.shortcutStyle,
            { when (it) { ShortcutStyle.MIXED -> str(R.string.mixed_shapes); ShortcutStyle.SQUIRCLE -> str(R.string.squircles); ShortcutStyle.CIRCLE -> str(R.string.circles); ShortcutStyle.FLOWER -> str(R.string.flowers) } },
            { v -> vm.launchSettings { it.copy(shortcutStyle = v) } },
        )
    }
    SettingsGroup(str(R.string.layout)) {
        ChoiceRow(str(R.string.homepage_layout), HomeDensity.entries, s.homeDensity, { if (it == HomeDensity.COMFORTABLE) str(R.string.comfortable) else str(R.string.compact) }, { v -> vm.launchSettings { it.copy(homeDensity = v) } })
    }
    SettingsFootnote(str(R.string.shortcuts_themselves_are_added_and_reord))
}

@Composable
private fun WallpaperRow(vm: EddySettingsController) {
    val wallpaperVersion by vm.wallpaperVersion.collectAsStateWithLifecycle()
    val pick = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri -> uri?.let(vm::setWallpaper) }
    var menu by remember { mutableStateOf(false) }
    val choose = { pick.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }
    Box {
        ActionRow(
            str(R.string.wallpaper), { if (wallpaperVersion == 0L) choose() else menu = true },
            if (wallpaperVersion == 0L) str(R.string.wallpaper_none) else str(R.string.wallpaper_set),
        )
        DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
            DropdownMenuItem(text = { Text(str(R.string.choose_image)) }, onClick = { menu = false; choose() })
            DropdownMenuItem(text = { Text(str(R.string.remove_wallpaper)) }, onClick = { menu = false; vm.removeWallpaper() })
        }
    }
}

@Composable
private fun SliderRowPct(vm: EddySettingsController, s: Settings) {
    SliderRow(
        str(R.string.page_text_size), "${s.textZoom}%", s.textZoom.toFloat(), 75f..200f, steps = 4,
        onChange = { v -> vm.launchSettings { it.copy(textZoom = (Math.round(v / 5f) * 5)) } },
    )
}
