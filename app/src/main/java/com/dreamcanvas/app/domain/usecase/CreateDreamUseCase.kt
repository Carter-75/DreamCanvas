package com.dreamcanvas.app.domain.usecase

import com.dreamcanvas.app.domain.model.Dream
import com.dreamcanvas.app.domain.repository.DreamRepository
import javax.inject.Inject

class CreateDreamUseCase @Inject constructor(
    private val dreamRepository: DreamRepository
) {
    suspend operator fun invoke(
        title: String,
        description: String,
        transcription: String? = null,
        mood: List<String> = emptyList()
    ): Result<Dream> {
        if (title.isBlank()) {
            return Result.failure(Exception("Title cannot be empty"))
        }
        if (description.isBlank() && transcription.isNullOrBlank()) {
            return Result.failure(Exception("Description cannot be empty"))
        }

        return dreamRepository.createDream(title, description, transcription, mood)
    }
}
