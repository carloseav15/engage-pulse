package com.example.engagepulse.ui.state

import androidx.paging.PagingData
import com.example.engagepulse.domain.model.ContentItem
import kotlinx.coroutines.flow.Flow

sealed class HomeUiState {
    data object Loading : HomeUiState()

    data class Content(val pagingData: Flow<PagingData<ContentItem>>) : HomeUiState()

    data object Empty : HomeUiState()

    data class Error(val message: String) : HomeUiState()
}
