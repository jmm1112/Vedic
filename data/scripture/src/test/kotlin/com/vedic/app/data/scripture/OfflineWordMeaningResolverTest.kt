package com.vedic.app.data.scripture

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class OfflineWordMeaningResolverTest {

    @Test
    fun extractsAuthenticWordMeaningsForChanakyaNitiOpeningVerse() {
        val text = """
            प्रणम्य शिरसा विष्णुं त्रैलोक्याधिपतिं प्रभुम् ।
            नानाशास्त्रोद्धृतं वक्ष्ये राजनीतिसमुच्चयम् ॥१॥
        """.trimIndent()

        val tokens = OfflineWordMeaningResolver.extractFromText(text, scriptCode = "Deva")

        assertThat(tokens.size).isAtLeast(6)
        assertThat(tokens.any { it.meaning.contains("bowed", ignoreCase = true) }).isTrue()
        assertThat(tokens.any { it.meaning.contains("Vishnu", ignoreCase = true) }).isTrue()
        assertThat(tokens.any { it.meaning.contains("three worlds", ignoreCase = true) }).isTrue()
        assertThat(tokens.any { it.meaning.contains("statecraft", ignoreCase = true) || it.meaning.contains("ethics", ignoreCase = true) }).isTrue()
    }

    @Test
    fun extractsCompoundWordMeaningForPatanjaliYogaSutra() {
        val text = "अथ योगानुशासनम् ॥ १.१ ॥"
        val tokens = OfflineWordMeaningResolver.extractFromText(text, scriptCode = "Deva")

        assertThat(tokens.size).isEqualTo(2)
        assertThat(tokens[0].meaning).contains("now")
        assertThat(tokens[1].meaning.lowercase()).contains("yoga")
        assertThat(tokens[1].meaning.lowercase()).contains("exposition")
    }

    @Test
    fun extractsWordMeaningsForAshtavakraGitaAndVivekachudamani() {
        val ashtavakra = """
            कथं ज्ञानमवाप्नोति कथं मुक्तिर्भविष्यति।
            वैराग्यं च कथं प्राप्तं एतद् ब्रूहि मम प्रभो॥१- १॥
        """.trimIndent()
        val avTokens = OfflineWordMeaningResolver.extractFromText(ashtavakra, scriptCode = "Deva")
        assertThat(avTokens.size).isAtLeast(6)
        assertThat(avTokens.any { it.meaning.contains("detachment", ignoreCase = true) }).isTrue()
        assertThat(avTokens.any { it.meaning.contains("Lord", ignoreCase = true) }).isTrue()

        val viveka = "गोविन्दं परमानन्दं सद्गुरुं प्रणतोऽस्म्यहम् ॥ १ ॥"
        val vcTokens = OfflineWordMeaningResolver.extractFromText(viveka, scriptCode = "Deva")
        assertThat(vcTokens.size).isAtLeast(3)
        assertThat(vcTokens.any { it.meaning.contains("Govinda", ignoreCase = true) }).isTrue()
        assertThat(vcTokens.any { it.meaning.contains("bliss", ignoreCase = true) }).isTrue()
    }

    @Test
    fun extractsWordMeaningsForOdiaBhagabataScript() {
        val odia = "ବାଗୀଶା ଯସ୍ୟ ବଦନେ ଲକ୍ଷ୍ମୀର୍ଯସ୍ୟ ଚ ବକ୍ଷସି । ଯସ୍ୟାସ୍ତେ ହୃଦୟେ ସମ୍ବିତ୍ ତଂ ନୃସିଂହମହଂ ଭଜେ ॥୧"
        val tokens = OfflineWordMeaningResolver.extractFromText(odia, scriptCode = "Orya")

        assertThat(tokens.size).isAtLeast(5)
        assertThat(tokens.any { it.meaning.contains("heart", ignoreCase = true) }).isTrue()
        assertThat(tokens.any { it.meaning.contains("worship", ignoreCase = true) }).isTrue()
    }

    @Test
    fun extractsVedicTermsForEnglishSamavedaGriffith() {
        val english = "Come, Agni, praised with song, to feast and sacrificial offering: sit As Hotar on the holy grass!"
        val tokens = OfflineWordMeaningResolver.extractFromText(english, scriptCode = "Latn")

        assertThat(tokens.size).isAtLeast(4)
        assertThat(tokens.any { it.sanskritTerm.equals("Agni", ignoreCase = true) }).isTrue()
        assertThat(tokens.any { it.sanskritTerm.equals("Hotar", ignoreCase = true) }).isTrue()
    }

    @Test
    fun filtersWikiMarkupLinesFromRigvedaPassages() {
        val rigveda = """
            thumb|नारदपुराणम्- पूर्वार्धः/अध्यायः ५१|अग्निः
            ॐ अग्निमीळे पुरोहितं यज्ञस्य देवमृत्विजम् ।
        """.trimIndent()
        val tokens = OfflineWordMeaningResolver.extractFromText(rigveda, scriptCode = "Deva")

        assertThat(tokens.none { it.sanskritTerm.contains("thumb", ignoreCase = true) }).isTrue()
        assertThat(tokens.any { it.meaning.contains("Om", ignoreCase = true) }).isTrue()
        assertThat(tokens.any { it.meaning.contains("yajna", ignoreCase = true) }).isTrue()
    }

    @Test
    fun hindiLexiconCoversEveryEnglishLexiconKeyAndResolvesHindiAcrossAllScriptures() {
        assertThat(DEVA_LEXICON_HI.keys).containsAtLeastElementsIn(EXACT_LEXICON.keys)
        assertThat(DEVA_LEXICON_HI.keys).containsAtLeastElementsIn(STEM_LEXICON.keys)
        assertThat(ENGLISH_VEDIC_LEXICON_HI.keys).containsAtLeastElementsIn(ENGLISH_VEDIC_LEXICON.keys)

        val yogaHi = OfflineWordMeaningResolver.extractFromText(
            originalText = "अथ योगानुशासनम् ॥ १.१ ॥",
            scriptCode = "Deva",
            targetLanguageCode = "hi",
        )
        assertThat(yogaHi).hasSize(2)
        assertThat(yogaHi[0].sanskritTerm).contains("अथ")
        assertThat(yogaHi[0].meaning).contains("मङ्गल आरम्भ")
        assertThat(yogaHi[1].meaning).contains("योग")
        assertThat(yogaHi[1].meaning).contains("अनुशासन")

        val samavedaHi = OfflineWordMeaningResolver.extractFromText(
            originalText = "Come, Agni, praised with song, to feast and sacrificial offering!",
            scriptCode = "Latn",
            targetLanguageCode = "hi",
        )
        assertThat(samavedaHi.any { it.meaning.contains("अग्नि") }).isTrue()

        val odiaHi = OfflineWordMeaningResolver.extractFromText(
            originalText = "ବାଗୀଶା ଯସ୍ୟ ବଦନେ ଲକ୍ଷ୍ମୀର୍ଯସ୍ୟ ଚ ବକ୍ଷସି ।",
            scriptCode = "Orya",
            targetLanguageCode = "hi",
        )
        assertThat(odiaHi.any { it.meaning.contains("लक्ष्मी") }).isTrue()
    }
}
