"""Tests validating Phase 10 generated expansion packs (.vpack) and manifests."""

from __future__ import annotations

import hashlib
import json
import zipfile
from pathlib import Path

from jsonschema import validate

REPO_ROOT = Path(__file__).resolve().parents[3]
PACKS_DIR = REPO_ROOT / "app" / "src" / "main" / "assets" / "packs"
MANIFESTS_DIR = REPO_ROOT / "datasets" / "manifests"
PACK_MANIFEST_SCHEMA = REPO_ROOT / "tools" / "data-pipeline" / "schemas" / "pack.manifest.schema.json"
VALIDATED_DIR = REPO_ROOT / "datasets" / "validated"


def test_all_seven_phase10_packs_exist_with_valid_sha256_and_validation_reports() -> None:
    catalog_path = PACKS_DIR / "pack_catalog.json"
    assert catalog_path.exists(), "pack_catalog.json missing"
    catalog = json.loads(catalog_path.read_text(encoding="utf-8"))
    manifest_schema = json.loads(PACK_MANIFEST_SCHEMA.read_text(encoding="utf-8"))

    pack_ids = {p["packId"] for p in catalog["packs"]}
    expected = {
        "samaveda-griffith",
        "odia-bhagabata",
        "ramcharitmanas",
        "principal-upanishads",
        "ashtavakra-gita",
        "vivekachudamani",
        "mahabharata-bhishma",
    }
    assert expected.issubset(pack_ids)

    for entry in catalog["packs"]:
        pid = entry["packId"]
        vpack = PACKS_DIR / f"{pid}.vpack"
        assert vpack.exists(), f"{vpack} missing"
        sha = hashlib.sha256(vpack.read_bytes()).hexdigest()
        assert sha == entry["sha256"]
        assert vpack.stat().st_size == entry["sizeBytes"]

        manifest_file = MANIFESTS_DIR / f"{pid}.manifest.json"
        assert manifest_file.exists()
        manifest = json.loads(manifest_file.read_text(encoding="utf-8"))
        validate(instance=manifest, schema=manifest_schema)
        assert manifest["artifacts"]["sqliteSha256"] == sha

        val_report = json.loads((VALIDATED_DIR / f"{pid}_validation.json").read_text(encoding="utf-8"))
        assert val_report["passed"] is True
        assert val_report["duplicateUrnsOrOrders"] == []
        assert val_report["mojibakeHits"] == []
        assert val_report["emptyOriginalVerses"] == []
        assert val_report["chapterCountMismatches"] == []


def test_ramcharitmanas_preserves_awadhi_and_odia_bhagabata_preserves_odia_and_mbh_crossrefs() -> None:
    with zipfile.ZipFile(PACKS_DIR / "ramcharitmanas.vpack") as zf:
        rcm_meta = json.loads(zf.read("meta.json").decode("utf-8"))
        assert rcm_meta["scripture"]["primaryLanguageCode"] == "awa"

    with zipfile.ZipFile(PACKS_DIR / "odia-bhagabata.vpack") as zf:
        ob_meta = json.loads(zf.read("meta.json").decode("utf-8"))
        ob_passages = json.loads(zf.read("passages.json").decode("utf-8"))
        assert ob_meta["scripture"]["primaryLanguageCode"] == "or"
        assert ob_meta["scripture"]["primaryScriptCode"] == "Orya"
        assert ob_meta["edition"]["licenseId"] == "cc-by-sa-4.0"
        assert "ଅର୍ଥଦୀପିକା" not in ob_passages[-1]["originalText"]
        assert "ବୋଡି - ପାଞ୍ଚଗଣ୍ଡା" not in ob_passages[-1]["originalText"]

    with zipfile.ZipFile(PACKS_DIR / "mahabharata-bhishma.vpack") as zf:
        mbh_passages = json.loads(zf.read("passages.json").decode("utf-8"))
        by_urn = {p["passageUrn"]: p for p in mbh_passages}
        gita_link = by_urn["vedic:mbh@bori:6.24.47"]["crossReferences"][0]["targetUrn"]
        assert gita_link == "vedic:bg:2.47"
