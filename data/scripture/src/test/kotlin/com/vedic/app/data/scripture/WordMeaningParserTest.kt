package com.vedic.app.data.scripture

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class WordMeaningParserTest {

    @Test
    fun parsesHyphenatedSanskritCompoundsWithoutSplittingCompoundHyphen() {
        val raw = "dhṛitarāśhtraḥ uvācha—Dhritarashtra said; dharma-kṣhetre—the land of dharma; māmakāḥ—my sons"
        val tokens = WordMeaningParser.parse(raw)
        assertThat(tokens).hasSize(3)
        assertThat(tokens[0].sanskritTerm).isEqualTo("dhṛitarāśhtraḥ uvācha")
        assertThat(tokens[0].meaning).isEqualTo("Dhritarashtra said")
        assertThat(tokens[1].sanskritTerm).isEqualTo("dharma-kṣhetre")
        assertThat(tokens[1].meaning).isEqualTo("the land of dharma")
    }
}
