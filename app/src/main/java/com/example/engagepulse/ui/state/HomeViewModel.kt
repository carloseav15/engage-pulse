package com.example.engagepulse.ui.state

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.cachedIn
import com.example.engagepulse.analytics.AnalyticsTracker
import com.example.engagepulse.data.experiment.RemoteConfigFlags
import com.example.engagepulse.data.experiment.RemoteConfigRepository
import com.example.engagepulse.data.experiment.ExperimentManager
import com.example.engagepulse.data.experiment.Variant
import com.example.engagepulse.data.retention.RecentContent
import com.example.engagepulse.data.retention.RecentContentManager
import com.example.engagepulse.domain.repository.ContentRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject
import dagger.hilt.android.lifecycle.HiltViewModel

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val repository: ContentRepository,
    private val analytics: AnalyticsTracker,
    private val remoteConfigRepository: RemoteConfigRepository,
    experimentManager: ExperimentManager,
    recentContentManager: RecentContentManager
) : ViewModel() {
    private val _uiState = MutableStateFlow<HomeUiState>(HomeUiState.Loading)
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private val _section = MutableStateFlow<String?>(null)
    val section: StateFlow<String?> = _section.asStateFlow()

    val variantFlow: StateFlow<Variant> = experimentManager.variantFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, Variant.A)

    val recentFlow: StateFlow<RecentContent?> = recentContentManager.recentFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    val flagsFlow: StateFlow<RemoteConfigFlags> = remoteConfigRepository.flagsFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, remoteConfigRepository.flagsFlow.value)

    private val pagingFlow = section
        .flatMapLatest { repository.observeFeed(it, null) }
        .cachedIn(viewModelScope)

    init {
        _uiState.value = HomeUiState.Content(pagingFlow)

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

    fun selectSection(sectionId: String?) {
        _section.value = sectionId
        analytics.track(
            eventName = "section_selected",
            params = mapOf("section" to (sectionId ?: "latest"))
        )
    }

    fun trackFeedLoaded(count: Int) {
        analytics.track(
            eventName = "feed_loaded",
            params = mapOf(
                "count" to count.toString(),
                "section" to (section.value ?: "latest")
            )
        )
    }

    fun trackOfflineBannerShown() {
        analytics.track(eventName = "offline_banner_shown")
    }
}
