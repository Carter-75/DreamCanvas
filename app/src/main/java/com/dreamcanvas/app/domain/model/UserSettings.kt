package com.dreamcanvas.app.domain.model

enum class AIProvider {
    OPENAI, BANANA
}

data class UserSettings(
    val userId: String,
    val aiProvider: AIProvider,
    val isPremium: Boolean,
    val freeGenerationsUsed: Int
)
