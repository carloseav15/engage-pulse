package com.example.engagepulse.ui.state

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.cachedIn
import com.example.engagepulse.analytics.AnalyticsTracker
import com.example.engagepulse.data.experiment.Variant
import com.example.engagepulse.di.ServiceLocator
import com.example.engagepulse.domain.repository.ContentRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class HomeViewModel(
    private val repository: ContentRepository = ServiceLocator.contentRepository,
    private val analytics: AnalyticsTracker = ServiceLocator.analyticsTracker,
    variantSource: Flow<Variant> = ServiceLocator.experimentManager.variantFlow
) : ViewModel() {
    private val _uiState = MutableStateFlow<HomeUiState>(HomeUiState.Loading)
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    val variantFlow: StateFlow<Variant> = variantSource
        .stateIn(viewModelScope, SharingStarted.Eagerly, Variant.A)

    private val pagingFlow = repository
        .observeFeed()
        .cachedIn(viewModelScope)

    init {
        viewModelScope.launch {
            _uiState.value = HomeUiState.Loading
            val refreshResult = runCatching { repository.refresh() }
            if (refreshResult.isFailure && !repository.hasCachedContent()) {
                _uiState.value = HomeUiState.Error(
                    refreshResult.exceptionOrNull()?.message
                        ?: "Unable to load the feed right now."
                )
                return@launch
            }
            _uiState.value = HomeUiState.Content(pagingFlow)
        }

        viewModelScope.launch {
            variantFlow.collectLatest { variant ->
                analytics.track(
                    eventName = "experiment_assigned",
                    params = mapOf("variant" to variant.name)
                )
            }
        }
    }

    fun toggleFavorite(id: String, isFavorite: Boolean) {
        viewModelScope.launch {
            repository.toggleFavorite(id, isFavorite)
            analytics.track(
                eventName = "favorite_toggled",
                params = mapOf("id" to id, "isFavorite" to isFavorite.toString())
            )
        }
    }

    fun trackFeedLoaded(count: Int) {
        analytics.track(
            eventName = "feed_loaded",
            params = mapOf("count" to count.toString())
        )
    }
}
