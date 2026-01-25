package com.example.engagepulse.ui.state

import com.example.engagepulse.domain.model.ContentItem

data class FeedUiState(
    val isLoading: Boolean = false,
    val items: List<ContentItem> = emptyList(),
    val errorMessage: String? = null,
)
