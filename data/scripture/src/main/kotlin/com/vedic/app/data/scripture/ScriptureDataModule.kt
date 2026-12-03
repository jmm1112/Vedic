package com.vedic.app.data.scripture

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class ScriptureDataModule {

    @Binds
    @Singleton
    abstract fun bindScriptureRepository(
        impl: OfflineScriptureRepository,
    ): ScriptureRepository
}
