"""Ingest and cross-validate Srimad Bhagavad Gita from gita/gita & DharmicData into normalized JSON."""

from __future__ import annotations

import argparse
import json
from pathlib import Path
from typing import Any

from pipeline.license_policy import GITA_AUTHOR_CLEARANCE, LICENSES
from pipeline.normalizer import (
    canonical_nfc,
    clean_commentary_prefix,
    detect_mojibake,
    devanagari_to_iast,
    is_placeholder_commentary,
    normalize_for_search,
    sha256_utf8,
    strip_verse_trailing_ref,
)

GITA_GITA_COMMIT = "c6fce39595445768876ddbb8d1268a9c935e1d2b"
DHARMIC_DATA_COMMIT = "5622969565532699f06094aec6625a6d6c456412"

# Standard Shankaracharya 700-verse recension starts Ch 13 directly with
# "sri bhagavan uvaca idam sariram kaunteya..." while gita/gita + DharmicData keep
# 13.1 ("arjuna uvaca prakrtim purusam caiva...") as verse 1 of 35 in Ch 13.
VARIANT_RECENSION_URNS = {"vedic:bg:13.1"}

# Verified refs where gita/gita carries OCR/conjunct/truncation defects
# (e.g. 'कश्िच', 'श्चशुराः', 'श्रृणु', missing 'म्'/'भिः') and DharmicData has clean Devanagari.
PREFER_DHARMIC_SAN_REFS = {
    (1, 34),
    (2, 39),
    (7, 3),
    (11, 17),
    (11, 21),
    (11, 28),
    (11, 54),
    (13, 24),
    (15, 4),
    (16, 20),
    (17, 25),
}


def _load_json(path: Path) -> Any:
    return json.loads(path.read_text(encoding="utf-8-sig"))


def _load_dharmic_map(dharmic_root: Path | None) -> dict[tuple[int, int], str]:
    if not dharmic_root or not dharmic_root.exists():
        return {}
    dharmic_map: dict[tuple[int, int], str] = {}
    for ch_num in range(1, 19):
        ch_file = dharmic_root / f"bhagavad_gita_chapter_{ch_num}.json"
        if not ch_file.exists():
            continue
        payload = _load_json(ch_file)
        for entry in payload.get("BhagavadGitaChapter", []):
            raw_text = entry["text"]
            # Fix ASCII colon used instead of Devanagari visarga in DharmicData 17.25 ('मोक्षकाङ्क्षिभि:।।')
            raw_text = raw_text.replace(":।", "ः।")
            dharmic_map[(int(entry["chapter"]), int(entry["verse"]))] = canonical_nfc(raw_text)
    return dharmic_map


def _compare_dharmic_verse_text(
    dharmic_map: dict[tuple[int, int], str],
    gita_verses: list[dict[str, Any]],
) -> dict[str, Any]:
    if not dharmic_map:
        return {"compared": False, "matchedCount": 0, "mismatches": []}

    mismatches: list[dict[str, str]] = []
    matched = 0
    for v in gita_verses:
        key = (int(v["chapter_number"]), int(v["verse_number"]))
        if key not in dharmic_map:
            mismatches.append({"ref": f"{key[0]}.{key[1]}", "reason": "missing_in_dharmic_data"})
            continue
        norm_gita = normalize_for_search(v["text"])
        norm_dharmic = normalize_for_search(dharmic_map[key])
        if norm_gita == norm_dharmic:
            matched += 1
        else:
            mismatches.append(
                {
                    "ref": f"{key[0]}.{key[1]}",
                    "reason": "normalized_text_differs",
                    "gitaSample": norm_gita[:80],
                    "dharmicSample": norm_dharmic[:80],
                }
            )
    return {"compared": True, "matchedCount": matched, "mismatches": mismatches}


