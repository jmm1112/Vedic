package com.vedic.app.core.model

import org.junit.Assert.assertEquals
import org.junit.Test

class PassageUrnResolverTest {

    @Test
    fun resolvesKnownScripturePrefixesAcrossCorpus() {
        assertEquals("bhagavad-gita", PassageUrnResolver.scriptureIdFromUrn("vedic:bg:2.47"))
        assertEquals("ramcharitmanas", PassageUrnResolver.scriptureIdFromUrn("vedic:rcm:1.1"))
        assertEquals("odia-bhagabata", PassageUrnResolver.scriptureIdFromUrn("vedic:ob:1.1.1"))
        assertEquals("ashtavakra-gita", PassageUrnResolver.scriptureIdFromUrn("vedic:ag:1.1"))
        assertEquals("vivekachudamani", PassageUrnResolver.scriptureIdFromUrn("vedic:vc:20"))
        assertEquals("principal-upanishads", PassageUrnResolver.scriptureIdFromUrn("vedic:up:isha.1"))
        assertEquals("samaveda-griffith", PassageUrnResolver.scriptureIdFromUrn("vedic:sv:1.1"))
        assertEquals("mahabharata-bhishma", PassageUrnResolver.scriptureIdFromUrn("vedic:mbh:6.1"))
        assertEquals("valmiki-ramayana", PassageUrnResolver.scriptureIdFromUrn("vedic:ram:1.1.1"))
        assertEquals("ramopakhyana", PassageUrnResolver.scriptureIdFromUrn("vedic:ro:3.257.1"))
        assertEquals("patanjali-yoga-sutras", PassageUrnResolver.scriptureIdFromUrn("vedic:ys:1.1"))
        assertEquals("manu-smriti-contextual", PassageUrnResolver.scriptureIdFromUrn("vedic:ms:1.1"))
        assertEquals("parashara-smriti", PassageUrnResolver.scriptureIdFromUrn("vedic:ps:1.1"))
        assertEquals("devi-mahatmyam", PassageUrnResolver.scriptureIdFromUrn("vedic:dm:1.1"))
        assertEquals("markandeya-purana", PassageUrnResolver.scriptureIdFromUrn("vedic:mp:1.1"))
        assertEquals("bhagavata-purana", PassageUrnResolver.scriptureIdFromUrn("vedic:bp:1.1.1"))
        assertEquals("charaka-samhita", PassageUrnResolver.scriptureIdFromUrn("vedic:cs:1.1"))
        assertEquals("yoga-vasishtha", PassageUrnResolver.scriptureIdFromUrn("vedic:yvas:1.1.1"))
        assertEquals("rigveda", PassageUrnResolver.scriptureIdFromUrn("vedic:rv:1.1.1"))
        assertEquals("yajurveda", PassageUrnResolver.scriptureIdFromUrn("vedic:yv:1.1.1.1"))
        assertEquals("atharvaveda", PassageUrnResolver.scriptureIdFromUrn("vedic:av:1.1.1"))
    }

    @Test
    fun fallsBackCleanlyForUnknownOrNonUrnStrings() {
        assertEquals("custom-text", PassageUrnResolver.scriptureIdFromUrn("vedic:custom-text:3.12"))
        assertEquals("bhagavad-gita", PassageUrnResolver.scriptureIdFromUrn("not-a-urn"))
    }
}
