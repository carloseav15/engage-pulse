package com.example.engagepulse.domain.model

data class ContentItem(
    val id: String,
    val title: String,
    val isFavorite: Boolean = false,
    val summary: String = ""
)
