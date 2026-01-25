package com.example.engagepulse.notifications

import android.content.Context
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import java.util.Calendar
import java.util.concurrent.TimeUnit

class NotificationScheduler(
    private val context: Context,
) : ReminderScheduler {
    fun scheduleDaily(
        hour: Int,
        minute: Int,
    ) {
        val delay = computeInitialDelayMillis(hour, minute)
        val request =
            PeriodicWorkRequestBuilder<DailyBriefWorker>(24, TimeUnit.HOURS)
                .setInitialDelay(delay, TimeUnit.MILLISECONDS)
                .build()
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            UNIQUE_WORK_NAME,
            ExistingPeriodicWorkPolicy.UPDATE,
            request,
        )
    }

    fun cancelDaily() {
        WorkManager.getInstance(context).cancelUniqueWork(UNIQUE_WORK_NAME)
    }

    override fun scheduleSaveReminder(
        contentId: String,
        title: String,
    ) {
        val request =
            OneTimeWorkRequestBuilder<SaveReminderWorker>()
                .setInitialDelay(REMINDER_DELAY_HOURS, TimeUnit.HOURS)
                .setInputData(
                    workDataOf(
                        SaveReminderWorker.KEY_CONTENT_ID to contentId,
                        SaveReminderWorker.KEY_CONTENT_TITLE to title,
                    ),
                )
                .build()
        WorkManager.getInstance(context).enqueueUniqueWork(
            reminderWorkName(contentId),
            ExistingWorkPolicy.REPLACE,
            request,
        )
    }

    override fun cancelSaveReminder(contentId: String) {
        WorkManager.getInstance(context).cancelUniqueWork(reminderWorkName(contentId))
    }

    private fun computeInitialDelayMillis(
        hour: Int,
        minute: Int,
    ): Long {
        val now = Calendar.getInstance()
        val next =
            Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, hour)
                set(Calendar.MINUTE, minute)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
                if (before(now)) {
                    add(Calendar.DAY_OF_YEAR, 1)
                }
            }
        return next.timeInMillis - now.timeInMillis
    }

    companion object {
        private const val UNIQUE_WORK_NAME = "daily_brief_worker"
        private const val REMINDER_DELAY_HOURS = 6L
    }

    private fun reminderWorkName(contentId: String): String = "save_reminder_$contentId"
}
