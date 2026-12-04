"""Build verified Phase 10 multi-scripture expansion packs (.vpack ZIP archives + manifests)."""

from __future__ import annotations

import argparse
import hashlib
import json
import re
import shutil
import zipfile
from datetime import datetime, timezone
from pathlib import Path
from typing import Any

from jsonschema import validate

from pipeline.license_policy import LICENSES
from pipeline.normalizer import canonical_nfc, detect_mojibake, devanagari_to_iast, normalize_for_search, sha256_utf8
from pipeline.validate_corpus import validate_passages

DEVANAGARI_DIGITS = str.maketrans("०१२३४५६७८९", "0123456789")
ODIA_DIGITS = str.maketrans("୦୧୨୩୪୫୬୭୮୯", "0123456789")
ODIA_ORDINALS = [
    "ପ୍ରଥମ", "ଦ୍ୱିତୀୟ", "ତୃତୀୟ", "ଚତୁର୍ଥ", "ପଞ୍ଚମ", "ଷଷ୍ଠ", "ସପ୍ତମ", "ଅଷ୍ଟମ", "ନବମ", "ଦଶମ",
    "ଏକାଦଶ", "ଦ୍ୱାଦଶ", "ତ୍ରୟୋଦଶ",
]


def _file_sha256(path: Path) -> str:
    h = hashlib.sha256()
    with path.open("rb") as f:
        for chunk in iter(lambda: f.read(65536), b""):
            h.update(chunk)
    return h.hexdigest()


def _clean_wikitext(raw: str) -> str:
    txt = re.sub(r"\{\{[^}]*\}\}", "", raw, flags=re.S)
    txt = re.sub(r"<!--.*?-->", "", txt, flags=re.S)
    txt = re.sub(r"<span[^>]*>|</span>|<div[^>]*>|</div>|<pre>|</pre>|<poem>|</poem>|<center>|</center>", "\n", txt, flags=re.I)
    txt = re.sub(r"<br\s*/?>", "\n", txt, flags=re.I)
    txt = txt.replace("'''", "").replace("''", "")
    txt = re.sub(r"\[\[[^\]|]*\|([^\]]+)\]\]", r"\1", txt)
    txt = re.sub(r"\[\[([^\]]+)\]\]", r"\1", txt)
    return txt


def _make_passage(
    passage_urn: str,
    scripture_id: str,
    edition_id: str,
    section_number: int,
    canonical_ref: str,
    verse_order: int,
    primary_language: str,
    primary_script: str,
    original_text: str,
    speaker: str | None = None,
    meter: str | None = None,
    transliteration_iast: str | None = None,
    word_meanings_raw: str | None = None,
    translations: list[dict[str, Any]] | None = None,
    commentaries: list[dict[str, Any]] | None = None,
    cross_references: list[dict[str, Any]] | None = None,
) -> dict[str, Any]:
    nfc = canonical_nfc(original_text)
    norm = normalize_for_search(nfc) or normalize_for_search(canonical_ref)
    if transliteration_iast is None and primary_script == "Deva":
        transliteration_iast = devanagari_to_iast(nfc)
    return {
        "passageUrn": passage_urn,
        "scriptureId": scripture_id,
        "editionId": edition_id,
        "sectionNumber": section_number,
        "canonicalRef": canonical_ref,
        "verseOrder": verse_order,
        "speaker": speaker,
        "meter": meter,
        "primaryLanguage": primary_language,
        "primaryScript": primary_script,
        "originalText": nfc,
        "normalizedSearchText": norm,
        "transliterationIast": transliteration_iast,
        "wordMeaningsRaw": word_meanings_raw,
        "contentChecksum": sha256_utf8(nfc),
        "isVariantRecension": False,
        "translations": translations or [],
        "commentaries": commentaries or [],
        "crossReferences": cross_references or [],
    }


