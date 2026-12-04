package com.vedic.app.core.artwork

data class SacredArtworkRecord(
    val id: String,
    val title: String,
    val artistOrTradition: String,
    val era: String,
    val sourceInstitution: String,
    val licenseName: String,
    val licenseUrl: String,
    val imageUrl: String,
    val accentHex: Long,
    val chapterScope: IntRange,
)

/**
 * Curated museum-verified Open Access (CC0 1.0 / Public Domain / CC BY-SA 4.0) Indian artworks
 * mapped contextually to scripture chapters, preserving explicit attribution and license links.
 */
object OpenAccessArtworkCatalog {

    val entries: List<SacredArtworkRecord> = listOf(
        SacredArtworkRecord(
            id = "met-vishnu-garuda",
            title = "Vishnu Seated on Garuda with Consorts",
            artistOrTradition = "North Indian Pahari School",
            era = "ca. 1730",
            sourceInstitution = "The Metropolitan Museum of Art",
            licenseName = "CC0 1.0 Public Domain",
            licenseUrl = "https://creativecommons.org/publicdomain/zero/1.0/",
            imageUrl = "https://upload.wikimedia.org/wikipedia/commons/9/91/Vishnu_on_Garuda_MET_DP-18171-001.jpg",
            accentHex = 0xFFB07D19,
            chapterScope = 1..3,
        ),
        SacredArtworkRecord(
            id = "konark-sun-wheel",
            title = "Carved Stone Wheel (Surya Ratha Chakra), Konark Sun Temple",
            artistOrTradition = "Kalinga Temple Architecture, Puri, Odisha",
            era = "13th Century CE",
            sourceInstitution = "Wikimedia Commons (Odisha Heritage)",
            licenseName = "CC BY-SA 4.0",
            licenseUrl = "https://creativecommons.org/licenses/by-sa/4.0/",
            imageUrl = "https://upload.wikimedia.org/wikipedia/commons/b/b3/Stone_wheel_engraved_in_the_13th_century_built_Konark_Sun_Temple_in_Orissa%2C_India.jpg",
            accentHex = 0xFFC85A17,
            chapterScope = 4..6,
        ),
        SacredArtworkRecord(
            id = "met-bhagavata-purana-leaf",
            title = "Illuminated Page from a Dispersed Bhagavata Purana",
            artistOrTradition = "North Indian Manuscript Workshop",
            era = "18th Century",
            sourceInstitution = "The Metropolitan Museum of Art",
            licenseName = "CC0 1.0 Public Domain",
            licenseUrl = "https://creativecommons.org/publicdomain/zero/1.0/",
            imageUrl = "https://upload.wikimedia.org/wikipedia/commons/2/29/MET_DP156150.jpg",
            accentHex = 0xFF7B1E2B,
            chapterScope = 7..9,
        ),
        SacredArtworkRecord(
            id = "met-krishna-govardhana-miskin",
            title = "Krishna Holds Up Mount Govardhana to Shelter Braj",
            artistOrTradition = "Miskin (Mughal Imperial Folio)",
            era = "ca. 1590–1595",
            sourceInstitution = "The Metropolitan Museum of Art",
            licenseName = "Public Domain",
            licenseUrl = "https://creativecommons.org/publicdomain/mark/1.0/",
            imageUrl = "https://upload.wikimedia.org/wikipedia/commons/6/6e/Krishna_Holds_Up_Mount_Govardhan_to_Shelter_the_Villagers_of_Braj%2C_ca.1590%E2%80%9395%2C_The_Met.jpg",
            accentHex = 0xFF1D5C96,
            chapterScope = 10..12,
        ),
        SacredArtworkRecord(
            id = "met-malwa-krishna-trivakra",
            title = "Krishna Accepts an Offering of Devotion (Malwa Series)",
            artistOrTradition = "Malwa Miniature Tradition, Central India",
            era = "ca. 1650",
            sourceInstitution = "The Metropolitan Museum of Art",
            licenseName = "CC0 1.0 Public Domain",
            licenseUrl = "https://creativecommons.org/publicdomain/zero/1.0/",
            imageUrl = "https://upload.wikimedia.org/wikipedia/commons/9/92/MET_DP152284.jpg",
            accentHex = 0xFF1B6B4F,
            chapterScope = 13..15,
        ),
        SacredArtworkRecord(
            id = "konark-main-temple",
            title = "Konark Sun Temple Chariot Mandapa, Odisha",
            artistOrTradition = "Eastern Ganga Dynasty Craftsmen",
            era = "13th Century CE",
            sourceInstitution = "Wikimedia Commons (Odisha Heritage)",
            licenseName = "CC BY-SA 4.0",
            licenseUrl = "https://creativecommons.org/licenses/by-sa/4.0/",
            imageUrl = "https://upload.wikimedia.org/wikipedia/commons/c/c4/Konark_Sun_Temple_Puri_district%2C_Odisha%2C_India.jpg",
            accentHex = 0xFF8A5A36,
            chapterScope = 16..18,
        ),
    )

    fun resolveForChapter(chapterNumber: Int?): SacredArtworkRecord {
        val ch = chapterNumber ?: 2
        return entries.firstOrNull { ch in it.chapterScope } ?: entries.first()
    }
}
