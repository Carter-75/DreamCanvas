package com.dreamcanvas.app.presentation.screens.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dreamcanvas.app.domain.model.AIProvider
import com.dreamcanvas.app.domain.repository.AuthRepository
import com.dreamcanvas.app.domain.repository.UserSettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val userSettingsRepository: UserSettingsRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState = _uiState.asStateFlow()

    init {
        loadSettings()
    }

    private fun loadSettings() {
        viewModelScope.launch {
            val userId = authRepository.currentUserId
            if (userId != null) {
                val settings = userSettingsRepository.getUserSettings(userId)
                val apiKey = userSettingsRepository.getApiKey(userId)
                if (settings != null) {
                    _uiState.value = _uiState.value.copy(
                        provider = settings.aiProvider,
                        apiKey = apiKey ?: "",
                        isPremium = settings.isPremium,
                        freeGenerationsUsed = settings.freeGenerationsUsed
                    )
                }
            }
        }
    }

    fun onEvent(event: SettingsEvent) {
        val userId = authRepository.currentUserId ?: return
        
        when (event) {
            is SettingsEvent.ProviderChanged -> {
                viewModelScope.launch {
                    userSettingsRepository.updateAIProvider(userId, event.provider)
                    _uiState.value = _uiState.value.copy(provider = event.provider)
                }
            }
            is SettingsEvent.ApiKeyChanged -> {
                _uiState.value = _uiState.value.copy(apiKey = event.apiKey)
            }
            is SettingsEvent.SaveApiKey -> {
                viewModelScope.launch {
                     userSettingsRepository.updateApiKey(userId, _uiState.value.apiKey)
                }
            }
            is SettingsEvent.Logout -> {
                viewModelScope.launch {
                    authRepository.signOut()
                    // Navigation handled by screen callback
                }
            }
        }
    }
}

data class SettingsUiState(
    val provider: AIProvider = AIProvider.OPENAI,
    val apiKey: String = "",
    val isPremium: Boolean = false,
    val freeGenerationsUsed: Int = 0
)

sealed class SettingsEvent {
    data class ProviderChanged(val provider: AIProvider) : SettingsEvent()
    data class ApiKeyChanged(val apiKey: String) : SettingsEvent()
    object SaveApiKey : SettingsEvent()
    object Logout : SettingsEvent()
}
