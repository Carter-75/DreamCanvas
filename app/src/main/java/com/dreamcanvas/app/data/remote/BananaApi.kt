package com.dreamcanvas.app.data.remote

import retrofit2.http.Body
import retrofit2.http.POST

interface BananaApi {
    @POST("/") // Base URL will be specific to the model or specific endpoint
    suspend fun generateImage(
        @Body request: BananaRequest
    ): BananaResponse
}

data class BananaRequest(
    val apiKey: String,
    val modelKey: String,
    val modelInputs: Map<String, Any>
)

data class BananaResponse(
    val id: String,
    val message: String,
    val created: Long,
    val apiVersion: String,
    val modelOutputs: List<Map<String, Any>>?
)
