package com.example.engagepulse.notifications

import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build

object NotificationChannels {
    const val DAILY_BRIEF_CHANNEL_ID = "daily_brief"
    const val PUSH_CHANNEL_ID = "push_news"
    const val REMINDER_CHANNEL_ID = "reading_reminders"

    fun ensureDailyBriefChannel(manager: NotificationManager) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel =
                NotificationChannel(
                    DAILY_BRIEF_CHANNEL_ID,
                    "Daily brief",
                    NotificationManager.IMPORTANCE_DEFAULT,
                )
            manager.createNotificationChannel(channel)
        }
    }

    fun ensurePushChannel(manager: NotificationManager) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel =
                NotificationChannel(
                    PUSH_CHANNEL_ID,
                    "EngagePulse updates",
                    NotificationManager.IMPORTANCE_DEFAULT,
                )
            manager.createNotificationChannel(channel)
        }
    }

    fun ensureReminderChannel(manager: NotificationManager) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel =
                NotificationChannel(
                    REMINDER_CHANNEL_ID,
                    "Reading reminders",
                    NotificationManager.IMPORTANCE_DEFAULT,
                )
            manager.createNotificationChannel(channel)
        }
    }
}
