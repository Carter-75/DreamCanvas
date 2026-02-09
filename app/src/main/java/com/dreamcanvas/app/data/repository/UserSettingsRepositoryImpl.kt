package com.dreamcanvas.app.data.repository

import com.dreamcanvas.app.data.local.DreamDao
import com.dreamcanvas.app.data.local.UserSettingsEntity
import com.dreamcanvas.app.domain.model.AIProvider
import com.dreamcanvas.app.domain.model.UserSettings
import com.dreamcanvas.app.domain.repository.UserSettingsRepository
import javax.inject.Inject

class UserSettingsRepositoryImpl @Inject constructor(
    private val dreamDao: DreamDao
    // TODO: Inject EncryptionManager for api key
) : UserSettingsRepository {

    override suspend fun getUserSettings(userId: String): UserSettings? {
        return dreamDao.getUserSettings(userId)?.toDomain()
    }

    override suspend fun updateAIProvider(userId: String, provider: AIProvider) {
        val current = dreamDao.getUserSettings(userId) ?: UserSettingsEntity(userId, provider.name, null)
        dreamDao.saveUserSettings(current.copy(aiProvider = provider.name))
        // TODO: Sync to Supabase
    }

    override suspend fun updateApiKey(userId: String, apiKey: String) {
        // TODO: Encrypt apiKey
        val encrypted = apiKey // Placeholder for encryption
        val current = dreamDao.getUserSettings(userId) ?: UserSettingsEntity(userId, "OPENAI", null)
        dreamDao.saveUserSettings(current.copy(encryptedApiKey = encrypted))
    }

    override suspend fun decrementFreeGenerations(userId: String) {
        val current = dreamDao.getUserSettings(userId) ?: return
        dreamDao.saveUserSettings(current.copy(freeGenerationsUsed = current.freeGenerationsUsed + 1))
    }

    override suspend fun setPremiumStatus(userId: String, isPremium: Boolean) {
        val current = dreamDao.getUserSettings(userId) ?: UserSettingsEntity(userId, "OPENAI", null)
        dreamDao.saveUserSettings(current.copy(isPremium = isPremium))
    }

    override suspend fun getApiKey(userId: String): String? {
        val entity = dreamDao.getUserSettings(userId)
        // TODO: Decrypt
        return entity?.encryptedApiKey
    }

    private fun UserSettingsEntity.toDomain() = UserSettings(
        userId = userId,
        aiProvider = AIProvider.valueOf(aiProvider),
        isPremium = isPremium,
        freeGenerationsUsed = freeGenerationsUsed
    )
}
