package com.dreamcanvas.app.presentation.screens.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dreamcanvas.app.domain.model.Dream
import com.dreamcanvas.app.domain.repository.DreamRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DreamDetailViewModel @Inject constructor(
    private val dreamRepository: DreamRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val dreamId: String = checkNotNull(savedStateHandle["dreamId"])
    
    private val _uiState = MutableStateFlow<Dream?>(null)
    val uiState = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            _uiState.value = dreamRepository.getDream(dreamId)
        }
    }
    
    fun deleteDream(onSuccess: () -> Unit) {
        viewModelScope.launch {
            // Confirm delete?
            dreamRepository.deleteDream(dreamId)
            onSuccess()
        }
    }
}
