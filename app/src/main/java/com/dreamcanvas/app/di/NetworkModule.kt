package com.dreamcanvas.app.di

import com.dreamcanvas.app.data.remote.BananaApi
import com.dreamcanvas.app.data.remote.OpenAIApi
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import javax.inject.Named
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Provides
    @Singleton
    @Named("OpenAI")
    fun provideOpenAIRetrofit(): Retrofit {
        return Retrofit.Builder()
            .baseUrl("https://api.openai.com/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    @Provides
    @Singleton
    fun provideOpenAIApi(@Named("OpenAI") retrofit: Retrofit): OpenAIApi {
        return retrofit.create(OpenAIApi::class.java)
    }

    @Provides
    @Singleton
    @Named("Banana")
    fun provideBananaRetrofit(): Retrofit {
        return Retrofit.Builder()
            .baseUrl("https://api.banana.dev/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    @Provides
    @Singleton
    fun provideBananaApi(@Named("Banana") retrofit: Retrofit): BananaApi {
        return retrofit.create(BananaApi::class.java)
    }
}
