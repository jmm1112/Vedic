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
 * Owns independent back stacks for each of the five primary tabs and follows
 * the Navigation 3 "exit through Home" pattern.
 */
@Stable
@ActivityRetainedScoped
class VedicNavigator @Inject constructor() {

    private val topLevelTabs: List<VedicTopLevelRoute> = listOf(
        VedicTopLevelRoute.Home,
        VedicTopLevelRoute.Library,
        VedicTopLevelRoute.Search,
        VedicTopLevelRoute.Notes,
        VedicTopLevelRoute.Ai,
    )

    private val backStacks: Map<VedicTopLevelRoute, SnapshotStateList<NavKey>> =
        topLevelTabs.associateWith { route -> mutableStateListOf<NavKey>(route) }

    var currentTopLevelRoute: VedicTopLevelRoute by mutableStateOf(VedicTopLevelRoute.Home)
        private set

    var pendingAiPassageUrn: String? by mutableStateOf(null)
        private set

    val activeBackStack: SnapshotStateList<NavKey>
        get() = backStacks.getValue(currentTopLevelRoute)

    fun openAiWithPassage(passageUrn: String) {
        pendingAiPassageUrn = passageUrn
        selectTab(VedicTopLevelRoute.Ai)
    }

    fun consumePendingAiPassageUrn(): String? {
        val current = pendingAiPassageUrn
        pendingAiPassageUrn = null
        return current
    }

    fun selectTab(route: VedicTopLevelRoute) {
        if (currentTopLevelRoute == route) {
            // Reselecting active tab pops back to tab root.
            val stack = backStacks.getValue(route)
            while (stack.size > 1) {
                stack.removeAt(stack.lastIndex)
            }
        } else {
            currentTopLevelRoute = route
        }
    }

    fun navigateTo(destination: NavKey) {
        if (destination is VedicTopLevelRoute) {
            selectTab(destination)
        } else if (activeBackStack.lastOrNull() != destination) {
            activeBackStack.add(destination)
        }
    }

    /**
     * Pops the current stack or returns to Home when at the root of a non-Home tab.
     * Returns true if navigation handled back, false if the system should finish the activity.
     */
    fun goBack(): Boolean {
        val currentStack = activeBackStack
        if (currentStack.size > 1) {
            currentStack.removeAt(currentStack.lastIndex)
            return true
        }
        if (currentTopLevelRoute != VedicTopLevelRoute.Home) {
            currentTopLevelRoute = VedicTopLevelRoute.Home
            return true
        }
        return false
    }
}
