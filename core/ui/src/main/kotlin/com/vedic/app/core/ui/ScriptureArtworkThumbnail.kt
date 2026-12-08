package com.vedic.app.core.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Resolves the bundled sacred artwork drawable resource name for any scripture ID and category.
 * Maps iconic Hindu scriptures (Bhagavad Gita, Ramayana, Mahabharata, Vedas, Upanishads,
 * Devi Mahatmyam, Bhagavata Purana, Yoga Sutras, etc.) to cohesive classical Indian paintings.
 */
fun resolveScriptureArtworkDrawableName(
    scriptureId: String,
    category: String = "",
    romanTitle: String = "",
): String {
    val id = scriptureId.lowercase()
    val title = romanTitle.lowercase()
    val cat = category.lowercase()

    return when {
        // 1. Bhagavad Gita
        "bhagavad" in id || ("gita" in id && "ashtavakra" !in id && "avadhuta" !in id && "govinda" !in id) ->
            "art_bhagavad_gita_1796662580103"

        // 2. Hanuman Chalisa / Bhakti Stotras
        "hanuman" in id || "hanuman" in title || "chalisa" in id ->
            "img_hanuman_bhakti_1796665489573"

        // 3. Ramcharitmanas (unique Tulsidas + Varanasi ghats)
        "ramcharit" in id || "ramcharit" in title || "tulsidas" in title ->
            "img_ramcharitmanas_1796722602800"

        // 4. Ramopakhyana (unique Markandeya & Yudhishthira forest narration)
        "ramopakhyana" in id || "ramopakhyana" in title ->
            "img_ramopakhyana_1796722603411"

        // 5. Valmiki Ramayana & Aditya Hridayam (Yuddha Kanda)
        "ramayan" in id || "ramayan" in title || "aditya" in id ->
            "art_ramayana_1796662580438"

        // 6. Mahabharata
        "mahabharata" in id || "mahabharata" in title ->
            "art_mahabharata_1796662582988"

        // 7. Jyotisha / Hora Shastra (must precede Parashara Smriti & Veda checks)
        "hora" in id || "jyotish" in id || "jataka" in id || "narasaraopet" in id ||
            "jyotish" in title || "hora" in title ->
            "img_jyotisha_hora_1796722606295"

        // 8–11. Four Vedas & Vedic Suktas/Mantras — each with its own unique painting
        "yajurveda" in id || "yajurveda" in title ->
            "img_yajurveda_1796722604721"

        "samaveda" in id || "samaveda" in title ->
            "img_samaveda_1796722603839"

        "atharvaveda" in id || "atharvaveda" in title ->
            "img_atharvaveda_1796722512420"

        "rigveda" in id || "rigveda" in title || "sukta" in id || "mantra" in id ||
            ("veda" in id && "vedanta" !in id && "ayurveda" !in id) ->
            "art_vedas_1796662581988"

        // 12. Ashtavakra Gita (unique Ashtavakra & King Janaka in Mithila)
        "ashtavakra" in id || "ashtavakra" in title ->
            "img_ashtavakra_gita_1796722510711"

        // 13. Vivekachudamani, Adi Shankara Stotras, Rudrashtadhyayi & Shiva / Advaita
        "vivekachudamani" in id || "shiva" in id || "rudra" in id || "shankara" in id ||
            "bhaja" in id || "nirvana" in id || "avadhuta" in id || "dakshinamurti" in id ||
            "advaita" in id || "shiva" in title || "shaiva" in cat ->
            "img_shiva_advaita_1796665482030"

        // 14. Yoga Vasishtha (unique Vasishtha teaching young Prince Rama)
        "vasishtha" in id || "vasishtha" in title ->
            "img_yoga_vasishtha_1796722605257"

        // 15. Principal Upanishads & Nyaya Darshana
        "upanishad" in id || "brahma-sutra" in id || "vedanta" in id || "nyaya" in id ||
            "upanishad" in title ->
            "art_upanishads_1796662606132"

        // 16. Odia Bhagabata (unique Jagannatha Dasa & Puri Jagannath temple)
        "odia-bhagabata" in id || "bhagabata" in id || "jagannath" in title ->
            "img_odia_bhagabata_1796722515647"

        // 17. Markandeya Purana (unique cosmic waters & banyan leaf vision)
        "markandeya" in id || "markandeya" in title ->
            "img_markandeya_purana_1796722516013"

        // 18. Devi Mahatmyam / Lalita Sahasranama / Shakti
        "devi" in id || "durga" in id || "shakti" in id || "lalita" in id ||
            "devi" in title || "shakta" in cat ->
            "art_devi_shakti_1796662607646"

        // 19. Bhagavata Purana, Vishnu Purana & Gita Govinda
        "bhagavata" in id || "krishna" in id || "vishnu" in id ||
            "purana" in id || "gita-govinda" in id || "narada" in id || "purana" in title ->
            "art_krishna_purana_1796662608591"

        // 20. Patanjali Yoga Sutras & Sankhya Karika
        "yoga" in id || "patanjali" in id || "hatha" in id || "sankhya" in id ||
            "yoga" in title ->
            "art_yoga_sadhana_1796662610075"

        // 21. Manu Smriti, Yajnavalkya Smriti & Chanakya Niti (Dharma Chakra & jurisprudence hall)
        "manu" in id || "manusmriti" in title || "manu smriti" in title ||
            "yajnavalkya" in id || "chanakya" in id || "niti" in id ->
            "img_manu_smriti_1796722514213"

        // 22. Parashara Smriti (unique Himalayan cedar hermitage)
        "parashara" in id || "parashara" in title ->
            "img_parashara_smriti_1796722515294"

        // 23. Charaka Samhita, Sushruta Samhita & Ayurveda
        "charaka" in id || "sushruta" in id || "ayurveda" in id || "samhita" in id ||
            "smriti" in id || "arthashastra" in id || "dharma" in id || "ayurveda" in title ->
            "img_ayurveda_dharma_1796665481550"

        // Category fallbacks
        "shruti" in cat || "veda" in cat -> "art_vedas_1796662581988"
        "upanishad" in cat || "vedanta" in cat -> "art_upanishads_1796662606132"
        "darshana" in cat -> "img_shiva_advaita_1796665482030"
        "itihasa" in cat || "epic" in cat -> "art_mahabharata_1796662582988"
        "purana" in cat -> "art_krishna_purana_1796662608591"
        "bhakti" in cat || "stotra" in cat || "devotional" in cat -> "img_hanuman_bhakti_1796665489573"
        "smriti" in cat || "ayurveda" in cat || "dharma" in cat -> "img_ayurveda_dharma_1796665481550"
        "yoga" in cat -> "art_yoga_sadhana_1796662610075"
        "jyotish" in cat -> "img_jyotisha_hora_1796722606295"
        else -> "art_bhagavad_gita_1796662580103"
    }
}