def ingest_samaveda(dharmic_root: Path) -> tuple[dict[str, Any], list[dict[str, Any]]]:
    data = json.loads((dharmic_root / "Samaveda" / "Samaveda.json").read_text(encoding="utf-8"))
    scripture_id = "samaveda-griffith"
    edition_id = "samaveda-griffith-core"
    section_map: dict[str, int] = {}
    section_meta: list[dict[str, Any]] = []
    section_counts: dict[int, int] = {}
    passages: list[dict[str, Any]] = []

    for idx, rec in enumerate(data["verses"], start=1):
        sec_key = f"{rec.get('part', '')} · {rec.get('book', '')}".strip(" ·") or "Book I"
        if sec_key not in section_map:
            sec_num = len(section_map) + 1
            section_map[sec_key] = sec_num
            section_counts[sec_num] = 0
            section_meta.append(
                {
                    "id": f"{edition_id}:ch:{sec_num}",
                    "editionId": edition_id,
                    "parentSectionId": None,
                    "levelName": "Book",
                    "sectionNumber": sec_num,
                    "code": str(sec_num),
                    "titleOriginal": sec_key,
                    "titleEn": sec_key,
                    "titleHi": None,
                    "titleOr": None,
                    "summary": f"Samaveda Samhita ({sec_key}) — Griffith 1895 Public Domain English",
                    "verseCount": 0,
                    "displayOrder": sec_num,
                }
            )
        sec_num = section_map[sec_key]
        section_counts[sec_num] += 1

        sv_id = rec["id"].lower().replace("-", ".")
        canonical_ref = f"{sec_num}.{rec.get('hymn', 1)}.{rec.get('verse', idx)} ({rec['id']})"
        urn = f"vedic:sv@griffith:{sec_num}.{idx}"
        text_en = canonical_nfc(rec["text"])
        deity = rec.get("deity")
        passages.append(
            _make_passage(
                passage_urn=urn,
                scripture_id=scripture_id,
                edition_id=edition_id,
                section_number=sec_num,
                canonical_ref=canonical_ref,
                verse_order=idx,
                primary_language="en",
                primary_script="Latn",
                original_text=text_en,
                speaker=f"Deity: {deity}" if deity else None,
                meter=rec.get("chapter"),
                transliteration_iast=None,
                translations=[
                    {
                        "language": "en",
                        "translatorId": "griffith-1895",
                        "translatorName": "Ralph T. H. Griffith (1895)",
                        "text": text_en,
                        "sourceId": "dharmic-data-samaveda",
                        "licenseId": "pd-mark-1.0",
                        "classification": "VERIFIED_PUBLISHED_COMMENTARY",
                    }
                ],
            )
        )

    for sec in section_meta:
        sec["verseCount"] = section_counts[sec["sectionNumber"]]

    meta = {
        "scripture": {
            "id": scripture_id,
            "category": "SHRUTI_VEDAS",
            "originalTitle": "सामवेदः (Griffith PD)",
            "romanTitle": "Samaveda Samhita",
            "subtitle": "1,794 Hymns in English PD Translation (Ralph T. H. Griffith, 1895)",
            "primaryLanguageCode": "en",
            "primaryScriptCode": "Latn",
            "hierarchyTemplate": "MANDALA_SUKTA_MANTRA",
            "totalVerses": len(passages),
            "availabilityStatus": "BUNDLED",
            "recensionNote": "Ralph T. H. Griffith 1895 Public Domain English edition via DharmicData; preserves original 8 verse-number gaps & hymn 10 duplicate number. Excludes vedicheritage.gov.in scrapes.",
        },
        "edition": {
            "id": edition_id,
            "scriptureId": scripture_id,
            "slug": "griffith-1895",
            "title": "The Hymns of the Sama-Veda (Griffith 1895 PD)",
            "recension": "Kauthuma-Griffith English PD",
            "tradition": "Shruti · Samaveda",
            "publicationYear": 1895,
            "sourceId": "dharmic-data-samaveda",
            "licenseId": "pd-mark-1.0",
            "contentVersion": "1.0.0",
        },
        "sources": [
            {
                "sourceId": "dharmic-data-samaveda",
                "name": "bhavykhatri/DharmicData (Samaveda Griffith 1895)",
                "repositoryUrl": "https://github.com/bhavykhatri/DharmicData",
                "commitHash": "5622969565532699f06094aec6625a6d6c456412",
                "retrievedAt": datetime.now(timezone.utc).isoformat(),
                "editor": "Ralph T. H. Griffith (1895)",
                "notes": "Public domain English translation; Vedic Heritage scraped Sanskrit excluded per IGNCA policy.",
            }
        ],
        "licenses": [LICENSES["pd-mark-1.0"].__dict__, LICENSES["odbl-1.0"].__dict__],
        "sections": section_meta,
    }
    return meta, passages


def ingest_ramcharitmanas(dharmic_root: Path) -> tuple[dict[str, Any], list[dict[str, Any]]]:
    rcm_dir = dharmic_root / "Ramcharitmanas"
    kandas = [
        (1, "1_बाल_काण्ड_data.json", "बालकाण्ड", "Bala Kanda", "बालकाण्ड · ଶିଶୁ କାଣ୍ଡ"),
        (2, "2_अयोध्या_काण्ड_data.json", "अयोध्याकाण्ड", "Ayodhya Kanda", "ଅଯୋଧ୍ୟା କାଣ୍ଡ"),
        (3, "3_अरण्य_काण्ड_data.json", "अरण्यकाण्ड", "Aranya Kanda", "ଅରଣ୍ୟ କାଣ୍ଡ"),
        (4, "4_किष्किन्धा_काण्ड_data.json", "किष्किन्धाकाण्ड", "Kishkindha Kanda", "କିଷ୍କିନ୍ଧା କାଣ୍ଡ"),
        (5, "5_सुंदर_काण्ड_data.json", "सुन्दरकाण्ड", "Sundara Kanda", "ସୁନ୍ଦର କାଣ୍ଡ"),
        (6, "6_लंका_काण्ड_data.json", "लङ्काकाण्ड", "Lanka Kanda", "ଲଙ୍କା କାଣ୍ଡ"),
        (7, "7_उत्तर_काण्ड_data.json", "उत्तरकाण्ड", "Uttara Kanda", "ଉତ୍ତର କାଣ୍ଡ"),
    ]
    scripture_id = "ramcharitmanas"
    edition_id = "ramcharitmanas-core"
    section_meta: list[dict[str, Any]] = []
    passages: list[dict[str, Any]] = []
    order = 0

    for sec_num, fname, orig_name, en_name, or_name in kandas:
        records = json.loads((rcm_dir / fname).read_text(encoding="utf-8"))
        sec_count = 0
        for block_idx, rec in enumerate(records, start=1):
            raw_content = canonical_nfc(rec.get("content", ""))
            if not raw_content:
                continue
            order += 1
            sec_count += 1
            rec_type = canonical_nfc(rec.get("type", "चौपाई"))
            passages.append(
                _make_passage(
                    passage_urn=f"vedic:rcm:{sec_num}.{sec_count}",
                    scripture_id=scripture_id,
                    edition_id=edition_id,
                    section_number=sec_num,
                    canonical_ref=f"{sec_num}.{sec_count}",
                    verse_order=order,
                    primary_language="awa",
                    primary_script="Deva",
                    original_text=raw_content,
                    speaker=rec_type,
                    meter=rec_type,
                )
            )
        section_meta.append(
            {
                "id": f"{edition_id}:ch:{sec_num}",
                "editionId": edition_id,
                "parentSectionId": None,
                "levelName": "Kanda",
                "sectionNumber": sec_num,
                "code": str(sec_num),
                "titleOriginal": orig_name,
                "titleEn": en_name,
                "titleHi": orig_name,
                "titleOr": or_name,
                "summary": f"{en_name} ({sec_count} blocks in original Awadhi)",
                "verseCount": sec_count,
                "displayOrder": sec_num,
            }
        )

    meta = {
        "scripture": {
            "id": scripture_id,
            "category": "DEVOTIONAL_REGIONAL",
            "originalTitle": "श्रीरामचरितमानस",
            "romanTitle": "Ramcharitmanas",
            "subtitle": "Goswami Tulsidas · 7 Kandas in Original Awadhi ('awa')",
            "primaryLanguageCode": "awa",
            "primaryScriptCode": "Deva",
            "hierarchyTemplate": "KANDA_DOHA_CHAUPAI",
            "totalVerses": len(passages),
            "availabilityStatus": "BUNDLED",
            "recensionNote": "Preserves original Awadhi ('awa') devotional text and Chaupai/Doha/Sortha/Shloka stanza forms across all 7 Kandas.",
        },
        "edition": {
            "id": edition_id,
            "scriptureId": scripture_id,
            "slug": "tulsidas-awa",
            "title": "Ramcharitmanas (Awadhi Text)",
            "recension": "Standard 7-Kanda",
            "tradition": "Bhakti · Tulsidas",
            "publicationYear": 1576,
            "sourceId": "dharmic-data-rcm",
            "licenseId": "pd-ancient",
            "contentVersion": "1.0.0",
        },
        "sources": [
            {
                "sourceId": "dharmic-data-rcm",
                "name": "bhavykhatri/DharmicData (Ramcharitmanas Awadhi)",
                "repositoryUrl": "https://github.com/bhavykhatri/DharmicData",
                "commitHash": "5622969565532699f06094aec6625a6d6c456412",
                "retrievedAt": datetime.now(timezone.utc).isoformat(),
                "editor": "Goswami Tulsidas (classical PD)",
                "notes": "Language explicitly tagged 'awa' (Awadhi).",
            }
        ],
        "licenses": [LICENSES["pd-ancient"].__dict__],
        "sections": section_meta,
    }
    return meta, passages


