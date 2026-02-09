package com.dreamcanvas.app.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_settings")
data class UserSettingsEntity(
    @PrimaryKey val userId: String,
    val aiProvider: String, // "OPENAI" or "BANANA"
    val encryptedApiKey: String?, // Encrypted locally
    val isPremium: Boolean = false,
    val freeGenerationsUsed: Int = 0,
    val lastResetDate: Long = 0
)
