package com.vedic.app.feature.notes

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class NotesTabSectionTest {

    @Test
    fun notesTabCoversPkmSectionsIncludingBookmarksHighlightsNotebooksGraphAndTrash() {
        assertThat(NotesTabSection.entries.map { it.label })
            .containsExactly("Notes", "Bookmarks", "Highlights", "Notebooks", "Graph", "Trash")
            .inOrder()
    }
}
