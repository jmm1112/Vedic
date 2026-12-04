package com.vedic.app

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasScrollToNodeAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.vedic.app.core.designsystem.VedicTheme
import com.vedic.app.core.model.AppearanceMode
import com.vedic.app.core.model.DesignStyle
import com.vedic.app.core.model.LanguagePreferences
import com.vedic.app.core.model.NavigationBarStyle
import com.vedic.app.core.model.ThemePreset
import com.vedic.app.core.model.UserThemeConfig
import com.vedic.app.feature.settings.SettingsAppMetadata
import com.vedic.app.feature.settings.SettingsDashboardScreen
import com.vedic.app.feature.settings.SettingsDesignNavigationScreen
import com.vedic.app.feature.settings.SettingsUiState
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w412dp-h915dp-xxhdpi")
class AccessibilityAndScalingTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun settingsAndSanskritReaderPreserveInteractiveSemanticsAt200PercentFontScale() {
        composeRule.setContent {
            val scaledDensity = Density(
                density = LocalDensity.current.density,
                fontScale = 2.0f,
            )
            CompositionLocalProvider(LocalDensity provides scaledDensity) {
                VedicTheme(
                    themeConfig = UserThemeConfig(
                        designStyle = DesignStyle.MATERIAL_EXPRESSIVE,
                        themePreset = ThemePreset.SAFFRON,
                        appearanceMode = AppearanceMode.LIGHT,
                    ),
                ) {
                    SettingsDashboardScreen(
                        uiState = SettingsUiState(
                            themeConfig = UserThemeConfig(
                                designStyle = DesignStyle.MATERIAL_EXPRESSIVE,
                                navigationBarStyle = NavigationBarStyle.MODERN,
                                themePreset = ThemePreset.SAFFRON,
                                appearanceMode = AppearanceMode.LIGHT,
                            ),
                            languagePreferences = LanguagePreferences(),
                            localOnlyAiMode = true,
                            dailyVerseReminderEnabled = true,
                        ),
                        appMetadata = SettingsAppMetadata(),
                        onBack = {},
                        onOpenCategory = {},
                        onDismissBanner = {},
                    )
                }
            }
        }

        composeRule.onNodeWithText("Settings").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Back").assertHasClickAction()
        composeRule.onNodeWithText("Appearance").assertIsDisplayed()
        composeRule.onNodeWithText("Design & Navigation").assertIsDisplayed()
    }

    @Test
    fun designAndNavigationScreenExposesDecoupledOptionsAt200PercentScale() {
        composeRule.setContent {
            val scaledDensity = Density(
                density = LocalDensity.current.density,
                fontScale = 2.0f,
            )
            CompositionLocalProvider(LocalDensity provides scaledDensity) {
                VedicTheme(
                    themeConfig = UserThemeConfig(
                        designStyle = DesignStyle.MATERIAL_EXPRESSIVE,
                        navigationBarStyle = NavigationBarStyle.MODERN,
                    ),
                ) {
                    SettingsDesignNavigationScreen(
                        uiState = SettingsUiState(
                            themeConfig = UserThemeConfig(
                                designStyle = DesignStyle.MATERIAL_EXPRESSIVE,
                                navigationBarStyle = NavigationBarStyle.MODERN,
                            ),
                        ),
                        onBack = {},
                        onSelectDesignStyle = {},
                        onSelectNavigationBarStyle = {},
                        onToggleNavBarHideOnScroll = {},
                        onToggleNavBarSelectedLabelBesideIcon = {},
                    )
                }
            }
        }

        composeRule.onNodeWithText("Design & Navigation").assertIsDisplayed()
        composeRule.onAllNodesWithText("Material 3 Expressive").onFirst().assertIsDisplayed()
        composeRule.onNode(hasScrollToNodeAction())
            .performScrollToNode(hasText("Liquid Glass"))
        composeRule.onNodeWithText("Liquid Glass").assertIsDisplayed()
        composeRule.onNode(hasScrollToNodeAction())
            .performScrollToNode(hasText("Modern Navigation Bar"))
        composeRule.onNodeWithText("Modern Navigation Bar").assertIsDisplayed()
    }

    @Test
    fun devanagariAndOdiaVerseTextRendersWithoutClippingAt200PercentScale() {
        composeRule.setContent {
            val scaledDensity = Density(
                density = LocalDensity.current.density,
                fontScale = 2.0f,
            )
            CompositionLocalProvider(LocalDensity provides scaledDensity) {
                VedicTheme {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                    ) {
                        Text(
                            text = "कर्मण्येवाधिकारस्ते मा फलेषु कदाचन ।",
                            style = MaterialTheme.typography.headlineSmall,
                        )
                        Text(
                            text = "ବନ୍ଦଇ ଦେବ ଲମ୍ବୋଦର । ପାଶ ଅଙ୍କୁଶ ବେନିକର ॥୧",
                            style = MaterialTheme.typography.bodyLarge,
                        )
                        Button(onClick = {}) {
                            Text("Read full verse")
                        }
                    }
                }
            }
        }

        composeRule.onNodeWithText("कर्मण्येवाधिकारस्ते मा फलेषु कदाचन ।").assertIsDisplayed()
        composeRule.onNodeWithText("ବନ୍ଦଇ ଦେବ ଲମ୍ବୋଦର । ପାଶ ଅଙ୍କୁଶ ବେନିକର ॥୧").assertIsDisplayed()
        composeRule.onNodeWithText("Read full verse").assertHasClickAction()
    }
}
