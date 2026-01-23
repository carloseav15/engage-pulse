package com.example.engagepulse.ui.state

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.engagepulse.analytics.AnalyticsTracker
import com.example.engagepulse.data.retention.RecentContentManager
import com.example.engagepulse.domain.repository.ContentRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import dagger.hilt.android.lifecycle.HiltViewModel

@HiltViewModel
class DetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: ContentRepository,
    private val analytics: AnalyticsTracker,
    private val recentManager: RecentContentManager
) : ViewModel() {
    private val contentId: String = android.net.Uri.decode(
        savedStateHandle.get<String>("itemId").orEmpty()
    )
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
                val readAt = System.currentTimeMillis()
                repository.markRead(item.id, readAt)
                analytics.track(
                    eventName = "content_opened",
                    params = mapOf("id" to item.id)
                )
                recentManager.setRecent(item.id, item.title)
                DetailUiState.Content(item.copy(isRead = true, lastReadAt = readAt))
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
