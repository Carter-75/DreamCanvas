package com.dreamcanvas.app.domain.repository

import com.dreamcanvas.app.domain.model.Dream
import kotlinx.coroutines.flow.Flow

interface DreamRepository {
    fun getDreams(): Flow<List<Dream>>
    suspend fun getDream(id: String): Dream?
    suspend fun createDream(title: String, description: String, transcription: String?, mood: List<String>): Result<Dream>
    suspend fun deleteDream(id: String): Result<Unit>
    suspend fun saveGeneratedImage(dreamId: String, prompt: String, localUri: String): Result<com.dreamcanvas.app.domain.model.GeneratedImage>
    suspend fun syncDreams()
}
