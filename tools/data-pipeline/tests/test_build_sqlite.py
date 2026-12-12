"""End-to-end pytest verification for Gita ingestion, SQLite Room asset build, and FTS4 search."""

from __future__ import annotations

import json
import sqlite3
from pathlib import Path

from pipeline.build_sqlite import build_sqlite_database


def test_shipped_gita_asset_includes_hindi_translations_and_search() -> None:
    repo_root = Path(__file__).resolve().parents[3]
    asset = repo_root / "app" / "src" / "main" / "assets" / "vedic_corpus.db"
    conn = sqlite3.connect(f"{asset.as_uri()}?mode=ro", uri=True)
    try:
        gita_verses = conn.execute("SELECT COUNT(*) FROM verses WHERE scripture_id = 'bhagavad-gita'").fetchone()
        assert gita_verses == (701,)

        untranslated = conn.execute(
            """
            SELECT v.passage_urn
            FROM verses v
            LEFT JOIN translations t ON t.passage_urn = v.passage_urn
                AND t.language_code = 'hi' AND t.translator_id = 'deepak-rakshit-mit-hi'
            WHERE v.scripture_id = 'bhagavad-gita'
            GROUP BY v.passage_urn
            HAVING COUNT(t.id) != 1
            """
        ).fetchall()
        assert len(untranslated) == 0, f"Incorrect Hindi translation coverage on {len(untranslated)} verses"

        hindi_hit = conn.execute(
            """
            SELECT 1 FROM verses v JOIN verses_fts f ON v.rowid = f.rowid
            WHERE verses_fts MATCH ? AND v.passage_urn = 'vedic:bg:2.47'
            """,
            ("अधिकार",),
        ).fetchone()
        assert hindi_hit == (1,)
    finally:
        conn.close()


def test_build_sqlite_from_normalized_gita_and_room_schema(tmp_path: Path) -> None:
    repo_root = Path(__file__).resolve().parents[3]
    meta_path = repo_root / "datasets" / "normalised" / "bhagavad-gita" / "bhagavad_gita_meta.json"
    passages_path = repo_root / "datasets" / "normalised" / "bhagavad-gita" / "bhagavad_gita_passages.json"
    room_schema_path = (
        repo_root
        / "core"
        / "database"
        / "schemas"
        / "com.vedic.app.core.database.VedicCorpusDatabase"
        / "1.json"
    )
    manifest_schema_path = repo_root / "tools" / "data-pipeline" / "schemas" / "pack.manifest.schema.json"
    sqlite_out = tmp_path / "vedic_corpus.db"
    manifest_out = tmp_path / "vedic-starter-gita.manifest.json"

    manifest = build_sqlite_database(
        meta_path=meta_path,
        passages_path=passages_path,
        room_schema_path=room_schema_path,
        sqlite_out_path=sqlite_out,
        manifest_out_path=manifest_out,
        manifest_schema_path=manifest_schema_path,
    )

    assert sqlite_out.exists()
    assert manifest["scriptures"][0]["verseCount"] == 701

    conn = sqlite3.connect(str(sqlite_out))
    try:
        verse_count = conn.execute("SELECT COUNT(*) FROM verses").fetchone()[0]
        assert verse_count == 701

        variant_count = conn.execute("SELECT COUNT(*) FROM verses WHERE is_variant_recension = 1").fetchone()[0]
        assert variant_count == 1
        assert conn.execute("SELECT passage_urn FROM verses WHERE is_variant_recension = 1").fetchone()[0] == "vedic:bg:13.1"

        # Verify OCR-reconciled Devanagari (e.g. 7.3 clean 'कश्चिद्यतति', 1.34 'श्वशुराः')
        v73 = conn.execute("SELECT original_text FROM verses WHERE passage_urn = 'vedic:bg:7.3'").fetchone()[0]
        assert "कश्चिद्यतति" in v73
        v134 = conn.execute("SELECT original_text FROM verses WHERE passage_urn = 'vedic:bg:1.34'").fetchone()[0]
        assert "श्वशुराः" in v134

        # Verify restricted translators/commentators were NOT inserted
        restricted_tr = conn.execute(
            "SELECT COUNT(*) FROM translations WHERE translator_name IN ('Swami Ramsukhdas', 'Swami Gambirananda', 'Swami Adidevananda', 'Swami Tejomayananda', 'Dr. S. Sankaranarayan')"
        ).fetchone()[0]
        assert restricted_tr == 0

        # Verify PD + MIT translators ARE present for every verse (701 * 2 EN + 701 HI = 2103)
        tr_count = conn.execute("SELECT COUNT(*) FROM translations").fetchone()[0]
        assert tr_count == 2103
        hi_count = conn.execute(
            "SELECT COUNT(*) FROM translations WHERE language_code = 'hi' AND translator_id = 'deepak-rakshit-mit-hi'"
        ).fetchone()[0]
        assert hi_count == 701

        # Verify placeholder commentaries were excluded (Shankaracharya started at Ch 2 -> 645 < 701)
        shankara_count = conn.execute(
            "SELECT COUNT(*) FROM commentaries WHERE author_id = 'shankaracharya'"
        ).fetchone()[0]
        assert shankara_count == 645

        # Verify FTS4 search works across Devanagari, folded IAST (exact & prefix), and English
        fts_karmany = conn.execute(
            "SELECT v.passage_urn FROM verses v JOIN verses_fts f ON v.rowid = f.rowid WHERE verses_fts MATCH 'karmany*'"
        ).fetchall()
        assert ("vedic:bg:2.47",) in fts_karmany

        fts_karmani = conn.execute(
            "SELECT v.passage_urn FROM verses v JOIN verses_fts f ON v.rowid = f.rowid WHERE verses_fts MATCH 'adhikarah'"
        ).fetchall()
        assert ("vedic:bg:2.47",) in fts_karmani

        fts_sanskrit = conn.execute(
            "SELECT v.passage_urn FROM verses v JOIN verses_fts f ON v.rowid = f.rowid WHERE verses_fts MATCH 'धर्मक्षेत्रे'"
        ).fetchall()
        assert ("vedic:bg:1.1",) in fts_sanskrit

        fts_english = conn.execute(
            "SELECT v.passage_urn FROM verses v JOIN verses_fts f ON v.rowid = f.rowid WHERE verses_fts MATCH 'inaction'"
        ).fetchall()
        assert ("vedic:bg:2.47",) in fts_english

        fts_hindi = conn.execute(
            "SELECT v.passage_urn FROM verses v JOIN verses_fts f ON v.rowid = f.rowid WHERE verses_fts MATCH 'अधिकार'"
        ).fetchall()
        assert ("vedic:bg:2.47",) in fts_hindi

        # Verify room_master_table identity hash matches exported Room schema JSON
        room_schema = json.loads(room_schema_path.read_text(encoding="utf-8"))
        db_hash = conn.execute("SELECT identity_hash FROM room_master_table WHERE id = 42").fetchone()[0]
        assert db_hash == room_schema["database"]["identityHash"]
    finally:
        conn.close()
