package com.vedic.app.core.navigation

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class VedicNavigatorTest {

    @Test
    fun maintainsSeparateBackStacksPerTabAndExitsThroughHome() {
        val navigator = VedicNavigator()
        assertThat(navigator.currentTopLevelRoute).isEqualTo(VedicTopLevelRoute.Home)

        navigator.selectTab(VedicTopLevelRoute.Library)
        navigator.navigateTo(ScriptureDetailsRoute("bhagavad-gita"))
        navigator.navigateTo(ReaderRoute("bhagavad-gita", "vedic:bg:2.47"))

        assertThat(navigator.activeBackStack).hasSize(3)

        navigator.selectTab(VedicTopLevelRoute.Notes)
        assertThat(navigator.activeBackStack).containsExactly(VedicTopLevelRoute.Notes)

        // Switching back preserves Library's reader stack.
        navigator.selectTab(VedicTopLevelRoute.Library)
        assertThat(navigator.activeBackStack).hasSize(3)

        assertThat(navigator.goBack()).isTrue() // pops Reader
        assertThat(navigator.goBack()).isTrue() // pops Details
        assertThat(navigator.goBack()).isTrue() // returns to Home
        assertThat(navigator.currentTopLevelRoute).isEqualTo(VedicTopLevelRoute.Home)
        assertThat(navigator.goBack()).isFalse() // ready to exit
    }
}
