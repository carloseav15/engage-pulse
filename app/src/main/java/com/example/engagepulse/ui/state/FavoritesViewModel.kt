package com.example.engagepulse.ui.state

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.example.engagepulse.analytics.AnalyticsEvents
import com.example.engagepulse.analytics.AnalyticsParams
import com.example.engagepulse.analytics.AnalyticsTracker
import com.example.engagepulse.domain.model.ContentItem
import com.example.engagepulse.domain.repository.ContentRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class FavoritesViewModel
    @Inject
    constructor(
        private val repository: ContentRepository,
        private val analytics: AnalyticsTracker,
    ) : ViewModel() {
        val favoritesFlow: Flow<PagingData<ContentItem>> =
            repository
                .observeFavorites()
                .cachedIn(viewModelScope)

        fun toggleFavorite(
            id: String,
            isFavorite: Boolean,
        ) {
            viewModelScope.launch {
                repository.toggleFavorite(id, isFavorite)
                analytics.track(
                    eventName = AnalyticsEvents.FAVORITE_TOGGLE,
                    params =
                        mapOf(
                            AnalyticsParams.CONTENT_ID to id,
                            AnalyticsParams.IS_FAVORITE to isFavorite.toString(),
                            AnalyticsParams.SOURCE_SCREEN to "favorites",
                        ),
                )
            }
        }
    }
