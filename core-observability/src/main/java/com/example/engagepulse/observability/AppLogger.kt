package com.example.engagepulse.observability

import android.util.Log

object AppLogger {
    fun info(
        tag: String,
        event: String,
        data: Map<String, String> = emptyMap(),
    ) {
        Log.i(tag, format(event, data))
    }

    fun warn(
        tag: String,
        event: String,
        data: Map<String, String> = emptyMap(),
        throwable: Throwable? = null,
    ) {
        Log.w(tag, format(event, data), throwable)
    }

    fun error(
        tag: String,
        event: String,
        data: Map<String, String> = emptyMap(),
        throwable: Throwable? = null,
    ) {
        Log.e(tag, format(event, data), throwable)
    }

    private fun format(
        event: String,
        data: Map<String, String>,
    ): String {
        if (data.isEmpty()) return event
        val payload = data.entries.joinToString(separator = " ") { (key, value) -> "$key=$value" }
        return "$event | $payload"
    }
}
