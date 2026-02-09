package com.dreamcanvas.app.data.remote

import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST

interface OpenAIApi {
    @POST("v1/images/generations")
    suspend fun generateImage(
        @Header("Authorization") apiKey: String,
        @Body request: OpenAIImageRequest
    ): OpenAIImageResponse
}

data class OpenAIImageRequest(
    val prompt: String,
    val model: String = "dall-e-3",
    val n: Int = 1,
    val size: String = "1024x1024",
    val response_format: String = "url"
)

data class OpenAIImageResponse(
    val created: Long,
    val data: List<OpenAIImageResult>
)

data class OpenAIImageResult(
    val url: String?,
    val revised_prompt: String?
)
