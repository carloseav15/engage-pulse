package com.example.engagepulse.data.billing

interface BillingClient {
    suspend fun startTrial(): BillingResult

    suspend fun restorePurchases(): BillingResult
}

data class BillingResult(
    val success: Boolean,
    val message: String = "",
)
