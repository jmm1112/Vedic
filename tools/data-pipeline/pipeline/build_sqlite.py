"""Build Room-compatible pre-populated vedic_corpus.db & manifest from normalized Vedic JSON."""

from __future__ import annotations

import argparse
import hashlib
import json
import sqlite3
from datetime import datetime, timezone
from pathlib import Path
from typing import Any

from jsonschema import validate

from pipeline.normalizer import normalize_for_search, sha256_utf8


def _file_sha256(path: Path) -> str:
    h = hashlib.sha256()
    with path.open("rb") as f:
        for chunk in iter(lambda: f.read(65536), b""):
            h.update(chunk)
    return h.hexdigest()


def _create_schema_from_room_json(conn: sqlite3.Connection, room_schema: dict[str, Any]) -> None:
    db_def = room_schema["database"]
    for entity in db_def["entities"]:
        table_name = entity["tableName"]
        create_sql = entity["createSql"].replace("${TABLE_NAME}", table_name)
        conn.execute(create_sql)
        for idx in entity.get("indices", []):
            idx_sql = idx["createSql"].replace("${TABLE_NAME}", table_name)
            conn.execute(idx_sql)
        for trig_sql in entity.get("contentSyncTriggers", []):
            conn.execute(trig_sql)

    for setup_sql in db_def.get("setupQueries", []):
        conn.execute(setup_sql)


