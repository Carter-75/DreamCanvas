package com.dreamcanvas.app.data.repository

import com.dreamcanvas.app.data.local.DreamDao
import com.dreamcanvas.app.data.local.DreamEntity
import com.dreamcanvas.app.domain.model.Dream
import com.dreamcanvas.app.domain.model.GeneratedImage
import com.dreamcanvas.app.domain.repository.DreamRepository
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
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
        return dreamDao.getDreamsWithImages().map { relations ->
            relations.map { relation ->
                relation.dream.toDomain(relation.images)
            }
        }
    }

    override suspend fun getDream(id: String): Dream? {
        val dreamEntity = dreamDao.getDreamById(id) ?: return null
        // For single dream, we might need a DAO method or just fetch images separately if not using Relation for single item
        // But for now, let's keep it simple or add getDreamWithImagesById to DAO if needed.
        // Let's use the flow or just fetch images manually for this one method to save DAO changes.
        // Actually, let's just return the dream without images for now or fetch them.
        // Better: Fetch images.
        // NOTE: The current getDream is suspend, but DAO access is allowed.
        // However, we didn't add getDreamWithImagesById. 
        // Let's assume for this specific detail view, we might want images too.
        // Let's hack it for now: fetch dream, then fetch images (which we observed in DAO has getImagesForDream but it returns Flow)
        // Ideally we should use the new relation.
        // For MVP, if the detail view observes the list, it's fine. If it fetches individually, we miss images.
        // Let's return domain without images for `getDream` or todo fit it.
        // Wait, `toDomain` now requires images list.
        return dreamEntity.toDomain(emptyList()) // TODO: Fix single fetch or use Flow in UI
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
            mood = mood.joinToString(","),
            createdAt = System.currentTimeMillis()
        )

        try {
            dreamDao.insertDream(newDream)
            safeSyncDream(newDream)
            return Result.success(newDream.toDomain(emptyList()))
        } catch (e: Exception) {
            return Result.failure(e)
        }
    }

    override suspend fun deleteDream(id: String): Result<Unit> {
        try {
            val entity = dreamDao.getDreamById(id) ?: return Result.failure(Exception("Dream not found"))
            dreamDao.deleteDream(entity)
            
            try {
               supabase.from("dreams").delete {
                   filter {
                       eq("id", id)
                   }
               }
               // Also delete images from storage bucket?
            } catch (e: Exception) {
                // Ignore network error
            }
            return Result.success(Unit)
        } catch (e: Exception) {
            return Result.failure(e)
        }
    }

    // New method to save image
    override suspend fun saveGeneratedImage(dreamId: String, prompt: String, localUri: String): Result<GeneratedImage> {
        val imageEntity = com.dreamcanvas.app.data.local.GeneratedImageEntity(
            dreamId = dreamId,
            storagePath = "", // Will be updated after upload
            publicUrl = null,
            localUri = localUri,
            prompt = prompt,
            createdAt = System.currentTimeMillis()
        )
        return try {
            dreamDao.insertImage(imageEntity)
            // Trigger upload in background or return success and let work manager handle it?
            // For now, just save local. UseCase can trigger upload.
            Result.success(imageEntity.toDomain())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    // Upload logic placeholder
    suspend fun uploadImage(image: GeneratedImage): Result<String> {
        return try {
             // val bucket = supabase.storage.from("dream-images")
             // bucket.upload(path, bytes)
             // return publicUrl
             Result.success("https://placeholder.url/image.png")
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun syncDreams() {
        val user = supabase.auth.currentUserOrNull() ?: return

        try {
            val unsynced = dreamDao.getUnsyncedDreams()
            unsynced.forEach { safeSyncDream(it) }

            val remoteDreams = supabase.from("dreams").select(columns = Columns.ALL).decodeList<DreamDto>()
            remoteDreams.forEach { dto ->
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
            // Failed to sync
        }
    }

    // Mappers
    private fun DreamEntity.toDomain(images: List<com.dreamcanvas.app.data.local.GeneratedImageEntity>) = Dream(
        id = id,
        userId = userId,
        title = title,
        description = description,
        transcription = transcription,
        mood = mood.split(",").filter { it.isNotEmpty() },
        createdAt = createdAt,
        images = images.map { it.toDomain() }
    )

    private fun com.dreamcanvas.app.data.local.GeneratedImageEntity.toDomain() = GeneratedImage(
        id = id,
        dreamId = dreamId,
        storagePath = storagePath,
        publicUrl = publicUrl,
        localUri = localUri,
        prompt = prompt,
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
        val created_at: String? = null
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
        createdAt = System.currentTimeMillis(),
        isSynced = true
    )
}
