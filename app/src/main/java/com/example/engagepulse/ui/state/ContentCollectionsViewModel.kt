package com.example.engagepulse.ui.state

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.engagepulse.analytics.AnalyticsEvents
import com.example.engagepulse.analytics.AnalyticsParams
import com.example.engagepulse.analytics.AnalyticsTracker
import com.example.engagepulse.data.local.CollectionEntity
import com.example.engagepulse.domain.repository.ContentRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ContentCollectionsState(
    val collections: List<CollectionEntity> = emptyList(),
)

@HiltViewModel
class ContentCollectionsViewModel
    @Inject
    constructor(
        private val repository: ContentRepository,
        private val analytics: AnalyticsTracker,
    ) : ViewModel() {
        private val _state = MutableStateFlow(ContentCollectionsState())
        val state: StateFlow<ContentCollectionsState> = _state.asStateFlow()

        fun load(contentId: String) {
            viewModelScope.launch {
                val collections = repository.getCollectionsForContent(contentId)
                _state.value = ContentCollectionsState(collections)
            }
        }

        fun createAndAdd(
            contentId: String,
            name: String,
            onDone: () -> Unit,
        ) {
            viewModelScope.launch {
                if (name.isBlank()) return@launch
                val id = repository.createCollection(name)
                repository.addToCollection(contentId, id)
                analytics.track(
                    AnalyticsEvents.COLLECTION_ADD,
                    mapOf(
                        AnalyticsParams.CONTENT_ID to contentId,
                        AnalyticsParams.COLLECTION_ID to id,
                    ),
                )
                onDone()
            }
        }

        fun addToCollection(
            contentId: String,
            collectionId: String,
            onDone: () -> Unit,
        ) {
            viewModelScope.launch {
                repository.addToCollection(contentId, collectionId)
                analytics.track(
                    AnalyticsEvents.COLLECTION_ADD,
                    mapOf(
                        AnalyticsParams.CONTENT_ID to contentId,
                        AnalyticsParams.COLLECTION_ID to collectionId,
                    ),
                )
                onDone()
            }
        }
    }
