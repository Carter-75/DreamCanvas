package com.dreamcanvas.app.di

import android.content.Context
import androidx.room.Room
import com.dreamcanvas.app.data.local.DreamDao
import com.dreamcanvas.app.data.local.DreamDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDreamDatabase(@ApplicationContext context: Context): DreamDatabase {
        return Room.databaseBuilder(
            context,
            DreamDatabase::class.java,
            "dream_canvas_db"
        ).build()
    }

    @Provides
    fun provideDreamDao(database: DreamDatabase): DreamDao {
        return database.dreamDao()
    }
}
