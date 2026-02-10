package com.dreamcanvas.app.presentation.screens.entry

import com.dreamcanvas.app.domain.model.Dream

data class DreamEntryUiState(
    val title: String = "",
    val description: String = "",
    val transcription: String = "",
    val moods: List<String> = emptyList(), // "Happy", "Scary", etc.
    val generatedImageUrl: String? = null,
    val isGenerating: Boolean = false,
    val isDownloading: Boolean = false,
    val isSaving: Boolean = false,
    val isSaved: Boolean = false,
    val error: String? = null,
    val existingDream: Dream? = null
)

sealed class DreamEntryEvent {
    data class TitleChanged(val title: String) : DreamEntryEvent()
    data class DescriptionChanged(val description: String) : DreamEntryEvent()
    data class TranscriptionChanged(val transcription: String) : DreamEntryEvent()
    data class AddMood(val mood: String) : DreamEntryEvent()
    object GenerateImage : DreamEntryEvent()
    object RegenerateImage : DreamEntryEvent()
    object DownloadImage : DreamEntryEvent()
    object SaveDream : DreamEntryEvent()
}
