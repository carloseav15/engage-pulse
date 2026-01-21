package com.example.engagepulse.ui.state

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.example.engagepulse.analytics.AnalyticsTracker
import com.example.engagepulse.di.ServiceLocator
import com.example.engagepulse.domain.model.ContentItem
import com.example.engagepulse.domain.repository.ContentRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

class FavoritesViewModel(
    private val repository: ContentRepository = ServiceLocator.contentRepository,
    private val analytics: AnalyticsTracker = ServiceLocator.analyticsTracker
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