def ingest_bhagavad_gita(
    gita_data_dir: Path,
    dharmic_gita_dir: Path | None,
    output_dir: Path,
) -> dict[str, Any]:
    """Produce deterministic normalized Bhagavad Gita catalog, chapters, and passages."""
    chapters_raw: list[dict[str, Any]] = _load_json(gita_data_dir / "chapters.json")
    verses_raw: list[dict[str, Any]] = _load_json(gita_data_dir / "verse.json")
    translations_raw: list[dict[str, Any]] = _load_json(gita_data_dir / "translation.json")
    commentaries_raw: list[dict[str, Any]] = _load_json(gita_data_dir / "commentary.json")

    dharmic_map = _load_dharmic_map(dharmic_gita_dir)
    dharmic_comparison = _compare_dharmic_verse_text(dharmic_map, verses_raw)

    trans_by_verse: dict[int, list[dict[str, Any]]] = {}
    held_out_counts: dict[str, int] = {}
    for row in translations_raw:
        author_id = int(row["author_id"])
        clearance = GITA_AUTHOR_CLEARANCE.get(author_id)
        if clearance is None or not clearance.bundled_allowed:
            name = clearance.display_name if clearance else str(row.get("authorName", author_id))
            held_out_counts[f"translation:{name}"] = held_out_counts.get(f"translation:{name}", 0) + 1
            continue
        text = canonical_nfc(row.get("description") or "")
        if not text:
            continue
        trans_by_verse.setdefault(int(row["verse_id"]), []).append(
            {
                "language": clearance.language_code,
                "translatorId": clearance.canonical_id,
                "translatorName": clearance.display_name,
                "text": text,
                "sourceId": "gita-gita",
                "licenseId": clearance.license_id,
                "classification": "VERIFIED_PUBLISHED_COMMENTARY",
            }
        )

    comm_by_verse: dict[int, list[dict[str, Any]]] = {}
    placeholder_counts: dict[str, int] = {}
    for row in commentaries_raw:
        author_id = int(row["author_id"])
        clearance = GITA_AUTHOR_CLEARANCE.get(author_id)
        if clearance is None or not clearance.bundled_allowed:
            name = clearance.display_name if clearance else str(row.get("authorName", author_id))
            held_out_counts[f"commentary:{name}"] = held_out_counts.get(f"commentary:{name}", 0) + 1
            continue
        raw_desc = row.get("description") or ""
        if is_placeholder_commentary(raw_desc):
            placeholder_counts[clearance.display_name] = placeholder_counts.get(clearance.display_name, 0) + 1
            continue
        cleaned = canonical_nfc(raw_desc)
        if detect_mojibake(cleaned):
            raise ValueError(f"Mojibake detected in commentary author={clearance.canonical_id} verse_id={row['verse_id']}")
        comm_by_verse.setdefault(int(row["verse_id"]), []).append(
            {
                "language": clearance.language_code,
                "authorId": clearance.canonical_id,
                "authorName": clearance.display_name,
                "tradition": clearance.tradition,
                "text": cleaned,
                "sourceId": "gita-gita",
                "licenseId": clearance.license_id,
                "classification": "VERIFIED_PUBLISHED_COMMENTARY",
            }
        )

    actual_ch_counts: dict[int, int] = {}
    for v in verses_raw:
        ch = int(v["chapter_number"])
        actual_ch_counts[ch] = actual_ch_counts.get(ch, 0) + 1

    sections: list[dict[str, Any]] = []
    for ch in sorted(chapters_raw, key=lambda x: int(x["chapter_number"])):
        ch_num = int(ch["chapter_number"])
        sections.append(
            {
                "id": f"bg-701:ch:{ch_num}",
                "editionId": "bg-701",
                "parentSectionId": None,
                "levelName": "Chapter",
                "sectionNumber": ch_num,
                "code": f"{ch_num}",
                "titleOriginal": canonical_nfc(ch["name"]),
                "titleEn": canonical_nfc(ch["name_translation"]),
                "titleHi": canonical_nfc(ch["name"]),
                "titleOr": None,
                "summary": canonical_nfc(ch.get("chapter_summary") or ""),
                "verseCount": actual_ch_counts.get(ch_num, int(ch["verses_count"])),
                "displayOrder": ch_num,
                "upstreamDeclaredVerseCount": int(ch["verses_count"]),
            }
        )

    reconciled_refs: list[str] = []
    passages: list[dict[str, Any]] = []
    for v in sorted(verses_raw, key=lambda x: int(x["verse_order"])):
        ch_num = int(v["chapter_number"])
        v_num = int(v["verse_number"])
        canonical_ref = f"{ch_num}.{v_num}"
        passage_urn = f"vedic:bg:{canonical_ref}"

        key = (ch_num, v_num)
        if key in PREFER_DHARMIC_SAN_REFS and key in dharmic_map:
            original_text = dharmic_map[key]
            reconciled_refs.append(canonical_ref)
        else:
            original_text = canonical_nfc(v["text"])

        if detect_mojibake(original_text):
            raise ValueError(f"Mojibake detected in Sanskrit verse {passage_urn}")

        verse_id = int(v["id"])
        translations = [
            {
                **t,
                "text": clean_commentary_prefix(t["text"], canonical_ref),
            }
            for t in trans_by_verse.get(verse_id, [])
        ]
        commentaries = [
            {
                **c,
                "text": clean_commentary_prefix(c["text"], canonical_ref),
            }
            for c in comm_by_verse.get(verse_id, [])
        ]

        iast = devanagari_to_iast(strip_verse_trailing_ref(original_text))

        cross_refs: list[dict[str, Any]] = []
        if ch_num == 13 and v_num >= 2:
            cross_refs.append(
                {
                    "targetUrn": f"vedic:bg@shankaracharya-700:13.{v_num - 1}",
                    "relationType": "RECENSION_EQUIVALENT",
                    "note": "Shankaracharya 700-verse numbering omits 13.1 ('arjuna uvaca prakrtim...')",
                }
            )
        if passage_urn == "vedic:bg:2.47":
            cross_refs.append(
                {
                    "targetUrn": "vedic:mbh@bori:6.24.47",
                    "relationType": "EMBEDDED_IN",
                    "note": "Bhishma Parva (Bhagavad Gita Parva) in Mahabharata Critical Edition",
                }
            )

        speaker = None
        first_line = original_text.splitlines()[0] if original_text else ""
        if "उवाच" in first_line:
            speaker = first_line.strip()

        passages.append(
            {
                "passageUrn": passage_urn,
                "scriptureId": "bhagavad-gita",
                "editionId": "bg-701",
                "sectionNumber": ch_num,
                "canonicalRef": canonical_ref,
                "verseOrder": int(v["verse_order"]),
                "speaker": speaker,
                "meter": None,
                "primaryLanguage": "sa",
                "primaryScript": "deva",
                "originalText": original_text,
                "normalizedSearchText": normalize_for_search(
                    " ".join([original_text, iast, canonical_nfc(v.get("word_meanings") or "")])
                ),
                "transliterationIast": iast,
                "wordMeaningsRaw": canonical_nfc(v.get("word_meanings") or "") or None,
                "contentChecksum": sha256_utf8(original_text),
                "isVariantRecension": passage_urn in VARIANT_RECENSION_URNS,
                "translations": sorted(translations, key=lambda item: (item["language"], item["translatorId"])),
                "commentaries": sorted(commentaries, key=lambda item: (item["language"], item["authorId"])),
                "crossReferences": cross_refs,
            }
        )

    output_dir.mkdir(parents=True, exist_ok=True)
    metadata = {
        "scripture": {
            "id": "bhagavad-gita",
            "category": "ITIHASA_EPICS",
            "originalTitle": "श्रीमद्भगवद्गीता",
            "romanTitle": "Srimad Bhagavad Gita",
            "subtitle": "The Song of the Lord — Mahabharata Bhishma Parva",
            "primaryLanguageCode": "sa",
            "primaryScriptCode": "deva",
            "hierarchyTemplate": "CHAPTER_VERSE",
            "totalVerses": len(passages),
            "availabilityStatus": "BUNDLED",
            "recensionNote": "Preserves 701 verses matching gita/gita & DharmicData (Ch 13 has 35 verses including 13.1 variant recension vs 700 in Shankaracharya numbering).",
        },
        "edition": {
            "id": "bg-701",
            "scriptureId": "bhagavad-gita",
            "slug": "gita-unlicense-701",
            "title": "Standard 701-Verse Recension (Cleared Public-Domain Translations & Classical Commentaries)",
            "recension": "701-verse (incl. Ch 13.1)",
            "tradition": "Multi-Sampradaya",
            "publicationYear": 1935,
            "sourceId": "gita-gita",
            "licenseId": "unlicense",
            "contentVersion": "1.0.0",
        },
        "sources": [
            {
                "sourceId": "gita-gita",
                "name": "gita/gita Bhagavad Gita Corpus",
                "repositoryUrl": "https://github.com/gita/gita.git",
                "commitHash": GITA_GITA_COMMIT,
                "retrievedAt": "2026-12-03T10:30:00Z",
                "editor": "Gita Initiative Contributors (filtered by author clearance)",
                "notes": "Primary JSON corpus; modern copyrighted translations filtered out until explicit publisher license",
            },
            {
                "sourceId": "dharmic-data",
                "name": "bhavykhatri/DharmicData",
                "repositoryUrl": "https://github.com/bhavykhatri/DharmicData.git",
                "commitHash": DHARMIC_DATA_COMMIT,
                "retrievedAt": "2026-12-03T10:30:00Z",
                "editor": "Bhavy Khatri",
                "notes": "Cross-validation and Devanagari OCR-defect reconciliation source for all 701 verses",
            },
        ],
        "licenses": [vars(entry) for entry in LICENSES.values()],
        "sections": sections,
        "audit": {
            "totalVerses": len(passages),
            "heldOutEntries": held_out_counts,
            "filteredPlaceholderCommentaries": placeholder_counts,
            "reconciledFromDharmicDataRefs": reconciled_refs,
            "dharmicDataCrossCheck": dharmic_comparison,
        },
    }

    (output_dir / "bhagavad_gita_meta.json").write_text(
        json.dumps(metadata, ensure_ascii=False, indent=2) + "\n",
        encoding="utf-8",
    )
    (output_dir / "bhagavad_gita_passages.json").write_text(
        json.dumps(passages, ensure_ascii=False, indent=2) + "\n",
        encoding="utf-8",
    )
    return metadata["audit"]


def main() -> None:
    parser = argparse.ArgumentParser(description="Ingest Srimad Bhagavad Gita JSON into normalized Vedic format.")
    parser.add_argument("--gita-dir", type=Path, required=True, help="Path to cloned gita/data directory")
    parser.add_argument("--dharmic-dir", type=Path, default=None, help="Path to DharmicData/SrimadBhagvadGita directory")
    parser.add_argument("--output-dir", type=Path, required=True, help="Destination directory for normalized JSON")
    args = parser.parse_args()
    audit = ingest_bhagavad_gita(args.gita_dir, args.dharmic_dir, args.output_dir)
    print(json.dumps(audit, ensure_ascii=False, indent=2))


if __name__ == "__main__":
    main()