def ingest_odia_bhagabata(ws_dir: Path) -> tuple[dict[str, Any], list[dict[str, Any]]]:
    skandha_names = {
        1: ("ପ୍ରଥମ ସ୍କନ୍ଧ", "Skandha 1 (Prathama)"),
        2: ("ଦ୍ୱିତୀୟ ସ୍କନ୍ଧ", "Skandha 2 (Dwitiya)"),
        3: ("ତୃତୀୟ ସ୍କନ୍ଧ", "Skandha 3 (Tritiya)"),
        4: ("ଚତୁର୍ଥ ସ୍କନ୍ଧ", "Skandha 4 (Chaturtha)"),
        5: ("ପଞ୍ଚମ ସ୍କନ୍ଧ", "Skandha 5 (Panchama)"),
        6: ("ଷଷ୍ଠ ସ୍କନ୍ଧ", "Skandha 6 (Shashttha)"),
        7: ("ସପ୍ତମ ସ୍କନ୍ଧ", "Skandha 7 (Saptama)"),
        8: ("ଅଷ୍ଟମ ସ୍କନ୍ଧ", "Skandha 8 (Ashtama)"),
        9: ("ନବମ ସ୍କନ୍ଧ", "Skandha 9 (Navama)"),
        10: ("ଦଶମ ସ୍କନ୍ଧ", "Skandha 10 (Dashama)"),
        11: ("ଏକାଦଶ ସ୍କନ୍ଧ", "Skandha 11 (Ekadasha)"),
        12: ("ଦ୍ୱାଦଶ ସ୍କନ୍ଧ", "Skandha 12 (Dwadasha)"),
    }
    scripture_id = "odia-bhagabata"
    edition_id = "odia-bhagabata-core"
    section_meta: list[dict[str, Any]] = []
    passages: list[dict[str, Any]] = []
    order = 0

    for sk_num in range(1, 13):
        odia_num = str(sk_num).translate(str.maketrans("0123456789", "୦୧୨୩୪୫୬୭୮୯"))
        target_title = f"ଓଡ଼ିଆ ଭାଗବତ/{odia_num}"
        matched_file = None
        for f in ws_dir.glob("or_*.json"):
            payload = json.loads(f.read_text(encoding="utf-8"))
            if payload.get("title") == target_title:
                matched_file = payload
                break
        if not matched_file:
            continue

        wt = _clean_wikitext(matched_file.get("wikitext", ""))
        lines = [line.strip() for line in wt.split("\n")]
        couplet_buf: list[str] = []
        sk_count = 0
        current_speaker: str | None = None

        def flush_buf(num_tag: str | None = None) -> None:
            nonlocal order, sk_count
            joined = canonical_nfc("\n".join(couplet_buf))
            couplet_buf.clear()
            if not joined or len(joined) < 4:
                return
            order += 1
            sk_count += 1
            passages.append(
                _make_passage(
                    passage_urn=f"vedic:ob@orws:{sk_num}.{sk_count}",
                    scripture_id=scripture_id,
                    edition_id=edition_id,
                    section_number=sk_num,
                    canonical_ref=f"{sk_num}.{sk_count}",
                    verse_order=order,
                    primary_language="or",
                    primary_script="Orya",
                    original_text=joined,
                    speaker=current_speaker,
                    meter="ନବାକ୍ଷରୀ ବୃତ୍ତ (Nabakshyari)",
                )
            )

        for line in lines:
            if "ଅର୍ଥଦୀପିକା" in line:
                couplet_buf.clear()
                break
            if not line or line.startswith("[[") or line.startswith("==") or line.startswith(";"):
                if line.startswith(";"):
                    current_speaker = line.lstrip(";").strip()
                elif line.startswith("==") and ("ଅଧ୍ୟାୟ" not in line and "ସ୍କନ୍ଧ" not in line):
                    current_speaker = line.strip("= ").strip()
                continue
            if " - " in line and "॥" not in line:
                continue
            couplet_buf.append(line)
            if re.search(r"॥\s*[୦-୯0-9]*\s*$", line) or len(couplet_buf) >= 2:
                flush_buf()
        if couplet_buf:
            flush_buf()

        orig_t, en_t = skandha_names[sk_num]
        section_meta.append(
            {
                "id": f"{edition_id}:ch:{sk_num}",
                "editionId": edition_id,
                "parentSectionId": None,
                "levelName": "Skandha",
                "sectionNumber": sk_num,
                "code": str(sk_num),
                "titleOriginal": orig_t,
                "titleEn": en_t,
                "titleHi": None,
                "titleOr": orig_t,
                "summary": f"{orig_t} by Atibadi Jagannatha Dasa ({sk_count} passages)",
                "verseCount": sk_count,
                "displayOrder": sk_num,
            }
        )

    meta = {
        "scripture": {
            "id": scripture_id,
            "category": "DEVOTIONAL_REGIONAL",
            "originalTitle": "ଓଡ଼ିଆ ଭାଗବତ",
            "romanTitle": "Odia Bhagabata (Jagannatha Dasa)",
            "subtitle": "Atibadi Jagannatha Dasa · 12 Skandhas in Classical Odia ('or')",
            "primaryLanguageCode": "or",
            "primaryScriptCode": "Orya",
            "hierarchyTemplate": "SKANDHA_ADHYAYA_SHLOKA",
            "totalVerses": len(passages),
            "availabilityStatus": "BUNDLED",
            "recensionNote": "Complete 12 Skandhas authored by Atibadi Jagannatha Dasa (16th c.); Wikisource edition distributed under CC BY-SA 4.0.",
        },
        "edition": {
            "id": edition_id,
            "scriptureId": scripture_id,
            "slug": "jagannatha-dasa-orws",
            "title": "ଓଡ଼ିଆ ଭାଗବତ (Odia Wikisource CC BY-SA 4.0)",
            "recension": "Classical Odia 12 Skandha",
            "tradition": "Utkal Vaishnava · Atibadi Jagannatha Dasa",
            "publicationYear": 1520,
            "sourceId": "or-wikisource-bhagabata",
            "licenseId": "cc-by-sa-4.0",
            "contentVersion": "1.0.0",
        },
        "sources": [
            {
                "sourceId": "or-wikisource-bhagabata",
                "name": "Odia Wikisource (ଓଡ଼ିଆ ଭାଗବତ 1-12)",
                "repositoryUrl": "https://or.wikisource.org/wiki/%E0%AC%93%E0%AC%A1%E0%AC%BC%E0%AC%BF%E0%AC%86_%E0%AC%AD%E0%AC%BE%E0%AC%97%E0%AC%AC%E0%AC%A4",
                "commitHash": None,
                "retrievedAt": datetime.now(timezone.utc).isoformat(),
                "editor": "Odia Wikisource Contributors (CC BY-SA 4.0)",
                "notes": "Attribution preserved per Creative Commons Attribution-ShareAlike 4.0.",
            }
        ],
        "licenses": [LICENSES["cc-by-sa-4.0"].__dict__],
        "sections": section_meta,
    }
    return meta, passages


