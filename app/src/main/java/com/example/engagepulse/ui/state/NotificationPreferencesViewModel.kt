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
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

data class NotificationPrefsState(
    val enabled: Boolean = false,
    val selectedTopics: Set<String> = emptySet(),
    val hour: Int = 7,
    val minute: Int = 30,
)

@HiltViewModel
class NotificationPreferencesViewModel
    @Inject
    constructor(
        private val onboardingManager: OnboardingManager,
        private val notificationPreferencesManager: NotificationPreferencesManager,
        private val notificationScheduler: NotificationScheduler,
        private val topicWeightManager: TopicWeightManager,
        private val analytics: AnalyticsTracker,
    ) : ViewModel() {
        val topics = listOf("Technology", "Business", "Science", "Culture", "Environment", "Health")

        private val _state = MutableStateFlow(NotificationPrefsState())
        val state: StateFlow<NotificationPrefsState> = _state.asStateFlow()

        init {
            viewModelScope.launch {
                val prefs = notificationPreferencesManager.preferences.first()
                val enabled = prefs.enabled
                val interests = onboardingManager.interests.first().toSet()
                _state.value =
                    NotificationPrefsState(
                        enabled = enabled,
                        selectedTopics = interests,
                        hour = prefs.hour,
                        minute = prefs.minute,
                    )
            }
        }

        fun toggleTopic(topic: String) {
            val next = _state.value.selectedTopics.toMutableSet()
            if (!next.add(topic)) next.remove(topic)
            _state.value = _state.value.copy(selectedTopics = next)
        }

        fun setEnabled(enabled: Boolean) {
            _state.value = _state.value.copy(enabled = enabled)
        }

        fun setTime(
            hour: Int,
            minute: Int,
        ) {
            _state.value = _state.value.copy(hour = hour, minute = minute)
        }

        fun save(onComplete: () -> Unit) {
            val selected = _state.value.selectedTopics.toList()
            viewModelScope.launch {
                onboardingManager.complete(selected)
                topicWeightManager.seedTopics(selected)
                notificationPreferencesManager.setEnabled(_state.value.enabled)
                notificationPreferencesManager.setTime(_state.value.hour, _state.value.minute)
                notificationPreferencesManager.markPrefsSeen()
                if (_state.value.enabled) {
                    notificationScheduler.scheduleDaily(_state.value.hour, _state.value.minute)
                    resubscribe(selected)
                } else {
                    notificationScheduler.cancelDaily()
                    unsubscribeAll()
                }
                analytics.track(
                    eventName = AnalyticsEvents.NOTIFICATION_PREFS_SAVED,
                    params =
                        mapOf(
                            AnalyticsParams.ENABLED to _state.value.enabled.toString(),
                            AnalyticsParams.TOPICS_COUNT to selected.size.toString(),
                        ),
                )
                onComplete()
            }
        }

        private fun resubscribe(topics: List<String>) {
            val allTopics = this.topics.map { it.trim().lowercase().replace(" ", "_") }
            allTopics.forEach { FirebaseMessaging.getInstance().unsubscribeFromTopic(it) }
            FirebaseMessaging.getInstance().subscribeToTopic("all")
            topics.map { it.trim().lowercase().replace(" ", "_") }
                .forEach { FirebaseMessaging.getInstance().subscribeToTopic(it) }
        }

        private fun unsubscribeAll() {
            FirebaseMessaging.getInstance().unsubscribeFromTopic("all")
            this.topics.map { it.trim().lowercase().replace(" ", "_") }
                .forEach { FirebaseMessaging.getInstance().unsubscribeFromTopic(it) }
        }
    }
