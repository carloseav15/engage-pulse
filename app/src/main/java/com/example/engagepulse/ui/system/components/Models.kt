package com.example.engagepulse.ui.system.components

import androidx.compose.runtime.Immutable

@Immutable
data class StoryModel(
    val id: String,
    val title: String,
    val source: String,
    val publishedAt: String,
    val snippet: String,
    val imageUrl: String,
    val isRead: Boolean,
)

@Immutable
data class HeroModel(
    val title: String,
    val summary: String,
    val progressLabel: String,
)

@Immutable
data class EmptyStateModel(
    val title: String,
    val body: String,
    val primaryLabel: String,
)

@Immutable
data class ErrorStateModel(
    val title: String,
    val body: String,
    val primaryLabel: String,
)
