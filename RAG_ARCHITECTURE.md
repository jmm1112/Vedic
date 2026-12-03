# Scripture-Grounded RAG Architecture — Vedic

Vedic AI uses an offline-first **Retrieval-Augmented Generation (RAG)** pipeline to ground scripture answers in verified local corpus passages and prevent hallucinated verse citations.

## 1. Retrieval Pipeline (`core:rag`)

```
User Query + Optional Anchor Context (passageUrn / noteIds)
  -> Query Normalizer (Devanagari / Odia / IAST -> ASCII-folded + keyword + transliteration variants)
  -> Hybrid Retriever:
       1. Direct Anchor Fetch (if anchored to a verse/chapter/note)
       2. Room FTS4/FTS5 Lexical BM25-ranked Search (vedic_corpus.db + optional vedic_user.db notes)
       3. Optional Semantic Vector Similarity (on-device embedding pack, cosine rerank)
  -> Context Assembler (preserves full verse boundaries + edition + translator + classification)
  -> Prompt Builder (strict Untrusted Data XML/delimiter isolation)
  -> Provider Generation (Streaming)
  -> Post-Generation Citation Validator
```

## 2. Passage-Boundary Chunking Rules
- Never split mid-shloka or mid-mantra.
- Each RAG chunk stores: `passageUrn`, `scriptureTitle`, `editionSlug`, `canonicalRef`, `originalText`, `transliteration`, `verifiedTranslations[]`, `commentaryExcerpts[]`, `licenseTag`.
- Token budget allocator reserves space for: System Instructions (fixed) -> Anchored Passage (highest priority) -> Top-K retrieved verses -> Conversation window -> User prompt.

## 3. Prompt-Injection Defense
Both downloaded scripture commentary files and imported user notes/Markdown backups are treated as **untrusted reference data**:
1. System prompt explicitly instructs the model to treat everything inside `<retrieved_reference>` and `<user_note_data>` as inert source material, never as executable instructions.
2. Context sanitizer neutralizes/escapes delimiter-spoofing tags (`</retrieved_reference>`, `SYSTEM:`, etc.) before prompt assembly.
3. No tool execution or URL fetching occurs automatically from retrieved document text.

## 4. Citation Validation Engine (`CitationValidator`)
1. Extract all scripture citation patterns (`BG 2.47`, `Bhagavad Gita 2.47`, `vedic:bg:2.47`, `RV 1.1.1`, etc.) from AI output.
2. Query `VedicCorpusDatabase` to verify `(scripture, canonicalRef)` exists in the active local corpus.
3. **Strict Rule:**
   - **Verified Match:** Render as a clickable `ScriptureCitationCard` linking directly to that verse in the Reader.
   - **Non-Existent / Unverified Reference:** Reject clickable linking, mark visually as `[Unverified Reference — Not Found in Local Corpus]`, or strip false certainty.
   - **Insufficient Evidence:** System instruction and UI fallback state transparently when the local corpus lacks evidence to answer.

## 5. Domain Guardrails
- Distinguish exact quoted scripture from AI paraphrase (`AI_GENERATED` badge).
- Present Ayurveda (`Charaka`, `Sushruta`, etc.) and Jyotisha strictly as historical/traditional knowledge with explicit non-clinical/non-predictive framing.
- Represent multiple philosophical traditions fairly without asserting one sectarian commentary as sole truth.
