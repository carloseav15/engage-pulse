package com.example.engagepulse.ui.state

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.example.engagepulse.analytics.AnalyticsTracker
import com.example.engagepulse.domain.model.ContentItem
import com.example.engagepulse.domain.repository.ContentRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import javax.inject.Inject
import dagger.hilt.android.lifecycle.HiltViewModel

@HiltViewModel
class FavoritesViewModel @Inject constructor(
    private val repository: ContentRepository,
    private val analytics: AnalyticsTracker
) : ViewModel() {
    val favoritesFlow: Flow<PagingData<ContentItem>> = repository
        .observeFavorites()
        .cachedIn(viewModelScope)

    fun toggleFavorite(id: String, isFavorite: Boolean) {
        viewModelScope.launch {
            repository.toggleFavorite(id, isFavorite)
            analytics.track(
                eventName = "favorite_toggled",
                params = mapOf("id" to id, "isFavorite" to isFavorite.toString())
            )
        }
    }
}
