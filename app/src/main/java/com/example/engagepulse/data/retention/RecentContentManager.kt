package com.example.engagepulse.data.retention

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RecentContentManager(
    private val dataStore: DataStore<Preferences>,
) {
    private val idKey = stringPreferencesKey("recent_content_id")
    private val titleKey = stringPreferencesKey("recent_content_title")
    private val lastReadAtKey = longPreferencesKey("recent_content_last_read_at")

    val recentFlow: Flow<RecentContent?> =
        dataStore.data.map { prefs ->
            val id = prefs[idKey]
            val title = prefs[titleKey]
            val lastReadAt = prefs[lastReadAtKey]
            if (id.isNullOrBlank() || title.isNullOrBlank() || lastReadAt == null) {
                null
            } else {
                RecentContent(id, title, lastReadAt)
            }
        }

    suspend fun setRecent(
        id: String,
        title: String,
        lastReadAt: Long,
    ) {
        dataStore.edit { prefs ->
            prefs[idKey] = id
            prefs[titleKey] = title
            prefs[lastReadAtKey] = lastReadAt
        }
    }
}

data class RecentContent(
    val id: String,
    val title: String,
    val lastReadAt: Long,
)
