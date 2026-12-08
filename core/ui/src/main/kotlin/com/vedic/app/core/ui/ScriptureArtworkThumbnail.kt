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
private data class ArtworkDrawableRule(
    val matches: (id: String, title: String, cat: String) -> Boolean,
    val drawableName: String,
)

private val ARTWORK_DRAWABLE_RULES: List<ArtworkDrawableRule> = listOf(
    ArtworkDrawableRule(
        matches = { id, _, _ -> "bhagavad" in id || ("gita" in id && "ashtavakra" !in id && "avadhuta" !in id && "govinda" !in id) },
        drawableName = "art_bhagavad_gita_1796662580103",
    ),
    ArtworkDrawableRule(
        matches = { id, title, _ -> "hanuman" in id || "hanuman" in title || "chalisa" in id },
        drawableName = "img_hanuman_bhakti_1796665489573",
    ),
    ArtworkDrawableRule(
        matches = { id, title, _ -> "ramcharit" in id || "ramcharit" in title || "tulsidas" in title },
        drawableName = "img_ramcharitmanas_1796722602800",
    ),
    ArtworkDrawableRule(
        matches = { id, title, _ -> "ramopakhyana" in id || "ramopakhyana" in title },
        drawableName = "img_ramopakhyana_1796722603411",
    ),
    ArtworkDrawableRule(
        matches = { id, title, _ -> "ramayan" in id || "ramayan" in title || "aditya" in id },
        drawableName = "art_ramayana_1796662580438",
    ),
    ArtworkDrawableRule(
        matches = { id, title, _ -> "mahabharata" in id || "mahabharata" in title },
        drawableName = "art_mahabharata_1796662582988",
    ),
    ArtworkDrawableRule(
        matches = { id, title, _ -> "hora" in id || "jyotish" in id || "jataka" in id || "narasaraopet" in id || "jyotish" in title || "hora" in title },
        drawableName = "img_jyotisha_hora_1796722606295",
    ),
    ArtworkDrawableRule(
        matches = { id, title, _ -> "yajurveda" in id || "yajurveda" in title },
        drawableName = "img_yajurveda_1796722604721",
    ),
    ArtworkDrawableRule(
        matches = { id, title, _ -> "samaveda" in id || "samaveda" in title },
        drawableName = "img_samaveda_1796722603839",
    ),
    ArtworkDrawableRule(
        matches = { id, title, _ -> "atharvaveda" in id || "atharvaveda" in title },
        drawableName = "img_atharvaveda_1796722512420",
    ),
    ArtworkDrawableRule(
        matches = { id, title, _ -> "rigveda" in id || "rigveda" in title || "sukta" in id || "mantra" in id || ("veda" in id && "vedanta" !in id && "ayurveda" !in id) },
        drawableName = "art_vedas_1796662581988",
    ),
    ArtworkDrawableRule(
        matches = { id, title, _ -> "ashtavakra" in id || "ashtavakra" in title },
        drawableName = "img_ashtavakra_gita_1796722510711",
    ),
    ArtworkDrawableRule(
        matches = { id, title, cat ->
            listOf("vivekachudamani", "shiva", "rudra", "shankara", "bhaja", "nirvana", "avadhuta", "dakshinamurti", "advaita").any { it in id } ||
                "shiva" in title || "shaiva" in cat
        },
        drawableName = "img_shiva_advaita_1796665482030",
    ),
    ArtworkDrawableRule(
        matches = { id, title, _ -> "vasishtha" in id || "vasishtha" in title },
        drawableName = "img_yoga_vasishtha_1796722605257",
    ),
    ArtworkDrawableRule(
        matches = { id, title, _ -> "upanishad" in id || "brahma-sutra" in id || "vedanta" in id || "nyaya" in id || "upanishad" in title },
        drawableName = "art_upanishads_1796662606132",
    ),
    ArtworkDrawableRule(
        matches = { id, title, _ -> "odia-bhagabata" in id || "bhagabata" in id || "jagannath" in title },
        drawableName = "img_odia_bhagabata_1796722515647",
    ),
    ArtworkDrawableRule(
        matches = { id, title, _ -> "markandeya" in id || "markandeya" in title },
        drawableName = "img_markandeya_purana_1796722516013",
    ),
    ArtworkDrawableRule(
        matches = { id, title, cat -> "devi" in id || "durga" in id || "shakti" in id || "lalita" in id || "devi" in title || "shakta" in cat },
        drawableName = "art_devi_shakti_1796662607646",
    ),
    ArtworkDrawableRule(
        matches = { id, title, _ ->
            listOf("bhagavata", "krishna", "vishnu", "purana", "gita-govinda", "narada").any { it in id } || "purana" in title
        },
        drawableName = "art_krishna_purana_1796662608591",
    ),
    ArtworkDrawableRule(
        matches = { id, title, _ -> "yoga" in id || "patanjali" in id || "hatha" in id || "sankhya" in id || "yoga" in title },
        drawableName = "art_yoga_sadhana_1796662610075",
    ),
    ArtworkDrawableRule(
        matches = { id, title, _ ->
            listOf("manu", "yajnavalkya", "chanakya", "niti").any { it in id } || "manusmriti" in title || "manu smriti" in title
        },
        drawableName = "img_manu_smriti_1796722514213",
    ),
    ArtworkDrawableRule(
        matches = { id, title, _ -> "parashara" in id || "parashara" in title },
        drawableName = "img_parashara_smriti_1796722515294",
    ),
    ArtworkDrawableRule(
        matches = { id, title, _ ->
            listOf("charaka", "sushruta", "ayurveda", "samhita", "smriti", "arthashastra", "dharma").any { it in id } || "ayurveda" in title
        },
        drawableName = "img_ayurveda_dharma_1796665481550",
    ),
    ArtworkDrawableRule(matches = { _, _, cat -> "shruti" in cat || "veda" in cat }, drawableName = "art_vedas_1796662581988"),
    ArtworkDrawableRule(matches = { _, _, cat -> "upanishad" in cat || "vedanta" in cat }, drawableName = "art_upanishads_1796662606132"),
    ArtworkDrawableRule(matches = { _, _, cat -> "darshana" in cat }, drawableName = "img_shiva_advaita_1796665482030"),
    ArtworkDrawableRule(matches = { _, _, cat -> "itihasa" in cat || "epic" in cat }, drawableName = "art_mahabharata_1796662582988"),
    ArtworkDrawableRule(matches = { _, _, cat -> "purana" in cat }, drawableName = "art_krishna_purana_1796662608591"),
    ArtworkDrawableRule(matches = { _, _, cat -> "bhakti" in cat || "stotra" in cat || "devotional" in cat }, drawableName = "img_hanuman_bhakti_1796665489573"),
    ArtworkDrawableRule(matches = { _, _, cat -> "smriti" in cat || "ayurveda" in cat || "dharma" in cat }, drawableName = "img_ayurveda_dharma_1796665481550"),
    ArtworkDrawableRule(matches = { _, _, cat -> "yoga" in cat }, drawableName = "art_yoga_sadhana_1796662610075"),
    ArtworkDrawableRule(matches = { _, _, cat -> "jyotish" in cat }, drawableName = "img_jyotisha_hora_1796722606295"),
)

fun resolveScriptureArtworkDrawableName(
    scriptureId: String,
    category: String = "",
    romanTitle: String = "",
): String {
    val id = scriptureId.lowercase()
    val title = romanTitle.lowercase()
    val cat = category.lowercase()
    return ARTWORK_DRAWABLE_RULES.firstOrNull { it.matches(id, title, cat) }?.drawableName
        ?: "art_bhagavad_gita_1796662580103"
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
