package com.example.engagepulse.observability

interface CrashReporter {
    fun setEnabled(enabled: Boolean)

    fun log(message: String)

    fun recordException(
        throwable: Throwable,
        context: Map<String, String> = emptyMap(),
    )
}
