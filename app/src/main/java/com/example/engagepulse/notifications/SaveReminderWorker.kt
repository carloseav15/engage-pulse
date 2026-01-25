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
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.flow.first

@HiltWorker
class SaveReminderWorker
    @AssistedInject
    constructor(
        @Assisted appContext: Context,
        @Assisted workerParams: WorkerParameters,
        private val notificationPreferencesManager: NotificationPreferencesManager,
    ) : CoroutineWorker(appContext, workerParams) {
        override suspend fun doWork(): Result {
            val prefs = notificationPreferencesManager.preferences.first()
            if (!prefs.enabled) return Result.success()

            val title = inputData.getString(KEY_CONTENT_TITLE).orEmpty()
            if (title.isBlank()) return Result.success()

            val manager = applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            NotificationChannels.ensureReminderChannel(manager)
            val openIntent = Intent(applicationContext, MainActivity::class.java)
            val openPendingIntent =
                PendingIntent.getActivity(
                    applicationContext,
                    0,
                    openIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
                )
            val notification =
                NotificationCompat.Builder(applicationContext, NotificationChannels.REMINDER_CHANNEL_ID)
                    .setSmallIcon(R.drawable.ic_launcher_foreground)
                    .setContentTitle("Finish reading")
                    .setContentText(title.take(64))
                    .setContentIntent(openPendingIntent)
                    .setAutoCancel(true)
                    .build()

            manager.notify(inputData.getString(KEY_CONTENT_ID)?.hashCode() ?: 2001, notification)
            return Result.success()
        }

        companion object {
            const val KEY_CONTENT_ID = "content_id"
            const val KEY_CONTENT_TITLE = "content_title"
        }
    }
