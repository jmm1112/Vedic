package com.vedic.app.core.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PassageUrnTest {

    @Test
    fun parsesCanonicalAndEditionUrnsCorrectly() {
        val canonical = PassageUrn("vedic:bg:2.47")
        assertEquals("bg", canonical.workSlug)
        assertNull(canonical.editionSlug)
        assertEquals("2.47", canonical.hierarchyPath)

        val editionQualified = canonical.withEdition("gita-unlicense")
        assertEquals("vedic:bg@gita-unlicense:2.47", editionQualified.value)
        assertEquals("gita-unlicense", editionQualified.editionSlug)
        assertEquals(canonical, editionQualified.canonical())
    }

    @Test
    fun rejectsMalformedUrnsSafely() {
        assertNull(PassageUrn.parseOrNull("invalid:bg:2.47"))
        assertNull(PassageUrn.parseOrNull("vedic:BG:2.47"))
        assertNull(PassageUrn.parseOrNull("vedic:bg:"))
    }
}