def build_sqlite_database(
    meta_path: Path,
    passages_path: Path,
    room_schema_path: Path,
    sqlite_out_path: Path,
    manifest_out_path: Path,
    manifest_schema_path: Path | None = None,
    pack_id: str = "vedic-starter-gita",
    pack_version: str = "1.0.0",
) -> dict[str, Any]:
    """Create Room-verified SQLite asset database and pack manifest."""
    meta = json.loads(meta_path.read_text(encoding="utf-8"))
    passages = json.loads(passages_path.read_text(encoding="utf-8"))
    room_schema = json.loads(room_schema_path.read_text(encoding="utf-8"))

    sqlite_out_path.parent.mkdir(parents=True, exist_ok=True)
    if sqlite_out_path.exists():
        sqlite_out_path.unlink()

    conn = sqlite3.connect(str(sqlite_out_path))
    try:
        conn.execute("PRAGMA foreign_keys = ON;")
        conn.execute("PRAGMA page_size = 4096;")
        conn.execute("PRAGMA journal_mode = DELETE;")
        _create_schema_from_room_json(conn, room_schema)

        for lic in meta["licenses"]:
            conn.execute(
                """
                INSERT INTO content_licenses (
                    license_id, spdx_id, name, url, is_public_domain,
                    allows_commercial, requires_attribution, requires_share_alike
                ) VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                """,
                (
                    lic["license_id"],
                    lic["spdx_id"],
                    lic["name"],
                    lic["url"],
                    1 if lic["is_public_domain"] else 0,
                    1 if lic["allows_commercial"] else 0,
                    1 if lic["requires_attribution"] else 0,
                    1 if lic["requires_share_alike"] else 0,
                ),
            )

        for src in meta["sources"]:
            conn.execute(
                """
                INSERT INTO content_sources (
                    source_id, name, repository_url, commit_hash, retrieved_at, editor, notes
                ) VALUES (?, ?, ?, ?, ?, ?, ?)
                """,
                (
                    src["sourceId"],
                    src["name"],
                    src["repositoryUrl"],
                    src.get("commitHash"),
                    src["retrievedAt"],
                    src.get("editor"),
                    src.get("notes"),
                ),
            )

        sc = meta["scripture"]
        conn.execute(
            """
            INSERT INTO scriptures (
                id, category, original_title, roman_title, subtitle,
                primary_language_code, primary_script_code, hierarchy_template,
                total_verses, availability_status, recension_note, is_favorite
            ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            """,
            (
                sc["id"],
                sc["category"],
                sc["originalTitle"],
                sc["romanTitle"],
                sc["subtitle"],
                sc["primaryLanguageCode"],
                sc["primaryScriptCode"],
                sc["hierarchyTemplate"],
                sc["totalVerses"],
                sc["availabilityStatus"],
                sc.get("recensionNote"),
                0,
            ),
        )

        ed = meta["edition"]
        conn.execute(
            """
            INSERT INTO editions (
                id, scripture_id, slug, title, recension, tradition,
                publication_year, source_id, license_id, content_version
            ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            """,
            (
                ed["id"],
                ed["scriptureId"],
                ed["slug"],
                ed["title"],
                ed["recension"],
                ed.get("tradition"),
                ed.get("publicationYear"),
                ed["sourceId"],
                ed["licenseId"],
                ed["contentVersion"],
            ),
        )

        for sec in meta["sections"]:
            conn.execute(
                """
                INSERT INTO sections (
                    id, edition_id, parent_section_id, level_name, section_number,
                    code, title_original, title_en, title_hi, title_or, summary,
                    verse_count, display_order
                ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """,
                (
                    sec["id"],
                    sec["editionId"],
                    sec.get("parentSectionId"),
                    sec["levelName"],
                    sec["sectionNumber"],
                    sec["code"],
                    sec["titleOriginal"],
                    sec["titleEn"],
                    sec.get("titleHi"),
                    sec.get("titleOr"),
                    sec.get("summary"),
                    sec["verseCount"],
                    sec["displayOrder"],
                ),
            )

        for p in passages:
            section_id = f"{p['editionId']}:ch:{p['sectionNumber']}"
            search_translations = normalize_for_search(
                " ".join(t["text"] for t in p.get("translations", []))
            )
            conn.execute(
                """
                INSERT INTO verses (
                    passage_urn, scripture_id, edition_id, section_id, canonical_ref,
                    verse_order, speaker, meter, original_text, normalized_search_text,
                    transliteration_iast, word_meanings_raw, search_translations_blob,
                    content_checksum, is_variant_recension
                ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """,
                (
                    p["passageUrn"],
                    p["scriptureId"],
                    p["editionId"],
                    section_id,
                    p["canonicalRef"],
                    p["verseOrder"],
                    p.get("speaker"),
                    p.get("meter"),
                    p["originalText"],
                    p["normalizedSearchText"],
                    p.get("transliterationIast"),
                    p.get("wordMeaningsRaw"),
                    search_translations,
                    p["contentChecksum"],
                    1 if p.get("isVariantRecension") else 0,
                ),
            )

            for idx, tr in enumerate(p.get("translations", []), start=1):
                tr_id = f"{p['passageUrn']}:tr:{tr['language']}:{tr['translatorId']}:{idx}"
                conn.execute(
                    """
                    INSERT INTO translations (
                        id, passage_urn, language_code, translator_id, translator_name,
                        source_id, license_id, classification, text, content_checksum
                    ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                    """,
                    (
                        tr_id,
                        p["passageUrn"],
                        tr["language"],
                        tr["translatorId"],
                        tr["translatorName"],
                        tr["sourceId"],
                        tr["licenseId"],
                        tr["classification"],
                        tr["text"],
                        sha256_utf8(tr["text"]),
                    ),
                )

            for idx, cm in enumerate(p.get("commentaries", []), start=1):
                cm_id = f"{p['passageUrn']}:cm:{cm['language']}:{cm['authorId']}:{idx}"
                conn.execute(
                    """
                    INSERT INTO commentaries (
                        id, passage_urn, language_code, author_id, author_name,
                        tradition, source_id, license_id, classification, text
                    ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                    """,
                    (
                        cm_id,
                        p["passageUrn"],
                        cm["language"],
                        cm["authorId"],
                        cm["authorName"],
                        cm.get("tradition"),
                        cm["sourceId"],
                        cm["licenseId"],
                        cm["classification"],
                        cm["text"],
                    ),
                )

            for idx, cr in enumerate(p.get("crossReferences", []), start=1):
                cr_id = f"{p['passageUrn']}:xref:{idx}"
                conn.execute(
                    """
                    INSERT INTO cross_references (
                        id, source_urn, target_urn, relation_type, note
                    ) VALUES (?, ?, ?, ?, ?)
                    """,
                    (
                        cr_id,
                        p["passageUrn"],
                        cr["targetUrn"],
                        cr["relationType"],
                        cr.get("note"),
                    ),
                )

        # Rebuild & optimize FTS index before commit so docids always align cleanly
        conn.execute("INSERT INTO verses_fts(verses_fts) VALUES('rebuild');")
        conn.execute("INSERT INTO verses_fts(verses_fts) VALUES('optimize');")
        conn.commit()
    finally:
        conn.close()

    sqlite_sha256 = _file_sha256(sqlite_out_path)
    sqlite_bytes = sqlite_out_path.stat().st_size

    manifest = {
        "schemaVersion": "1.0.0",
        "packId": pack_id,
        "version": pack_version,
        "builtAtUtc": datetime.now(timezone.utc).strftime("%Y-%m-%dT%H:%M:%SZ"),
        "roomCorpusVersion": room_schema["database"]["version"],
        "roomIdentityHash": room_schema["database"]["identityHash"],
        "scriptures": [
            {
                "scriptureId": sc["id"],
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
                "licenseId": ed["licenseId"] if s["sourceId"] == ed["sourceId"] else "odbl-1.0",
            }
            for s in meta["sources"]
        ],
        "artifacts": {
            "sqliteAssetPath": sqlite_out_path.name,
            "sqliteSha256": sqlite_sha256,
            "sqliteBytes": sqlite_bytes,
        },
    }

    if manifest_schema_path and manifest_schema_path.exists():
        schema = json.loads(manifest_schema_path.read_text(encoding="utf-8"))
        validate(instance=manifest, schema=schema)

    manifest_out_path.parent.mkdir(parents=True, exist_ok=True)
    manifest_out_path.write_text(json.dumps(manifest, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    return manifest


def main() -> None:
    parser = argparse.ArgumentParser(description="Build Room-compatible SQLite corpus database from normalized JSON.")
    parser.add_argument("--meta", type=Path, required=True)
    parser.add_argument("--passages", type=Path, required=True)
    parser.add_argument("--room-schema", type=Path, required=True)
    parser.add_argument("--sqlite-out", type=Path, required=True)
    parser.add_argument("--manifest-out", type=Path, required=True)
    parser.add_argument("--manifest-schema", type=Path, default=None)
    args = parser.parse_args()
    manifest = build_sqlite_database(
        meta_path=args.meta,
        passages_path=args.passages,
        room_schema_path=args.room_schema,
        sqlite_out_path=args.sqlite_out,
        manifest_out_path=args.manifest_out,
        manifest_schema_path=args.manifest_schema,
    )
    print(json.dumps(manifest, ensure_ascii=False, indent=2))


if __name__ == "__main__":
    main()
