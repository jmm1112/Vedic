package com.vedic.app.data.scripture

import com.vedic.app.core.model.AvailabilityStatus
import com.vedic.app.core.model.ScriptureCategory

/**
 * Honest catalog registry listing downloadable Phase 10 scripture packs and explicitly
 * unverified/blocked entries alongside the pre-bundled starter corpus.
 */
object PlannedCatalogRegistry {

    val roadmapItems: List<LibraryRoadmapCatalogItem> = listOf(
        LibraryRoadmapCatalogItem(
            id = "samaveda-griffith",
            category = ScriptureCategory.SHRUTI_VEDAS,
            originalTitle = "सामवेदः",
            romanTitle = "Samaveda Samhita",
            subtitle = "1,794 verses (Ralph T. H. Griffith 1895 Public Domain)",
            languageBadge = "EN PD · Phase 10 Pack",
            availability = AvailabilityStatus.DOWNLOADABLE,
            attributionSummary = "DharmicData Samaveda PD (preserves upstream numbering notes)",
        ),
        LibraryRoadmapCatalogItem(
            id = "principal-upanishads",
            category = ScriptureCategory.UPANISHADS,
            originalTitle = "दशोपनिषदः",
            romanTitle = "Principal Upanishads",
            subtitle = "Isha, Kena, Katha, Prashna, Mundaka, Mandukya, Taittiriya, Aitareya, Chandogya, Brihadaranyaka",
            languageBadge = "SA + EN · Phase 10 Pack",
            availability = AvailabilityStatus.DOWNLOADABLE,
            attributionSummary = "Cleared PD classical editions & GRETIL provenance tracking",
        ),
        LibraryRoadmapCatalogItem(
            id = "valmiki-ramayana",
            category = ScriptureCategory.ITIHASA_EPICS,
            originalTitle = "श्रीमद्वाल्मीकीयरामायणम्",
            romanTitle = "Valmiki Ramayana",
            subtitle = "7 Kandas · 648 Sargas · ~23,592 shlokas",
            languageBadge = "SA + EN (86%) · Phase 10 Pack",
            availability = AvailabilityStatus.DOWNLOADABLE,
            attributionSummary = "Cleared Sanskrit & PD/open-attributed English sections",
        ),
        LibraryRoadmapCatalogItem(
            id = "mahabharata-bori",
            category = ScriptureCategory.ITIHASA_EPICS,
            originalTitle = "महाभारतम्",
            romanTitle = "Mahabharata (Critical Edition & Ganguli PD)",
            subtitle = "18 Parvas · Embedded cross-links to Bhagavad Gita",
            languageBadge = "SA + EN PD · Phase 10 Pack",
            availability = AvailabilityStatus.DOWNLOADABLE,
            attributionSummary = "BORI CE Sanskrit + K. M. Ganguli English PD (1883-1896)",
        ),
        LibraryRoadmapCatalogItem(
            id = "odia-bhagabata",
            category = ScriptureCategory.DEVOTIONAL_REGIONAL,
            originalTitle = "ଓଡ଼ିଆ ଭାଗବତ",
            romanTitle = "Odia Bhagabata (Jagannatha Dasa)",
            subtitle = "12 Skandhas · Classical Odia sacred literature",
            languageBadge = "OR · CC BY-SA 4.0 · Phase 10 Pack",
            availability = AvailabilityStatus.DOWNLOADABLE,
            attributionSummary = "Atibadi Jagannatha Dasa (16th c.); Odia Wikisource CC BY-SA 4.0",
        ),
        LibraryRoadmapCatalogItem(
            id = "ramcharitmanas",
            category = ScriptureCategory.DEVOTIONAL_REGIONAL,
            originalTitle = "श्रीरामचरितमानस",
            romanTitle = "Ramcharitmanas (Goswami Tulsidas)",
            subtitle = "7 Kandas in original Awadhi (tagged language 'awa', not Sanskrit)",
            languageBadge = "AWA · Phase 10 Pack",
            availability = AvailabilityStatus.DOWNLOADABLE,
            attributionSummary = "Public domain classical Awadhi doha-chaupai blocks",
        ),
        LibraryRoadmapCatalogItem(
            id = "bhagavata-purana",
            category = ScriptureCategory.PURANAS,
            originalTitle = "श्रीमद्भागवतपुराणम्",
            romanTitle = "Srimad Bhagavata Purana",
            subtitle = "18 Mahapuranas collection gateway",
            languageBadge = "SA · Phase 10 Pack",
            availability = AvailabilityStatus.DOWNLOADABLE,
            attributionSummary = "Audited classical Puranic text registry",
        ),
        LibraryRoadmapCatalogItem(
            id = "patanjali-yoga-sutras",
            category = ScriptureCategory.PHILOSOPHY_YOGA,
            originalTitle = "पातञ्जलयोगसूत्राणि",
            romanTitle = "Patanjali Yoga Sutras",
            subtitle = "4 Padas · 195 Sutras across Samadhi, Sadhana, Vibhuti, Kaivalya",
            languageBadge = "SA + EN PD · Phase 10 Pack",
            availability = AvailabilityStatus.DOWNLOADABLE,
            attributionSummary = "Classical Sanskrit sutras + Vivekananda / Woods PD notes",
        ),
        LibraryRoadmapCatalogItem(
            id = "manu-smriti-contextual",
            category = ScriptureCategory.DHARMA_SMRITI,
            originalTitle = "मनुस्मृतिः",
            romanTitle = "Dharma Shastra & Smriti Archive",
            subtitle = "Historical, traditional & scholarly contextualized editions",
            languageBadge = "SA + EN PD · Phase 10 Pack",
            availability = AvailabilityStatus.DOWNLOADABLE,
            attributionSummary = "Buhler SBE PD translation with historical framing notes",
        ),
        LibraryRoadmapCatalogItem(
            id = "charaka-samhita",
            category = ScriptureCategory.AYURVEDA,
            originalTitle = "चरकसंहिता",
            romanTitle = "Charaka & Sushruta Samhita",
            subtitle = "Classical historical Ayurvedic knowledge literature (educational only)",
            languageBadge = "SA · Phase 10 Pack",
            availability = AvailabilityStatus.DOWNLOADABLE,
            attributionSummary = "Presented with non-medical historical disclaimer",
        ),
        LibraryRoadmapCatalogItem(
            id = "narasaraopet-hora-sastra",
            category = ScriptureCategory.JYOTISHA_ASTRONOMY,
            originalTitle = "Narasaraopet Hora (Unverified)",
            romanTitle = "Narasaraopet Hora Sastra",
            subtitle = "Unavailable: Audit found only regional Narasaraopet Panchang planetary-hour tables, not an authenticated classical treatise",
            languageBadge = "BLOCKED · Unverified Source",
            availability = AvailabilityStatus.UNAVAILABLE,
            attributionSummary = "Zero fabricated verses; awaits primary treatise verification",
        ),
    )
}
