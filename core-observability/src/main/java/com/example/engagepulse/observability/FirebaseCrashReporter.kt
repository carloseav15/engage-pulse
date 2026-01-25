package com.example.engagepulse.observability

import com.google.firebase.crashlytics.FirebaseCrashlytics
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FirebaseCrashReporter
    @Inject
    constructor() : CrashReporter {
        private val crashlytics = FirebaseCrashlytics.getInstance()

        override fun setEnabled(enabled: Boolean) {
            crashlytics.setCrashlyticsCollectionEnabled(enabled)
        }

        override fun log(message: String) {
            crashlytics.log(message)
        }

        override fun recordException(
            throwable: Throwable,
            context: Map<String, String>,
        ) {
            context.forEach { (key, value) ->
                crashlytics.setCustomKey(key, value)
            }
            crashlytics.recordException(throwable)
        }
    }
