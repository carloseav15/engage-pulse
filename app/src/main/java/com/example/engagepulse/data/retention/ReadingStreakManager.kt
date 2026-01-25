package com.example.engagepulse.data.retention

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class ReadingStreakManager(
    private val dataStore: DataStore<Preferences>,
) {
    private val streakKey = intPreferencesKey("reading_streak_count")
    private val lastDateKey = stringPreferencesKey("reading_streak_last_date")

    val streakFlow: Flow<Int> =
        dataStore.data.map { prefs -> prefs[streakKey] ?: 0 }

    suspend fun recordRead(timestampMillis: Long = System.currentTimeMillis()) {
        val today = formatDate(timestampMillis)
        val yesterday = formatYesterday(timestampMillis)
        dataStore.edit { prefs ->
            val lastDate = prefs[lastDateKey]
            val currentStreak = prefs[streakKey] ?: 0
            if (lastDate == today) return@edit
            val nextStreak =
                if (lastDate == yesterday) {
                    currentStreak + 1
                } else {
                    1
                }
            prefs[streakKey] = nextStreak
            prefs[lastDateKey] = today
        }
    }

    private fun formatDate(timestampMillis: Long): String {
        val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        return formatter.format(Date(timestampMillis))
    }

    private fun formatYesterday(timestampMillis: Long): String {
        val calendar = Calendar.getInstance().apply { timeInMillis = timestampMillis }
        calendar.add(Calendar.DAY_OF_YEAR, -1)
        return formatDate(calendar.timeInMillis)
    }
}
