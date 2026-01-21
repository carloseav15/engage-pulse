package com.example.engagepulse.data.remote

data class ContentDto(
    val id: String,
    val title: String,
    val body: String,
    val source: String,
    val publishedAt: String,
    val imageUrl: String,
    val linkUrl: String
)
