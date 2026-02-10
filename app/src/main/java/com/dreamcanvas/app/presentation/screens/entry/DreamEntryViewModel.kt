package com.dreamcanvas.app.presentation.screens.entry

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dreamcanvas.app.domain.model.Dream
import com.dreamcanvas.app.domain.repository.AuthRepository
import com.dreamcanvas.app.domain.repository.DreamRepository
import com.dreamcanvas.app.domain.usecase.CreateDreamUseCase
import com.dreamcanvas.app.domain.usecase.GenerateDreamImageUseCase
import com.dreamcanvas.app.domain.usecase.DownloadImageUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DreamEntryViewModel @Inject constructor(
    private val createDreamUseCase: CreateDreamUseCase,
    private val generateDreamImageUseCase: GenerateDreamImageUseCase,
    private val downloadImageUseCase: DownloadImageUseCase,
    private val dreamRepository: DreamRepository,
    private val authRepository: AuthRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val dreamId: String? = savedStateHandle["dreamId"]

    private val _uiState = MutableStateFlow(DreamEntryUiState())
    val uiState = _uiState.asStateFlow()

    init {
        // If dreamId exists, load dream
        if (dreamId != null && dreamId.isNotBlank() && dreamId != "{dreamId}") {
            loadDream(dreamId)
        }
    }

    private fun loadDream(id: String) {
        viewModelScope.launch {
            val dream = dreamRepository.getDream(id)
            if (dream != null) {
                _uiState.value = _uiState.value.copy(
                    title = dream.title,
                    description = dream.description,
                    transcription = dream.transcription ?: "",
                    moods = dream.mood,
                    generatedImageUrl = dream.images.firstOrNull()?.localUri ?: dream.images.firstOrNull()?.publicUrl,
                    existingDream = dream
                )
            }
        }
    }

    fun onEvent(event: DreamEntryEvent) {
        when (event) {
            is DreamEntryEvent.TitleChanged -> _uiState.value = _uiState.value.copy(title = event.title)
            is DreamEntryEvent.DescriptionChanged -> _uiState.value = _uiState.value.copy(description = event.description)
            is DreamEntryEvent.TranscriptionChanged -> _uiState.value = _uiState.value.copy(transcription = event.transcription)
            is DreamEntryEvent.GenerateImage -> generateImage()
            is DreamEntryEvent.RegenerateImage -> regenerateImage()
            is DreamEntryEvent.DownloadImage -> downloadImage()
            is DreamEntryEvent.SaveDream -> saveDream()
            is DreamEntryEvent.AddMood -> _uiState.value = _uiState.value.copy(moods = _uiState.value.moods + event.mood)
        }
    }

    private fun generateImage() {
        if (_uiState.value.description.isBlank()) return

        val userId = authRepository.currentUserId
        if (userId == null) {
            _uiState.value = _uiState.value.copy(error = "You must be logged in to generate images")
            return
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isGenerating = true, error = null)
            
            // For MVP: Passing "TEMPORARY" as dreamId. 
            // The UseCase works, but linkage to DB happens on SaveDream if we wanted to be strict.
            // Here we just get the URL to display.
            
            val result = generateDreamImageUseCase(
                userId = userId,
                dreamId = "TEMPORARY", 
                prompt = _uiState.value.description
            )
            
            if (result.isSuccess) {
                _uiState.value = _uiState.value.copy(isGenerating = false, generatedImageUrl = result.getOrNull())
            } else {
                _uiState.value = _uiState.value.copy(isGenerating = false, error = result.exceptionOrNull()?.message)
            }
        }
    }

    private fun regenerateImage() {
        generateImage()
    }

    private fun downloadImage() {
        val imageUrl = _uiState.value.generatedImageUrl ?: return
        
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isDownloading = true)
            val title = _uiState.value.title.ifBlank { "Dream_${System.currentTimeMillis()}" }
            
            val result = downloadImageUseCase(imageUrl, title)
            
            if (result.isSuccess) {
                _uiState.value = _uiState.value.copy(isDownloading = false, error = null) 
            } else {
                 _uiState.value = _uiState.value.copy(isDownloading = false, error = "Failed to download: ${result.exceptionOrNull()?.message}")
            }
        }
    }

    private fun saveDream() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isSaving = true)
            val result = createDreamUseCase(
                title = _uiState.value.title,
                description = _uiState.value.description,
                transcription = _uiState.value.transcription.takeIf { it.isNotBlank() },
                mood = _uiState.value.moods
            )
            
            if (result.isSuccess) {
                _uiState.value = _uiState.value.copy(isSaving = false, isSaved = true)
            } else {
                _uiState.value = _uiState.value.copy(isSaving = false, error = result.exceptionOrNull()?.message)
            }
        }
    }
}
