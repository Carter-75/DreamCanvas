package com.dreamcanvas.app.domain.model

data class GeneratedImage(
    val id: String,
    val dreamId: String,
    val storagePath: String,
    val publicUrl: String?,
    val localUri: String?,
    val prompt: String,
    val createdAt: Long
)
