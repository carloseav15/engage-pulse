package com.example.engagepulse.notifications

import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.engagepulse.MainActivity
import com.example.engagepulse.R
import com.example.engagepulse.data.preferences.NotificationPreferencesManager
import com.example.engagepulse.data.retention.RecentContentManager
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.flow.first

@HiltWorker
class DailyBriefWorker
    @AssistedInject
    constructor(
        @Assisted appContext: Context,
        @Assisted workerParams: WorkerParameters,
        private val notificationPreferencesManager: NotificationPreferencesManager,
        private val recentContentManager: RecentContentManager,
    ) : CoroutineWorker(appContext, workerParams) {
        override suspend fun doWork(): Result {
            val prefs = notificationPreferencesManager.preferences.first()
            if (!prefs.enabled) return Result.success()
            val recentTitle = recentContentManager.recentFlow.first()?.title

            val manager = applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            NotificationChannels.ensureDailyBriefChannel(manager)
            val openIntent = Intent(applicationContext, MainActivity::class.java)
            val openPendingIntent =
                PendingIntent.getActivity(
                    applicationContext,
                    0,
                    openIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
                )

            val notification =
                NotificationCompat.Builder(applicationContext, NotificationChannels.DAILY_BRIEF_CHANNEL_ID)
                    .setSmallIcon(R.drawable.ic_launcher_foreground)
                    .setContentTitle("Your daily brief is ready")
                    .setContentText(recentTitle?.let { "Based on $it" } ?: "Catch up on today’s top stories.")
                    .setContentIntent(openPendingIntent)
                    .setAutoCancel(true)
                    .build()

            manager.notify(NOTIFICATION_ID, notification)
            return Result.success()
        }

        companion object {
            const val NOTIFICATION_ID = 1001
        }
    }