/**
 * Renders a rounded sacred miniature artwork thumbnail for a scripture in Library cards,
 * Scripture Overview headers, and Reading recommendations.
 */
@Composable
fun ScriptureArtworkThumbnail(
    scriptureId: String,
    category: String,
    romanTitle: String,
    fallbackGlyph: String,
    size: Dp = 64.dp,
    shape: Shape = RoundedCornerShape(16.dp),
    borderColor: Color = MaterialTheme.colorScheme.primary.copy(alpha = 0.28f),
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val drawableName = remember(scriptureId, category, romanTitle) {
        resolveScriptureArtworkDrawableName(scriptureId, category, romanTitle)
    }
    val resId = remember(drawableName, context.packageName) {
        runCatching {
            val primary = context.resources.getIdentifier(drawableName, "drawable", context.packageName)
            if (primary != 0) {
                primary
            } else {
                context.resources.getIdentifier(
                    "art_bhagavad_gita_1796662580103",
                    "drawable",
                    context.packageName,
                )
            }
        }.getOrDefault(0)
    }

    Surface(
        modifier = modifier.size(size),
        shape = shape,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        border = BorderStroke(1.dp, borderColor),
        shadowElevation = 2.dp,
    ) {
        if (resId != 0) {
            Image(
                painter = painterResource(id = resId),
                contentDescription = "$romanTitle sacred artwork",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(shape),
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                MaterialTheme.colorScheme.primaryContainer,
                                MaterialTheme.colorScheme.secondaryContainer,
                            ),
                        ),
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = fallbackGlyph.take(2),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
            }
        }
    }
}
