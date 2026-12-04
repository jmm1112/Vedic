package com.vedic.app.screenshot

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.LibraryBooks
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Book
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.github.takahirom.roborazzi.captureRoboImage
import com.vedic.app.core.designsystem.VedicTheme
import com.vedic.app.core.model.AppearanceMode
import com.vedic.app.core.model.DesignStyle
import com.vedic.app.core.model.ExplanationClassification
import com.vedic.app.core.model.ThemePreset
import com.vedic.app.core.model.UserThemeConfig
import com.vedic.app.core.ui.GlassSourceBackdropContainer
import com.vedic.app.core.ui.ProvenanceBadge
import com.vedic.app.core.ui.VedicFloatingGlassBottomBar
import com.vedic.app.core.ui.VedicNavItem
import com.vedic.app.core.ui.VedicSurfaceCard
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w412dp-h915dp-xxhdpi")
class ThemeMatrixScreenshotTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun m3ExpressiveSaffronLight() {
        captureVariant(
            fileName = "src/test/snapshots/m3e_saffron_light.png",
            config = UserThemeConfig(
                designStyle = DesignStyle.MATERIAL_EXPRESSIVE,
                themePreset = ThemePreset.SAFFRON,
                appearanceMode = AppearanceMode.LIGHT,
            ),
        )
    }

    @Test
    fun m3ExpressiveEmeraldDark() {
        captureVariant(
            fileName = "src/test/snapshots/m3e_emerald_dark.png",
            config = UserThemeConfig(
                designStyle = DesignStyle.MATERIAL_EXPRESSIVE,
                themePreset = ThemePreset.EMERALD_GREEN,
                appearanceMode = AppearanceMode.DARK,
            ),
        )
    }

    @Test
    fun liquidGlassRoyalIndigoDark() {
        captureVariant(
            fileName = "src/test/snapshots/liquid_glass_royal_indigo_dark.png",
            config = UserThemeConfig(
                designStyle = DesignStyle.LIQUID_GLASS,
                themePreset = ThemePreset.ROYAL_INDIGO,
                appearanceMode = AppearanceMode.DARK,
            ),
        )
    }

    @Test
    fun frostedGlassLotusLight() {
        captureVariant(
            fileName = "src/test/snapshots/frosted_glass_lotus_light.png",
            config = UserThemeConfig(
                designStyle = DesignStyle.FROSTED_GLASS,
                themePreset = ThemePreset.LOTUS_PINK,
                appearanceMode = AppearanceMode.LIGHT,
            ),
        )
    }

    @Test
    fun amoledSacredGoldTrueBlack() {
        captureVariant(
            fileName = "src/test/snapshots/m3e_amoled_sacred_gold.png",
            config = UserThemeConfig(
                designStyle = DesignStyle.MATERIAL_EXPRESSIVE,
                themePreset = ThemePreset.SACRED_GOLD,
                appearanceMode = AppearanceMode.DARK,
                amoledDarkEnabled = true,
            ),
        )
    }

    @Test
    fun m3eSaffronModernFloatingPill() {
        captureVariant(
            fileName = "src/test/snapshots/m3e_saffron_modern_pill.png",
            config = UserThemeConfig(
                designStyle = DesignStyle.MATERIAL_EXPRESSIVE,
                navigationBarStyle = com.vedic.app.core.model.NavigationBarStyle.MODERN,
                themePreset = ThemePreset.SAFFRON,
                appearanceMode = AppearanceMode.LIGHT,
            ),
        )
    }

    @Test
    fun frostedGlassDarkContrastFixed() {
        captureVariant(
            fileName = "src/test/snapshots/frosted_glass_dark_modern.png",
            config = UserThemeConfig(
                designStyle = DesignStyle.FROSTED_GLASS,
                navigationBarStyle = com.vedic.app.core.model.NavigationBarStyle.MODERN,
                themePreset = ThemePreset.SAFFRON,
                appearanceMode = AppearanceMode.DARK,
            ),
        )
    }

    @Test
    fun liquidGlassAmoledModernPill() {
        captureVariant(
            fileName = "src/test/snapshots/liquid_glass_amoled_modern.png",
            config = UserThemeConfig(
                designStyle = DesignStyle.LIQUID_GLASS,
                navigationBarStyle = com.vedic.app.core.model.NavigationBarStyle.MODERN,
                themePreset = ThemePreset.ROYAL_INDIGO,
                appearanceMode = AppearanceMode.DARK,
                amoledDarkEnabled = true,
            ),
        )
    }

    private fun captureVariant(fileName: String, config: UserThemeConfig) {
        composeRule.setContent {
            VedicTheme(themeConfig = config) {
                DeterministicSampleScreen(config = config)
            }
        }
        composeRule.onNodeWithTag("snapshot_root").captureRoboImage(fileName)
    }
}

@Composable
private fun DeterministicSampleScreen(config: UserThemeConfig) {
    val navItems = listOf(
        VedicNavItem("home", "Home", Icons.Outlined.Home),
        VedicNavItem("library", "Library", Icons.AutoMirrored.Outlined.LibraryBooks),
        VedicNavItem("search", "Search", Icons.Outlined.Search),
        VedicNavItem("notes", "Notes", Icons.Outlined.Book),
        VedicNavItem("ai", "AI", Icons.Outlined.AutoAwesome),
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .testTag("snapshot_root"),
    ) {
        GlassSourceBackdropContainer(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp, vertical = 20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text(
                            text = "Vedic",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                        Text(
                            text = "${config.designStyle.displayName} · ${config.themePreset.displayName}",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                    ProvenanceBadge(ExplanationClassification.VERIFIED_PUBLISHED_COMMENTARY)
                }

                VedicSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "BHAGAVAD GITA 2.47",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "कर्मण्येवाधिकारस्ते मा फलेषु कदाचन ।\nमा कर्मफलहेतुर्भूर्मा ते सङ्गोऽस्त्वकर्मणि ॥",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "karmaṇy evādhikāras te mā phaleṣu kadācana\nmā karma-phala-hetur bhūr mā te saṅgo 'stv akarmaṇi",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                VedicSurfaceCard(
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Personal Reflection",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = "Anchored note · Action without anxiety over outcomes.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        ProvenanceBadge(ExplanationClassification.USER_CREATED)
                    }
                }
            }
        }

        VedicFloatingGlassBottomBar(
            items = navItems,
            selectedId = "home",
            onSelect = {},
            modifier = Modifier.align(Alignment.BottomCenter),
        )
    }
}
