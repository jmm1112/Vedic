# Database Schema — Vedic

Vedic isolates **downloadable scripture content** from **irreplaceable user data** across two Room databases (`Room 2.8.5` with KSP + SQLite FTS). Upgrading or uninstalling any scripture pack never drops or mutates personal notes, highlights, reading history, or AI conversations.

## 1. `VedicCorpusDatabase` (`vedic_corpus.db`)

### Core Catalog & Provenance
- **`content_licenses`**: `license_id` (PK), `spdx_id`, `name`, `url`, `is_public_domain`, `allows_commercial`, `requires_attribution`, `requires_share_alike`, `notes`
- **`content_sources`**: `source_id` (PK), `name`, `repository_url`, `commit_hash`, `retrieved_at`, `editor`, `notes`
- **`dataset_manifests`**: `pack_id` (PK), `version`, `schema_version`, `sha256`, `byte_size`, `built_at`, `source_id` (FK), `license_id` (FK)
- **`languages`**: `code` (PK: `sa`, `en`, `or`, `hi`, `awa`, ...), `name_en`, `native_name`, `rtl`, `priority_rank`
- **`scripts`**: `code` (PK: `deva`, `orya`, `latn_iast`, `latn_iso15919`, `beng`, `gujr`, `telu`, `knda`, `mlym`, `taml`), `name_en`

### Scripture Hierarchy (Arbitrary Depth)
- **`scriptures`**: `id` (PK, slug e.g. `bhagavad-gita`), `category_id`, `original_title`, `roman_title`, `primary_language_code` (FK), `primary_script_code` (FK), `hierarchy_template` (e.g. `CHAPTER_VERSE`, `KANDA_SARGA_SHLOKA`, `MANDALA_SUKTA_MANTRA`, `PARVA_ADHYAYA_SHLOKA`, `KANDA_DOHA_CHAUPAI`), `recension_note`, `availability_status` (`BUNDLED`, `DOWNLOADABLE`, `PARTIAL`, `UNAVAILABLE`), `cover_artwork_id`
- **`editions`**: `id` (PK), `scripture_id` (FK), `slug`, `title`, `recension`, `tradition`, `publication_year`, `source_id` (FK), `license_id` (FK), `content_version`
- **`sections`**: `id` (PK), `edition_id` (FK), `parent_section_id` (nullable FK self-ref), `level_name` (e.g. `Kanda`, `Parva`, `Mandala`, `Chapter`), `section_number`, `code`, `title_original`, `title_en`, `title_hi`, `title_or`, `summary`, `display_order`
- **`verses`**: `passage_urn` (PK, e.g. `vedic:bg:2.47`), `edition_id` (FK), `section_id` (FK), `canonical_ref` (`2.47`), `verse_order` (INT), `speaker` (nullable), `meter` (nullable), `original_text` (preserves Vedic accents `U+0951`/`U+0952`/`U+1CD0-1CFF`), `normalized_search_text`, `transliteration_iast`, `word_meanings_raw`, `content_checksum` (SHA-256), `is_variant_recension` (BOOLEAN)
- **`verse_lines`**: `id` (PK), `passage_urn` (FK), `line_number`, `line_text`, `padaccheda` (nullable)

### Translations, Commentaries, Explanations & Lexicon
- **`translators`**: `id` (PK), `name`, `tradition`, `era_year`, `notes`
- **`translations`**: `id` (PK), `passage_urn` (FK), `language_code` (FK), `translator_id` (FK), `source_id` (FK), `license_id` (FK), `classification` (`VERIFIED_PUBLISHED`, `SCHOLAR_REVIEWED`, `AI_GENERATED`), `text`, `content_checksum`
- **`commentaries`**: `id` (PK), `passage_urn` (FK), `language_code` (FK), `author_id` (FK), `tradition`, `source_id` (FK), `license_id` (FK), `classification`, `text`
- **`explanations`**: `id` (PK), `passage_urn` (FK), `language_code`, `section_type` (`SIMPLE_MEANING`, `CONTEXT`, `DETAILED`, `REAL_LIFE_EXAMPLE`, `BEGINNER_TAKEAWAY`, `ADVANCED_PHILOSOPHY`), `classification` (`EDITORIAL`, `SCHOLAR_REVIEWED`, `AI_GENERATED`), `body`, `model_id` (nullable), `generated_at`
- **`word_definitions`** & **`grammatical_analyses`**: `id` (PK), `headword_deva`, `headword_slp1`, `headword_iast`, `root_dhatu`, `pos_grammar`, `is_machine_inferred` (BOOLEAN), `meaning_en`, `meaning_or`, `meaning_hi`, `source_id` (FK), `license_id` (FK)
- **`verse_words`**: `id` (PK), `passage_urn` (FK), `token_index`, `surface_form`, `lemma_slp1`, `sandhi_split`, `contextual_meaning_en`, `contextual_meaning_or`, `word_def_id` (nullable FK)

