package com.example.engagepulse.analytics

interface AnalyticsTracker {
    fun track(
        eventName: String,
        params: Map<String, String> = emptyMap(),
    )
}
