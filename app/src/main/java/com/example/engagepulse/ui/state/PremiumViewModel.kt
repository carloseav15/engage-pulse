package com.example.engagepulse.ui.state

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.engagepulse.analytics.AnalyticsEvents
import com.example.engagepulse.analytics.AnalyticsParams
import com.example.engagepulse.analytics.AnalyticsTracker
import com.example.engagepulse.data.billing.BillingClient
import com.example.engagepulse.data.billing.EntitlementManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PremiumViewModel
    @Inject
    constructor(
        private val billingClient: BillingClient,
        private val entitlementManager: EntitlementManager,
        private val analytics: AnalyticsTracker,
    ) : ViewModel() {
        val isPremium: StateFlow<Boolean> =
            entitlementManager.isPremium
                .stateIn(viewModelScope, SharingStarted.Eagerly, false)

        private val _isBusy = MutableStateFlow(false)
        val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

        fun startTrial() {
            if (_isBusy.value) return
            viewModelScope.launch {
                _isBusy.value = true
                val result = billingClient.startTrial()
                if (result.success) {
                    analytics.track(
                        eventName = AnalyticsEvents.CONVERSION_EVENT,
                        params =
                            mapOf(
                                AnalyticsParams.CONVERSION_TYPE to "premium_start_trial",
                                AnalyticsParams.SCREEN_NAME to "premium",
                            ),
                    )
                }
                _isBusy.value = false
            }
        }

        fun restore() {
            if (_isBusy.value) return
            viewModelScope.launch {
                _isBusy.value = true
                val result = billingClient.restorePurchases()
                if (result.success) {
                    analytics.track(
                        eventName = AnalyticsEvents.CONVERSION_EVENT,
                        params =
                            mapOf(
                                AnalyticsParams.CONVERSION_TYPE to "premium_restore",
                                AnalyticsParams.SCREEN_NAME to "premium",
                            ),
                    )
                }
                _isBusy.value = false
            }
        }
    }
