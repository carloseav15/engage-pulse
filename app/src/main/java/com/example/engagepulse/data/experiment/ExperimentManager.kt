package com.example.engagepulse.data.experiment

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.example.engagepulse.analytics.AnalyticsEvents
import com.example.engagepulse.analytics.AnalyticsParams
import com.example.engagepulse.analytics.AnalyticsTracker
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import java.util.UUID

class ExperimentManager(
    private val dataStore: DataStore<Preferences>,
    private val remoteConfigRepository: RemoteConfigRepository,
    private val segmentProvider: SegmentProvider,
) {
    internal val userIdKey = stringPreferencesKey("experiment_user_id")
    internal val variantKey = stringPreferencesKey("experiment_variant_home_favorite")
    internal val exposureKey = booleanPreferencesKey("experiment_exposed_home_favorite")
    private val measuredKey = booleanPreferencesKey("experiment_measured_home_favorite")
    private val disabledKey = booleanPreferencesKey("experiment_disabled_home_favorite")
    private val localKillSwitchKey = booleanPreferencesKey("experiments_kill_switch_local")

    val homeFavoriteExperimentId: String = HOME_FAVORITE_EXPERIMENT_ID
    private val homeExperimentDefinition =
        ExperimentDefinition(
            id = HOME_FAVORITE_EXPERIMENT_ID,
            primaryMetricEvent = AnalyticsEvents.FAVORITE_TOGGLE,
            primaryMetricParams = mapOf(AnalyticsParams.SOURCE_SCREEN to "home"),
        )

    val variantFlow: Flow<Variant> =
        remoteConfigRepository.flagsFlow
            .map { flags -> flags }
            .flatMapLatest { flags ->
                when {
                    isKillSwitchEnabled(flags) -> {
                        markDisabled()
                        kotlinx.coroutines.flow.flowOf(Variant.A)
                    }
                    !flags.experimentsEnabled -> kotlinx.coroutines.flow.flowOf(Variant.A)
                    !isEligible(flags) -> kotlinx.coroutines.flow.flowOf(Variant.A)
                    flags.homeVariantOverride != null -> kotlinx.coroutines.flow.flowOf(flags.homeVariantOverride)
                    else -> {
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
            }

    suspend fun getVariant(): Variant {
        ensureAssignment()
        val prefs = dataStore.data.first()
        val flags = remoteConfigRepository.flagsFlow.value
        if (isKillSwitchEnabled(flags)) {
            markDisabled()
            return Variant.A
        }
        if (!flags.experimentsEnabled || !isEligible(flags)) return Variant.A
        return flags.homeVariantOverride ?: when (prefs[variantKey]) {
            Variant.B.name -> Variant.B
            else -> Variant.A
        }
    }

    val segmentKey: String
        get() = segmentProvider.current().key

    suspend fun recordExposure(
        analytics: AnalyticsTracker,
        variant: Variant,
    ) {
        val flags = remoteConfigRepository.flagsFlow.value
        if (isKillSwitchEnabled(flags)) {
            markDisabled()
            return
        }
        if (!flags.experimentsEnabled && flags.homeVariantOverride == null) return
        if (!isEligible(flags)) return
        var shouldLog = false
        dataStore.edit { prefs ->
            if (prefs[exposureKey] != true) {
                prefs[exposureKey] = true
                shouldLog = true
            }
        }
        if (shouldLog) {
            analytics.track(
                eventName = AnalyticsEvents.EXPERIMENT_EXPOSURE,
                params =
                    mapOf(
                        AnalyticsParams.EXPERIMENT_ID to homeFavoriteExperimentId,
                        AnalyticsParams.VARIANT to variant.name,
                        AnalyticsParams.SEGMENT to segmentKey,
                    ),
            )
        }
    }

    suspend fun recordMetricForEvent(
        eventName: String,
        params: Map<String, String>,
    ) {
        val definition = homeExperimentDefinition
        if (eventName != definition.primaryMetricEvent) return
        if (!definition.matches(params)) return
        val flags = remoteConfigRepository.flagsFlow.value
        if (isKillSwitchEnabled(flags)) return
        val prefs = dataStore.data.first()
        if (prefs[exposureKey] != true) return
        if (prefs[measuredKey] == true) return
        dataStore.edit { prefsEdit ->
            prefsEdit[measuredKey] = true
        }
    }

    suspend fun setLocalKillSwitch(enabled: Boolean) {
        dataStore.edit { prefs -> prefs[localKillSwitchKey] = enabled }
    }

    suspend fun getLifecycleStage(): ExperimentLifecycleStage {
        val flags = remoteConfigRepository.flagsFlow.value
        if (isKillSwitchEnabled(flags)) return ExperimentLifecycleStage.DISABLED
        val prefs = dataStore.data.first()
        if (prefs[disabledKey] == true) return ExperimentLifecycleStage.DISABLED
        if (prefs[measuredKey] == true) return ExperimentLifecycleStage.MEASURED
        if (prefs[exposureKey] == true) return ExperimentLifecycleStage.EXPOSED
        return if (prefs[variantKey] == null) {
            ExperimentLifecycleStage.ASSIGNED
        } else {
            ExperimentLifecycleStage.ASSIGNED
        }
    }

    private suspend fun isKillSwitchEnabled(flags: RemoteConfigFlags): Boolean {
        if (flags.experimentsKillSwitch) return true
        val prefs = dataStore.data.first()
        return prefs[localKillSwitchKey] == true
    }

    private suspend fun markDisabled() {
        dataStore.edit { prefs -> prefs[disabledKey] = true }
    }

    private suspend fun ensureAssignment() {
        dataStore.edit { prefs ->
            val userId =
                prefs[userIdKey] ?: UUID.randomUUID().toString().also {
                    prefs[userIdKey] = it
                }
            if (prefs[variantKey] == null) {
                val assignment = if (userId.hashCode() % 2 == 0) Variant.A else Variant.B
                prefs[variantKey] = assignment.name
            }
        }
    }

    private suspend fun isEligible(flags: RemoteConfigFlags): Boolean {
        val prefs = dataStore.data.first()
        val userId =
            prefs[userIdKey] ?: UUID.randomUUID().toString().also {
                dataStore.edit { innerPrefs -> innerPrefs[userIdKey] = it }
            }
        val inRollout = isInRollout(userId, flags.homeExperimentRolloutPercent)
        val allowlist = flags.homeExperimentLocaleAllowlist
        if (allowlist.isEmpty()) return inRollout
        val language = segmentProvider.current().language.lowercase()
        return inRollout && allowlist.contains(language)
    }

    private fun isInRollout(
        userId: String,
        percent: Int,
    ): Boolean {
        if (percent <= 0) return false
        if (percent >= 100) return true
        val bucket = kotlin.math.abs(userId.hashCode()) % 100
        return bucket < percent
    }
}

enum class Variant {
    A,
    B,
}

enum class ExperimentLifecycleStage {
    ASSIGNED,
    EXPOSED,
    MEASURED,
    DISABLED,
}

data class ExperimentDefinition(
    val id: String,
    val primaryMetricEvent: String,
    val primaryMetricParams: Map<String, String> = emptyMap(),
) {
    fun matches(params: Map<String, String>): Boolean {
        return primaryMetricParams.all { (key, value) -> params[key] == value }
    }
}

private const val HOME_FAVORITE_EXPERIMENT_ID = "home_favorite_cta"
