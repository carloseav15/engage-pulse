package com.example.engagepulse.ui.state

import com.example.engagepulse.domain.model.ContentItem

sealed class DetailUiState {
    data object Loading : DetailUiState()

    data class Content(val item: ContentItem) : DetailUiState()

    data class Error(val message: String) : DetailUiState()
}
