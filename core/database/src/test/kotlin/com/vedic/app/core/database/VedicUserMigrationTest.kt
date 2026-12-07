package com.vedic.app.core.database

import android.content.Context
import androidx.room.Room
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.sqlite.db.SupportSQLiteOpenHelper
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.common.truth.Truth.assertThat
import com.vedic.app.core.database.user.AiConversationEntity
import com.vedic.app.core.database.user.AiMessageEntity
import com.vedic.app.core.database.user.AiProviderEntity
import com.vedic.app.core.database.user.CollectionEntity
import com.vedic.app.core.database.user.LocalAiModelEntity
import com.vedic.app.core.database.user.NoteVersionEntity
import com.vedic.app.core.database.user.TagEntity
import java.io.File
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.json.JSONObject
import org.junit.After
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class VedicUserMigrationTest {

    private val dbName = "migration_user_v1_v2_test.db"

    @After
    fun cleanup() {
        ApplicationProvider.getApplicationContext<Context>().deleteDatabase(dbName)
    }

    @Test
    fun migrate1To2PreservesPreExistingUserNotesAndValidatesV2SchemaInRoom() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        context.deleteDatabase(dbName)

        // Build genuine v1 database straight from committed Room 1.json schema export
        val v1SchemaText = readSchemaV1Json(context)
        createV1Database(context, dbName, v1SchemaText)

        // Open via production Room.databaseBuilder + VedicUserMigrations 1->2->3->4
        val migratedDb = Room.databaseBuilder(
            context,
            VedicUserDatabase::class.java,
            dbName,
        )
            .addMigrations(
                VedicUserMigrations.MIGRATION_1_2,
                VedicUserMigrations.MIGRATION_2_3,
                VedicUserMigrations.MIGRATION_3_4,
            )
            .allowMainThreadQueries()
            .build()

        try {
            val dao = migratedDb.userKnowledgeDao()
            // Room schema validator runs on first query
            val notes = dao.observeActiveNotes().first()
            assertThat(notes).hasSize(1)
            assertThat(notes.single().id).isEqualTo("n-v1")
            assertThat(notes.single().title).isEqualTo("Pre-upgrade Reflection")
            assertThat(notes.single().aiAssistedSummary).isNull()
            assertThat(notes.single().colorToken).isEqualTo("DEFAULT")

            // Verify new v2 & v3 tables work cleanly on migrated database
            dao.upsertTag(TagEntity(id = "t1", name = "karma", colorToken = "saffron"))
            dao.upsertCollection(CollectionEntity("c1", "Core Gita", null, null, false, 2_000L))
            dao.insertNoteVersion(
                NoteVersionEntity("v1", "n-v1", "Pre-upgrade Reflection", "BG 2.47 teaches equanimity.", 2_000L, "USER"),
            )
            dao.upsertAiConversation(
                AiConversationEntity(
                    id = "conv-1",
                    title = "Karma Yoga Study",
                    folderName = "Bhagavad Gita",
                    parentConversationId = null,
                    branchedFromMessageId = null,
                    aiMode = "GENERAL_ASK",
                    providerId = "ollama-local",
                    modelId = "gemma3",
                    createdAtEpochMs = 2_000L,
                    updatedAtEpochMs = 2_000L,
                ),
            )
            dao.upsertAiMessage(
                AiMessageEntity(
                    id = "msg-1",
                    conversationId = "conv-1",
                    role = "ASSISTANT",
                    content = "Grounded answer citing Bhagavad Gita 2.47.",
                    verifiedCitationsJson = "[\"vedic:bg:2.47\"]",
                    retrievedUrnsJson = "[\"vedic:bg:2.47\"]",
                    isAiGenerated = true,
                    createdAtEpochMs = 2_001L,
                ),
            )
            dao.upsertAiProvider(
                AiProviderEntity(
                    id = "ollama-local",
                    kind = "OLLAMA",
                    displayName = "Ollama LAN",
                    baseUrl = "http://127.0.0.1:11434",
                    defaultModel = "gemma3",
                    isLocal = true,
                    isActive = true,
                ),
            )
            dao.upsertLocalAiModel(
                LocalAiModelEntity(
                    id = "litert-gemma",
                    displayName = "Gemma 3 1B",
                    filePath = "/data/local/gemma.litertlm",
                    sha256 = "abc123",
                    sizeBytes = 500_000_000L,
                    preferredBackend = "CPU",
                    minRamGb = 4,
                    isReady = true,
                    addedAtEpochMs = 2_000L,
                ),
            )
            assertThat(dao.observeAllTags().first().map { it.name }).containsExactly("karma")
            assertThat(dao.observeCollections().first().map { it.title }).containsExactly("Core Gita")
            assertThat(dao.observeNoteVersions("n-v1").first()).hasSize(1)
            assertThat(dao.observeAiConversations().first()).hasSize(1)
            assertThat(dao.observeAiMessages("conv-1").first()).hasSize(1)
            assertThat(dao.observeAiProviders().first()).hasSize(1)
            assertThat(dao.observeLocalAiModels().first()).hasSize(1)
        } finally {
            migratedDb.close()
        }
    }

    private fun readSchemaV1Json(context: Context): String {
        val schemaRel = "com.vedic.app.core.database.VedicUserDatabase/1.json"
        return runCatching {
            context.assets.open(schemaRel).bufferedReader().use { it.readText() }
        }.getOrElse {
            File("schemas/$schemaRel").takeIf { it.exists() }?.readText()
                ?: File("core/database/schemas/$schemaRel").readText()
        }
    }

    private fun createV1Database(context: Context, name: String, schemaJson: String) {
        val root = JSONObject(schemaJson).getJSONObject("database")
        val entities = root.getJSONArray("entities")
        val setupQueries = root.getJSONArray("setupQueries")

        val helper = FrameworkSQLiteOpenHelperFactory().create(
            SupportSQLiteOpenHelper.Configuration.builder(context)
                .name(name)
                .callback(
                    object : SupportSQLiteOpenHelper.Callback(1) {
                        override fun onCreate(db: SupportSQLiteDatabase) {
                            for (i in 0 until entities.length()) {
                                val entity = entities.getJSONObject(i)
                                val tableName = entity.getString("tableName")
                                db.execSQL(entity.getString("createSql").replace("\${TABLE_NAME}", tableName))
                                val indices = entity.optJSONArray("indices")
                                if (indices != null) {
                                    for (j in 0 until indices.length()) {
                                        db.execSQL(
                                            indices.getJSONObject(j)
                                                .getString("createSql")
                                                .replace("\${TABLE_NAME}", tableName),
                                        )
                                    }
                                }
                                val triggers = entity.optJSONArray("contentSyncTriggers")
                                if (triggers != null) {
                                    for (j in 0 until triggers.length()) {
                                        db.execSQL(triggers.getString(j))
                                    }
                                }
                            }
                            for (k in 0 until setupQueries.length()) {
                                db.execSQL(setupQueries.getString(k))
                            }
                            db.execSQL(
                                """
                                INSERT INTO notes (id, notebook_id, title, markdown_body, is_pinned, is_archived, deleted_at_epoch_ms, created_at_epoch_ms, updated_at_epoch_ms)
                                VALUES ('n-v1', NULL, 'Pre-upgrade Reflection', 'BG 2.47 teaches equanimity.', 1, 0, NULL, 1000, 1000)
                                """.trimIndent(),
                            )
                        }

                        override fun onUpgrade(db: SupportSQLiteDatabase, oldVersion: Int, newVersion: Int) = Unit
                    },
                )
                .build(),
        )
        helper.writableDatabase.use { db ->
            assertThat(db.version).isEqualTo(1)
        }
        helper.close()
    }
}
