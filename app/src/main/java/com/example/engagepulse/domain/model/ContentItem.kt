package com.example.engagepulse.domain.model

data class ContentItem(
    val id: String,
    val title: String,
    val body: String,
    val source: String,
    val publishedAt: String,
    val imageUrl: String,
    val linkUrl: String,
    val isFavorite: Boolean = false
)
