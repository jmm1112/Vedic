package com.vedic.app.feature.library

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class LibraryFilterTest {

    @Test
    fun sortOrderCoversRecentTitleAndVerseCounts() {
        assertThat(LibrarySortOrder.entries.map { it.label })
            .containsExactly("Recently Read", "Title A–Z", "Most Passages")
            .inOrder()
    }
}
