package com.example.engagepulse.observability

import android.os.SystemClock
import com.example.engagepulse.BuildConfig
import java.util.concurrent.atomic.AtomicBoolean

object StartupTimer {
    private val logged = AtomicBoolean(false)
    private var startMs: Long = 0L

    fun markAppStart() {
        startMs = SystemClock.elapsedRealtime()
        logged.set(false)
    }

    fun markFirstContentRender(source: String) {
        if (!BuildConfig.DEBUG) return
        val startedAt = startMs
        if (startedAt == 0L) return
        if (logged.compareAndSet(false, true)) {
            val elapsed = SystemClock.elapsedRealtime() - startedAt
            AppLogger.info(
                tag = "Startup",
                event = "first_content_render",
                data = mapOf("ms" to elapsed.toString(), "source" to source),
            )
        }
    }
}
