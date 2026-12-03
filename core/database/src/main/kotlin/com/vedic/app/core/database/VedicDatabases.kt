package com.vedic.app.core.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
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
import com.vedic.app.core.database.user.HighlightEntity
import com.vedic.app.core.database.user.NoteAnchorCrossRef
import com.vedic.app.core.database.user.NoteEntity
import com.vedic.app.core.database.user.NoteFtsEntity
import com.vedic.app.core.database.user.NoteLinkEntity
import com.vedic.app.core.database.user.NotebookEntity
import com.vedic.app.core.database.user.ReadingProgressEntity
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
    ],
    version = 1,
    exportSchema = true,
)
abstract class VedicUserDatabase : RoomDatabase() {
    abstract fun userKnowledgeDao(): UserKnowledgeDao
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
        ).build()

    @Provides
    fun provideCorpusDao(db: VedicCorpusDatabase): CorpusDao = db.corpusDao()

    @Provides
    fun provideUserKnowledgeDao(db: VedicUserDatabase): UserKnowledgeDao = db.userKnowledgeDao()
}
