package com.dreamcanvas.app.presentation.screens.gallery

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dreamcanvas.app.data.local.DreamDao
import com.dreamcanvas.app.domain.model.GeneratedImage
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class GalleryViewModel @Inject constructor(
    private val dreamDao: DreamDao // Directly using DAO for simplicity in this view-only screen
) : ViewModel() {

    val images: StateFlow<List<GeneratedImage>> = dreamDao.getAllImages()
        .map { entities -> 
            entities.map { entity ->
                GeneratedImage(
                    id = entity.id,
                    dreamId = entity.dreamId,
                    storagePath = entity.storagePath,
                    publicUrl = entity.publicUrl,
                    localUri = entity.localUri,
                    prompt = entity.prompt,
                    createdAt = entity.createdAt
                )
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
}
