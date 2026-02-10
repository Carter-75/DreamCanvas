package com.dreamcanvas.app.data.local

import androidx.room.Embedded
import androidx.room.Relation

data class DreamWithImages(
    @Embedded val dream: DreamEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "dreamId"
    )
    val images: List<GeneratedImageEntity>
)
