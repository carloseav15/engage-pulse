package com.example.engagepulse.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "content_items")
data class ContentEntity(
    @PrimaryKey val id: String,
    val title: String,
    val summary: String,
    val isFavorite: Boolean = false
)
