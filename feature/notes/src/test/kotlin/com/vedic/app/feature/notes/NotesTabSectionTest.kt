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
}
