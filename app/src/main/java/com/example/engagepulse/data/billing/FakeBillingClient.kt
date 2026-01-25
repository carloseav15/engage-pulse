package com.example.engagepulse.data.billing

import kotlinx.coroutines.delay
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FakeBillingClient
    @Inject
    constructor(
        private val entitlementManager: EntitlementManager,
    ) : BillingClient {
        override suspend fun startTrial(): BillingResult {
            delay(350)
            entitlementManager.setPremium(true)
            return BillingResult(success = true, message = "Trial started")
        }

        override suspend fun restorePurchases(): BillingResult {
            delay(250)
            entitlementManager.setPremium(true)
            return BillingResult(success = true, message = "Restored")
        }
    }