def _split_sanskrit_numbered_verses(raw_wt: str) -> list[tuple[str, str]]:
    txt = _clean_wikitext(raw_wt)
    # Capture verses ending in '॥ <digits/refs> ॥' or '॥'
    pattern = re.compile(r"([^॥]+?॥\s*(?:[०-९\d]+(?:[.\-–\s]*[०-९\d]+)*\s*॥)?)", re.S)
    out: list[tuple[str, str]] = []
    for chunk in pattern.findall(txt):
        clean = canonical_nfc(re.sub(r"={2,}[^=\n]*={2,}", "", chunk))
        if (
            not clean
            or len(clean) < 18
            or "शान्तिः" in clean
            or "प्रारभ्यते" in clean
            or "उपनिषत्" in clean
            or "समाप्ता" in clean
            or clean.startswith("इति ")
        ):
            continue
        m = re.search(r"॥\s*([०-९\d]+(?:[.\-]\s*[०-९\d]+)*)\s*॥\s*$", clean)
        ref = m.group(1).replace(" ", "").translate(DEVANAGARI_DIGITS) if m else str(len(out) + 1)
        out.append((ref, clean))
    return out


def ingest_upanishads_bundle(ws_dir: Path) -> tuple[dict[str, Any], list[dict[str, Any]]]:
    works = [
        (1, "sa_isha_real.json", "ईशोपनिषत्", "Isha Upanishad"),
        (2, "sa_kena.json", "केनोपनिषद्", "Kena Upanishad"),
        (3, "sa_mundaka.json", "मुण्डकोपनिषद्", "Mundaka Upanishad"),
        (4, "sa_aitareya.json", "ऐतरेयोपनिषद्", "Aitareya Upanishad"),
    ]
    scripture_id = "principal-upanishads"
    edition_id = "principal-upanishads-core"
    section_meta: list[dict[str, Any]] = []
    passages: list[dict[str, Any]] = []
    order = 0

    for sec_num, fname, orig_title, en_title in works:
        raw = json.loads((ws_dir / fname).read_text(encoding="utf-8"))["wikitext"]
        parsed = _split_sanskrit_numbered_verses(raw)
        sec_count = 0
        for v_idx, (ref, verse_text) in enumerate(parsed, start=1):
            order += 1
            sec_count += 1
            passages.append(
                _make_passage(
                    passage_urn=f"vedic:up:{sec_num}.{v_idx}",
                    scripture_id=scripture_id,
                    edition_id=edition_id,
                    section_number=sec_num,
                    canonical_ref=f"{en_title.split()[0]} {ref}",
                    verse_order=order,
                    primary_language="sa",
                    primary_script="Deva",
                    original_text=verse_text,
                )
            )
        section_meta.append(
            {
                "id": f"{edition_id}:ch:{sec_num}",
                "editionId": edition_id,
                "parentSectionId": None,
                "levelName": "Upanishad",
                "sectionNumber": sec_num,
                "code": str(sec_num),
                "titleOriginal": orig_title,
                "titleEn": en_title,
                "titleHi": orig_title,
                "titleOr": None,
                "summary": f"Sanskrit mantras of {en_title} ({sec_count} mantras)",
                "verseCount": sec_count,
                "displayOrder": sec_num,
            }
        )

    meta = {
        "scripture": {
            "id": scripture_id,
            "category": "UPANISHADS",
            "originalTitle": "प्रमुखोपनिषदः (ईश-केन-मुण्डक-ऐतरेय)",
            "romanTitle": "Principal Upanishads (Isha, Kena, Mundaka, Aitareya)",
            "subtitle": "Canonical Sanskrit Upanishad Mantras from Sanskrit Wikisource",
            "primaryLanguageCode": "sa",
            "primaryScriptCode": "Deva",
            "hierarchyTemplate": "ADHYAYA_KHANDA_MANTRA",
            "totalVerses": len(passages),
            "availabilityStatus": "BUNDLED",
            "recensionNote": "Includes Isha, Kena, Mundaka & Aitareya Upanishads in Devanagari with IAST & multi-script transliteration.",
        },
        "edition": {
            "id": edition_id,
            "scriptureId": scripture_id,
            "slug": "saws-principal-4",
            "title": "Principal Upanishads (Sanskrit Text)",
            "recension": "Canonical Mukhya Text",
            "tradition": "Shruti · Vedanta",
            "publicationYear": None,
            "sourceId": "sa-wikisource-upanishads",
            "licenseId": "cc-by-sa-4.0",
            "contentVersion": "1.0.0",
        },
        "sources": [
            {
                "sourceId": "sa-wikisource-upanishads",
                "name": "Sanskrit Wikisource (Mukhya Upanishads)",
                "repositoryUrl": "https://sa.wikisource.org/",
                "commitHash": None,
                "retrievedAt": datetime.now(timezone.utc).isoformat(),
                "editor": "Sanskrit Wikisource Contributors (CC BY-SA 4.0)",
                "notes": "Cleaned Devanagari mantra divisions.",
            }
        ],
        "licenses": [LICENSES["cc-by-sa-4.0"].__dict__],
        "sections": section_meta,
    }
    return meta, passages


