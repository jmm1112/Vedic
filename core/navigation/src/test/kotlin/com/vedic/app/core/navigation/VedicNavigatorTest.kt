package com.vedic.app.core.navigation

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class VedicNavigatorTest {

    @Test
    fun maintainsSeparateBackStacksPerTabAndExitsThroughHome() {
        val navigator = VedicNavigator()
        assertThat(navigator.topLevelTabs).containsExactly(
            VedicTopLevelRoute.Home,
            VedicTopLevelRoute.Library,
            VedicTopLevelRoute.Study,
            VedicTopLevelRoute.Notes,
            VedicTopLevelRoute.Ai,
        ).inOrder()
        assertThat(navigator.currentTab).isEqualTo(VedicTopLevelRoute.Home)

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
        assertThat(navigator.currentTab).isEqualTo(VedicTopLevelRoute.Home)
        assertThat(navigator.goBack()).isFalse() // ready to exit
    }

    @Test
    fun searchAndSettingsPushOnActiveTabAndRestoreOriginatingTabOnBack() {
        val navigator = VedicNavigator()
        navigator.selectTab(VedicTopLevelRoute.Study)
        navigator.navigateTo(SearchRoute(initialQuery = "dharma"))
        assertThat(navigator.currentDestination).isEqualTo(SearchRoute(initialQuery = "dharma"))

        navigator.navigateTo(SettingsRoute)
        assertThat(navigator.currentDestination).isEqualTo(SettingsRoute)
        assertThat(navigator.isAtTopLevelRoot).isFalse()

        assertThat(navigator.goBack()).isTrue()
        assertThat(navigator.currentDestination).isEqualTo(SearchRoute(initialQuery = "dharma"))
        assertThat(navigator.goBack()).isTrue()
        assertThat(navigator.currentTab).isEqualTo(VedicTopLevelRoute.Study)
        assertThat(navigator.isAtTopLevelRoot).isTrue()
    }

    @Test
    fun openAiWithContextSwitchesToAiTabAndConsumesPayloadOnce() {
        val navigator = VedicNavigator()
        navigator.selectTab(VedicTopLevelRoute.Notes)

        val payload = PendingAiLaunchContext(
            prompt = "Summarize my reflection on karma yoga",
            modeName = "NOTE_SUMMARIZER",
            focusPassageUrn = "vedic:bg:2.47",
            noteId = "note-42",
            includeNotes = true,
        )
        navigator.openAiWithContext(payload)

        assertThat(navigator.currentTab).isEqualTo(VedicTopLevelRoute.Ai)
        assertThat(navigator.pendingAiContext).isEqualTo(payload)
        assertThat(navigator.consumePendingAiContext()).isEqualTo(payload)
        assertThat(navigator.consumePendingAiContext()).isNull()
    }

    @Test
    fun browserChatHistoryAndThreadHandoffsOpenTheAiRoot() {
        val navigator = VedicNavigator()
        listOf(
            PendingAiLaunchContext(openHistory = true),
            PendingAiLaunchContext(conversationId = "browser-chat"),
        ).forEach { context ->
            navigator.selectTab(VedicTopLevelRoute.Ai)
            navigator.navigateTo(SettingsAiRoute)
            navigator.selectTab(VedicTopLevelRoute.Browser)

            navigator.openAiWithContext(context)

            assertThat(navigator.currentDestination).isEqualTo(VedicTopLevelRoute.Ai)
            assertThat(navigator.consumePendingAiContext()).isEqualTo(context)
        }
    }

    @Test
    fun visibleTopLevelTabsExposeBrowserOnlyWhenEnabledAndMaintainStack() {
        val navigator = VedicNavigator()
        assertThat(navigator.visibleTopLevelTabs(includeBrowser = false)).hasSize(5)
        assertThat(navigator.visibleTopLevelTabs(includeBrowser = true)).containsExactly(
            VedicTopLevelRoute.Home,
            VedicTopLevelRoute.Library,
            VedicTopLevelRoute.Study,
            VedicTopLevelRoute.Notes,
            VedicTopLevelRoute.Ai,
            VedicTopLevelRoute.Browser,
        ).inOrder()

        navigator.selectTab(VedicTopLevelRoute.Browser)
        assertThat(navigator.currentTab).isEqualTo(VedicTopLevelRoute.Browser)
        assertThat(navigator.goBack()).isTrue() // returns to Home
        assertThat(navigator.currentTab).isEqualTo(VedicTopLevelRoute.Home)
    }
}
