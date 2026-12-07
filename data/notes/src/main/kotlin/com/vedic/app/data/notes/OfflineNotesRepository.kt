package com.vedic.app.data.notes

import com.vedic.app.core.common.Dispatcher
import com.vedic.app.core.common.Sha256Hasher
import com.vedic.app.core.common.VedicDispatchers
import com.vedic.app.core.database.corpus.CorpusDao
import com.vedic.app.core.database.user.AnnotationAnchorEntity
import com.vedic.app.core.database.user.BookmarkEntity
import com.vedic.app.core.database.user.CollectionEntity
import com.vedic.app.core.database.user.HighlightEntity
import com.vedic.app.core.database.user.NoteAnchorCrossRef
import com.vedic.app.core.database.user.NoteEntity
import com.vedic.app.core.database.user.NoteLinkEntity
import com.vedic.app.core.database.user.NoteTagCrossRef
import com.vedic.app.core.database.user.NoteVersionEntity
import com.vedic.app.core.database.user.NotebookEntity
import com.vedic.app.core.database.user.TagEntity
import com.vedic.app.core.database.user.UserKnowledgeDao
import com.vedic.app.core.model.AnchorStatus
import com.vedic.app.core.model.AnnotationTargetKind
import com.vedic.app.core.model.HighlightStyle
import java.io.File
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