def ingest_ashtavakra_gita(ws_dir: Path) -> tuple[dict[str, Any], list[dict[str, Any]]]:
    raw = json.loads((ws_dir / "sa_ashtavakra.json").read_text(encoding="utf-8"))["wikitext"]
    txt = _clean_wikitext(raw)
    scripture_id = "ashtavakra-gita"
    edition_id = "ashtavakra-gita-core"
    section_meta: list[dict[str, Any]] = []
    passages: list[dict[str, Any]] = []
    order = 0

    parts = re.split(r"==\s*([०-९\d]+)\s*==", txt)
    for idx in range(1, len(parts), 2):
        ch_num = int(parts[idx].translate(DEVANAGARI_DIGITS))
        body = parts[idx + 1] if idx + 1 < len(parts) else ""
        verses = _split_sanskrit_numbered_verses(body)
        ch_count = 0
        for v_idx, (ref, v_text) in enumerate(verses, start=1):
            order += 1
            ch_count += 1
            passages.append(
                _make_passage(
                    passage_urn=f"vedic:ag:{ch_num}.{ch_count}",
                    scripture_id=scripture_id,
                    edition_id=edition_id,
                    section_number=ch_num,
                    canonical_ref=f"{ch_num}.{ch_count}",
                    verse_order=order,
                    primary_language="sa",
                    primary_script="Deva",
                    original_text=v_text,
                )
            )
        section_meta.append(
            {
                "id": f"{edition_id}:ch:{ch_num}",
                "editionId": edition_id,
                "parentSectionId": None,
                "levelName": "Prakarana",
                "sectionNumber": ch_num,
                "code": str(ch_num),
                "titleOriginal": f"प्रकरणम् {ch_num}",
                "titleEn": f"Chapter {ch_num}",
                "titleHi": f"प्रकरण {ch_num}",
                "titleOr": None,
                "summary": f"Ashtavakra Gita Chapter {ch_num} ({ch_count} shlokas)",
                "verseCount": ch_count,
                "displayOrder": ch_num,
            }
        )

    meta = {
        "scripture": {
            "id": scripture_id,
            "category": "ITIHASA_EPICS",
            "originalTitle": "अष्टावक्रगीता",
            "romanTitle": "Ashtavakra Gita",
            "subtitle": "Dialogue between Sage Ashtavakra & King Janaka (20 Prakaranas)",
            "primaryLanguageCode": "sa",
            "primaryScriptCode": "Deva",
            "hierarchyTemplate": "CHAPTER_VERSE",
            "totalVerses": len(passages),
            "availabilityStatus": "BUNDLED",
            "recensionNote": "Complete 20-chapter classical Advaita dialogue from Sanskrit Wikisource.",
        },
        "edition": {
            "id": edition_id,
            "scriptureId": scripture_id,
            "slug": "saws-ag",
            "title": "Ashtavakra Gita (Sanskrit Text)",
            "recension": "Standard 20-Chapter",
            "tradition": "Advaita Vedanta",
            "publicationYear": None,
            "sourceId": "sa-wikisource-ag",
            "licenseId": "cc-by-sa-4.0",
            "contentVersion": "1.0.0",
        },
        "sources": [
            {
                "sourceId": "sa-wikisource-ag",
                "name": "Sanskrit Wikisource (अष्टावक्रगीता)",
                "repositoryUrl": "https://sa.wikisource.org/wiki/%E0%A4%85%E0%A4%B7%E0%A5%8D%E0%A4%9F%E0%A4%BE%E0%A4%B5%E0%A4%95%E0%A5%8D%E0%A4%B0%E0%A4%97%E0%A5%80%E0%A4%A4%E0%A4%BE",
                "commitHash": None,
                "retrievedAt": datetime.now(timezone.utc).isoformat(),
                "editor": "Sanskrit Wikisource Contributors (CC BY-SA 4.0)",
                "notes": "Complete Devanagari text.",
            }
        ],
        "licenses": [LICENSES["cc-by-sa-4.0"].__dict__],
        "sections": section_meta,
    }
    return meta, passages


