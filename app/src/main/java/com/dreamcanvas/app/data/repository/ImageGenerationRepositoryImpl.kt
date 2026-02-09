package com.dreamcanvas.app.data.repository

import com.dreamcanvas.app.data.remote.BananaApi
import com.dreamcanvas.app.data.remote.BananaRequest
import com.dreamcanvas.app.data.remote.OpenAIApi
import com.dreamcanvas.app.data.remote.OpenAIImageRequest
import com.dreamcanvas.app.domain.model.AIProvider
import com.dreamcanvas.app.domain.repository.ImageGenerationRepository
import javax.inject.Inject

class ImageGenerationRepositoryImpl @Inject constructor(
    private val openAIApi: OpenAIApi,
    private val bananaApi: BananaApi
) : ImageGenerationRepository {

    override suspend fun generateImage(
        prompt: String,
        provider: AIProvider,
        apiKey: String
    ): Result<String> {
        return when (provider) {
            AIProvider.OPENAI -> generateOpenAI(prompt, apiKey)
            AIProvider.BANANA -> generateBanana(prompt, apiKey)
        }
    }

    private suspend fun generateOpenAI(prompt: String, apiKey: String): Result<String> {
        return try {
            val response = openAIApi.generateImage(
                apiKey = "Bearer $apiKey",
                request = OpenAIImageRequest(prompt = prompt)
            )
            val url = response.data.firstOrNull()?.url
            if (url != null) Result.success(url) else Result.failure(Exception("No image URL returned"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private suspend fun generateBanana(prompt: String, apiKey: String): Result<String> {
        // Mocking Banana implementation as modelKey is needed
        // Assuming user enters apiKey as "apiKey:modelKey" or we add a field for modelKey
        // For now, simplify or assume single model
        return try {
            val parts = apiKey.split(":")
            val key = parts.getOrElse(0) { "" }
            val model = parts.getOrElse(1) { "default-model" }
            
            val response = bananaApi.generateImage(
                request = BananaRequest(
                    apiKey = key,
                    modelKey = model,
                    modelInputs = mapOf("prompt" to prompt)
                )
            )
            // Banana response structure for images depends on model, assume standard base64 or url
             val outputs = response.modelOutputs?.firstOrNull()
             // Assuming output contains "image_base64" or "image_url"
             val imageUrl = outputs?.get("image_url") as? String
             if (imageUrl != null) Result.success(imageUrl) 
             else Result.failure(Exception("No image output from Banana"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
