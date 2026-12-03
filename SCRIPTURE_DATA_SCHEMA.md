# Scripture Data Schema & Pipeline — Vedic

Vedic separates raw upstream repositories (`datasets/sources/`), intermediate parses (`datasets/raw/`), normalized canonical JSON (`datasets/normalised/`), validated packages (`datasets/validated/`), manifests (`datasets/manifests/`), and packaged SQLite/content packs (`content-packs/`).

## 1. Canonical Normalized JSON Schema (Draft 2020-12)

Inspired by `crine-in/art-hinduism` schemas while extending support for multi-hierarchy structures, recension variants, word-by-word meanings, multi-author commentaries, and passage-level provenance.

### `pack.manifest.json`
```json
{
  "packId": "bhagavad-gita-core",
  "schemaVersion": "1.0.0",
  "contentVersion": "2026.12.03",
  "title": "Srimad Bhagavad Gita (Starter Corpus)",
  "generatedAtUtc": "2026-12-03T00:00:00Z",
  "deterministicHash": "<sha256-of-canonical-payload>",
  "sources": [
    {
      "sourceId": "gita-gita",
      "repoUrl": "https://github.com/gita/gita.git",
      "commitHash": "c6fce39595445768876ddbb8d1268a9c935e1d2b",
      "licenseSpdx": "Unlicense"
    }
  ],
  "completeness": {
    "expectedPassages": 700,
    "actualPassages": 701,
    "variantNotes": "Includes 13.1 Arjuna uvaca variant found in Gita Press / gita/gita recension."
  }
}
```

### `passage.schema.json` (Record Contract)
Every passage record must contain:
- `passageUrn`: string matching `^vedic:[a-z0-9-]+:[a-z0-9.-]+$` (e.g., `vedic:bg:2.47`)
- `scriptureId`, `editionId`, `hierarchyPath` (`[{ "level": "Chapter", "number": 2, "code": "2" }]`)
- `canonicalRef`: string (`"2.47"`)
- `verseOrder`: integer (`>= 1`)
- `primaryLanguage`: ISO 639 code (`"sa"`, `"awa"`, `"or"`, `"en"`)
- `primaryScript`: ISO 15924 code (`"Deva"`, `"Orya"`, `"Latn"`)
- `originalText`: raw canonical UTF-8 NFC text preserving Vedic accents (`U+0951`, `U+0952`, `U+1CD0–U+1CFF`) and dandas
- `normalizedSearchText`: stripped accents/punctuation for diacritic-insensitive search
- `transliterationIast`: optional validated IAST
- `lines`: ordered array of `{ lineNumber, text }`
- `translations`: array of `{ language, translatorId, translatorName, text, sourceId, licenseSpdx, classification }`
- `commentaries`: array of `{ language, authorId, authorName, tradition, text, sourceId, licenseSpdx, classification }`
- `crossReferences`: array of `{ targetUrn, relationType, note }`
- `contentChecksum`: SHA-256 of canonical `originalText`

## 2. Deterministic Python Pipeline Stages (`tools/data-pipeline/`)

1. **Source Manifest Verification**: Pin source repo + commit hash + license record.
2. **UTF-8 & Encoding Validation**: Reject BOM artifacts, mojibake, legacy non-Unicode ASCII-font encodings (e.g. Kruti Dev / Akruti), and stray control chars.
3. **Unicode Normalization**: Apply NFC to canonical Sanskrit/Odia/Hindi while preserving `U+0951` (udatta), `U+0952` (anudatta), `U+1CD0–U+1CFF` (Vedic extensions), and `U+0B00–U+0B7F` (Odia).
4. **Hierarchy & Numbering Validation**: Detect gaps, duplicate `(editionId, canonicalRef)` entries, and recension mismatches (e.g., Gita 700 vs 701 verses).
5. **Alignment & License Filtering**: Attach only translations/commentaries whose individual license clears distribution; exclude restricted items cleanly and mark gaps transparently.
6. **Cross-Reference Generation**: Link embedded scriptures (e.g., `vedic:bg:*` <-> `vedic:mbh:06.023..040`, `vedic:dm:*` <-> `vedic:mp:*`).
7. **Deterministic SQLite + FTS Build**: Emit `vedic_corpus.db` with sorted inserts, FTS index population, and `CONTENT_VALIDATION_REPORT.md` + `TRANSLATION_COVERAGE.md` metrics.
