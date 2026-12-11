package com.vedic.app.core.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

/**
 * Top-level bottom navigation destinations for Vedic:
 * Home | Library | Study | Notes | AI
 */
@Serializable
sealed interface VedicTopLevelRoute : NavKey {
    @Serializable
    data object Home : VedicTopLevelRoute

    @Serializable
    data object Library : VedicTopLevelRoute

    @Serializable
    data object Study : VedicTopLevelRoute

    @Serializable
    data object Notes : VedicTopLevelRoute

    @Serializable
    data object Ai : VedicTopLevelRoute

    @Serializable
    data object Browser : VedicTopLevelRoute
}

/**
 * Unified Search destination launched from the top-right header Search action
 * across Home, Library, Study, Notes, and AI.
 */
@Serializable
data class SearchRoute(
    val initialQuery: String? = null,
    val initialScriptureId: String? = null,
) : NavKey

@Serializable
data class ScriptureDetailsRoute(
    val scriptureId: String,
    val initialSectionId: String? = null,
) : NavKey

@Serializable
data class ReaderRoute(
    val scriptureId: String,
    val passageUrn: String? = null,
) : NavKey

@Serializable
data class NoteEditorRoute(
    val noteId: String? = null,
    val initialPassageUrn: String? = null,
    val startAsChecklist: Boolean = false,
) : NavKey

@Serializable
data class InAppBrowserRoute(
    val url: String,
    val title: String? = null,
    val openDownloads: Boolean = false,
) : NavKey

@Serializable
data object LearningRoute : NavKey

@Serializable
data object SettingsRoute : NavKey

@Serializable
data object SettingsAppearanceRoute : NavKey

@Serializable
data object SettingsDesignNavigationRoute : NavKey

@Serializable
data class SettingsBrowserRoute(
    val initialPage: String? = null,
) : NavKey

@Serializable
data object SettingsReadingPreferencesRoute : NavKey

@Serializable
data object SettingsLanguageScriptRoute : NavKey

@Serializable
data object SettingsAiRoute : NavKey

@Serializable
data object SettingsAppIconRoute : NavKey

@Serializable
data object SettingsNotificationsWidgetsRoute : NavKey

@Serializable
data object SettingsDownloadsStorageRoute : NavKey

@Serializable
data object SettingsPrivacySecurityRoute : NavKey

@Serializable
data object SettingsBackupRestoreRoute : NavKey

@Serializable
data object SettingsAccessibilityRoute : NavKey

@Serializable
data object SettingsAboutRoute : NavKey

@Serializable
data object SettingsChangelogRoute : NavKey

@Serializable
data object SettingsUpdateRoute : NavKey

@Serializable
data object SettingsLicencesProvenanceRoute : NavKey

@Serializable
data object OssLicensesRoute : NavKey
