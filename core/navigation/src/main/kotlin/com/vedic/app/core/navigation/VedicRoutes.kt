package com.vedic.app.core.navigation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

typealias EntryProviderInstaller = EntryProviderScope<NavKey>.() -> Unit

/**
 * Five primary top-level destinations of Vedic.
 */
@Serializable
sealed interface VedicTopLevelRoute : NavKey {
    @Serializable
    data object Home : VedicTopLevelRoute

    @Serializable
    data object Library : VedicTopLevelRoute

    @Serializable
    data object Search : VedicTopLevelRoute

    @Serializable
    data object Notes : VedicTopLevelRoute

    @Serializable
    data object Ai : VedicTopLevelRoute
}

@Serializable
data class ScriptureDetailsRoute(val scriptureId: String) : NavKey

@Serializable
data class ReaderRoute(
    val scriptureId: String,
    val passageUrn: String? = null,
) : NavKey

@Serializable
data object SettingsRoute : NavKey

@Serializable
data object SettingsAppearanceRoute : NavKey

@Serializable
data object SettingsDesignNavigationRoute : NavKey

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
data object SettingsLicencesProvenanceRoute : NavKey

@Serializable
data class NoteEditorRoute(
    val noteId: String? = null,
    val initialPassageUrn: String? = null,
) : NavKey

@Serializable
data object LearningRoute : NavKey

@Serializable
data object OssLicensesRoute : NavKey
