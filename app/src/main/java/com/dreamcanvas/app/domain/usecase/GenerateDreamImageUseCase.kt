package com.dreamcanvas.app.domain.usecase

import com.dreamcanvas.app.domain.model.GeneratedImage
import com.dreamcanvas.app.domain.repository.DreamRepository
import com.dreamcanvas.app.domain.repository.ImageGenerationRepository
import com.dreamcanvas.app.domain.repository.UserSettingsRepository
import javax.inject.Inject

class GenerateDreamImageUseCase @Inject constructor(
    private val dreamRepository: DreamRepository,
    private val userSettingsRepository: UserSettingsRepository,
    private val imageGenerationRepository: ImageGenerationRepository
) {

    suspend operator fun invoke(
        userId: String,
        dreamId: String,
        prompt: String,
        isRefinementEnabled: Boolean = true
    ): Result<String> { // Returns Image URL
        
        // 1. Check Settings & Entitlement
        val settings = userSettingsRepository.getUserSettings(userId) 
            ?: return Result.failure(Exception("User settings not found"))

        if (!settings.isPremium && settings.freeGenerationsUsed >= 3) {
            return Result.failure(Exception("Free limit reached. Please upgrade to Premium."))
        }

        val apiKey = userSettingsRepository.getApiKey(userId)
        if (apiKey.isNullOrBlank()) {
            return Result.failure(Exception("API Key not found. Please configure it in Settings."))
        }

        // 2. Refine Prompt (Simple concatenation for now, could use AI to refine)
        // 2. Refine Prompt
        val finalPrompt = if (isRefinementEnabled) {
            val refinementResult = imageGenerationRepository.refinePrompt(prompt, settings.aiProvider, apiKey)
            refinementResult.getOrElse {
                // Fallback to simple template if refinement fails
                "A surreal, dreamlike scene of $prompt, ethereal lighting, vibrant colors, in the style of Salvador Dalí, high detail"
            }
        } else {
            prompt
        }

        // 3. Generate Image
        val result = imageGenerationRepository.generateImage(finalPrompt, settings.aiProvider, apiKey)

        if (result.isSuccess) {
            val imageUrl = result.getOrNull()!!
            
            // 4. Update Usage
            if (!settings.isPremium) {
                userSettingsRepository.decrementFreeGenerations(userId)
            }

            // 5. Save to DB (Local first)
            // Note: UseCase received "dreamId". If it's "TEMPORARY", we might need to handle it.
            // But assuming we have a real dreamId (saved before generation), we save it.
            if (dreamId != "TEMPORARY") {
                 dreamRepository.saveGeneratedImage(dreamId, finalPrompt, imageUrl)
            }
        }

        return result
    }
}
