package com.vedic.app.feature.notes

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class NotesTabSectionTest {

    @Test
    fun notesTabCoversVedicKnowledgeHubSectionsInOrder() {
        assertThat(NotesTabSection.entries.map { it.label })
            .containsExactly(
                "All Notes",
                "Pinned",
                "Bookmarks",
                "Highlights",
                "Saved Words",
                "Scripture Refs",
                "Notebooks",
                "Collections",
                "AI-Assisted",
                "Recent",
                "Archived",
                "Graph",
                "Trash",
            )
            .inOrder()
    }

    @Test
    fun emptyChecklistDraftIsDetectedAsEffectivelyEmpty() {
        assertThat(isEffectivelyEmptyNote("", "", "")).isTrue()
        assertThat(isEffectivelyEmptyNote("", "- [ ] ", "")).isTrue()
        assertThat(isEffectivelyEmptyNote("  ", "- [ ] \n- [x]   \n", "")).isTrue()
        assertThat(isEffectivelyEmptyNote("", "- [ ] Read BG 2.47", "")).isFalse()
        assertThat(isEffectivelyEmptyNote("Morning Tasks", "- [ ] ", "")).isFalse()
    }

    @Test
    fun cleanAiFormattedNoteBodyStripsOuterMarkdownFence() {
        val wrapped = "```markdown\n## Karma Yoga\n- Act without attachment\n```"
        assertThat(cleanAiFormattedNoteBody(wrapped)).isEqualTo("## Karma Yoga\n- Act without attachment")
    }
}