@Singleton
class OfflineNotesRepository @Inject constructor(
    private val userDao: UserKnowledgeDao,
    private val corpusDao: CorpusDao,
    @param:Dispatcher(VedicDispatchers.IO) private val ioDispatcher: CoroutineDispatcher,
) : NotesRepository {

    private val noteMetadataBundleFlow = combine(
        userDao.observeAllTags(),
        userDao.observeAllNoteTagCrossRefs(),
        userDao.observeAllAnchors(),
        userDao.observeAllNoteAnchors(),
        userDao.observeAllNoteLinks(),
    ) { tags, noteTags, anchors, noteAnchors, noteLinks ->
        NoteMetaBundle(
            tagsById = tags.associateBy { it.id },
            tagIdsByNote = noteTags.groupBy({ it.noteId }, { it.tagId }),
            anchorsById = anchors.associateBy { it.id },
            anchorIdsByNote = noteAnchors.groupBy({ it.noteId }, { it.anchorId }),
            outgoingBySource = noteLinks.groupBy({ it.sourceNoteId }, { it.targetNoteId }),
            incomingByTarget = noteLinks.groupBy({ it.targetNoteId }, { it.sourceNoteId }),
        )
    }

    override fun observeActiveNotes(): Flow<List<NoteModel>> =
        combine(userDao.observeActiveNotes(), noteMetadataBundleFlow) { notes, bundle ->
            notes.map { it.toModel(bundle) }
        }.flowOn(ioDispatcher)

    override fun observeTrashNotes(): Flow<List<NoteModel>> =
        combine(userDao.observeTrashNotes(), noteMetadataBundleFlow) { notes, bundle ->
            notes.map { it.toModel(bundle) }
        }.flowOn(ioDispatcher)

    override fun observeArchivedNotes(): Flow<List<NoteModel>> =
        combine(userDao.observeArchivedNotes(), noteMetadataBundleFlow) { notes, bundle ->
            notes.map { it.toModel(bundle) }
        }.flowOn(ioDispatcher)

    override fun observeNotebooks(): Flow<List<NotebookModel>> =
        combine(userDao.observeActiveNotebooks(), userDao.observeActiveNotes()) { notebooks, notes ->
            val counts = notes.groupingBy { it.notebookId }.eachCount()
            notebooks.map { nb ->
                NotebookModel(
                    id = nb.id,
                    parentFolderId = nb.parentFolderId,
                    title = nb.title,
                    colorToken = nb.colorToken,
                    noteCount = counts[nb.id] ?: 0,
                )
            }
        }.flowOn(ioDispatcher)

    override fun observeTags(): Flow<List<TagModel>> =
        userDao.observeAllTags().map { list ->
            list.map { TagModel(it.id, it.name, it.colorToken) }
        }.flowOn(ioDispatcher)

    override fun observeCollections(): Flow<List<CollectionModel>> =
        userDao.observeCollections().map { list ->
            list.map { CollectionModel(it.id, it.title, it.description, it.isSmart, it.ruleJson) }
        }.flowOn(ioDispatcher)

    override fun observeHighlights(): Flow<List<HighlightDetailModel>> =
        combine(userDao.observeAllHighlights(), userDao.observeAllAnchors()) { highlights, anchors ->
            val anchorsById = anchors.associateBy { it.id }
            highlights.mapNotNull { hl ->
                val anchor = anchorsById[hl.anchorId] ?: return@mapNotNull null
                HighlightDetailModel(
                    id = hl.id,
                    anchor = anchor.toModel(),
                    colorToken = hl.colorToken,
                    style = runCatching { HighlightStyle.valueOf(hl.style) }.getOrDefault(HighlightStyle.BACKGROUND),
                    createdAtEpochMs = hl.createdAtEpochMs,
                )
            }
        }.flowOn(ioDispatcher)

    override fun observeBookmarks(): Flow<List<BookmarkDetailModel>> =
        combine(userDao.observeAllBookmarks(), userDao.observeAllAnchors()) { bookmarks, anchors ->
            val anchorsById = anchors.associateBy { it.id }
            bookmarks.mapNotNull { bm ->
                val anchor = anchorsById[bm.anchorId] ?: return@mapNotNull null
                BookmarkDetailModel(
                    id = bm.id,
                    anchor = anchor.toModel(),
                    title = bm.title,
                    category = bm.category,
                    createdAtEpochMs = bm.createdAtEpochMs,
                )
            }
        }.flowOn(ioDispatcher)

    override fun observeNoteVersions(noteId: String): Flow<List<NoteVersionModel>> =
        userDao.observeNoteVersions(noteId).map { list ->
            list.map {
                NoteVersionModel(
                    id = it.id,
                    noteId = it.noteId,
                    title = it.title,
                    markdownBody = it.markdownBody,
                    savedAtEpochMs = it.savedAtEpochMs,
                    changeOrigin = it.changeOrigin,
                )
            }
        }.flowOn(ioDispatcher)

    override fun observeKnowledgeGraph(): Flow<KnowledgeGraphData> =
        combine(
            observeActiveNotes(),
            observeNotebooks(),
        ) { notes, notebooks ->
            val nodes = mutableMapOf<String, KnowledgeGraphNode>()
            val edges = mutableListOf<KnowledgeGraphEdge>()

            notes.forEach { n ->
                val nId = "note:${n.id}"
                nodes[nId] = KnowledgeGraphNode(
                    id = nId,
                    label = n.title.ifBlank { "Untitled" },
                    kind = KnowledgeGraphNodeKind.NOTE,
                    noteId = n.id,
                )
                n.notebookId?.let { nbId ->
                    val nb = notebooks.firstOrNull { it.id == nbId }
                    if (nb != null) {
                        val nbNodeId = "nb:${nb.id}"
                        nodes.putIfAbsent(
                            nbNodeId,
                            KnowledgeGraphNode(nbNodeId, nb.title, KnowledgeGraphNodeKind.NOTEBOOK),
                        )
                        edges.add(KnowledgeGraphEdge(nId, nbNodeId, "IN_NOTEBOOK"))
                    }
                }
                n.tags.forEach { tag ->
                    val tNodeId = "tag:${tag.id}"
                    nodes.putIfAbsent(
                        tNodeId,
                        KnowledgeGraphNode(tNodeId, "#${tag.name}", KnowledgeGraphNodeKind.TAG),
                    )
                    edges.add(KnowledgeGraphEdge(nId, tNodeId, "TAGGED"))
                }
                n.linkedAnchors.forEach { anc ->
                    val vNodeId = "verse:${anc.passageUrn}"
                    nodes.putIfAbsent(
                        vNodeId,
                        KnowledgeGraphNode(
                            id = vNodeId,
                            label = anc.passageUrn.removePrefix("vedic:"),
                            kind = KnowledgeGraphNodeKind.VERSE,
                            targetUrn = anc.passageUrn,
                        ),
                    )
                    edges.add(KnowledgeGraphEdge(nId, vNodeId, "ANCHORED"))
                }
                n.outgoingNoteIds.forEach { targetId ->
                    edges.add(KnowledgeGraphEdge(nId, "note:$targetId", "LINKS_TO"))
                }
            }

            KnowledgeGraphData(
                nodes = nodes.values.toList(),
                edges = edges,
            )
        }.flowOn(ioDispatcher)

    override suspend fun getNoteById(noteId: String): NoteModel? = withContext(ioDispatcher) {
        val entity = userDao.getNoteById(noteId) ?: return@withContext null
        val bundle = noteMetadataBundleFlow.first()
        entity.toModel(bundle)
    }

    override suspend fun searchNotes(query: String): List<NoteModel> = withContext(ioDispatcher) {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return@withContext emptyList()
        val fts = trimmed.split(Regex("\\s+")).filter { it.isNotEmpty() }.joinToString(" ") {
            "${it.replace("\"", "").replace("*", "")}*"
        }
        val hits = runCatching { userDao.searchNotesFts(fts) }.getOrElse { emptyList() }
        val bundle = noteMetadataBundleFlow.first()
        hits.map { it.toModel(bundle) }
    }

    override suspend fun createOrGetNoteForPassage(passageUrn: String, versePreview: String): String =
        withContext(ioDispatcher) {
            val verse = corpusDao.getVerseByUrn(passageUrn)
            val title = "Reflection on ${passageUrn.uppercase()}"
            val initialBody = buildString {
                if (verse != null) {
                    appendLine("> ${verse.originalText}")
                    verse.transliterationIast?.let { appendLine("> *$it*") }
                    appendLine()
                } else if (versePreview.isNotBlank()) {
                    appendLine("> $versePreview")
                    appendLine()
                }
                appendLine("Ref: $passageUrn")
                appendLine()
            }
            saveNote(
                noteId = null,
                title = title,
                markdownBody = initialBody,
                tags = listOf("study"),
                saveVersionSnapshot = true,
            )
        }

    override suspend fun saveNote(
        noteId: String?,
        title: String,
        markdownBody: String,
        aiAssistedSummary: String?,
        notebookId: String?,
        tags: List<String>,
        isPinned: Boolean,
        saveVersionSnapshot: Boolean,
        changeOrigin: String,
        colorToken: String?,
    ): String = withContext(ioDispatcher) {
        val now = System.currentTimeMillis()
        val id = noteId ?: "note-${UUID.randomUUID()}"
        val existing = userDao.getNoteById(id)
        val cleanTitle = title.trim().ifBlank { "Untitled Note" }
        val resolvedColor = colorToken ?: existing?.colorToken ?: "DEFAULT"

        userDao.upsertNote(
            NoteEntity(
                id = id,
                notebookId = notebookId,
                title = cleanTitle,
                markdownBody = markdownBody,
                aiAssistedSummary = aiAssistedSummary?.takeIf { it.isNotBlank() },
                isPinned = isPinned,
                isArchived = existing?.isArchived ?: false,
                deletedAtEpochMs = existing?.deletedAtEpochMs,
                createdAtEpochMs = existing?.createdAtEpochMs ?: now,
                updatedAtEpochMs = now,
                colorToken = resolvedColor,
            ),
        )

        if (saveVersionSnapshot || existing == null) {
            userDao.insertNoteVersion(
                NoteVersionEntity(
                    id = "ver-${UUID.randomUUID()}",
                    noteId = id,
                    title = cleanTitle,
                    markdownBody = markdownBody,
                    savedAtEpochMs = now,
                    changeOrigin = changeOrigin,
                ),
            )
        }

        // Sync inline hashtags + explicit tags
        val mergedTags = (tags + MarkdownWikiLinkParser.extractHashtags(markdownBody))
            .map { it.trim().lowercase().removePrefix("#") }
            .filter { it.isNotEmpty() }
            .distinct()
        val existingTagsByName = userDao.observeAllTags().first().associateBy { it.name.lowercase() }
        userDao.clearTagsForNote(id)
        mergedTags.forEach { tagName ->
            val existingTag = existingTagsByName[tagName]
            val tagId = existingTag?.id ?: "tag-${UUID.randomUUID()}"
            if (existingTag == null) {
                userDao.upsertTag(TagEntity(id = tagId, name = tagName, colorToken = "saffron"))
            }
            userDao.linkNoteToTag(NoteTagCrossRef(noteId = id, tagId = tagId))
        }

        // Resolve [[WikiLinks]] into bidirectional note links
        userDao.clearOutgoingNoteLinks(id)
        val linkTitles = MarkdownWikiLinkParser.extractWikiLinkTitles(markdownBody)
        if (linkTitles.isNotEmpty()) {
            val allNotes = userDao.observeActiveNotes().first()
            linkTitles.forEach { targetTitle ->
                val target = allNotes.firstOrNull {
                    it.id != id && it.title.equals(targetTitle, ignoreCase = true)
                }
                if (target != null) {
                    userDao.linkNotes(NoteLinkEntity(sourceNoteId = id, targetNoteId = target.id))
                }
            }
        }

        // Attach verse URNs referenced inside note markdown body (`vedic:bg:...`)
        val urns = MarkdownWikiLinkParser.extractPassageUrns(markdownBody)
        val existingAnchors = userDao.observeAllNoteAnchors().first().filter { it.noteId == id }
        val allAnchorsById = userDao.observeAllAnchors().first().associateBy { it.id }
        val existingAnchorUrns = existingAnchors.mapNotNull { ref ->
            allAnchorsById[ref.anchorId]?.passageUrn
        }.toSet()

        urns.filter { it !in existingAnchorUrns }.forEach { urn ->
            val verse = corpusDao.getVerseByUrn(urn)
            val scripture = verse?.scriptureId?.let { corpusDao.observeScriptureById(it).first() }
            val quote = verse?.originalText ?: urn
            val anchorId = "anc-${UUID.randomUUID()}"
            val inferredScriptureId = verse?.scriptureId
                ?: urn.removePrefix("vedic:").substringBefore(':', "unknown")
            userDao.insertAnchor(
                AnnotationAnchorEntity(
                    id = anchorId,
                    targetKind = AnnotationTargetKind.VERSE.name,
                    scriptureId = inferredScriptureId,
                    editionId = verse?.editionId ?: "$inferredScriptureId-primary",
                    sectionId = verse?.sectionId ?: "$inferredScriptureId:sec:1",
                    passageUrn = urn,
                    endPassageUrn = null,
                    lineNumber = null,
                    languageCode = scripture?.primaryLanguageCode ?: "sa",
                    scriptCode = scripture?.primaryScriptCode ?: "Deva",
                    translationId = null,
                    translatorId = null,
                    commentaryId = null,
                    targetField = "original_text",
                    startOffset = 0,
                    endOffset = quote.length,
                    exactQuote = quote.take(240),
                    prefixContext = "",
                    suffixContext = "",
                    contentVersion = "1.0.0",
                    contentChecksum = verse?.contentChecksum ?: Sha256Hasher.hashUtf8(quote),
                    anchorStatus = AnchorStatus.VALID.name,
                    createdAtEpochMs = now,
                ),
            )
            userDao.linkNoteToAnchor(NoteAnchorCrossRef(noteId = id, anchorId = anchorId))
        }

        id
    }

    override suspend fun restoreNoteVersion(noteId: String, version: NoteVersionModel) {
        val current = getNoteById(noteId) ?: return
        saveNote(
            noteId = noteId,
            title = version.title,
            markdownBody = version.markdownBody,
            aiAssistedSummary = current.aiAssistedSummary,
            notebookId = current.notebookId,
            tags = current.tags.map { it.name },
            isPinned = current.isPinned,
            saveVersionSnapshot = true,
            changeOrigin = "USER",
        )
    }

    override suspend fun togglePin(noteId: String) = withContext(ioDispatcher) {
        val note = userDao.getNoteById(noteId) ?: return@withContext
        userDao.upsertNote(note.copy(isPinned = !note.isPinned, updatedAtEpochMs = System.currentTimeMillis()))
    }

    override suspend fun toggleArchive(noteId: String) = withContext(ioDispatcher) {
        val note = userDao.getNoteById(noteId) ?: return@withContext
        userDao.upsertNote(note.copy(isArchived = !note.isArchived, updatedAtEpochMs = System.currentTimeMillis()))
    }

    override suspend fun updateNoteColor(noteId: String, colorToken: String) = withContext(ioDispatcher) {
        val note = userDao.getNoteById(noteId) ?: return@withContext
        userDao.upsertNote(note.copy(colorToken = colorToken, updatedAtEpochMs = System.currentTimeMillis()))
    }

    override suspend fun toggleChecklistLine(noteId: String, lineIndex: Int) = withContext(ioDispatcher) {
        val note = userDao.getNoteById(noteId) ?: return@withContext
        val lines = note.markdownBody.split("\n").toMutableList()
        if (lineIndex !in lines.indices) return@withContext
        val line = lines[lineIndex]
        val uncheckedRegex = Regex("^(\\s*[-*]\\s+)\\[ \\](.*)$")
        val checkedRegex = Regex("^(\\s*[-*]\\s+)\\[[xX]\\](.*)$")
        val updated = when {
            uncheckedRegex.matches(line) -> uncheckedRegex.replace(line, "$1[x]$2")
            checkedRegex.matches(line) -> checkedRegex.replace(line, "$1[ ]$2")
            else -> return@withContext
        }
        lines[lineIndex] = updated
        userDao.upsertNote(
            note.copy(
                markdownBody = lines.joinToString("\n"),
                updatedAtEpochMs = System.currentTimeMillis(),
            ),
        )
    }

    override suspend fun duplicateNote(noteId: String): String? {
        val existing = getNoteById(noteId) ?: return null
        val copyTitle = if (existing.title.endsWith("(Copy)")) {
            existing.title
        } else {
            "${existing.title} (Copy)"
        }
        return saveNote(
            noteId = null,
            title = copyTitle,
            markdownBody = existing.markdownBody,
            aiAssistedSummary = existing.aiAssistedSummary,
            notebookId = existing.notebookId,
            tags = existing.tags.map { it.name },
            isPinned = false,
            saveVersionSnapshot = true,
            changeOrigin = "USER",
            colorToken = existing.colorToken,
        )
    }

    override suspend fun createQuickChecklistNote(): String =
        saveNote(
            noteId = null,
            title = "",
            markdownBody = "- [ ] ",
            isPinned = false,
            saveVersionSnapshot = false,
            changeOrigin = "USER",
            colorToken = "DEFAULT",
        )

    override suspend fun appendToNote(
        noteId: String,
        markdownToAppend: String,
        changeOrigin: String,
    ) {
        val existing = getNoteById(noteId) ?: return
        val combinedBody = buildString {
            append(existing.markdownBody.trimEnd())
            if (isNotEmpty()) append("\n\n---\n\n")
            append(markdownToAppend.trim())
        }
        saveNote(
            noteId = existing.id,
            title = existing.title,
            markdownBody = combinedBody,
            aiAssistedSummary = existing.aiAssistedSummary,
            notebookId = existing.notebookId,
            tags = existing.tags.map { it.name },
            isPinned = existing.isPinned,
            saveVersionSnapshot = true,
            changeOrigin = changeOrigin,
        )
    }

    override suspend fun moveToTrash(noteId: String) = withContext(ioDispatcher) {
        val note = userDao.getNoteById(noteId) ?: return@withContext
        userDao.upsertNote(note.copy(deletedAtEpochMs = System.currentTimeMillis()))
    }

    override suspend fun restoreFromTrash(noteId: String) = withContext(ioDispatcher) {
        val note = userDao.getNoteById(noteId) ?: return@withContext
        userDao.upsertNote(note.copy(deletedAtEpochMs = null, updatedAtEpochMs = System.currentTimeMillis()))
    }

    override suspend fun deletePermanently(noteId: String) = withContext(ioDispatcher) {
        userDao.deleteNotePermanently(noteId)
    }

    override suspend fun createNotebook(
        title: String,
        parentFolderId: String?,
        colorToken: String,
    ): String = withContext(ioDispatcher) {
        val id = "nb-${UUID.randomUUID()}"
        val now = System.currentTimeMillis()
        userDao.upsertNotebook(
            NotebookEntity(
                id = id,
                parentFolderId = parentFolderId,
                title = title.trim().ifBlank { "Study Notebook" },
                colorToken = colorToken,
                createdAtEpochMs = now,
                updatedAtEpochMs = now,
            ),
        )
        id
    }

    override suspend fun createCollection(
        title: String,
        description: String?,
        isSmart: Boolean,
        ruleJson: String?,
    ): String = withContext(ioDispatcher) {
        val id = "col-${UUID.randomUUID()}"
        userDao.upsertCollection(
            CollectionEntity(
                id = id,
                title = title.trim().ifBlank { "Study Collection" },
                description = description,
                ruleJson = ruleJson,
                isSmart = isSmart,
                createdAtEpochMs = System.currentTimeMillis(),
            ),
        )
        id
    }

    override suspend fun createHighlight(
        scriptureId: String,
        editionId: String,
        sectionId: String,
        passageUrn: String,
        targetField: String,
        fullText: String,
        startOffset: Int,
        endOffset: Int,
        contentChecksum: String,
        colorToken: String,
        style: HighlightStyle,
    ): String = withContext(ioDispatcher) {
        val safeStart = startOffset.coerceIn(0, fullText.length)
        val safeEnd = endOffset.coerceIn(safeStart, fullText.length)
        val quote = fullText.substring(safeStart, safeEnd)
        val prefix = fullText.substring((safeStart - 24).coerceAtLeast(0), safeStart)
        val suffix = fullText.substring(safeEnd, (safeEnd + 24).coerceAtMost(fullText.length))
        val now = System.currentTimeMillis()
        val anchorId = "anc-${UUID.randomUUID()}"
        userDao.insertAnchor(
            AnnotationAnchorEntity(
                id = anchorId,
                targetKind = AnnotationTargetKind.TEXT_RANGE.name,
                scriptureId = scriptureId,
                editionId = editionId,
                sectionId = sectionId,
                passageUrn = passageUrn,
                endPassageUrn = null,
                lineNumber = null,
                languageCode = "sa",
                scriptCode = "Deva",
                translationId = null,
                translatorId = null,
                commentaryId = null,
                targetField = targetField,
                startOffset = safeStart,
                endOffset = safeEnd,
                exactQuote = quote,
                prefixContext = prefix,
                suffixContext = suffix,
                contentVersion = "1.0.0",
                contentChecksum = contentChecksum,
                anchorStatus = AnchorStatus.VALID.name,
                createdAtEpochMs = now,
            ),
        )
        val highlightId = "hl-${UUID.randomUUID()}"
        userDao.insertHighlight(
            HighlightEntity(
                id = highlightId,
                anchorId = anchorId,
                colorToken = colorToken,
                style = style.name,
                createdAtEpochMs = now,
                updatedAtEpochMs = now,
            ),
        )
        highlightId
    }

    override suspend fun deleteHighlight(highlightId: String) = withContext(ioDispatcher) {
        userDao.deleteHighlightById(highlightId)
    }

    override suspend fun deleteBookmark(bookmarkId: String) = withContext(ioDispatcher) {
        userDao.deleteBookmarkById(bookmarkId)
    }

    override suspend fun reconcileAnchorsForUpdatedPassage(
        editionId: String,
        passageUrn: String,
        updatedText: String,
        updatedVersion: String,
        updatedChecksum: String,
    ): Int = withContext(ioDispatcher) {
        val anchors = userDao.getAnchorsForEdition(editionId).filter { it.passageUrn == passageUrn }
        anchors.forEach { anchor ->
            val result = AnchorReconciler.reconcile(
                existingStartOffset = anchor.startOffset,
                existingEndOffset = anchor.endOffset,
                exactQuote = anchor.exactQuote,
                prefixContext = anchor.prefixContext,
                suffixContext = anchor.suffixContext,
                existingChecksum = anchor.contentChecksum,
                updatedFullText = updatedText,
                updatedVersion = updatedVersion,
                updatedChecksum = updatedChecksum,
            )
            userDao.updateAnchorReconciliation(
                anchorId = anchor.id,
                startOffset = result.startOffset,
                endOffset = result.endOffset,
                contentVersion = result.contentVersion,
                contentChecksum = result.contentChecksum,
                status = result.status.name,
            )
        }
        anchors.size
    }

    override suspend fun exportPayload(): VedicBackupPayload = withContext(ioDispatcher) {
        val notebooks = userDao.observeActiveNotebooks().first()
        val notes = userDao.observeActiveNotes().first() +
            userDao.observeArchivedNotes().first() +
            userDao.observeTrashNotes().first()
        val tags = userDao.observeAllTags().first()
        val noteTags = userDao.observeAllNoteTagCrossRefs().first()
        val anchors = userDao.observeAllAnchors().first()
        val noteAnchors = userDao.observeAllNoteAnchors().first()
        val noteLinks = userDao.observeAllNoteLinks().first()
        val highlights = userDao.observeAllHighlights().first()
        val bookmarks = userDao.observeAllBookmarks().first()
        val collections = userDao.observeCollections().first()

        VedicBackupPayload(
            exportedAtEpochMs = System.currentTimeMillis(),
            notebooks = notebooks.map {
                BackupNotebook(it.id, it.parentFolderId, it.title, it.colorToken, it.isArchived, it.deletedAtEpochMs, it.createdAtEpochMs, it.updatedAtEpochMs)
            },
            notes = notes.map {
                BackupNote(it.id, it.notebookId, it.title, it.markdownBody, it.aiAssistedSummary, it.isPinned, it.isArchived, it.deletedAtEpochMs, it.createdAtEpochMs, it.updatedAtEpochMs, it.colorToken)
            },
            tags = tags.map { BackupTag(it.id, it.name, it.colorToken) },
            noteTags = noteTags.map { BackupNoteTag(it.noteId, it.tagId) },
            anchors = anchors.map {
                BackupAnchor(
                    it.id, it.targetKind, it.scriptureId, it.editionId, it.sectionId, it.passageUrn,
                    it.endPassageUrn, it.lineNumber, it.languageCode, it.scriptCode, it.translationId,
                    it.translatorId, it.commentaryId, it.targetField, it.startOffset, it.endOffset,
                    it.exactQuote, it.prefixContext, it.suffixContext, it.contentVersion,
                    it.contentChecksum, it.anchorStatus, it.createdAtEpochMs,
                )
            },
            noteAnchors = noteAnchors.map { BackupNoteAnchor(it.noteId, it.anchorId) },
            noteLinks = noteLinks.map { BackupNoteLink(it.sourceNoteId, it.targetNoteId) },
            highlights = highlights.map { BackupHighlight(it.id, it.anchorId, it.colorToken, it.style, it.createdAtEpochMs, it.updatedAtEpochMs) },
            bookmarks = bookmarks.map { BackupBookmark(it.id, it.anchorId, it.title, it.category, it.createdAtEpochMs) },
            collections = collections.map { BackupCollection(it.id, it.title, it.description, it.ruleJson, it.isSmart, it.createdAtEpochMs) },
        )
    }

    override suspend fun exportEncryptedBackup(passphrase: CharArray): ByteArray = withContext(ioDispatcher) {
        NotesBackupSerializer.encodeEncryptedBackup(exportPayload(), passphrase)
    }

    override suspend fun importPayload(payload: VedicBackupPayload) = withContext(ioDispatcher) {
        payload.notebooks.forEach {
            userDao.upsertNotebook(NotebookEntity(it.id, it.parentFolderId, it.title, it.colorToken, it.isArchived, it.deletedAtEpochMs, it.createdAtEpochMs, it.updatedAtEpochMs))
        }
        payload.tags.forEach {
            userDao.upsertTag(TagEntity(it.id, it.name, it.colorToken))
        }
        payload.anchors.forEach {
            userDao.insertAnchor(
                AnnotationAnchorEntity(
                    it.id, it.targetKind, it.scriptureId, it.editionId, it.sectionId, it.passageUrn,
                    it.endPassageUrn, it.lineNumber, it.languageCode, it.scriptCode, it.translationId,
                    it.translatorId, it.commentaryId, it.targetField, it.startOffset, it.endOffset,
                    it.exactQuote, it.prefixContext, it.suffixContext, it.contentVersion,
                    it.contentChecksum, it.anchorStatus, it.createdAtEpochMs,
                ),
            )
        }
        payload.notes.forEach {
            userDao.upsertNote(
                NoteEntity(
                    it.id, it.notebookId, it.title, it.markdownBody, it.aiAssistedSummary,
                    it.isPinned, it.isArchived, it.deletedAtEpochMs, it.createdAtEpochMs, it.updatedAtEpochMs,
                    it.colorToken,
                ),
            )
        }
        payload.noteTags.forEach { userDao.linkNoteToTag(NoteTagCrossRef(it.noteId, it.tagId)) }
        payload.noteAnchors.forEach { userDao.linkNoteToAnchor(NoteAnchorCrossRef(it.noteId, it.anchorId)) }
        payload.noteLinks.forEach { userDao.linkNotes(NoteLinkEntity(it.sourceNoteId, it.targetNoteId)) }
        payload.highlights.forEach { userDao.insertHighlight(HighlightEntity(it.id, it.anchorId, it.colorToken, it.style, it.createdAtEpochMs, it.updatedAtEpochMs)) }
        payload.bookmarks.forEach { userDao.insertBookmark(BookmarkEntity(it.id, it.anchorId, it.title, it.category, it.createdAtEpochMs)) }
        payload.collections.forEach { userDao.upsertCollection(CollectionEntity(it.id, it.title, it.description, it.ruleJson, it.isSmart, it.createdAtEpochMs)) }
    }

    override suspend fun verifyEncryptedBackup(
        encryptedBytes: ByteArray,
        passphrase: CharArray,
        sandboxRoot: File,
    ): BackupVerificationSummary = withContext(ioDispatcher) {
        val payload = NotesBackupSerializer.decodeEncryptedBackup(encryptedBytes, passphrase, sandboxRoot)
        NotesBackupSerializer.summarize(payload, isEncrypted = true)
    }

    override suspend fun importEncryptedBackup(
        encryptedBytes: ByteArray,
        passphrase: CharArray,
        sandboxRoot: File,
    ) {
        val payload = NotesBackupSerializer.decodeEncryptedBackup(encryptedBytes, passphrase, sandboxRoot)
        importPayload(payload)
    }

    private fun NoteEntity.toModel(bundle: NoteMetaBundle): NoteModel = NoteModel(
        id = id,
        notebookId = notebookId,
        title = title,
        markdownBody = markdownBody,
        aiAssistedSummary = aiAssistedSummary,
        isPinned = isPinned,
        isArchived = isArchived,
        deletedAtEpochMs = deletedAtEpochMs,
        createdAtEpochMs = createdAtEpochMs,
        updatedAtEpochMs = updatedAtEpochMs,
        tags = bundle.tagIdsByNote[id].orEmpty()
            .mapNotNull { bundle.tagsById[it] }
            .map { TagModel(it.id, it.name, it.colorToken) },
        linkedAnchors = bundle.anchorIdsByNote[id].orEmpty()
            .mapNotNull { bundle.anchorsById[it]?.toModel() },
        outgoingNoteIds = bundle.outgoingBySource[id].orEmpty(),
        incomingBacklinkNoteIds = bundle.incomingByTarget[id].orEmpty(),
        colorToken = colorToken,
    )

    private fun AnnotationAnchorEntity.toModel(): AnchorDetailModel = AnchorDetailModel(
        id = id,
        targetKind = runCatching { AnnotationTargetKind.valueOf(targetKind) }.getOrDefault(AnnotationTargetKind.VERSE),
        scriptureId = scriptureId,
        editionId = editionId,
        sectionId = sectionId,
        passageUrn = passageUrn,
        languageCode = languageCode,
        scriptCode = scriptCode,
        targetField = targetField,
        startOffset = startOffset,
        endOffset = endOffset,
        exactQuote = exactQuote,
        prefixContext = prefixContext,
        suffixContext = suffixContext,
        contentVersion = contentVersion,
        contentChecksum = contentChecksum,
        status = runCatching { AnchorStatus.valueOf(anchorStatus) }.getOrDefault(AnchorStatus.VALID),
        createdAtEpochMs = createdAtEpochMs,
    )

    private data class NoteMetaBundle(
        val tagsById: Map<String, TagEntity>,
        val tagIdsByNote: Map<String, List<String>>,
        val anchorsById: Map<String, AnnotationAnchorEntity>,
        val anchorIdsByNote: Map<String, List<String>>,
        val outgoingBySource: Map<String, List<String>>,
        val incomingByTarget: Map<String, List<String>>,
    )
}
