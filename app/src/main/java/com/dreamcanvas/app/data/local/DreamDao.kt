package com.dreamcanvas.app.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface DreamDao {
    @Query("SELECT * FROM dreams ORDER BY createdAt DESC")
    fun getAllDreams(): Flow<List<DreamEntity>>

    @Transaction
    @Query("SELECT * FROM dreams ORDER BY createdAt DESC")
    fun getDreamsWithImages(): Flow<List<DreamWithImages>>

    @Query("SELECT * FROM dreams WHERE id = :id")
    suspend fun getDreamById(id: String): DreamEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDream(dream: DreamEntity)

    @Delete
    suspend fun deleteDream(dream: DreamEntity)

    @Query("SELECT * FROM dreams WHERE isSynced = 0")
    suspend fun getUnsyncedDreams(): List<DreamEntity>
    
    // Images
    @Query("SELECT * FROM generated_images WHERE dreamId = :dreamId")
    fun getImagesForDream(dreamId: String): Flow<List<GeneratedImageEntity>>

    @Query("SELECT * FROM generated_images ORDER BY createdAt DESC")
    fun getAllImages(): Flow<List<GeneratedImageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertImage(image: GeneratedImageEntity)
    
    // Settings
    @Query("SELECT * FROM user_settings WHERE userId = :userId")
    suspend fun getUserSettings(userId: String): UserSettingsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveUserSettings(settings: UserSettingsEntity)
}
