package com.vedic.app.core.localisation

import com.google.common.truth.Truth.assertThat
import com.vedic.app.core.model.ScriptOption
import org.junit.Test

class IndicTransliteratorTest {

    @Test
    fun devanagariToIastHandlesConjunctsAvagrahaAndVirama() {
        val gita247 = "कर्मण्येवाधिकारस्ते मा फलेषु कदाचन। मा कर्मफलहेतुर्भूर्मा ते सङ्गोऽस्त्वकर्मणि॥"
        val iast = IndicTransliterator.transliterateFromDevanagari(gita247, ScriptOption.IAST)
        assertThat(iast).contains("karmaṇyevādhikāraste mā phaleṣu kadācana")
        assertThat(iast).contains("saṅgo'stvakarmaṇi")
    }

    @Test
    fun devanagariToOdiaProducesCleanOriyaScriptWithDandas() {
        val gita11 = "धर्मक्षेत्रे कुरुक्षेत्रे समवेता युयुत्सवः।"
        val odia = IndicTransliterator.transliterateFromDevanagari(gita11, ScriptOption.ODIA)
        assertThat(odia).contains("ଧର୍ମକ୍ଷେତ୍ରେ")
        assertThat(odia).contains("କୁରୁକ୍ଷେତ୍ରେ")
        assertThat(odia).contains("।")
    }

    @Test
    fun vedicSvaraAccentsFoldCleanlyDuringScriptConversionWhilePreservingTextIdentity() {
        val vedic = "अ॒ग्निमी॑ळे पु॒रोहि॑तं"
        val iast = IndicTransliterator.transliterateFromDevanagari(vedic, ScriptOption.IAST)
        assertThat(iast).isEqualTo("agnimīḷe purohitaṁ")

        val iso = IndicTransliterator.transliterateFromDevanagari("योगः", ScriptOption.ISO_15919)
        assertThat(iso).isEqualTo("yōgaḥ")
    }

    @Test
    fun supportsBengaliGujaratiTeluguKannadaMalayalamAndGurmukhiWithoutUnassignedCodepoints() {
        val sample = "धृतराष्ट्र उवाच कर्मण्येवाधिकारस्ते सङ्गोऽस्त्वकर्मणि॥"
        ScriptOption.entries.forEach { target ->
            val converted = IndicTransliterator.transliterateFromDevanagari(sample, target)
            assertThat(converted).isNotEmpty()
            converted.codePoints().forEach { cp ->
                assertThat(Character.isDefined(cp)).isTrue()
            }
        }
        val short = "कर्मयोगः"
        assertThat(IndicTransliterator.transliterateFromDevanagari(short, ScriptOption.BENGALI)).contains("কর্মযোগঃ")
        assertThat(IndicTransliterator.transliterateFromDevanagari(short, ScriptOption.GUJARATI)).contains("કર્મયોગઃ")
        assertThat(IndicTransliterator.transliterateFromDevanagari(short, ScriptOption.TELUGU)).contains("కర్మయోగః")
        assertThat(IndicTransliterator.transliterateFromDevanagari(short, ScriptOption.KANNADA)).contains("ಕರ್ಮಯೋಗಃ")
        assertThat(IndicTransliterator.transliterateFromDevanagari(short, ScriptOption.MALAYALAM)).contains("കര്മയോഗഃ")
        assertThat(IndicTransliterator.transliterateFromDevanagari(short, ScriptOption.TAMIL)).isNotEmpty()
        assertThat(IndicTransliterator.transliterateFromDevanagari(short, ScriptOption.GURMUKHI)).contains("ਕਰ੍ਮਯੋਗਃ")
    }

    @Test
    fun odiaToDevanagariAndIastConvertsOdiaBhagabataCleanlyWhilePreservingNativeOdia() {
        val odia = "ଓଁ ନମୋ ଭଗବତେ ବାସୁଦେବାୟ ।୧।"
        assertThat(IndicTransliterator.transliterateFromOdia(odia, ScriptOption.ODIA)).isEqualTo(odia)

        val deva = IndicTransliterator.transliterateFromOdia(odia, ScriptOption.DEVANAGARI)
        assertThat(deva).contains("ॐ नमो भगबते बासुदेबाय")
        assertThat(deva).contains("१")

        val iast = IndicTransliterator.transliterateFromOdia(odia, ScriptOption.IAST)
        assertThat(iast).contains("oṁ namo bhagabate")
    }
}
