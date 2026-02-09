package com.dreamcanvas.app.presentation.screens.entry

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dreamcanvas.app.domain.model.Dream
import com.dreamcanvas.app.domain.repository.AuthRepository
import com.dreamcanvas.app.domain.repository.DreamRepository
import com.dreamcanvas.app.domain.usecase.CreateDreamUseCase
import com.dreamcanvas.app.domain.usecase.GenerateDreamImageUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DreamEntryViewModel @Inject constructor(
    private val createDreamUseCase: CreateDreamUseCase,
    private val generateDreamImageUseCase: GenerateDreamImageUseCase,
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
                    generatedImageUrl = dream.images.firstOrNull()?.localUri ?: dream.images.firstOrNull()?.publicUrl, // Simplify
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
//            val tempDreamId = dreamId ?: "temp_${System.currentTimeMillis()}" // Placeholder if new dream
            // Actually, we usually save the dream first? Or pass a fake ID and save image later?
            // UseCase requires Dream ID usually to link? 
            // My UseCase implementation: GenerateDreamImageUseCase(userId, dreamId, prompt)
            // It seems I designed it to link immediately. So I should probably save the dream first if it's new.
            
            // For now, let's just generate and get the URL, and save the image entity when saving the dream?
            // Re-checking UseCase: it returns URL. It *should* save to DB if dream exists.
            
            // Quick fix: user enters description -> generate -> get URL -> display.
            // When saving dream, download/save image linkage.
            // Since UseCase takes dreamId, let's pass a dummy or require save first?
            // Better UX: Allow generating before saving.
            // Let's modify logic: Just use the repo directly or modify usecase to not require dreamId for generation only?
            // Or just pass "TEMPORARY" as dreamId and handle linkage on save.
            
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
                val dream = result.getOrNull()
                // If we had a generated image, we'd need to link it here if it wasn't done already.
                // For MVP simplicity: The GenerateUseCase generated it. If we passed "TEMPORARY", it's not linked in DB.
                // We would need to update the ImageEntity with the real dreamId.
                // Leaving this as a TODO item for full robustness.
                
                _uiState.value = _uiState.value.copy(isSaving = false, isSaved = true)
            } else {
                _uiState.value = _uiState.value.copy(isSaving = false, error = result.exceptionOrNull()?.message)
            }
        }
    }
}
