package com.vedic.app.core.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.vedic.app.core.database.corpus.CommentaryEntity
import com.vedic.app.core.database.corpus.ContentLicenseEntity
import com.vedic.app.core.database.corpus.ContentSourceEntity
import com.vedic.app.core.database.corpus.CorpusDao
import com.vedic.app.core.database.corpus.CrossReferenceEntity
import com.vedic.app.core.database.corpus.EditionEntity
import com.vedic.app.core.database.corpus.ExplanationEntity
import com.vedic.app.core.database.corpus.ScriptureEntity
import com.vedic.app.core.database.corpus.SectionEntity
import com.vedic.app.core.database.corpus.TranslationEntity
import com.vedic.app.core.database.corpus.VerseEntity
import com.vedic.app.core.database.corpus.VerseFtsEntity
import com.vedic.app.core.database.user.AnnotationAnchorEntity
import com.vedic.app.core.database.user.BookmarkEntity
import com.vedic.app.core.database.user.CollectionEntity
import com.vedic.app.core.database.user.HighlightEntity
import com.vedic.app.core.database.user.NoteAnchorCrossRef
import com.vedic.app.core.database.user.NoteEntity
import com.vedic.app.core.database.user.NoteFtsEntity
import com.vedic.app.core.database.user.NoteLinkEntity
import com.vedic.app.core.database.user.NoteTagCrossRef
import com.vedic.app.core.database.user.NoteVersionEntity
import com.vedic.app.core.database.user.NotebookEntity
import com.vedic.app.core.database.user.ReadingProgressEntity
import com.vedic.app.core.database.user.TagEntity
import com.vedic.app.core.database.user.UserKnowledgeDao
import com.vedic.app.core.database.user.VerseReadEventEntity
import com.vedic.app.core.database.user.VocabularyEntity
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Database(
    entities = [
        ContentLicenseEntity::class,
        ContentSourceEntity::class,
        ScriptureEntity::class,
        EditionEntity::class,
        SectionEntity::class,
        VerseEntity::class,
        VerseFtsEntity::class,
        TranslationEntity::class,
        CommentaryEntity::class,
        ExplanationEntity::class,
        CrossReferenceEntity::class,
    ],
    version = 1,
    exportSchema = true,
)
abstract class VedicCorpusDatabase : RoomDatabase() {
    abstract fun corpusDao(): CorpusDao
}

@Database(
    entities = [
        ReadingProgressEntity::class,
        VerseReadEventEntity::class,
        AnnotationAnchorEntity::class,
        BookmarkEntity::class,
        HighlightEntity::class,
        NotebookEntity::class,
        NoteEntity::class,
        NoteFtsEntity::class,
        NoteAnchorCrossRef::class,
        NoteLinkEntity::class,
        VocabularyEntity::class,
        TagEntity::class,
        NoteTagCrossRef::class,
        CollectionEntity::class,
        NoteVersionEntity::class,
    ],
    version = 2,
    exportSchema = true,
)
abstract class VedicUserDatabase : RoomDatabase() {
    abstract fun userKnowledgeDao(): UserKnowledgeDao
}

object VedicUserMigrations {
    val MIGRATION_1_2: Migration = object : Migration(1, 2) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("ALTER TABLE `notes` ADD COLUMN `ai_assisted_summary` TEXT")
            db.execSQL(
                "CREATE TABLE IF NOT EXISTS `tags` (`id` TEXT NOT NULL, `name` TEXT NOT NULL, `color_token` TEXT NOT NULL, PRIMARY KEY(`id`))",
            )
            db.execSQL(
                "CREATE UNIQUE INDEX IF NOT EXISTS `index_tags_name` ON `tags` (`name`)",
            )
            db.execSQL(
                "CREATE TABLE IF NOT EXISTS `note_tags` (`note_id` TEXT NOT NULL, `tag_id` TEXT NOT NULL, PRIMARY KEY(`note_id`, `tag_id`), FOREIGN KEY(`note_id`) REFERENCES `notes`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE , FOREIGN KEY(`tag_id`) REFERENCES `tags`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )",
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_note_tags_tag_id` ON `note_tags` (`tag_id`)",
            )
            db.execSQL(
                "CREATE TABLE IF NOT EXISTS `collections` (`id` TEXT NOT NULL, `title` TEXT NOT NULL, `description` TEXT, `rule_json` TEXT, `is_smart` INTEGER NOT NULL, `created_at_epoch_ms` INTEGER NOT NULL, PRIMARY KEY(`id`))",
            )
            db.execSQL(
                "CREATE TABLE IF NOT EXISTS `note_versions` (`id` TEXT NOT NULL, `note_id` TEXT NOT NULL, `title` TEXT NOT NULL, `markdown_body` TEXT NOT NULL, `saved_at_epoch_ms` INTEGER NOT NULL, `change_origin` TEXT NOT NULL, PRIMARY KEY(`id`), FOREIGN KEY(`note_id`) REFERENCES `notes`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )",
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_note_versions_note_id_saved_at_epoch_ms` ON `note_versions` (`note_id`, `saved_at_epoch_ms`)",
            )
        }
    }
}

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideCorpusDatabase(
        @ApplicationContext context: Context,
    ): VedicCorpusDatabase =
        Room.databaseBuilder(
            context,
            VedicCorpusDatabase::class.java,
            "vedic_corpus.db",
        )
            .createFromAsset("vedic_corpus.db")
            .build()

    @Provides
    @Singleton
    fun provideUserDatabase(
        @ApplicationContext context: Context,
    ): VedicUserDatabase =
        Room.databaseBuilder(
            context,
            VedicUserDatabase::class.java,
            "vedic_user.db",
        )
            .addMigrations(VedicUserMigrations.MIGRATION_1_2)
            .build()

    @Provides
    fun provideCorpusDao(db: VedicCorpusDatabase): CorpusDao = db.corpusDao()

    @Provides
    fun provideUserKnowledgeDao(db: VedicUserDatabase): UserKnowledgeDao = db.userKnowledgeDao()
}
