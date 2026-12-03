package com.vedic.app.feature.search

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class SearchSuggestionsTest {

    @Test
    fun suggestedQueriesCoverReferenceSanskritIastAndEnglish() {
        assertThat(SearchViewModel.suggestedQueries).containsAtLeast("2.47", "karmany", "धर्मक्षेत्रे", "inaction")
    }
}
