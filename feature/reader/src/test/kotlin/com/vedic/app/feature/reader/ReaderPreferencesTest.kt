package com.vedic.app.feature.reader

import com.google.common.truth.Truth.assertThat
import com.vedic.app.core.model.ReaderMode
import com.vedic.app.core.model.ReaderPreferences
import com.vedic.app.core.model.ReaderSectionType
import org.junit.Test

class ReaderPreferencesTest {

    @Test
    fun allSixteenReaderSectionsAndThirteenModesAreRegistered() {
        assertThat(ReaderSectionType.entries).hasSize(16)
        assertThat(ReaderMode.entries).hasSize(13)
    }

    @Test
    fun originalOnlyAndTranslationOnlyModesFilterSectionsPredictably() {
        val originalOnly = ReaderViewModel.visibleSectionsForMode(
            ReaderPreferences(readerMode = ReaderMode.ORIGINAL_ONLY),
        )
        assertThat(originalOnly).containsExactly(
            ReaderSectionType.VERSE_HEADER,
            ReaderSectionType.ORIGINAL_TEXT,
            ReaderSectionType.TRANSLITERATION,
        ).inOrder()

        val translationOnly = ReaderViewModel.visibleSectionsForMode(
            ReaderPreferences(readerMode = ReaderMode.TRANSLATION_ONLY),
        )
        assertThat(translationOnly).containsExactly(
            ReaderSectionType.VERSE_HEADER,
            ReaderSectionType.PRIMARY_TRANSLATION,
            ReaderSectionType.SECONDARY_TRANSLATIONS,
            ReaderSectionType.SIMPLE_MEANING,
        ).inOrder()
    }
}
