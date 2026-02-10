package com.dreamcanvas.app.data.repository

import com.dreamcanvas.app.data.remote.OpenAIApi
import com.dreamcanvas.app.data.remote.OpenAIImageRequest
import com.dreamcanvas.app.domain.model.AIProvider
import com.dreamcanvas.app.domain.repository.ImageGenerationRepository
import javax.inject.Inject

class ImageGenerationRepositoryImpl @Inject constructor(
    private val openAIApi: OpenAIApi,
    private val googleGeminiApi: com.dreamcanvas.app.data.remote.GoogleGeminiApi
) : ImageGenerationRepository {

    override suspend fun generateImage(
        prompt: String,
        provider: AIProvider,
        apiKey: String
    ): Result<String> {
        return when (provider) {
            AIProvider.OPENAI -> generateOpenAI(prompt, apiKey)
            AIProvider.GOOGLE -> generateGoogle(prompt, apiKey)
        }
    }

    override suspend fun refinePrompt(
        originalPrompt: String,
        provider: AIProvider,
        apiKey: String
    ): Result<String> {
        val systemInstruction = "Rewrite the following dream description into a detailed, artistic image generation prompt. Focus on visual details, lighting, and style. Description: "
        
        return when (provider) {
            AIProvider.OPENAI -> try {
                val response = openAIApi.generateCompletion(
                    apiKey = "Bearer $apiKey",
                    request = com.dreamcanvas.app.data.remote.OpenAIChatRequest(
                        messages = listOf(
                            com.dreamcanvas.app.data.remote.OpenAIMessage("system", "You are a creative assistant helping to visualize dreams."),
                            com.dreamcanvas.app.data.remote.OpenAIMessage("user", systemInstruction + originalPrompt)
                        )
                    )
                )
                val refined = response.choices.firstOrNull()?.message?.content
                if (refined != null) Result.success(refined) else Result.failure(Exception("Empty response from OpenAI"))
            } catch (e: Exception) {
                Result.failure(e)
            }
            
            AIProvider.GOOGLE -> try {
                val response = googleGeminiApi.generateContent(
                    apiKey = apiKey,
                    request = com.dreamcanvas.app.data.remote.GeminiRequest(
                        contents = listOf(
                            com.dreamcanvas.app.data.remote.GeminiContent(
                                parts = listOf(com.dreamcanvas.app.data.remote.GeminiPart(text = systemInstruction + originalPrompt))
                            )
                        )
                    )
                )
                val refined = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                if (refined != null) Result.success(refined) else Result.failure(Exception("Empty response from Google"))
            } catch (e: Exception) {
                Result.failure(e)
            }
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

    private suspend fun generateGoogle(prompt: String, apiKey: String): Result<String> {
        // Placeholder for Google Imagen via Gemini API (Nano Banana)
        // Since standard Gemini Pro doesn't return image URLs directly via text prompt yet in this library version without specific setup,
        // we will implement a placeholder or assume a specific endpoint if available.
        // For now, returning a failure explanation or a mock if testing.
        return Result.failure(Exception("Google Image Generation (Imagen) requires specific API access which is not yet fully configured in this library."))
    }
}
