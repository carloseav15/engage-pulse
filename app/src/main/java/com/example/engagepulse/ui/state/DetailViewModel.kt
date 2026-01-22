package com.example.engagepulse.ui.state

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.engagepulse.analytics.AnalyticsTracker
import com.example.engagepulse.data.retention.RecentContentManager
import com.example.engagepulse.di.ServiceLocator
import com.example.engagepulse.domain.repository.ContentRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class DetailViewModel(
    private val contentId: String,
    private val repository: ContentRepository = ServiceLocator.contentRepository,
    private val analytics: AnalyticsTracker = ServiceLocator.analyticsTracker,
    private val recentManager: RecentContentManager = ServiceLocator.recentContentManager
) : ViewModel() {
    private val _uiState = MutableStateFlow<DetailUiState>(DetailUiState.Loading)
    val uiState: StateFlow<DetailUiState> = _uiState.asStateFlow()

    init {
        load()
    }

    private fun load() {
        viewModelScope.launch {
            _uiState.value = DetailUiState.Loading
            val item = runCatching { repository.getById(contentId) }.getOrNull()
            _uiState.value = if (item != null) {
                analytics.track(
                    eventName = "content_opened",
                    params = mapOf("id" to item.id)
                )
                recentManager.setRecent(item.id, item.title)
                DetailUiState.Content(item)
            } else {
                DetailUiState.Error("Content unavailable. Try again later.")
            }
        }
    }

    fun toggleFavorite() {
        val current = (_uiState.value as? DetailUiState.Content)?.item ?: return
        val next = current.copy(isFavorite = !current.isFavorite)
        viewModelScope.launch {
            repository.toggleFavorite(current.id, next.isFavorite)
            analytics.track(
                eventName = "favorite_toggled",
                params = mapOf("id" to current.id, "isFavorite" to next.isFavorite.toString())
            )
            _uiState.value = DetailUiState.Content(next)
        }
    }

    fun trackShareClicked(id: String) {
        analytics.track(
            eventName = "share_clicked",
            params = mapOf("id" to id)
        )
    }
}

class DetailViewModelFactory(
    private val contentId: String,
    private val repository: ContentRepository = ServiceLocator.contentRepository,
    private val analytics: AnalyticsTracker = ServiceLocator.analyticsTracker,
    private val recentManager: RecentContentManager = ServiceLocator.recentContentManager
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(DetailViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return DetailViewModel(contentId, repository, analytics, recentManager) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
