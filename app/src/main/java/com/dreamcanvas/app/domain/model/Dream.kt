package com.dreamcanvas.app.domain.model

data class Dream(
    val id: String,
    val userId: String,
    val title: String,
    val description: String,
    val transcription: String?,
    val mood: List<String>,
    val createdAt: Long,
    val images: List<GeneratedImage> = emptyList()
)
