package com.dreamcanvas.app.presentation.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dreamcanvas.app.domain.model.Dream
import com.dreamcanvas.app.domain.repository.DreamRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val dreamRepository: DreamRepository
) : ViewModel() {

    val dreams: StateFlow<List<Dream>> = dreamRepository.getDreams()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    init {
        // Trigger sync on load
        viewModelScope.launch {
            dreamRepository.syncDreams()
        }
    }
}
