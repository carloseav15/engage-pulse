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
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CollectionDetailViewModel
    @Inject
    constructor(
        savedStateHandle: SavedStateHandle,
        private val repository: ContentRepository,
        private val analytics: AnalyticsTracker,
        experimentManager: ExperimentManager,
    ) : ViewModel() {
        private val collectionId: String = savedStateHandle.get<String>("collectionId").orEmpty()

        val items: Flow<PagingData<ContentItem>> =
            repository
                .observeCollectionItems(collectionId)
                .cachedIn(viewModelScope)

        val variantFlow: StateFlow<Variant> =
            experimentManager.variantFlow
                .stateIn(viewModelScope, SharingStarted.Eagerly, Variant.A)

        fun remove(contentId: String) {
            viewModelScope.launch {
                repository.removeFromCollection(contentId, collectionId)
                analytics.track(
                    AnalyticsEvents.COLLECTION_ITEM_REMOVED,
                    mapOf(
                        AnalyticsParams.CONTENT_ID to contentId,
                        AnalyticsParams.COLLECTION_ID to collectionId,
                    ),
                )
            }
        }
    }
