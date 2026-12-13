package com.vedic.app.core.ui

import androidx.compose.ui.text.font.FontWeight
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CompactMarkdownPreviewTest {
    @Test
    fun rendersHeadingsEmphasisAndListMarkersForNoteCards() {
        val preview = compactMarkdownPreview("## Study plan\n\n- Read **Chapter 2**\n- Revisit _notes_")

        assertEquals("Study plan\n• Read Chapter 2\n• Revisit notes", preview.text)
        assertTrue(preview.spanStyles.any { it.item.fontWeight == FontWeight.Bold && it.start == 0 })
    }
}
