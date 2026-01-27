package com.example.engagepulse.data.preferences

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class OnboardingManager(
    private val dataStore: DataStore<Preferences>,
) {
    private val completedKey = booleanPreferencesKey("onboarding_completed")
    private val interestsKey = stringPreferencesKey("onboarding_interests")

    val onboardingCompleted: Flow<Boolean> =
        dataStore.data.map { prefs ->
            prefs[completedKey] ?: false
        }

    // Signals that we've received at least one DataStore emission.
    val onboardingReady: Flow<Boolean> =
        dataStore.data.map { true }

    val interests: Flow<List<String>> =
        dataStore.data.map { prefs ->
            val raw = prefs[interestsKey].orEmpty()
            if (raw.isBlank()) emptyList() else raw.split("|").filter { it.isNotBlank() }
        }

    suspend fun complete(interests: List<String>) {
        dataStore.edit { prefs ->
            prefs[completedKey] = true
            prefs[interestsKey] = interests.joinToString("|")
        }
    }
}
