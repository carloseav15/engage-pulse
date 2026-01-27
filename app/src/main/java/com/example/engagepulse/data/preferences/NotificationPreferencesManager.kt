package com.example.engagepulse.data.preferences

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

data class NotificationPreferences(
    val enabled: Boolean,
    val hour: Int,
    val minute: Int,
)

class NotificationPreferencesManager(
    private val dataStore: DataStore<Preferences>,
) {
    private val enabledKey = booleanPreferencesKey("daily_brief_enabled")
    private val hourKey = intPreferencesKey("daily_brief_hour")
    private val minuteKey = intPreferencesKey("daily_brief_minute")
    private val prefsSeenKey = booleanPreferencesKey("notifications_prefs_seen")

    val preferences: Flow<NotificationPreferences> =
        dataStore.data.map { prefs ->
            NotificationPreferences(
                enabled = prefs[enabledKey] ?: false,
                hour = prefs[hourKey] ?: 7,
                minute = prefs[minuteKey] ?: 30,
            )
        }

    val prefsSeen: Flow<Boolean> =
        dataStore.data.map { prefs ->
            prefs[prefsSeenKey] ?: false
        }

    suspend fun setEnabled(enabled: Boolean) {
        dataStore.edit { prefs -> prefs[enabledKey] = enabled }
    }

    suspend fun setTime(
        hour: Int,
        minute: Int,
    ) {
        dataStore.edit { prefs ->
            prefs[hourKey] = hour
            prefs[minuteKey] = minute
        }
    }

    suspend fun markPrefsSeen() {
        dataStore.edit { prefs -> prefs[prefsSeenKey] = true }
    }
}
