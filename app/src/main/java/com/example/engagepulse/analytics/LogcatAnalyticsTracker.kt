package com.example.engagepulse.analytics

import android.util.Log

class LogcatAnalyticsTracker : AnalyticsTracker {
    override fun track(
        eventName: String,
        params: Map<String, String>,
    ) {
        val payload =
            if (params.isEmpty()) {
                "{}"
            } else {
                params.entries.joinToString(
                    prefix = "{",
                    postfix = "}",
                    separator = ", ",
                ) { (key, value) -> "$key=$value" }
            }
        Log.d("EngagePulseAnalytics", "$eventName $payload")
    }
}
