package com.example.engagepulse.ui.state

import android.content.Context
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.engagepulse.analytics.AnalyticsEvents
import com.example.engagepulse.analytics.AnalyticsParams
import com.example.engagepulse.analytics.AnalyticsTracker
import com.example.engagepulse.data.growth.ReferralManager
import com.example.engagepulse.data.preferences.ReadingFont
import com.example.engagepulse.data.preferences.ReadingPreferences
import com.example.engagepulse.data.preferences.ReadingPreferencesManager
import com.example.engagepulse.data.retention.ReadingStreakManager
import com.example.engagepulse.data.retention.RecentContentManager
import com.example.engagepulse.domain.repository.ContentRepository
import com.example.engagepulse.notifications.ReminderScheduler
import com.example.engagepulse.widgets.WidgetUpdater
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DetailViewModel
    @Inject
    constructor(
        savedStateHandle: SavedStateHandle,
        private val repository: ContentRepository,
        private val analytics: AnalyticsTracker,
        private val recentManager: RecentContentManager,
        private val streakManager: ReadingStreakManager,
        private val reminderScheduler: ReminderScheduler,
        private val readingPreferencesManager: ReadingPreferencesManager,
        private val referralManager: ReferralManager,
        @ApplicationContext private val appContext: Context,
    ) : ViewModel() {
        private val contentId: String =
            android.net.Uri.decode(
                savedStateHandle.get<String>("itemId").orEmpty(),
            )
        private val _uiState = MutableStateFlow<DetailUiState>(DetailUiState.Loading)
        val uiState: StateFlow<DetailUiState> = _uiState.asStateFlow()

        val readingPreferences: StateFlow<ReadingPreferences> =
            readingPreferencesManager.preferences
                .stateIn(
                    viewModelScope,
                    SharingStarted.Eagerly,
                    ReadingPreferences(
                        1.0f,
                        com.example.engagepulse.data.preferences.ReadingTheme.Standard,
                        1.0f,
                        ReadingFont.Sans,
                        false,
                        1.0f,
                    ),
                )

        val referralCode: StateFlow<String?> =
            referralManager.codeFlow
                .stateIn(viewModelScope, SharingStarted.Eagerly, null)

        init {
            viewModelScope.launch { referralManager.ensureCode() }
            load()
        }

        private fun load() {
            viewModelScope.launch {
                _uiState.value = DetailUiState.Loading
                val item = runCatching { repository.getById(contentId) }.getOrNull()
                _uiState.value =
                    if (item != null) {
                        val readAt = System.currentTimeMillis()
                        repository.markRead(item.id, readAt)
                        analytics.track(
                            eventName = AnalyticsEvents.CONTENT_OPEN,
                            params =
                                mapOf(
                                    AnalyticsParams.CONTENT_ID to item.id,
                                    AnalyticsParams.SOURCE_SCREEN to "detail",
                                ),
                        )
                        analytics.track(
                            eventName = AnalyticsEvents.CONTENT_READ,
                            params =
                                mapOf(
                                    AnalyticsParams.CONTENT_ID to item.id,
                                    AnalyticsParams.SECTION to item.section,
                                ),
                        )
                        recentManager.setRecent(item.id, item.title, readAt)
                        streakManager.recordRead(readAt)
                        WidgetUpdater.updateRecentContentWidget(appContext)
                        DetailUiState.Content(item.copy(isRead = true, lastReadAt = readAt))
                    } else {
                        DetailUiState.Error("Content unavailable. Try again later.")
                    }
            }
        }

        fun toggleFavorite() {
            val current = (_uiState.value as? DetailUiState.Content)?.item ?: return
            val next = current.copy(isFavorite = !current.isFavorite)
            viewModelScope.launch {
                repository.toggleFavorite(current.id, next.isFavorite)
                if (next.isFavorite) {
                    reminderScheduler.scheduleSaveReminder(current.id, current.title)
                } else {
                    reminderScheduler.cancelSaveReminder(current.id)
                }
                analytics.track(
                    eventName = AnalyticsEvents.FAVORITE_TOGGLE,
                    params =
                        mapOf(
                            AnalyticsParams.CONTENT_ID to current.id,
                            AnalyticsParams.IS_FAVORITE to next.isFavorite.toString(),
                            AnalyticsParams.SOURCE_SCREEN to "detail",
                        ),
                )
                _uiState.value = DetailUiState.Content(next)
            }
        }

        fun trackShareClicked(id: String) {
            analytics.track(
                eventName = AnalyticsEvents.SHARE_CLICKED,
                params =
                    mapOf(
                        AnalyticsParams.CONTENT_ID to id,
                        AnalyticsParams.SOURCE_SCREEN to "detail",
                        AnalyticsParams.REFERRAL_CODE to (referralCode.value ?: ""),
                        AnalyticsParams.SHARE_CHANNEL to "share_sheet",
                    ),
            )
        }

        fun setTextScale(scale: Float) {
            viewModelScope.launch {
                readingPreferencesManager.setTextScale(scale)
            }
        }

        fun setTheme(theme: com.example.engagepulse.data.preferences.ReadingTheme) {
            viewModelScope.launch {
                readingPreferencesManager.setTheme(theme)
            }
        }

        fun setLineHeight(scale: Float) {
            viewModelScope.launch {
                readingPreferencesManager.setLineHeight(scale)
            }
        }

        fun setFont(font: ReadingFont) {
            viewModelScope.launch {
                readingPreferencesManager.setFont(font)
            }
        }

        fun setImmersiveMode(enabled: Boolean) {
            viewModelScope.launch {
                readingPreferencesManager.setImmersiveMode(enabled)
            }
        }

        fun setContentPadding(scale: Float) {
            viewModelScope.launch {
                readingPreferencesManager.setContentPadding(scale)
            }
        }
    }
