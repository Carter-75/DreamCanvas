package com.dreamcanvas.app.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(tableName = "generated_images")
data class GeneratedImageEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val dreamId: String,
    val storagePath: String, // Supabase storage path
    val publicUrl: String?,   // Cached public URL
    val localUri: String?,    // Path to local file if cached
    val prompt: String,
    val createdAt: Long
)