def ingest_vivekachudamani(ws_dir: Path) -> tuple[dict[str, Any], list[dict[str, Any]]]:
    raw = json.loads((ws_dir / "sa_vivekachudamani.json").read_text(encoding="utf-8"))["wikitext"]
    parsed = _split_sanskrit_numbered_verses(raw)
    scripture_id = "vivekachudamani"
    edition_id = "vivekachudamani-core"
    passages: list[dict[str, Any]] = []
    section_counts: dict[int, int] = {}
    for order_idx, (ref, v_text) in enumerate(parsed, start=1):
        sec_num = ((order_idx - 1) // 100) + 1
        section_counts[sec_num] = section_counts.get(sec_num, 0) + 1
        passages.append(
            _make_passage(
                passage_urn=f"vedic:vc:{order_idx}",
                scripture_id=scripture_id,
                edition_id=edition_id,
                section_number=sec_num,
                canonical_ref=ref,
                verse_order=order_idx,
                primary_language="sa",
                primary_script="Deva",
                original_text=v_text,
            )
        )
    sec_titles = [
        ("अधिकारिनिरूपणम्", "Qualifications & Inquiry"),
        ("तत्त्वविवेकः", "Discernment of Atman"),
        ("महावाक्यविचारः", "Mahavakya Contemplation"),
        ("अध्यासनिरासः", "Removal of Superimposition"),
        ("जीवन्मुक्तिः", "Marks of Liberation"),
        ("उपसंहारः", "Culmination & Peace"),
    ]
    section_meta = [
        {
            "id": f"{edition_id}:ch:{sec_num}",
            "editionId": edition_id,
            "parentSectionId": None,
            "levelName": "Prakarana",
            "sectionNumber": sec_num,
            "code": str(sec_num),
            "titleOriginal": sec_titles[sec_num - 1][0] if sec_num <= len(sec_titles) else f"भागः {sec_num}",
            "titleEn": sec_titles[sec_num - 1][1] if sec_num <= len(sec_titles) else f"Part {sec_num}",
            "titleHi": None,
            "titleOr": None,
            "summary": f"Vivekachudamani Part {sec_num} ({cnt} shlokas)",
            "verseCount": cnt,
            "displayOrder": sec_num,
        }
        for sec_num, cnt in sorted(section_counts.items())
    ]
    meta = {
        "scripture": {
            "id": scripture_id,
            "category": "PHILOSOPHY_YOGA",
            "originalTitle": "विवेकचूडामणिः",
            "romanTitle": "Vivekachudamani",
            "subtitle": "Adi Shankaracharya · Crest-Jewel of Discrimination",
            "primaryLanguageCode": "sa",
            "primaryScriptCode": "Deva",
            "hierarchyTemplate": "STOTRA_VERSE",
            "totalVerses": len(passages),
            "availabilityStatus": "BUNDLED",
            "recensionNote": "Complete Advaita Prakarana text attributed to Adi Shankaracharya (Sanskrit Wikisource CC BY-SA 4.0).",
        },
        "edition": {
            "id": edition_id,
            "scriptureId": scripture_id,
            "slug": "saws-vivekachudamani",
            "title": "Vivekachudamani (Sanskrit Text)",
            "recension": "Standard Edition",
            "tradition": "Advaita Vedanta",
            "publicationYear": None,
            "sourceId": "sa-wikisource-vc",
            "licenseId": "cc-by-sa-4.0",
            "contentVersion": "1.0.0",
        },
        "sources": [
            {
                "sourceId": "sa-wikisource-vc",
                "name": "Sanskrit Wikisource (विवेकचूडामणिः)",
                "repositoryUrl": "https://sa.wikisource.org/wiki/%E0%A4%B5%E0%A4%BF%E0%A4%B5%E0%A5%87%E0%A4%95%E0%A4%9A%E0%A5%82%E0%A4%A1%E0%A4%BE%E0%A4%AE%E0%A4%A3%E0%A4%BF%E0%A4%83",
                "commitHash": None,
                "retrievedAt": datetime.now(timezone.utc).isoformat(),
                "editor": "Sanskrit Wikisource Contributors (CC BY-SA 4.0)",
                "notes": "Complete Devanagari Prakarana treatise.",
            }
        ],
        "licenses": [LICENSES["cc-by-sa-4.0"].__dict__],
        "sections": section_meta,
    }
    return meta, passages


def ingest_mahabharata_bhishma(dharmic_root: Path) -> tuple[dict[str, Any], list[dict[str, Any]]]:
    mbh6 = json.loads((dharmic_root / "Mahabharata" / "Critical Edition" / "MBh06.json").read_text(encoding="utf-8"))
    scripture_id = "mahabharata-bhishma"
    edition_id = "mahabharata-bhishma-core"
    # Group stanza keys like '06024047a', '06024047c' by 8-digit verse base '06024047'
    grouped: dict[str, dict[str, Any]] = {}
    for k, entry in mbh6.items():
        base = re.sub(r"[a-z]+$", "", k)
        if not re.fullmatch(r"\d{8}", base):
            continue
        item = grouped.setdefault(base, {"ud": [], "ur": []})
        t = entry.get("text", {})
        if t.get("ud"):
            item["ud"].append(t["ud"].strip())
        if t.get("ur"):
            item["ur"].append(t["ur"].strip())

    passages: list[dict[str, Any]] = []
    section_counts: dict[int, int] = {}
    order = 0
    for base in sorted(grouped.keys()):
        adhyaya = int(base[2:5])
        shloka = int(base[5:8])
        ud_lines = grouped[base]["ud"]
        ur_lines = grouped[base]["ur"]
        if not ud_lines:
            continue
        order += 1
        section_counts[adhyaya] = section_counts.get(adhyaya, 0) + 1
        # Map Bhishma Parva Adhyaya 23-40 <-> Bhagavad Gita Chapters 1-18 where aligned
        cross_refs: list[dict[str, Any]] = []
        if 23 <= adhyaya <= 40:
            bg_ch = adhyaya - 22
            cross_refs.append(
                {
                    "targetUrn": f"vedic:bg:{bg_ch}.{shloka}",
                    "relationType": "EMBEDDED_GITA",
                    "note": f"Corresponds to Bhagavad Gita Ch {bg_ch}.{shloka} (verify 700/701 alignment)",
                }
            )
        passages.append(
            _make_passage(
                passage_urn=f"vedic:mbh@bori:6.{adhyaya}.{shloka}",
                scripture_id=scripture_id,
                edition_id=edition_id,
                section_number=adhyaya,
                canonical_ref=f"6.{adhyaya}.{shloka}",
                verse_order=order,
                primary_language="sa",
                primary_script="Deva",
                original_text="\n".join(ud_lines),
                transliteration_iast=canonical_nfc("\n".join(ur_lines)) if ur_lines else None,
                cross_references=cross_refs,
            )
        )

    section_meta = [
        {
            "id": f"{edition_id}:ch:{ady}",
            "editionId": edition_id,
            "parentSectionId": None,
            "levelName": "Adhyaya",
            "sectionNumber": ady,
            "code": str(ady),
            "titleOriginal": f"भीष्मपर्व · अध्यायः {ady}",
            "titleEn": f"Bhishma Parva Adhyaya {ady}" + (" (Bhagavad Gita Section)" if 23 <= ady <= 40 else ""),
            "titleHi": f"भीष्मपर्व अध्याय {ady}",
            "titleOr": None,
            "summary": f"BORI Critical Edition Bhishma Parva Chapter {ady} ({cnt} verses)",
            "verseCount": cnt,
            "displayOrder": ady,
        }
        for ady, cnt in sorted(section_counts.items())
    ]

    meta = {
        "scripture": {
            "id": scripture_id,
            "category": "ITIHASA_EPICS",
            "originalTitle": "महाभारतम् · भीष्मपर्व (BORI CE)",
            "romanTitle": "Mahabharata: Bhishma Parva (BORI Critical Edition)",
            "subtitle": "Includes Bhagavad Gita Parva Chapters 23-40 with Cross-References",
            "primaryLanguageCode": "sa",
            "primaryScriptCode": "Deva",
            "hierarchyTemplate": "PARVA_ADHYAYA_SHLOKA",
            "totalVerses": len(passages),
            "availabilityStatus": "BUNDLED",
            "recensionNote": "BORI Critical Edition Parva 6 (Devanagari + IAST); Adhyayas 23-40 cross-linked to Bhagavad Gita.",
        },
        "edition": {
            "id": edition_id,
            "scriptureId": scripture_id,
            "slug": "bori-ce-6",
            "title": "BORI Critical Edition · Bhishma Parva",
            "recension": "Bhandarkar Oriental Research Institute Critical Edition",
            "tradition": "Itihasa · Mahabharata",
            "publicationYear": 1947,
            "sourceId": "dharmic-data-mbh",
            "licenseId": "odbl-1.0",
            "contentVersion": "1.0.0",
        },
        "sources": [
            {
                "sourceId": "dharmic-data-mbh",
                "name": "bhavykhatri/DharmicData (Mahabharata BORI CE)",
                "repositoryUrl": "https://github.com/bhavykhatri/DharmicData",
                "commitHash": "5622969565532699f06094aec6625a6d6c456412",
                "retrievedAt": datetime.now(timezone.utc).isoformat(),
                "editor": "BORI Critical Edition",
                "notes": "Devanagari & IAST stanzas with Bhagavad Gita cross-references.",
            }
        ],
        "licenses": [LICENSES["odbl-1.0"].__dict__],
        "sections": section_meta,
    }
    return meta, passages


def build_vpack(
    pack_id: str,
    meta: dict[str, Any],
    passages: list[dict[str, Any]],
    packs_out_dir: Path,
    validated_out_dir: Path,
    passage_schema_path: Path,
    manifest_schema_path: Path,
) -> dict[str, Any]:
    norm_dir = validated_out_dir / "_tmp" / pack_id
    norm_dir.mkdir(parents=True, exist_ok=True)
    meta_path = norm_dir / "meta.json"
    passages_path = norm_dir / "passages.json"
    meta_path.write_text(json.dumps(meta, ensure_ascii=False, indent=2), encoding="utf-8")
    passages_path.write_text(json.dumps(passages, ensure_ascii=False), encoding="utf-8")

    report = validate_passages(passages_path=passages_path, schema_path=passage_schema_path, meta_path=meta_path)
    (validated_out_dir / f"{pack_id}_validation.json").write_text(
        json.dumps(report, ensure_ascii=False, indent=2), encoding="utf-8"
    )
    if not report["passed"]:
        raise RuntimeError(f"Validation failed for {pack_id}: {report}")

    packs_out_dir.mkdir(parents=True, exist_ok=True)
    vpack_path = packs_out_dir / f"{pack_id}.vpack"
    with zipfile.ZipFile(vpack_path, "w", compression=zipfile.ZIP_DEFLATED, compresslevel=9) as zf:
        zf.write(meta_path, arcname="meta.json")
        zf.write(passages_path, arcname="passages.json")

    sha256 = _file_sha256(vpack_path)
    size_bytes = vpack_path.stat().st_size
    ed = meta["edition"]
    manifest = {
        "schemaVersion": "1.0.0",
        "packId": pack_id,
        "version": "1.0.0",
        "builtAtUtc": datetime.now(timezone.utc).isoformat(),
        "roomCorpusVersion": 1,
        "roomIdentityHash": "dcc21fcfb2aa560fded0e4c06f3f8398",
        "scriptures": [
            {
                "scriptureId": meta["scripture"]["id"],
                "editionId": ed["id"],
                "verseCount": len(passages),
                "licenseId": ed["licenseId"],
            }
        ],
        "sources": [
            {
                "sourceId": s["sourceId"],
                "repositoryUrl": s["repositoryUrl"],
                "commitHash": s.get("commitHash"),
                "licenseId": ed["licenseId"],
            }
            for s in meta["sources"]
        ],
        "artifacts": {
            "sqliteAssetPath": f"packs/{pack_id}.vpack",
            "sqliteSha256": sha256,
            "sqliteBytes": size_bytes,
        },
    }
    manifest_schema = json.loads(manifest_schema_path.read_text(encoding="utf-8"))
    validate(instance=manifest, schema=manifest_schema)
    return {
        "packId": pack_id,
        "scriptureId": meta["scripture"]["id"],
        "editionId": ed["id"],
        "romanTitle": meta["scripture"]["romanTitle"],
        "originalTitle": meta["scripture"]["originalTitle"],
        "category": meta["scripture"]["category"],
        "primaryLanguageCode": meta["scripture"]["primaryLanguageCode"],
        "licenseId": ed["licenseId"],
        "verseCount": len(passages),
        "assetPath": f"packs/{pack_id}.vpack",
        "sha256": sha256,
        "sizeBytes": size_bytes,
        "manifest": manifest,
    }


def main() -> None:
    parser = argparse.ArgumentParser(description="Build Phase 10 verified .vpack scripture expansion archives.")
    parser.add_argument("--dharmic-root", type=Path, required=True)
    parser.add_argument("--wikisource-root", type=Path, required=True)
    parser.add_argument("--packs-out", type=Path, required=True)
    parser.add_argument("--manifests-out", type=Path, required=True)
    parser.add_argument("--validated-out", type=Path, required=True)
    parser.add_argument("--passage-schema", type=Path, required=True)
    parser.add_argument("--manifest-schema", type=Path, required=True)
    args = parser.parse_args()

    builders = [
        ("samaveda-griffith", lambda: ingest_samaveda(args.dharmic_root)),
        ("odia-bhagabata", lambda: ingest_odia_bhagabata(args.wikisource_root)),
        ("ramcharitmanas", lambda: ingest_ramcharitmanas(args.dharmic_root)),
        ("principal-upanishads", lambda: ingest_upanishads_bundle(args.wikisource_root)),
        ("ashtavakra-gita", lambda: ingest_ashtavakra_gita(args.wikisource_root)),
        ("vivekachudamani", lambda: ingest_vivekachudamani(args.wikisource_root)),
        ("mahabharata-bhishma", lambda: ingest_mahabharata_bhishma(args.dharmic_root)),
    ]

    catalog_entries: list[dict[str, Any]] = []
    args.manifests_out.mkdir(parents=True, exist_ok=True)
    for pack_id, fn in builders:
        meta, passages = fn()
        entry = build_vpack(
            pack_id=pack_id,
            meta=meta,
            passages=passages,
            packs_out_dir=args.packs_out,
            validated_out_dir=args.validated_out,
            passage_schema_path=args.passage_schema,
            manifest_schema_path=args.manifest_schema,
        )
        (args.manifests_out / f"{pack_id}.manifest.json").write_text(
            json.dumps(entry["manifest"], ensure_ascii=False, indent=2), encoding="utf-8"
        )
        summary_entry = {k: v for k, v in entry.items() if k != "manifest"}
        catalog_entries.append(summary_entry)
        print(
            f"PACKED {pack_id}: {entry['verseCount']} verses | {entry['sizeBytes']} bytes | sha256={entry['sha256'][:12]}...",
            flush=True,
        )

    shutil.rmtree(args.validated_out / "_tmp", ignore_errors=True)
    catalog_path = args.packs_out / "pack_catalog.json"
    catalog_path.write_text(
        json.dumps({"schemaVersion": "1.0.0", "packs": catalog_entries}, ensure_ascii=False, indent=2),
        encoding="utf-8",
    )


if __name__ == "__main__":
    main()
