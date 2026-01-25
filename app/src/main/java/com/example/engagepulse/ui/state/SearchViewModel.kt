package com.example.engagepulse.ui.state

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.example.engagepulse.analytics.AnalyticsEvents
import com.example.engagepulse.analytics.AnalyticsParams
import com.example.engagepulse.analytics.AnalyticsTracker
import com.example.engagepulse.data.experiment.ExperimentManager
import com.example.engagepulse.data.experiment.Variant
import com.example.engagepulse.domain.model.ContentItem
import com.example.engagepulse.domain.repository.ContentRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SearchViewModel
    @Inject
    constructor(
        savedStateHandle: SavedStateHandle,
        private val repository: ContentRepository,
        private val analytics: AnalyticsTracker,
        experimentManager: ExperimentManager,
    ) : ViewModel() {
        private val initialQuery =
            android.net.Uri.decode(
                savedStateHandle.get<String>("query").orEmpty(),
            ).trim()

        private val _submittedQuery = MutableStateFlow(initialQuery)
        val submittedQuery: StateFlow<String> = _submittedQuery.asStateFlow()

        val variantFlow: StateFlow<Variant> =
            experimentManager.variantFlow
                .stateIn(viewModelScope, kotlinx.coroutines.flow.SharingStarted.Eagerly, Variant.A)

        val results: StateFlow<PagingData<ContentItem>> =
            _submittedQuery
                .flatMapLatest { query ->
                    val trimmed = query.trim()
                    if (trimmed.isBlank()) {
                        flowOf(PagingData.empty())
                    } else {
                        repository.observeSearch(trimmed)
                    }
                }
                .cachedIn(viewModelScope)
                .stateIn(viewModelScope, kotlinx.coroutines.flow.SharingStarted.Eagerly, PagingData.empty())

        init {
            analytics.track(eventName = AnalyticsEvents.SEARCH_OPENED)
            if (initialQuery.isNotBlank()) {
                analytics.track(
                    eventName = AnalyticsEvents.SEARCH_SUBMITTED,
                    params = mapOf(AnalyticsParams.QUERY to initialQuery),
                )
            }
        }

        fun submitQuery(query: String) {
            val trimmed = query.trim()
            _submittedQuery.value = trimmed
            if (trimmed.isNotBlank()) {
                analytics.track(
                    eventName = AnalyticsEvents.SEARCH_SUBMITTED,
                    params = mapOf(AnalyticsParams.QUERY to trimmed),
                )
            }
        }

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
                            AnalyticsParams.SOURCE_SCREEN to "search",
                        ),
                )
            }
        }
    }
