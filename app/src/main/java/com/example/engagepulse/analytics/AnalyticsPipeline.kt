package com.example.engagepulse.analytics

import com.example.engagepulse.data.experiment.ExperimentManager
import com.example.engagepulse.observability.AppLogger
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AnalyticsPipeline
    @Inject
    constructor(
        private val tracker: FirebaseAnalyticsTracker,
        private val experimentManager: ExperimentManager,
    ) : AnalyticsTracker {
        private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

        override fun track(
            eventName: String,
            params: Map<String, String>,
        ) {
            if (!AnalyticsEvents.ALLOWED.contains(eventName)) {
                AppLogger.warn(
                    tag = "Analytics",
                    event = "unknown_event",
                    data = mapOf("event" to eventName),
                )
                return
            }
            when (val result = AnalyticsSchema.validate(eventName, params)) {
                is AnalyticsSchema.ValidationResult.Valid -> {
                    tracker.track(eventName, params)
                    scope.launch {
                        experimentManager.recordMetricForEvent(eventName, params)
                    }
                }
                is AnalyticsSchema.ValidationResult.Invalid -> {
                    AppLogger.warn(
                        tag = "Analytics",
                        event = "invalid_event",
                        data =
                            mapOf(
                                "event" to eventName,
                                "missing" to result.missing.joinToString(","),
                            ),
                    )
                }
            }
        }
    }
