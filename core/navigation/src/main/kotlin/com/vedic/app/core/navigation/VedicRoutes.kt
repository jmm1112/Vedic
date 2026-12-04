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
data object PersonalisationRoute : NavKey

@Serializable
data class NoteEditorRoute(
    val noteId: String? = null,
    val initialPassageUrn: String? = null,
) : NavKey

@Serializable
data object LearningRoute : NavKey

@Serializable
data object OssLicensesRoute : NavKey
