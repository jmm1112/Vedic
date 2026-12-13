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

    @Test
    fun aiPreviewUnwrapsMarkdownWithoutRemovingFencedCodeInsideTheNote() {
        val body = "## Example\r\n\r\n```kotlin\r\nval result = 1\r\n```"
        assertThat(cleanAiFormattedNoteBody("~~~~ MARKDOWN\r\n$body\r\n~~~~")).isEqualTo(body)
        assertThat(cleanAiFormattedNoteBody("```kotlin\nval result = 1\n```")).isEqualTo("```kotlin\nval result = 1\n```")
    }
}
