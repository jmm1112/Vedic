# Scripture Catalog — Vedic

This catalog defines the extensible hierarchy, target coverage, and phased availability status of Vedic's scripture library. Unavailable or unverified texts are never misrepresented as complete.

## Availability Tiers
- **Tier A — Bundled Offline Starter (Phase 3):** Complete Bhagavad Gita (`vedic:bg:*`) with verified translations & classical commentaries.
- **Tier B — Verified Open-License Downloadable Packs (Phase 10):** Samaveda (Griffith PD), Mahabharata BORI CE (via DharmicData/CC0/public sources audited per work), Valmiki Ramayana, Ramcharitmanas (Awadhi), Odia Bhagabata (`or.wikisource.org` CC BY-SA 4.0), Principal Upanishads, Patanjali Yoga Sutras, Devi Mahatmyam, Manu Smriti (Buhler PD), Vishnu/Shiva Sahasranama, Hanuman Chalisa.
- **Tier C — Academic / NonCommercial-Restricted or Pending Clearance:** GRETIL `CC BY-NC-SA 4.0` corpora (Vedic/Purana/Ayurveda/Darshana TEI files via `art-hinduism` / GRETIL) require matching NC-compatible distribution policy or separate PD digitization. Scraped `vedicheritage.gov.in` Rigveda/Yajurveda/Atharvaveda from `DharmicData` are **excluded** pending IGNCA written permission or substitution with verified GRETIL/PD editions.
- **Blocked / Unverified:** *Narasaraopet Hora Sastra* — initial bibliographic check indicates *Narasaraopet Hora* refers to modern local Panchang planetary-hour (Hora) calculation tables for Narasaraopet, Andhra Pradesh rather than an established classical Sanskrit Jyotisha shastra. Held out of import unless user provides exact edition details.

## Master Catalog Matrix

| Category | Work (`slug`) | Hierarchy | Original Language | Target Phase | Source Verification |
| --- | --- | --- | --- | --- | --- |
| **Itihasa** | Srimad Bhagavad Gita (`bg`) | Chapter -> Verse | Sanskrit | Phase 3 (Bundled) | `gita/gita` + `DharmicData` cross-checked |
| **Itihasa** | Valmiki Ramayana (`vr`) | Kanda -> Sarga -> Shloka | Sanskrit | Phase 10 | `DharmicData` / `Valmiki_Ramayan_Dataset` (audit IITK rights) |
| **Itihasa** | Mahabharata (`mbh`) | Parva -> Adhyaya -> Shloka | Sanskrit | Phase 10 | `DharmicData` BORI CE + Ganguli PD (`sacred-texts`) |
| **Itihasa** | Ashtavakra Gita (`ag`), Uddhava Gita, Harivamsha, Adhyatma Ramayana | Section -> Chapter -> Verse | Sanskrit | Phase 10 | GRETIL / Wikisource / Sanskrit Documents audit |
| **Shruti** | Rigveda (`rv`), Shukla & Krishna Yajurveda, Samaveda (`sv`), Atharvaveda (`av`) | Mandala/Kanda -> Sukta -> Mantra | Vedic Sanskrit | Phase 10 | Griffith PD (`sv`), GRETIL `CC BY-NC-SA` (`rv`/`av`), PD Sacred Texts |
| **Upanishads** | Principal 13 (`isha`..`maitri`) + 108 collection | Adhyaya -> Khanda -> Mantra | Sanskrit | Phase 10 | Sacred Texts (Max Muller PD), GRETIL, Wikisource |
| **Puranas** | 18 Mahapuranas + Devi Mahatmyam + Devi Bhagavata + Lalita Sahasranama | Skandha/Khanda -> Adhyaya -> Shloka | Sanskrit | Phase 10 | GRETIL / Wilson Vishnu Purana PD / Wikisource |
| **Regional / Devotional** | Ramcharitmanas (`rcm`) | Kanda -> Doha/Chaupai | Awadhi | Phase 10 | `DharmicData` (check IITK reuse) / Wikisource |
| **Regional / Devotional** | Odia Bhagabata (`obg` by Jagannatha Dasa) | Skandha -> Adhyaya -> Pada | Odia | Phase 10 | `or.wikisource.org` (`CC BY-SA 4.0`) |
| **Regional / Devotional** | Hanuman Chalisa, Sundarkand, Vinaya Patrika, Vishnu/Shiva Sahasranama, Aditya Hridayam | Stotra / Verse | Awadhi / Sanskrit | Phase 10 | Wikisource / Public Domain |
| **Dharma Shastra** | Manu, Yajnavalkya, Parashara, Narada Smriti | Adhyaya -> Shloka | Sanskrit | Phase 10 | Buhler PD / GRETIL (presented with historical context) |
| **Darshana & Yoga** | Patanjali Yoga Sutras, Brahma Sutras, Sankhya Karika, Nyaya/Vaisheshika/Mimamsa Sutras, Vivekachudamani, Atma Bodha, Yoga Vasishtha | Pada -> Sutra / Prakarana | Sanskrit | Phase 10 | GRETIL / Sacred Texts PD / Vivekananda PD |
| **Ayurveda** | Charaka Samhita, Sushruta Samhita, Ashtanga Hridaya, Ashtanga Sangraha | Sthana -> Adhyaya -> Shloka | Sanskrit | Phase 10 | GRETIL / Bhishagratna Sushruta PD (educational/historical disclaimer mandatory) |
| **Jyotisha** | Brihat Parashara Hora Shastra, Brihat Jataka, Phaladeepika, Saravali, Surya Siddhanta | Adhyaya -> Shloka | Sanskrit | Phase 10 | Public Domain / Internet Archive / GRETIL; *Narasaraopet Hora Sastra* unverified/excluded |
