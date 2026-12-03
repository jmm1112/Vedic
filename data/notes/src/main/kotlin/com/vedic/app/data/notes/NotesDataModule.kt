package com.vedic.app.data.notes

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class NotesDataModule {

    @Binds
    @Singleton
    abstract fun bindNotesRepository(
        impl: OfflineNotesRepository,
    ): NotesRepository
}
