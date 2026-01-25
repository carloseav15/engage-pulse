package com.example.engagepulse.data.billing

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class EntitlementManager
    @Inject
    constructor(
        private val dataStore: DataStore<Preferences>,
    ) {
        private val premiumKey = booleanPreferencesKey("entitlement_premium")

        val isPremium: Flow<Boolean> =
            dataStore.data
                .map { prefs -> prefs[premiumKey] == true }
                .distinctUntilChanged()

        suspend fun setPremium(enabled: Boolean) {
            dataStore.edit { prefs -> prefs[premiumKey] = enabled }
        }
    }
