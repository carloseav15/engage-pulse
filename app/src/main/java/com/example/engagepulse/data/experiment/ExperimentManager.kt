package com.example.engagepulse.data.experiment

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import java.util.UUID

class ExperimentManager(
    private val dataStore: DataStore<Preferences>,
    private val remoteConfigRepository: RemoteConfigRepository
) {
    internal val userIdKey = stringPreferencesKey("experiment_user_id")
    internal val variantKey = stringPreferencesKey("experiment_variant_home_favorite")

    val variantFlow: Flow<Variant> = remoteConfigRepository.flagsFlow
        .map { it.homeVariantOverride }
        .flatMapLatest { override ->
            if (override != null) {
                kotlinx.coroutines.flow.flowOf(override)
            } else {
                dataStore.data
                    .map { prefs ->
                        when (prefs[variantKey]) {
                            Variant.B.name -> Variant.B
                            Variant.A.name -> Variant.A
                            else -> Variant.A
                        }
                    }
                    .onStart { ensureAssignment() }
            }
        }

    suspend fun getVariant(): Variant {
        ensureAssignment()
        val prefs = dataStore.data.first()
        return remoteConfigRepository.flagsFlow.value.homeVariantOverride ?: when (prefs[variantKey]) {
            Variant.B.name -> Variant.B
            else -> Variant.A
        }
    }

    private suspend fun ensureAssignment() {
        dataStore.edit { prefs ->
            val userId = prefs[userIdKey] ?: UUID.randomUUID().toString().also {
                prefs[userIdKey] = it
            }
            if (prefs[variantKey] == null) {
                val assignment = if (userId.hashCode() % 2 == 0) Variant.A else Variant.B
                prefs[variantKey] = assignment.name
            }
        }
    }
}

enum class Variant {
    A,
    B
}
