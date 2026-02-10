package com.dreamcanvas.app.data.repository

import com.dreamcanvas.app.data.local.DreamDao
import com.dreamcanvas.app.data.local.UserSettingsEntity
import com.dreamcanvas.app.domain.model.AIProvider
import com.dreamcanvas.app.domain.model.UserSettings
import com.dreamcanvas.app.domain.repository.UserSettingsRepository
import javax.inject.Inject

class UserSettingsRepositoryImpl @Inject constructor(
    private val dreamDao: DreamDao,
    @dagger.hilt.android.qualifiers.ApplicationContext private val context: android.content.Context
) : UserSettingsRepository {

    private val masterKey = androidx.security.crypto.MasterKey.Builder(context)
        .setKeyScheme(androidx.security.crypto.MasterKey.KeyScheme.AES256_GCM)
        .build()

    private val sharedPreferences = androidx.security.crypto.EncryptedSharedPreferences.create(
        context,
        "secret_shared_prefs",
        masterKey,
        androidx.security.crypto.EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        androidx.security.crypto.EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
    )

    override suspend fun getUserSettings(userId: String): UserSettings? {
        return dreamDao.getUserSettings(userId)?.toDomain()
    }

    override suspend fun updateAIProvider(userId: String, provider: AIProvider) {
        val current = dreamDao.getUserSettings(userId) ?: UserSettingsEntity(userId, provider.name, null)
        dreamDao.saveUserSettings(current.copy(aiProvider = provider.name))
    }

    override suspend fun updateApiKey(userId: String, apiKey: String) {
        // Store in EncryptedSharedPreferences
        sharedPreferences.edit().putString("api_key_$userId", apiKey).apply()
        
        // Update DB entity to reflect that a key exists (optional, or just keep null in DB)
        // We'll keep the DB field null or store a flag if needed, but for now just rely on Prefs
        val current = dreamDao.getUserSettings(userId) ?: UserSettingsEntity(userId, "OPENAI", null)
        // We might want to clear the DB field if it was there
        dreamDao.saveUserSettings(current.copy(encryptedApiKey = "STORED_IN_SECURE_PREFS")) 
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
        return sharedPreferences.getString("api_key_$userId", null)
    }

    private fun UserSettingsEntity.toDomain() = UserSettings(
        userId = userId,
        aiProvider = AIProvider.valueOf(aiProvider),
        isPremium = isPremium,
        freeGenerationsUsed = freeGenerationsUsed
    )
}
