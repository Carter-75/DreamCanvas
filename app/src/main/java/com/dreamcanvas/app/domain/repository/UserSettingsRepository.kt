package com.dreamcanvas.app.domain.repository

import com.dreamcanvas.app.domain.model.AIProvider
import com.dreamcanvas.app.domain.model.UserSettings
import kotlinx.coroutines.flow.Flow

interface UserSettingsRepository {
    suspend fun getUserSettings(userId: String): UserSettings?
    suspend fun updateAIProvider(userId: String, provider: AIProvider)
    suspend fun updateApiKey(userId: String, apiKey: String)
    suspend fun decrementFreeGenerations(userId: String)
    suspend fun setPremiumStatus(userId: String, isPremium: Boolean)
    suspend fun getApiKey(userId: String): String?
}
