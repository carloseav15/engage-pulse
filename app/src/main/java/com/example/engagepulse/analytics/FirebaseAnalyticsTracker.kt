package com.example.engagepulse.analytics

import android.content.Context
import android.os.Bundle
import com.google.firebase.analytics.FirebaseAnalytics
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FirebaseAnalyticsTracker
    @Inject
    constructor(
        @ApplicationContext context: Context,
    ) : AnalyticsTracker {
        private val analytics = FirebaseAnalytics.getInstance(context)

        override fun track(
            eventName: String,
            params: Map<String, String>,
        ) {
            val bundle =
                Bundle().apply {
                    params.forEach { (key, value) ->
                        putString(key, value)
                    }
                }
            analytics.logEvent(eventName, bundle)
        }
    }
