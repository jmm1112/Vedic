package com.vedic.app.feature.library

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class LibraryFilterTest {

    @Test
    fun availabilityFilterCoversBundledAndAllStates() {
        assertThat(LibraryAvailabilityFilter.entries.map { it.label })
            .containsExactly("All", "Bundled Offline", "Favorites")
            .inOrder()
    }
}
