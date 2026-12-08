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

/**
 * Scripture-specific hero artwork descriptor paired with a bundled classical painting
 * so every scripture in the Immersive Reader renders distinct, character- and theme-matched art offline.
 */
data class ScriptureHeroArtwork(
    val drawableName: String,
    val title: String,
    val charactersOrTheme: String,
    val tradition: String,
    val badgeLabel: String,
    val accentHex: Long,
)

object ScriptureArtworkCatalog {

    private data class HeroRule(
        val matches: (id: String, title: String, cat: String) -> Boolean,
        val build: (id: String, title: String, chapterNumber: Int?) -> ScriptureHeroArtwork,
    )

    private val heroRules: List<HeroRule> = listOf(
        HeroRule(
            matches = { id, _, _ -> "bhagavad" in id || ("gita" in id && "ashtavakra" !in id && "avadhuta" !in id && "govinda" !in id) },
            build = { _, _, ch ->
                val scene = when (ch ?: 1) {
                    in 1..6 -> "Sri Krishna & Arjuna on the Chariot of Kurukshetra"
                    in 7..12 -> "Sri Krishna Reveals Divine Glory & Devotion"
                    else -> "Wisdom of Dharma, Field & Liberation on Kurukshetra"
                }
                ScriptureHeroArtwork(
                    drawableName = "art_bhagavad_gita_1796662580103",
                    title = scene,
                    charactersOrTheme = "Lord Sri Krishna · Arjuna · Dharma & Yoga",
                    tradition = "Classical Pahari Sacred Miniature · Itihasa",
                    badgeLabel = "Kurukshetra",
                    accentHex = 0xFFC86A1E,
                )
            },
        ),
        HeroRule(
            matches = { id, title, _ -> "hanuman" in id || "hanuman" in title || "chalisa" in id },
            build = { _, _, _ ->
                ScriptureHeroArtwork(
                    drawableName = "img_hanuman_bhakti_1796665489573",
                    title = "Sri Hanuman Bearing the Luminous Dronagiri Peak",
                    charactersOrTheme = "Lord Hanuman · Fearless Devotion & Strength",
                    tradition = "Kangra Devotional Painting · Bhakti Stotra",
                    badgeLabel = "Hanuman Bhakti",
                    accentHex = 0xFFD96B1B,
                )
            },
        ),
        HeroRule(
            matches = { id, title, _ -> "ramcharit" in id || "ramcharit" in title || "tulsidas" in title },
            build = { _, _, _ ->
                ScriptureHeroArtwork(
                    drawableName = "img_ramcharitmanas_1796722602800",
                    title = "Goswami Tulsidas Composing Ramcharitmanas by the Ganges",
                    charactersOrTheme = "Goswami Tulsidas · Sri Rama Darbar · Awadhi Bhakti",
                    tradition = "Varanasi Devotional Miniature · Bhakti Itihasa",
                    badgeLabel = "Ramcharitmanas",
                    accentHex = 0xFFC06018,
                )
            },
        ),
        HeroRule(
            matches = { id, title, _ -> "ramopakhyana" in id || "ramopakhyana" in title },
            build = { _, _, _ ->
                ScriptureHeroArtwork(
                    drawableName = "img_ramopakhyana_1796722603411",
                    title = "Sage Markandeya Narrating the Tale of Rama to Yudhishthira",
                    charactersOrTheme = "Rishi Markandeya · Yudhishthira · Draupadi · Vana Parva",
                    tradition = "Pahari Epic Miniature · Mahabharata",
                    badgeLabel = "Ramopakhyana",
                    accentHex = 0xFF3E6B3E,
                )
            },
        ),
        HeroRule(
            matches = { id, _, _ -> "aditya" in id },
            build = { _, _, _ ->
                ScriptureHeroArtwork(
                    drawableName = "art_ramayana_1796662580438",
                    title = "Sage Agastya Imparting Aditya Hridayam to Sri Rama",
                    charactersOrTheme = "Lord Rama · Surya Narayana · Sage Agastya · Yuddha Kanda",
                    tradition = "Traditional Ramayana Sacred Art · Solar Stotra",
                    badgeLabel = "Aditya Hridayam",
                    accentHex = 0xFFD97B1E,
                )
            },
        ),
        HeroRule(
            matches = { id, title, _ -> "ramayan" in id || "ramayan" in title },
            build = { _, _, _ ->
                ScriptureHeroArtwork(
                    drawableName = "art_ramayana_1796662580438",
                    title = "Sri Rama, Devi Sita, Lakshmana & Hanuman",
                    charactersOrTheme = "Lord Rama · Sita · Lakshmana · Hanuman",
                    tradition = "Traditional Ramayana Sacred Art · Itihasa",
                    badgeLabel = "Valmiki Ramayana",
                    accentHex = 0xFFB85D19,
                )
            },
        ),
        HeroRule(
            matches = { id, title, _ -> "mahabharata" in id || "mahabharata" in title },
            build = { _, _, _ ->
                ScriptureHeroArtwork(
                    drawableName = "art_mahabharata_1796662582988",
                    title = "Maharshi Vyasa & The Grand Chronicle of Bharata",
                    charactersOrTheme = "Sage Vyasa · Pandavas · Sri Krishna · Epic Dharma",
                    tradition = "Classical Epic Folio Painting · Itihasa",
                    badgeLabel = "Mahabharata",
                    accentHex = 0xFF8C2D19,
                )
            },
        ),
        HeroRule(
            matches = { id, title, _ -> listOf("hora", "jyotish", "jataka", "narasaraopet").any { it in id } || "jyotish" in title || "hora" in title },
            build = { id, _, _ ->
                val jyotishaTitle = when {
                    "parashara" in id -> "Maharshi Parashara · Brihat Parashara Hora Shastra"
                    "jataka" in id -> "Acharya Varahamihira · Brihat Jataka Celestial Charts"
                    else -> "Maharshi Lagadha · Vedanga Jyotisha & Celestial Observatory"
                }
                ScriptureHeroArtwork(
                    drawableName = "img_jyotisha_hora_1796722606295",
                    title = jyotishaTitle,
                    charactersOrTheme = "Jyotisha Vedanga · Nakshatras, Grahas & Armillary Sphere",
                    tradition = "Astronomical Folio Illumination · Jyotisha",
                    badgeLabel = if ("parashara" in id) "Hora Shastra" else "Jyotisha",
                    accentHex = 0xFF283A6E,
                )
            },
        ),
        HeroRule(
            matches = { id, title, _ -> "yajurveda" in id || "yajurveda" in title },
            build = { _, _, _ ->
                ScriptureHeroArtwork(
                    drawableName = "img_yajurveda_1796722604721",
                    title = "Sacred Yajna Fire Altar & Dawn Mantra Offerings",
                    charactersOrTheme = "Adhvaryu Rishis · Agni · Sacred Yajna Mantras",
                    tradition = "Ancient Shruti Illumination · Yajurveda",
                    badgeLabel = "Yajurveda",
                    accentHex = 0xFFD06A1A,
                )
            },
        ),
        HeroRule(
            matches = { id, title, _ -> "samaveda" in id || "samaveda" in title },
            build = { _, _, _ ->
                ScriptureHeroArtwork(
                    drawableName = "img_samaveda_1796722603839",
                    title = "Udgatr Sages Chanting Melodic Sama Hymns with Veena",
                    charactersOrTheme = "Vedic Musicians · Rudra Veena · Sacred Chants",
                    tradition = "Classical Musical Illumination · Samaveda",
                    badgeLabel = "Samaveda",
                    accentHex = 0xFF2E7D87,
                )
            },
        ),
        HeroRule(
            matches = { id, title, _ -> "atharvaveda" in id || "atharvaveda" in title },
            build = { _, _, _ ->
                ScriptureHeroArtwork(
                    drawableName = "img_atharvaveda_1796722512420",
                    title = "Atharvan Rishis Invoking Peace, Healing Herbs & Cosmic Order",
                    charactersOrTheme = "Atharvan Sages · Healing Herbs · Golden Lotus Pond",
                    tradition = "Mystic Shruti Miniature · Atharvaveda",
                    badgeLabel = "Atharvaveda",
                    accentHex = 0xFF284878,
                )
            },
        ),
        HeroRule(
            matches = { id, title, _ -> "rigveda" in id || "rigveda" in title || "sukta" in id || "mantra" in id || ("veda" in id && "vedanta" !in id && "ayurveda" !in id) },
            build = { id, _, _ ->
                ScriptureHeroArtwork(
                    drawableName = "art_vedas_1796662581988",
                    title = if ("sukta" in id) "Sacred Vedic Suktas · Purusha Sukta & Sri Sukta Chanting" else "Rishis Singing the Hymns of Rigveda to Agni & Surya",
                    charactersOrTheme = "Vedic Rishis · Agni · Surya · Rta (Cosmic Order)",
                    tradition = "Ancient Shruti Sacred Illumination · Veda",
                    badgeLabel = if ("sukta" in id) "Vedic Suktas" else "Rigveda",
                    accentHex = 0xFFCC7722,
                )
            },
        ),
        HeroRule(
            matches = { id, title, _ -> "ashtavakra" in id || "ashtavakra" in title },
            build = { _, _, _ ->
                ScriptureHeroArtwork(
                    drawableName = "img_ashtavakra_gita_1796722510711",
                    title = "Sage Ashtavakra Imparting Non-Dual Wisdom to King Janaka",
                    charactersOrTheme = "Sage Ashtavakra · King Janaka · Court of Mithila",
                    tradition = "Classical Vedanta Painting · Advaita",
                    badgeLabel = "Ashtavakra Gita",
                    accentHex = 0xFFB07D19,
                )
            },
        ),
        HeroRule(
            matches = { id, title, cat ->
                listOf("vivekachudamani", "shiva", "rudra", "shankara", "bhaja", "nirvana", "avadhuta", "dakshinamurti", "advaita").any { it in id } ||
                    "shiva" in title || "shaiva" in cat
            },
            build = { id, _, _ ->
                val advaitaTitle = when {
                    "vivekachudamani" in id -> "Adi Shankara & Dakshinamurti · Crown Jewel of Discrimination"
                    "rudra" in id -> "Sri Rudrashtadhyayi · Sacred Vedic Hymns to Lord Rudra"
                    "tandava" in id -> "Lord Shiva Nataraja · Cosmic Rhythm of Shiva Tandava"
                    "shankara" in id || "bhaja" in id -> "Adi Shankaracharya · Bhaja Govindam & Nirvana Shatkam"
                    "avadhuta" in id -> "Sri Dattatreya · Non-Dual Song of the Avadhuta Gita"
                    else -> "Adi Yogi Dakshinamurti in Silent Wisdom on Kailash"
                }
                ScriptureHeroArtwork(
                    drawableName = "img_shiva_advaita_1796665482030",
                    title = advaitaTitle,
                    charactersOrTheme = "Lord Shiva Dakshinamurti · Advaita & Self-Inquiry",
                    tradition = "Himalayan Kailash Painting · Vedanta & Shaiva",
                    badgeLabel = if ("rudra" in id) "Sri Rudram" else "Advaita · Shiva",
                    accentHex = 0xFF28557A,
                )
            },
        ),
        HeroRule(
            matches = { id, title, _ -> "vasishtha" in id || "vasishtha" in title },
            build = { _, _, _ ->
                ScriptureHeroArtwork(
                    drawableName = "img_yoga_vasishtha_1796722605257",
                    title = "Maharshi Vasishtha Instructing Young Prince Rama in Ayodhya",
                    charactersOrTheme = "Sage Vasishtha · Prince Rama · Consciousness & Inquiry",
                    tradition = "Royal Gurukul Miniature · Vedanta",
                    badgeLabel = "Yoga Vasishtha",
                    accentHex = 0xFF2B6A73,
                )
            },
        ),
        HeroRule(
            matches = { id, title, _ -> listOf("upanishad", "brahma-sutra", "vedanta", "nyaya").any { it in id } || "upanishad" in title },
            build = { id, _, _ ->
                val isNyaya = "nyaya" in id
                ScriptureHeroArtwork(
                    drawableName = "art_upanishads_1796662606132",
                    title = if (isNyaya) "Maharshi Gautama · Classical Academy of Nyaya Logic" else "Guru & Disciple Beneath the Sacred Banyan of Knowledge",
                    charactersOrTheme = if (isNyaya) "Aksapada Gautama · Pramanas & Analytical Reasoning" else "Rishi & Shishya · Atman, Brahman & Silent Inquiry",
                    tradition = "Ashrama Gurukul Miniature · Upanishad & Darshana",
                    badgeLabel = if (isNyaya) "Nyaya Sutras" else "Upanishads",
                    accentHex = 0xFF2E6B4E,
                )
            },
        ),
        HeroRule(
            matches = { id, title, _ -> "odia-bhagabata" in id || "bhagabata" in id || "jagannath" in title },
            build = { _, _, _ ->
                ScriptureHeroArtwork(
                    drawableName = "img_odia_bhagabata_1796722515647",
                    title = "Atibadi Jagannatha Dasa Reciting Odia Bhagabata in Puri",
                    charactersOrTheme = "Jagannatha Dasa · Sri Jagannath · Palm-Leaf Pothi",
                    tradition = "Kalinga Odisha Devotional Painting · Bhakti",
                    badgeLabel = "Odia Bhagabata",
                    accentHex = 0xFFB84323,
                )
            },
        ),
        HeroRule(
            matches = { id, title, _ -> "markandeya" in id || "markandeya" in title },
            build = { _, _, _ ->
                ScriptureHeroArtwork(
                    drawableName = "img_markandeya_purana_1796722516013",
                    title = "Immortal Rishi Markandeya Beholding the Cosmic Waters & Golden Leaf",
                    charactersOrTheme = "Rishi Markandeya · Cosmic Dissolution · Eternal Grace",
                    tradition = "Celestial Puranic Miniature · Purana",
                    badgeLabel = "Markandeya Purana",
                    accentHex = 0xFF1F4B7A,
                )
            },
        ),
        HeroRule(
            matches = { id, title, cat -> listOf("devi", "durga", "shakti", "lalita").any { it in id } || "devi" in title || "shakta" in cat },
            build = { id, _, _ ->
                val isLalita = "lalita" in id
                ScriptureHeroArtwork(
                    drawableName = "art_devi_shakti_1796662607646",
                    title = if (isLalita) "Sri Lalita Tripurasundari · Thousand Sacred Names of Shakti" else "Maa Durga · Radiance of the Supreme Shakti",
                    charactersOrTheme = "Devi Mahamaya · Lalita · Cosmic Grace & Victory",
                    tradition = "Shakta Temple Miniature · Purana & Stotra",
                    badgeLabel = if (isLalita) "Lalita Sahasranama" else "Devi Mahatmyam",
                    accentHex = 0xFF9E1F34,
                )
            },
        ),
        HeroRule(
            matches = { id, title, _ -> listOf("bhagavata", "krishna", "vishnu", "purana", "gita-govinda", "narada").any { it in id } || "purana" in title },
            build = { id, _, _ ->
                val puranaTitle = when {
                    "gita-govinda" in id -> "Sri Jayadeva · Radha & Sri Krishna in Moonlit Vrindavan"
                    "vishnu" in id -> "Lord Sri Mahavishnu · Cosmic Preserver of the Vishnu Purana"
                    "narada" in id -> "Devarshi Narada · Aphorisms of Supreme Devotion"
                    else -> "Sri Krishna · Divine Play & Devotion of the Bhagavata"
                }
                val badge = when {
                    "gita-govinda" in id -> "Gita Govinda"
                    "vishnu" in id -> "Vishnu Purana"
                    else -> "Bhagavata Purana"
                }
                ScriptureHeroArtwork(
                    drawableName = "art_krishna_purana_1796662608591",
                    title = puranaTitle,
                    charactersOrTheme = "Lord Sri Krishna · Sri Vishnu · Supreme Bhakti",
                    tradition = "Vaishnava Classical Miniature · Purana",
                    badgeLabel = badge,
                    accentHex = 0xFF1F5D99,
                )
            },
        ),
        HeroRule(
            matches = { id, title, _ -> listOf("yoga", "patanjali", "hatha", "sankhya").any { it in id } || "yoga" in title },
            build = { id, _, _ ->
                val isSankhya = "sankhya" in id
                ScriptureHeroArtwork(
                    drawableName = "art_yoga_sadhana_1796662610075",
                    title = if (isSankhya) "Acharya Ishvarakrishna · Purusha, Prakriti & Sankhya Darshana" else "Maharshi Patanjali's Path · Himalayan Yogi in Dhyana",
                    charactersOrTheme = "Ashtanga Yoga · Stillness of Mind & Samadhi",
                    tradition = "Contemplative Himalayan Art · Darshana",
                    badgeLabel = if (isSankhya) "Sankhya Karika" else "Yoga Sutras",
                    accentHex = 0xFF3E5C76,
                )
            },
        ),
        HeroRule(
            matches = { id, title, _ -> listOf("manu", "yajnavalkya", "chanakya", "niti").any { it in id } || "manusmriti" in title || "manu smriti" in title },
            build = { id, _, _ ->
                val smritiTitle = when {
                    "yajnavalkya" in id -> "Maharshi Yajnavalkya · Classical Dharmashastra Jurisprudence"
                    "chanakya" in id -> "Acharya Chanakya · Classical Niti Shastra & Statecraft"
                    else -> "Ancient Assembly Hall of Dharma Chakra & Palm-Leaf Jurisprudence"
                }
                val badge = when {
                    "yajnavalkya" in id -> "Yajnavalkya Smriti"
                    "chanakya" in id -> "Chanakya Niti"
                    else -> "Manu Smriti"
                }
                ScriptureHeroArtwork(
                    drawableName = "img_manu_smriti_1796722514213",
                    title = smritiTitle,
                    charactersOrTheme = "Dharma Chakra · Classical Social, Ethical & Legal History",
                    tradition = "Heritage Manuscript Illumination · Smriti & Niti",
                    badgeLabel = badge,
                    accentHex = 0xFF8A4A24,
                )
            },
        ),
        HeroRule(
            matches = { id, title, _ -> "parashara" in id || "parashara" in title },
            build = { _, _, _ ->
                ScriptureHeroArtwork(
                    drawableName = "img_parashara_smriti_1796722515294",
                    title = "Maharshi Parashara Composing Dharmic Treatises in the Himalayas",
                    charactersOrTheme = "Sage Parashara · Himalayan Cedar Hermitage · Dharma",
                    tradition = "Himalayan Ashrama Painting · Smriti",
                    badgeLabel = "Parashara Smriti",
                    accentHex = 0xFF4C6E45,
                )
            },
        ),
        HeroRule(
            matches = { id, title, _ -> listOf("charaka", "sushruta", "ayurveda", "samhita", "smriti", "arthashastra", "dharma").any { it in id } || "ayurveda" in title },
            build = { id, _, _ ->
                val isSushruta = "sushruta" in id
                ScriptureHeroArtwork(
                    drawableName = "img_ayurveda_dharma_1796665481550",
                    title = if (isSushruta) "Acharya Sushruta's Gurukul · Classical Ayurveda & Healing Science" else "Acharya Charaka's Gurukul · Wisdom of Ayurveda & Healing",
                    charactersOrTheme = if (isSushruta) "Acharya Sushruta · Dhanvantari Tradition · Life Science" else "Acharya Charaka · Holistic Medicine & Life Science",
                    tradition = "Palm-Leaf Medical Illumination · Ayurveda",
                    badgeLabel = if (isSushruta) "Sushruta Samhita" else "Charaka Samhita",
                    accentHex = 0xFF7A562E,
                )
            },
        ),
        HeroRule(
            matches = { _, _, cat -> "shruti" in cat || "veda" in cat },
            build = { _, _, _ -> ScriptureHeroArtwork("art_vedas_1796662581988", "Vedic Rishis Around the Sacred Fire", "Shruti · Eternal Hymns & Sacred Chanting", "Vedic Heritage Painting · Shruti", "Shruti", 0xFFCC7722) },
        ),
        HeroRule(
            matches = { _, _, cat -> "upanishad" in cat || "vedanta" in cat },
            build = { _, _, _ -> ScriptureHeroArtwork("art_upanishads_1796662606132", "Forest Ashrama of the Upanishadic Sages", "Guru & Disciple · Knowledge of the Self", "Gurukul Painting · Vedanta", "Vedanta", 0xFF2E6B4E) },
        ),
        HeroRule(
            matches = { _, _, cat -> "purana" in cat },
            build = { _, _, _ -> ScriptureHeroArtwork("art_krishna_purana_1796662608591", "Sacred Puranic Chronicles of Divine Grace", "Devotion · Cosmic Cycles & Sacred Narratives", "Classical Puranic Art · Purana", "Purana", 0xFF1F5D99) },
        ),
        HeroRule(
            matches = { _, _, cat -> "jyotish" in cat },
            build = { _, _, _ -> ScriptureHeroArtwork("img_jyotisha_hora_1796722606295", "Classical Jyotisha Observatory & Celestial Armillary Sphere", "Jyotisha Shastra · Nakshatras & Planetary Astronomy", "Astronomical Folio Illumination · Vedanga", "Jyotisha", 0xFF283A6E) },
        ),
        HeroRule(
            matches = { _, _, cat -> "smriti" in cat || "ayurveda" in cat || "dharma" in cat },
            build = { _, _, _ -> ScriptureHeroArtwork("img_ayurveda_dharma_1796665481550", "Sages of the Gurukul & Palm-Leaf Archives", "Ethics · Healing & Classical Indian Knowledge", "Manuscript Illumination · Smriti", "Smriti", 0xFF7A562E) },
        ),
    )

    fun resolveForScripture(
        scriptureId: String?,
        scriptureCategory: String = "",
        scriptureTitle: String = "",
        chapterNumber: Int? = null,
    ): ScriptureHeroArtwork {
        val id = scriptureId.orEmpty().lowercase()
        val title = scriptureTitle.lowercase()
        val cat = scriptureCategory.lowercase()

        return heroRules.firstOrNull { it.matches(id, title, cat) }?.build(id, title, chapterNumber)
            ?: ScriptureHeroArtwork(
                drawableName = "art_bhagavad_gita_1796662580103",
                title = scriptureTitle.ifBlank { "Sacred Contemplation & Scriptural Wisdom" },
                charactersOrTheme = "Sanatan Dharma · Living Scriptural Tradition",
                tradition = "Classical Indian Sacred Painting",
                badgeLabel = "Sacred Art",
                accentHex = 0xFFB07D19,
            )
    }
}
