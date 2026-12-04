package com.vedic.app.core.artwork

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class ArtworkCatalogTest {

    @Test
    fun allChaptersOneToEighteenMapToAttributedOpenAccessArtworks() {
        for (ch in 1..18) {
            val art = OpenAccessArtworkCatalog.resolveForChapter(ch)
            assertThat(art.title).isNotEmpty()
            assertThat(art.licenseName).containsMatch("CC0|Public Domain|CC BY-SA")
            assertThat(art.sourceInstitution).isNotEmpty()
            assertThat(art.imageUrl).startsWith("https://upload.wikimedia.org/")
        }
    }
}
