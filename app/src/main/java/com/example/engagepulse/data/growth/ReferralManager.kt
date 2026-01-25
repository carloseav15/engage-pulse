package com.example.engagepulse.data.growth

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ReferralManager
    @Inject
    constructor(
        private val dataStore: DataStore<Preferences>,
    ) {
        private val codeKey = stringPreferencesKey("referral_code")

        val codeFlow: Flow<String?> =
            dataStore.data.map { prefs ->
                prefs[codeKey]
            }

        suspend fun ensureCode(): String {
            val existing =
                dataStore.data.map { prefs -> prefs[codeKey] }.firstOrNull()
            if (!existing.isNullOrBlank()) return existing
            val generated = UUID.randomUUID().toString().replace("-", "").take(8)
            dataStore.edit { prefs ->
                prefs[codeKey] = generated
            }
            return generated
        }
    }
