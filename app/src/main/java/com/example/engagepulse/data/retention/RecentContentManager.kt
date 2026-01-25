package com.example.engagepulse.data.retention

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RecentContentManager(
    private val dataStore: DataStore<Preferences>,
) {
    private val idKey = stringPreferencesKey("recent_content_id")
    private val titleKey = stringPreferencesKey("recent_content_title")

    val recentFlow: Flow<RecentContent?> =
        dataStore.data.map { prefs ->
            val id = prefs[idKey]
            val title = prefs[titleKey]
            if (id.isNullOrBlank() || title.isNullOrBlank()) null else RecentContent(id, title)
        }

    suspend fun setRecent(
        id: String,
        title: String,
    ) {
        dataStore.edit { prefs ->
            prefs[idKey] = id
            prefs[titleKey] = title
        }
    }
}

data class RecentContent(
    val id: String,
    val title: String,
)
