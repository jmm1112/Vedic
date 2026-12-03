# Vedic Scripture Data Pipeline (`tools/data-pipeline/`)

Deterministic Python pipeline converting verified open-license upstream scripture corpora into validated canonical JSON (`datasets/normalised/`, `datasets/validated/`) and packaged `vedic_corpus.db` SQLite databases (`content-packs/`).

## Directory Layout
- `schemas/` — Draft 2020-12 JSON schemas (`passage.schema.json`, `pack.manifest.schema.json`)
- `pipeline/` — Deterministic ingestion, normalization, recension alignment, validation, and SQLite FTS packaging scripts (implemented in Phase 3)
- `tests/` — `pytest` verification suite covering encoding, Vedic accents, missing/duplicate verses, and license filtering

## Usage (Phase 3)
```bash
python -m venv .venv
.venv/Scripts/activate
pip install -r requirements.txt
pytest tests/
```
