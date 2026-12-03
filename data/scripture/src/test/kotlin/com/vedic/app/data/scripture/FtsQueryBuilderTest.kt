package com.vedic.app.data.scripture

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class FtsQueryBuilderTest {

    @Test
    fun recognizesCanonicalVerseReferencesAndSanitizesFtsTokens() {
        assertThat(FtsQueryBuilder.extractCanonicalVerseRef("2.47")).isEqualTo("2.47")
        assertThat(FtsQueryBuilder.extractCanonicalVerseRef("BG 13:1")).isEqualTo("13.1")
        assertThat(FtsQueryBuilder.extractCanonicalVerseRef("vedic:bg:18.66")).isEqualTo("18.66")
        assertThat(FtsQueryBuilder.extractCanonicalVerseRef("karma yoga")).isNull()

        assertThat(FtsQueryBuilder.toSafeFtsPrefixQuery("karmaṇy \"yoga\"*")).isEqualTo("karmany* yoga*")
        assertThat(FtsQueryBuilder.toSafeFtsPrefixQuery("   ")).isNull()
    }
}
