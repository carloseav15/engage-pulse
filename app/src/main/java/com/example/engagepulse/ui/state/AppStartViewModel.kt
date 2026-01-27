package com.example.engagepulse.ui.state

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.engagepulse.data.preferences.NotificationPreferencesManager
import com.example.engagepulse.data.preferences.OnboardingManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class AppStartViewModel
    @Inject
    constructor(
        onboardingManager: OnboardingManager,
        notificationPreferencesManager: NotificationPreferencesManager,
    ) : ViewModel() {
        val onboardingCompleted: StateFlow<Boolean> =
            onboardingManager.onboardingCompleted
                .stateIn(viewModelScope, SharingStarted.Eagerly, false)

        val onboardingReady: StateFlow<Boolean> =
            onboardingManager.onboardingReady
                .stateIn(viewModelScope, SharingStarted.Eagerly, false)

        val notificationsPrefsSeen: StateFlow<Boolean> =
            notificationPreferencesManager.prefsSeen
                .stateIn(viewModelScope, SharingStarted.Eagerly, false)
    }