### Interconnections, Media & Search
- **`cross_references`**: `id` (PK), `source_urn`, `target_urn`, `relation_type` (`EMBEDDED_IN`, `PARALLEL_TEACHING`, `QUOTED_BY`, `THEMATIC`), `note`
- **`topics`**, **`characters`**, **`locations`**, **`verse_entities`**: Knowledge-graph nodes and edges linking scriptures and themes
- **`artwork_assets`**: `id` (PK), `title`, `artist`, `year`, `style`, `source_name`, `source_url`, `license_spdx`, `attribution_text`, `asset_kind` (`STATIC`, `LAYERED_PARALLAX`, `LOTTIE`, `AI_INTERPRETATION`), `local_uri`, `remote_url`, `sha256`
- **`artwork_bindings`**: `id` (PK), `artwork_id` (FK), `scripture_id` (nullable), `section_id` (nullable), `passage_urn` (nullable), `topic_slug` (nullable), `priority`
- **`audio_tracks`**: `id` (PK), `passage_urn` (nullable), `section_id` (nullable), `language_code`, `reciter`, `recording_kind` (`AUTHENTIC_CHANT`, `SYNTHETIC_TTS`), `source_id`, `license_id`, `local_uri`, `remote_url`, `duration_ms`, `verse_timing_json`
- **`verses_fts`**: Room `@Fts4` virtual table indexing `passage_urn`, `scripture_id`, `original_text`, `normalized_search_text`, `transliteration_iast`, `translations_joined`, `topics_joined`

### Indices on `VedicCorpusDatabase`
- `idx_verses_edition_section(edition_id, section_id, verse_order)`
- `idx_translations_urn_lang(passage_urn, language_code)`
- `idx_commentaries_urn_lang(passage_urn, language_code)`
- `idx_crossref_src(source_urn)`, `idx_crossref_tgt(target_urn)`
- `idx_word_slp1(headword_slp1)`, `idx_word_deva(headword_deva)`

## 2. `VedicUserDatabase` (`vedic_user.db`)

- **`reading_progress`**: `scripture_id` (PK), `edition_id`, `last_passage_urn`, `last_section_id`, `completed_verses_count`, `updated_at`
- **`verse_read_events`**: `passage_urn` (PK), `scripture_id`, `first_read_at`, `dwell_ms`, `marked_complete` (requires dwell/scroll verification)
- **`reading_sessions`**: `id` (PK), `started_at`, `ended_at`, `duration_ms`, `scripture_id`, `verses_covered`
- **`reading_plans`** & **`reading_plan_items`**: Plan metadata, schedule cadence, item completion
- **`notebooks`**: `id` (PK), `parent_folder_id` (nullable FK), `title`, `icon`, `color_hex`, `is_archived`, `deleted_at`, `created_at`, `updated_at`
- **`collections`**, **`tags`**, **`note_tags`**: Organizational hierarchies and smart-collection query specs
- **`annotation_anchors`**: `id` (PK), `target_kind` (`SCRIPTURE`, `CHAPTER`, `VERSE`, `VERSE_SPAN`, `WORD`, `TEXT_RANGE`, `TRANSLATION`, `COMMENTARY`, `EXPLANATION`, `AI_MESSAGE`), `scripture_id`, `edition_id`, `section_id`, `passage_urn`, `end_passage_urn`, `line_number`, `language_code`, `script_code`, `translation_id`, `translator_id`, `commentary_id`, `target_field`, `start_offset`, `end_offset`, `exact_quote`, `prefix_context`, `suffix_context`, `content_version`, `content_checksum`, `anchor_status` (`VALID`, `RELOCATED`, `ORPHANED_PRESERVED`), `created_at`
- **`bookmarks`**: `id` (PK), `anchor_id` (FK), `title`, `category`, `created_at`
- **`highlights`**: `id` (PK), `anchor_id` (FK), `color_token`, `style` (`BACKGROUND`, `UNDERLINE`), `created_at`, `updated_at`
- **`notes`**: `id` (PK), `notebook_id` (nullable FK), `title`, `markdown_body`, `is_pinned`, `is_archived`, `deleted_at`, `ai_assisted_summary`, `created_at`, `updated_at`
- **`note_anchors`**: Join table linking a `note_id` dynamically to multiple `annotation_anchors`
- **`note_links`**: Bidirectional links `(source_note_id, target_note_id)` for backlinks & knowledge graph
- **`note_versions`**: `id` (PK), `note_id` (FK), `title`, `markdown_body`, `saved_at`, `change_origin` (`USER`, `AI_CONFIRMED`)
- **`vocabulary_entries`** & **`flashcards`**: `id`, `word_deva`, `iast`, `meaning_en`, `meaning_or`, `meaning_hi`, `passage_urn`, `ease_factor`, `interval_days`, `repetitions`, `due_epoch_ms`, `last_reviewed_at`
- **`ai_conversations`**, **`ai_messages`**, **`ai_citations`**: Folder, title, pinned state, branch parent message ID, mode, provider ID, model ID, message role/content, draft persistence, and validated citation rows `(message_id, passage_urn, edition_id, verification_status)`
- **`installed_packs`** & **`local_models`**: Installed pack checksums/versions and downloaded `.litertlm` model file paths/hashes/benchmarks
- **`notes_fts`**: Room `@Fts4` index over user notes and bookmarks for instant local search
