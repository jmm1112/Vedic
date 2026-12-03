"""pytest suite verifying Vedic Unicode preservation, license policy, and schema validation."""

from __future__ import annotations

import json
from pathlib import Path

from pipeline.license_policy import GITA_AUTHOR_CLEARANCE
from pipeline.normalizer import (
    canonical_nfc,
    clean_commentary_prefix,
    detect_mojibake,
    devanagari_to_iast,
    devanagari_to_odia,
    is_placeholder_commentary,
    normalize_for_search,
    sha256_utf8,
)
from pipeline.validate_corpus import validate_passages


def test_vedic_accents_and_dandas_preserved_in_canonical_nfc() -> None:
    raw = "\ufeffअ॒ग्निमी॑ळे पु॒रोहि॑तं॥१॥"
    canonical = canonical_nfc(raw)
    assert "\u0951" in canonical  # Udatta / svara
    assert "\u0952" in canonical  # Anudatta
    assert "॥१॥" in canonical
    assert not canonical.startswith("\ufeff")


def test_search_normalization_folds_vedic_marks_and_iast() -> None:
    assert normalize_for_search("अ॒ग्निमी॑ळे") == "अग्निमीळे"
    assert normalize_for_search("karmaṇy evādhikāras te") == "karmany evadhikaras te"
    assert normalize_for_search("ଧର୍ମକ୍ଷେତ୍ରେ") == "ଧର୍ମକ୍ଷେତ୍ରେ"


def test_devanagari_to_odia_and_iast_script_conversion() -> None:
    sanskrit = "धर्मक्षेत्रे कुरुक्षेत्रे"
    odia = devanagari_to_odia(sanskrit)
    iast = devanagari_to_iast(sanskrit)
    assert "ଧର୍ମ" in odia
    assert iast == "dharmakṣetre kurukṣetre"


def test_placeholder_and_mojibake_detectors() -> None:
    assert is_placeholder_commentary("।।1.1।।Sri Madhvacharya  did not comment on this sloka. The commentary starts from 2.11.")
    assert not is_placeholder_commentary("धृतराष्ट्र उवाच धर्मक्षेत्रे कुरुक्षेत्रे...")
    assert detect_mojibake("à¤§à¤°à¥à¤®")
    assert not detect_mojibake("कर्मण्येवाधिकारस्ते मा फलेषु कदाचन॥")


def test_commentary_prefix_cleaning() -> None:
    assert clean_commentary_prefix("।।2.47।। Your duty alone is your concern.", "2.47") == "Your duty alone is your concern."


def test_restricted_modern_authors_are_never_bundled() -> None:
    held_out = {author.display_name for author in GITA_AUTHOR_CLEARANCE.values() if not author.bundled_allowed}
    assert "Swami Ramsukhdas" in held_out
    assert "Swami Gambirananda" in held_out
    assert "Swami Chinmayananda" in held_out
    assert "Swami Adidevananda" in held_out
    assert GITA_AUTHOR_CLEARANCE[21].bundled_allowed is True  # Shri Purohit Swami PD
    assert GITA_AUTHOR_CLEARANCE[14].bundled_allowed is True  # Adi Shankaracharya PD


def test_validator_catches_duplicates_and_passes_valid_passage(tmp_path: Path) -> None:
    schema_path = Path(__file__).resolve().parents[1] / "schemas" / "passage.schema.json"
    p1_text = canonical_nfc("कर्मण्येवाधिकारस्ते मा फलेषु कदाचन।")
    p1 = {
        "passageUrn": "vedic:bg:2.47",
        "scriptureId": "bhagavad-gita",
        "editionId": "bg-701",
        "sectionNumber": 2,
        "canonicalRef": "2.47",
        "verseOrder": 1,
        "speaker": None,
        "meter": None,
        "primaryLanguage": "sa",
        "primaryScript": "deva",
        "originalText": p1_text,
        "normalizedSearchText": normalize_for_search(p1_text),
        "transliterationIast": devanagari_to_iast(p1_text),
        "wordMeaningsRaw": None,
        "contentChecksum": sha256_utf8(p1_text),
        "isVariantRecension": False,
        "translations": [
            {
                "language": "en",
                "translatorId": "purohit-swami",
                "translatorName": "Shri Purohit Swami",
                "text": "Action alone is thy province, never the fruits thereof.",
                "sourceId": "gita-gita",
                "licenseId": "pd-mark-1.0",
                "classification": "VERIFIED_PUBLISHED_COMMENTARY",
            }
        ],
        "commentaries": [],
        "crossReferences": [],
    }
    good_file = tmp_path / "good.json"
    good_file.write_text(json.dumps([p1]), encoding="utf-8")
    good_res = validate_passages(good_file, schema_path)
    assert good_res["passed"] is True

    dup_file = tmp_path / "dup.json"
    dup_file.write_text(json.dumps([p1, p1]), encoding="utf-8")
    dup_res = validate_passages(dup_file, schema_path)
    assert dup_res["passed"] is False
    assert "vedic:bg:2.47" in dup_res["duplicateUrnsOrOrders"]
