package com.example.engagepulse.ui.state

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.engagepulse.analytics.AnalyticsEvents
import com.example.engagepulse.analytics.AnalyticsParams
import com.example.engagepulse.analytics.AnalyticsTracker
import com.example.engagepulse.data.local.TopicWeightManager
import com.example.engagepulse.data.preferences.NotificationPreferencesManager
import com.example.engagepulse.data.preferences.OnboardingManager
import com.example.engagepulse.notifications.NotificationScheduler
import com.google.firebase.messaging.FirebaseMessaging
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class OnboardingState(
    val selectedTopics: Set<String> = emptySet(),
    val notificationsEnabled: Boolean = false,
)

@HiltViewModel
class OnboardingViewModel
    @Inject
    constructor(
        private val onboardingManager: OnboardingManager,
        private val notificationPreferencesManager: NotificationPreferencesManager,
        private val notificationScheduler: NotificationScheduler,
        private val topicWeightManager: TopicWeightManager,
        private val analytics: AnalyticsTracker,
    ) : ViewModel() {
        val topics = listOf("Technology", "Business", "Science", "Culture", "Environment", "Health")

        private val _state = MutableStateFlow(OnboardingState())
        val state: StateFlow<OnboardingState> = _state.asStateFlow()

        fun toggleTopic(topic: String) {
            val next = _state.value.selectedTopics.toMutableSet()
            if (!next.add(topic)) next.remove(topic)
            _state.value = _state.value.copy(selectedTopics = next)
        }

        fun setNotificationsEnabled(enabled: Boolean) {
            _state.value = _state.value.copy(notificationsEnabled = enabled)
        }

        fun complete(onComplete: () -> Unit) {
            val selected = _state.value.selectedTopics.toList()
            viewModelScope.launch {
                onboardingManager.complete(selected)
                topicWeightManager.seedTopics(selected)
                subscribeToTopics(selected)
                if (_state.value.notificationsEnabled) {
                    notificationPreferencesManager.setEnabled(true)
                    notificationPreferencesManager.setTime(7, 30)
                    notificationScheduler.scheduleDaily(7, 30)
                } else {
                    notificationPreferencesManager.setEnabled(false)
                    notificationScheduler.cancelDaily()
                }
                analytics.track(
                    eventName = AnalyticsEvents.ONBOARDING_COMPLETED,
                    params =
                        mapOf(
                            AnalyticsParams.TOPICS_COUNT to selected.size.toString(),
                            AnalyticsParams.NOTIFICATIONS to _state.value.notificationsEnabled.toString(),
                        ),
                )
                onComplete()
            }
        }

        private fun subscribeToTopics(topics: List<String>) {
            val normalized = topics.map { it.trim().lowercase().replace(" ", "_") }
            FirebaseMessaging.getInstance().subscribeToTopic("all")
            normalized.forEach { topic ->
                FirebaseMessaging.getInstance().subscribeToTopic(topic)
            }
        }
    }
