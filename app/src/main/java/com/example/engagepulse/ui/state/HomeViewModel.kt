package com.example.engagepulse.ui.state

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.cachedIn
import com.example.engagepulse.data.repository.ContentRepository
import com.example.engagepulse.data.repository.FakeContentRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.launch

class HomeViewModel(
    private val repository: ContentRepository = FakeContentRepository()
) : ViewModel() {
    private val _uiState = MutableStateFlow<HomeUiState>(HomeUiState.Loading)
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private val pagingFlow = repository
        .observeFeed()
        .cachedIn(viewModelScope)

    init {
        viewModelScope.launch {
            pagingFlow
                .onStart { _uiState.value = HomeUiState.Loading }
                .catch { throwable ->
                    _uiState.value = HomeUiState.Error(
                        throwable.message ?: "Something went wrong loading the feed."
                    )
                }
                .collect { _ ->
                    _uiState.value = HomeUiState.Content(pagingFlow)
                }
        }
    }
}
