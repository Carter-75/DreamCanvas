package com.dreamcanvas.app.di

import com.dreamcanvas.app.data.repository.SupabaseAuthRepository
import com.dreamcanvas.app.domain.repository.AuthRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindAuthRepository(
        impl: SupabaseAuthRepository
    ): AuthRepository

    @Binds
    @Singleton
    abstract fun bindDreamRepository(
        impl: com.dreamcanvas.app.data.repository.DreamRepositoryImpl
    ): com.dreamcanvas.app.domain.repository.DreamRepository

    @Binds
    @Singleton
    abstract fun bindUserSettingsRepository(
        impl: com.dreamcanvas.app.data.repository.UserSettingsRepositoryImpl
    ): com.dreamcanvas.app.domain.repository.UserSettingsRepository

    @Binds
    @Singleton
    abstract fun bindImageGenerationRepository(
        impl: com.dreamcanvas.app.data.repository.ImageGenerationRepositoryImpl
    ): com.dreamcanvas.app.domain.repository.ImageGenerationRepository
}
