package com.vedic.app.core.navigation

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.navigation3.runtime.NavKey
import dagger.hilt.android.scopes.ActivityRetainedScoped
import javax.inject.Inject

/**
 * Rich contextual handoff payload when opening Vedic AI from Reader or Notes.
 */
data class PendingAiLaunchContext(
    val prompt: String? = null,
    val modeName: String? = null,
    val focusPassageUrn: String? = null,
    val noteId: String? = null,
    val noteTitle: String? = null,
    val includeNotes: Boolean = false,
    val conversationId: String? = null,
    val openHistory: Boolean = false,
)

/**
 * Multi-back-stack Navigation 3 coordinator holding independent [SnapshotStateList] stacks per
 * top-level tab (`Home`, `Library`, `Study`, `Notes`, `AI`).
 *
 * Opening Settings or Search pushes onto the active tab's back stack so pressing Back always
 * restores the exact originating tab and scroll/detail state.
 */
@Stable
@ActivityRetainedScoped
class VedicNavigator @Inject constructor() {

    val topLevelTabs: List<VedicTopLevelRoute> = listOf(
        VedicTopLevelRoute.Home,
        VedicTopLevelRoute.Library,
        VedicTopLevelRoute.Study,
        VedicTopLevelRoute.Notes,
        VedicTopLevelRoute.Ai,
    )

    private val allTopLevelTabs: List<VedicTopLevelRoute> = topLevelTabs + VedicTopLevelRoute.Browser

    private val tabStacks: Map<VedicTopLevelRoute, SnapshotStateList<NavKey>> =
        allTopLevelTabs.associateWith { tab -> mutableStateListOf<NavKey>(tab) }

    var currentTab: VedicTopLevelRoute by mutableStateOf(VedicTopLevelRoute.Home)
        private set

    var pendingAiContext: PendingAiLaunchContext? by mutableStateOf(null)
        private set

    val activeBackStack: SnapshotStateList<NavKey>
        get() = checkNotNull(tabStacks[currentTab])

    val currentDestination: NavKey
        get() = activeBackStack.last()

    val isAtTopLevelRoot: Boolean
        get() = activeBackStack.size == 1 && activeBackStack.last() is VedicTopLevelRoute

    fun selectTab(tab: VedicTopLevelRoute) {
        if (currentTab == tab) {
            returnToTabRoot()
        } else {
            currentTab = tab
        }
    }

    private fun returnToTabRoot() {
        val stack = activeBackStack
        while (stack.size > 1) {
            stack.removeAt(stack.lastIndex)
        }
    }

    fun visibleTopLevelTabs(includeBrowser: Boolean): List<VedicTopLevelRoute> =
        if (includeBrowser) allTopLevelTabs else topLevelTabs

    fun navigateTo(destination: NavKey) {
        if (destination is VedicTopLevelRoute) {
            selectTab(destination)
            return
        }
        if (destination is LearningRoute) {
            selectTab(VedicTopLevelRoute.Study)
            return
        }
        val stack = activeBackStack
        if (stack.lastOrNull() != destination) {
            stack.add(destination)
        }
    }

    fun openAiWithContext(context: PendingAiLaunchContext) {
        pendingAiContext = context
        selectTab(VedicTopLevelRoute.Ai)
        if (context.openHistory || context.conversationId != null) returnToTabRoot()
    }

    fun consumePendingAiContext(): PendingAiLaunchContext? {
        val current = pendingAiContext
        pendingAiContext = null
        return current
    }

    fun goBack(): Boolean {
        val stack = activeBackStack
        if (stack.size > 1) {
            stack.removeAt(stack.lastIndex)
            return true
        }
        if (currentTab != VedicTopLevelRoute.Home) {
            currentTab = VedicTopLevelRoute.Home
            return true
        }
        return false
    }
}
