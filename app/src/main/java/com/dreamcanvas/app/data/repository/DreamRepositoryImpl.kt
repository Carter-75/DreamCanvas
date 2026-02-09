package com.dreamcanvas.app.data.repository

import com.dreamcanvas.app.data.local.DreamDao
import com.dreamcanvas.app.data.local.DreamEntity
import com.dreamcanvas.app.domain.model.Dream
import com.dreamcanvas.app.domain.model.GeneratedImage
import com.dreamcanvas.app.domain.repository.DreamRepository
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.gotrue.auth
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Columns
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.Serializable
import java.util.UUID
import javax.inject.Inject

class DreamRepositoryImpl @Inject constructor(
    private val dreamDao: DreamDao,
    private val supabase: SupabaseClient
) : DreamRepository {

    override fun getDreams(): Flow<List<Dream>> {
        return dreamDao.getAllDreams().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun getDream(id: String): Dream? {
        return dreamDao.getDreamById(id)?.toDomain()
    }

    override suspend fun createDream(
        title: String,
        description: String,
        transcription: String?,
        mood: List<String>
    ): Result<Dream> {
        val user = supabase.auth.currentUserOrNull() ?: return Result.failure(Exception("Not logged in"))
        
        val newDream = DreamEntity(
            userId = user.id,
            title = title,
            description = description,
            transcription = transcription,
            mood = mood.joinToString(","), // Simple CSV for now, could use JSON
            createdAt = System.currentTimeMillis()
        )

        try {
            dreamDao.insertDream(newDream)
            // Try to sync immediately
            safeSyncDream(newDream)
            return Result.success(newDream.toDomain())
        } catch (e: Exception) {
            return Result.failure(e)
        }
    }

    override suspend fun deleteDream(id: String): Result<Unit> {
        try {
            val entity = dreamDao.getDreamById(id) ?: return Result.failure(Exception("Dream not found"))
            dreamDao.deleteDream(entity)
            
            // Delete from Supabase
            try {
               supabase.from("dreams").delete {
                   filter {
                       eq("id", id)
                   }
               }
            } catch (e: Exception) {
                // Ignore network error for now, maybe mark as deleted locally
            }
            return Result.success(Unit)
        } catch (e: Exception) {
            return Result.failure(e)
        }
    }

    override suspend fun syncDreams() {
        // Simple sync: Push unsynced, then pulling is harder without specific timestamp tracking
        // For MVP: Pull all dreams for user
        val user = supabase.auth.currentUserOrNull() ?: return

        try {
            // Push unsynced
            val unsynced = dreamDao.getUnsyncedDreams()
            unsynced.forEach { safeSyncDream(it) }

            // Pull remote
            val remoteDreams = supabase.from("dreams").select(columns = Columns.ALL).decodeList<DreamDto>()
            remoteDreams.forEach { dto ->
                // Upsert to Room
                dreamDao.insertDream(dto.toEntity())
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private suspend fun safeSyncDream(dream: DreamEntity) {
        try {
            val dto = dream.toDto()
            supabase.from("dreams").insert(dto)
            dreamDao.insertDream(dream.copy(isSynced = true))
        } catch (e: Exception) {
            // Failed to sync, keep isSynced = false
        }
    }

    // Mappers
    private fun DreamEntity.toDomain() = Dream(
        id = id,
        userId = userId,
        title = title,
        description = description,
        transcription = transcription,
        mood = mood.split(",").filter { it.isNotEmpty() },
        createdAt = createdAt
    )
    
    // DTO for Supabase
    @Serializable
    data class DreamDto(
        val id: String,
        val user_id: String,
        val title: String,
        val description: String,
        val transcription: String?,
        val mood: String,
        val created_at: String? = null // Timestamptz handled as string or ignored on insert
    )

    private fun DreamEntity.toDto() = DreamDto(
        id = id,
        user_id = userId,
        title = title,
        description = description,
        transcription = transcription,
        mood = mood
    )

    private fun DreamDto.toEntity() = DreamEntity(
        id = id,
        userId = user_id,
        title = title,
        description = description,
        transcription = transcription,
        mood = mood,
        createdAt = System.currentTimeMillis(), // Approximate if not parsing 'created_at' perfectly
        isSynced = true
    )
}
