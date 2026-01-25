package com.example.engagepulse.ui.state

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.example.engagepulse.analytics.AnalyticsEvents
import com.example.engagepulse.analytics.AnalyticsParams
import com.example.engagepulse.analytics.AnalyticsTracker
import com.example.engagepulse.data.billing.EntitlementManager
import com.example.engagepulse.data.experiment.ExperimentManager
import com.example.engagepulse.data.experiment.RemoteConfigFlags
import com.example.engagepulse.data.experiment.RemoteConfigRepository
import com.example.engagepulse.data.experiment.Variant
import com.example.engagepulse.data.growth.ReferralManager
import com.example.engagepulse.data.retention.ReadingStreakManager
import com.example.engagepulse.data.retention.RecentContent
import com.example.engagepulse.data.retention.RecentContentManager
import com.example.engagepulse.domain.model.ContentItem
import com.example.engagepulse.domain.repository.ContentRepository
import com.example.engagepulse.notifications.ReminderScheduler
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit
import javax.inject.Inject

@HiltViewModel
class HomeViewModel
    @Inject
    constructor(
        private val repository: ContentRepository,
        private val analytics: AnalyticsTracker,
        private val remoteConfigRepository: RemoteConfigRepository,
        experimentManager: ExperimentManager,
        recentContentManager: RecentContentManager,
        streakManager: ReadingStreakManager,
        entitlementManager: EntitlementManager,
        private val reminderScheduler: ReminderScheduler,
        private val referralManager: ReferralManager,
    ) : ViewModel() {
        private val _uiState = MutableStateFlow<HomeUiState>(HomeUiState.Loading)
        val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

        private val _section = MutableStateFlow<String?>(null)
        val section: StateFlow<String?> = _section.asStateFlow()

        val variantFlow: StateFlow<Variant> =
            experimentManager.variantFlow
                .stateIn(viewModelScope, SharingStarted.Eagerly, Variant.A)

        val recentFlow: StateFlow<RecentContent?> =
            recentContentManager.recentFlow
                .map { recent ->
                    if (recent == null) {
                        null
                    } else {
                        val windowMillis = TimeUnit.HOURS.toMillis(48)
                        val age = System.currentTimeMillis() - recent.lastReadAt
                        if (age <= windowMillis) recent else null
                    }
                }
                .stateIn(viewModelScope, SharingStarted.Eagerly, null)

        val streakFlow: StateFlow<Int> =
            streakManager.streakFlow
                .stateIn(viewModelScope, SharingStarted.Eagerly, 0)

        val flagsFlow: StateFlow<RemoteConfigFlags> =
            remoteConfigRepository.flagsFlow
                .stateIn(viewModelScope, SharingStarted.Eagerly, remoteConfigRepository.flagsFlow.value)

        val premiumFlow: StateFlow<Boolean> =
            entitlementManager.isPremium
                .stateIn(viewModelScope, SharingStarted.Eagerly, false)

        val referralCodeFlow: StateFlow<String?> =
            referralManager.codeFlow
                .stateIn(viewModelScope, SharingStarted.Eagerly, null)

        private val pagingFlow =
            section
                .flatMapLatest { sectionId ->
                    flow {
                        val stream =
                            runCatching {
                                if (sectionId == "for_you") {
                                    repository.observePersonalizedFeed()
                                } else {
                                    repository.observeFeed(sectionId, null)
                                }
                            }.getOrElse {
                                _uiState.value = HomeUiState.Error("Unable to load feed.")
                                emit(PagingData.empty<ContentItem>())
                                return@flow
                            }
                        emitAll(stream)
                    }
                }
                .cachedIn(viewModelScope)

        init {
            _uiState.value = HomeUiState.Content(pagingFlow)

            viewModelScope.launch {
                referralManager.ensureCode()
            }

            viewModelScope.launch {
                variantFlow.collectLatest { variant ->
                    analytics.track(
                        eventName = AnalyticsEvents.EXPERIMENT_ASSIGNED,
                        params =
                            mapOf(
                                AnalyticsParams.EXPERIMENT_ID to experimentManager.homeFavoriteExperimentId,
                                AnalyticsParams.VARIANT to variant.name,
                                AnalyticsParams.SEGMENT to experimentManager.segmentKey,
                            ),
                    )
                    experimentManager.recordExposure(analytics, variant)
                }
            }
        }

        fun toggleFavorite(
            id: String,
            isFavorite: Boolean,
            title: String? = null,
        ) {
            viewModelScope.launch {
                repository.toggleFavorite(id, isFavorite)
                if (title != null) {
                    if (isFavorite) {
                        reminderScheduler.scheduleSaveReminder(id, title)
                    } else {
                        reminderScheduler.cancelSaveReminder(id)
                    }
                }
                analytics.track(
                    eventName = AnalyticsEvents.FAVORITE_TOGGLE,
                    params =
                        mapOf(
                            AnalyticsParams.CONTENT_ID to id,
                            AnalyticsParams.IS_FAVORITE to isFavorite.toString(),
                            AnalyticsParams.SOURCE_SCREEN to "home",
                        ),
                )
            }
        }

        fun selectSection(sectionId: String?) {
            _section.value = sectionId
            viewModelScope.launch {
                repository.refresh(force = true)
            }
            analytics.track(
                eventName = AnalyticsEvents.SECTION_SELECTED,
                params =
                    mapOf(
                        AnalyticsParams.SECTION to (sectionId ?: "latest"),
                        AnalyticsParams.SCREEN_NAME to "home",
                    ),
            )
        }

        fun trackFeedLoaded(count: Int) {
            analytics.track(
                eventName = AnalyticsEvents.CONTENT_IMPRESSION,
                params =
                    mapOf(
                        AnalyticsParams.COUNT to count.toString(),
                        AnalyticsParams.SCREEN_NAME to "home",
                        AnalyticsParams.SECTION to (section.value ?: "latest"),
                    ),
            )
        }

        fun trackOfflineBannerShown() {
            analytics.track(eventName = AnalyticsEvents.OFFLINE_BANNER_SHOWN)
        }

        fun trackPremiumUpsellClicked() {
            analytics.track(
                eventName = AnalyticsEvents.CONVERSION_EVENT,
                params =
                    mapOf(
                        AnalyticsParams.CONVERSION_TYPE to "premium_cta",
                        AnalyticsParams.SCREEN_NAME to "home",
                    ),
            )
        }
    }
