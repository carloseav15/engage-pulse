package com.example.engagepulse.notifications

interface ReminderScheduler {
    fun scheduleSaveReminder(
        contentId: String,
        title: String,
    )

    fun cancelSaveReminder(contentId: String)
}
