package com.example.engagepulse.ui.state

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.engagepulse.analytics.AnalyticsEvents
import com.example.engagepulse.analytics.AnalyticsParams
import com.example.engagepulse.analytics.AnalyticsTracker
import com.example.engagepulse.data.local.CollectionSummary
import com.example.engagepulse.domain.repository.ContentRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CollectionsViewModel
    @Inject
    constructor(
        private val repository: ContentRepository,
        private val analytics: AnalyticsTracker,
    ) : ViewModel() {
        val collections: StateFlow<List<CollectionSummary>> =
            repository.observeCollections()
                .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

        fun createCollection(
            name: String,
            onCreated: (String) -> Unit,
        ) {
            viewModelScope.launch {
                if (name.isBlank()) return@launch
                val id = repository.createCollection(name)
                analytics.track(
                    AnalyticsEvents.COLLECTION_CREATED,
                    mapOf(AnalyticsParams.NAME to name),
                )
                onCreated(id)
            }
        }
    }
