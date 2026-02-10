package com.dreamcanvas.app.domain.repository

import com.dreamcanvas.app.domain.model.AIProvider

interface ImageGenerationRepository {
    suspend fun generateImage(
        prompt: String,
        provider: AIProvider,
        apiKey: String
    ): Result<String> // Returns URL

    suspend fun refinePrompt(
        originalPrompt: String,
        provider: AIProvider,
        apiKey: String
    ): Result<String>
}
