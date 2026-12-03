"""Schema & corpus integrity validation for Vedic normalized datasets."""

from __future__ import annotations

import argparse
import json
from pathlib import Path
from typing import Any

from jsonschema import Draft202012Validator

from pipeline.normalizer import detect_mojibake


def validate_passages(passages_path: Path, schema_path: Path, meta_path: Path | None = None) -> dict[str, Any]:
    """Validate every passage against JSON Schema and structural/integrity invariants."""
    passages: list[dict[str, Any]] = json.loads(passages_path.read_text(encoding="utf-8"))
    schema: dict[str, Any] = json.loads(schema_path.read_text(encoding="utf-8"))
    validator = Draft202012Validator(schema)

    schema_errors: list[str] = []
    seen_urns: set[str] = set()
    seen_orders: set[int] = set()
    duplicate_urns: list[str] = []
    mojibake_hits: list[str] = []
    empty_original: list[str] = []

    translator_counts: dict[str, int] = {}
    commentator_counts: dict[str, int] = {}

    for idx, passage in enumerate(passages):
        for err in validator.iter_errors(passage):
            schema_errors.append(f"index={idx} urn={passage.get('passageUrn')}: {err.message}")
            if len(schema_errors) >= 25:
                break

        urn = passage["passageUrn"]
        order = int(passage["verseOrder"])
        if urn in seen_urns:
            duplicate_urns.append(urn)
        seen_urns.add(urn)
        if order in seen_orders:
            duplicate_urns.append(f"order:{order}")
        seen_orders.add(order)

        if not passage["originalText"].strip():
            empty_original.append(urn)
        if detect_mojibake(passage["originalText"]) or (
            passage.get("transliterationIast") and detect_mojibake(passage["transliterationIast"])
        ):
            mojibake_hits.append(urn)

        for t in passage.get("translations", []):
            key = f"{t['language']}:{t['translatorId']}"
            translator_counts[key] = translator_counts.get(key, 0) + 1
        for c in passage.get("commentaries", []):
            key = f"{c['language']}:{c['authorId']}"
            commentator_counts[key] = commentator_counts.get(key, 0) + 1

    expected_orders = set(range(1, len(passages) + 1))
    missing_orders = sorted(expected_orders - seen_orders)

    meta_chapter_gaps: list[str] = []
    if meta_path and meta_path.exists():
        meta = json.loads(meta_path.read_text(encoding="utf-8"))
        for sec in meta.get("sections", []):
            sec_num = int(sec["sectionNumber"])
            actual = sum(1 for p in passages if p.get("sectionNumber") == sec_num)
            if actual != int(sec["verseCount"]):
                meta_chapter_gaps.append(f"section {sec_num}: actual={actual} != verseCount={sec['verseCount']}")

    passed = (
        not schema_errors
        and not duplicate_urns
        and not missing_orders
        and not mojibake_hits
        and not empty_original
        and not meta_chapter_gaps
        and len(passages) > 0
    )

    return {
        "passed": passed,
        "passageCount": len(passages),
        "schemaErrors": schema_errors,
        "duplicateUrnsOrOrders": duplicate_urns,
        "missingVerseOrders": missing_orders,
        "mojibakeHits": mojibake_hits,
        "emptyOriginalVerses": empty_original,
        "chapterCountMismatches": meta_chapter_gaps,
        "translatorCoverage": dict(sorted(translator_counts.items())),
        "commentatorCoverage": dict(sorted(commentator_counts.items())),
    }


def main() -> None:
    parser = argparse.ArgumentParser(description="Validate normalized Vedic passage JSON against schema and invariants.")
    parser.add_argument("--passages", type=Path, required=True)
    parser.add_argument("--schema", type=Path, required=True)
    parser.add_argument("--meta", type=Path, default=None)
    parser.add_argument("--report-out", type=Path, default=None)
    args = parser.parse_args()

    result = validate_passages(args.passages, args.schema, args.meta)
    rendered = json.dumps(result, ensure_ascii=False, indent=2) + "\n"
    if args.report_out:
        args.report_out.parent.mkdir(parents=True, exist_ok=True)
        args.report_out.write_text(rendered, encoding="utf-8")
    print(rendered)
    if not result["passed"]:
        raise SystemExit(1)


if __name__ == "__main__":
    main()
