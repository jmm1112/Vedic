package com.vedic.app.core.common

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class IndicUnicodeNormalizerTest {

    @Test
    fun canonicalNfcPreservesVedicAccentsAndStripsBom() {
        val raw = "\uFEFFअ॒ग्निमी॑ळे पु॒रोहि॑तं॥१॥"
        val canonical = IndicUnicodeNormalizer.canonicalNfc(raw)
        assertTrue(canonical.contains('\u0951'))
        assertTrue(canonical.contains('\u0952'))
        assertTrue(!canonical.startsWith("\uFEFF"))
    }

    @Test
    fun normalizeForSearchFoldsIastAndVedicMarksButPreservesIndicScript() {
        val vedic = "अ॒ग्निमी॑ळे"
        assertEquals("अग्निमीळे", IndicUnicodeNormalizer.normalizeForSearch(vedic))

        val iast = "karmaṇy evādhikāras te"
        assertEquals("karmany evadhikaras te", IndicUnicodeNormalizer.normalizeForSearch(iast))

        val odia = "ଧର୍ମକ୍ଷେତ୍ରେ କୁରୁକ୍ଷେତ୍ରେ"
        assertEquals("ଧର୍ମକ୍ଷେତ୍ରେ କୁରୁକ୍ଷେତ୍ରେ", IndicUnicodeNormalizer.normalizeForSearch(odia))
    }

    @Test
    fun sha256ProducesDeterministicDigest() {
        val h1 = Sha256Hasher.hashUtf8("धर्मक्षेत्रे कुरुक्षेत्रे")
        val h2 = Sha256Hasher.hashUtf8("धर्मक्षेत्रे कुरुक्षेत्रे")
        assertEquals(64, h1.length)
        assertEquals(h1, h2)
    }
}
