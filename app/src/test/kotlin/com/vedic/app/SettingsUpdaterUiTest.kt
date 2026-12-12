package com.vedic.app

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.common.truth.Truth.assertThat
import com.vedic.app.core.designsystem.VedicTheme
import com.vedic.app.feature.settings.AppUpdateDownload
import com.vedic.app.feature.settings.AppUpdateDownloadStage
import com.vedic.app.feature.settings.AppUpdateUiState
import com.vedic.app.feature.settings.SettingsAppMetadata
import com.vedic.app.feature.settings.SettingsUpdateScreen
import java.util.UUID
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w412dp-h915dp-xxhdpi")
class SettingsUpdaterUiTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun downloadProgressTransitionsToInstallActionWithoutLeavingTheUpdater() {
        var download by mutableStateOf(
            AppUpdateDownload(UUID.randomUUID(), "v0.0.4", AppUpdateDownloadStage.DOWNLOADING, 500, 1_000),
        )
        var cancelRequested = false
        var installRequested = false

        compose.setContent {
            VedicTheme {
                SettingsUpdateScreen(
                    uiState = AppUpdateUiState(download = download),
                    appMetadata = SettingsAppMetadata(canInstallGitHubUpdates = true),
                    onBack = {},
                    onCheckNow = {},
                    onDownloadRelease = {},
                    onOpenGitHubReleases = {},
                    onOpenNoteLink = {},
                    onToggleAutoCheck = {},
                    onTogglePreReleases = {},
                    onSkipRelease = {},
                    onClearSkippedVersion = {},
                    onDismissStatus = {},
                    onCancelDownload = { cancelRequested = true },
                    onInstallUpdate = { installRequested = true },
                )
            }
        }

        compose.onNodeWithTag("update_download_progress").assertIsDisplayed()
        compose.onNodeWithText("50%", substring = true).assertIsDisplayed()
        compose.onNodeWithText("Cancel").performClick()
        compose.runOnIdle {
            assertThat(cancelRequested).isTrue()
            download = download.copy(stage = AppUpdateDownloadStage.VERIFYING)
        }
        compose.onNodeWithText("Verifying v0.0.4").assertIsDisplayed()
        compose.runOnIdle { download = download.copy(stage = AppUpdateDownloadStage.READY) }
        compose.onNodeWithText("Install v0.0.4").assertIsDisplayed().performClick()
        compose.runOnIdle { assertThat(installRequested).isTrue() }
    }
}
