package com.example.engagepulse

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import com.example.engagepulse.analytics.AnalyticsTracker
import com.example.engagepulse.data.experiment.ExperimentManager
import com.example.engagepulse.data.experiment.FeedCardDensity
import com.example.engagepulse.data.experiment.RemoteConfigFlags
import com.example.engagepulse.data.experiment.RemoteConfigRepository
import com.example.engagepulse.data.experiment.SegmentProvider
import com.example.engagepulse.data.experiment.UserSegment
import com.example.engagepulse.data.experiment.Variant
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import java.io.File

@OptIn(ExperimentalCoroutinesApi::class)
class ExperimentManagerTest {
    @Test
    fun `assigns same variant for same stored user id`() =
        runTest {
            val file = File.createTempFile("experiment", ".preferences_pb").apply { delete() }
            val scope = CoroutineScope(SupervisorJob() + UnconfinedTestDispatcher(testScheduler))
            try {
                val dataStore: DataStore<Preferences> =
                    PreferenceDataStoreFactory.create(
                        scope = scope,
                        produceFile = { file },
                    )

                val manager =
                    ExperimentManager(
                        dataStore,
                        ExperimentFakeRemoteConfigRepository(),
                        ExperimentFakeSegmentProvider(),
                    )
                dataStore.edit { prefs ->
                    prefs[manager.userIdKey] = "stable-user-id"
                }

                val first = manager.getVariant()
                val second = manager.getVariant()

                val expected = if ("stable-user-id".hashCode() % 2 == 0) Variant.A else Variant.B

                assertEquals(expected, first)
                assertEquals(first, second)
            } finally {
                scope.cancel()
            }
        }

    @Test
    fun `records exposure only once`() =
        runTest {
            val file = File.createTempFile("experiment", ".preferences_pb").apply { delete() }
            val scope = CoroutineScope(SupervisorJob() + UnconfinedTestDispatcher(testScheduler))
            try {
                val dataStore: DataStore<Preferences> =
                    PreferenceDataStoreFactory.create(
                        scope = scope,
                        produceFile = { file },
                    )
                val manager =
                    ExperimentManager(
                        dataStore,
                        ExperimentFakeRemoteConfigRepository(),
                        ExperimentFakeSegmentProvider(),
                    )
                val analytics = RecordingAnalytics()

                val variant = manager.getVariant()
                manager.recordExposure(analytics, variant)
                manager.recordExposure(analytics, variant)

                assertEquals(1, analytics.count)
            } finally {
                scope.cancel()
            }
        }

    @Test
    fun `ineligible segment forces variant A`() =
        runTest {
            val file = File.createTempFile("experiment", ".preferences_pb").apply { delete() }
            val scope = CoroutineScope(SupervisorJob() + UnconfinedTestDispatcher(testScheduler))
            try {
                val dataStore: DataStore<Preferences> =
                    PreferenceDataStoreFactory.create(
                        scope = scope,
                        produceFile = { file },
                    )
                val flags =
                    RemoteConfigFlags(
                        experimentsEnabled = true,
                        experimentsKillSwitch = false,
                        homeVariantOverride = Variant.B,
                        homeExperimentRolloutPercent = 100,
                        homeExperimentLocaleAllowlist = setOf("es"),
                        showSponsoredCard = true,
                        showContinueChip = true,
                        enableSearch = false,
                        feedCardDensity = FeedCardDensity.Standard,
                        offlineBannerEnabled = true,
                        premiumUpsellEnabled = false,
                    )
                val manager =
                    ExperimentManager(
                        dataStore,
                        StaticRemoteConfigRepository(flags),
                        ExperimentFakeSegmentProvider(),
                    )

                val variant = manager.getVariant()

                assertEquals(Variant.A, variant)
            } finally {
                scope.cancel()
            }
        }
}

private class ExperimentFakeRemoteConfigRepository : RemoteConfigRepository {
    override val flagsFlow =
        MutableStateFlow(
            RemoteConfigFlags(
                experimentsEnabled = true,
                experimentsKillSwitch = false,
                homeVariantOverride = null,
                homeExperimentRolloutPercent = 100,
                homeExperimentLocaleAllowlist = emptySet(),
                showSponsoredCard = true,
                showContinueChip = true,
                enableSearch = false,
                feedCardDensity = FeedCardDensity.Standard,
                offlineBannerEnabled = true,
                premiumUpsellEnabled = false,
            ),
        )

    override fun refresh() = Unit
}

private class StaticRemoteConfigRepository(
    flags: RemoteConfigFlags,
) : RemoteConfigRepository {
    override val flagsFlow = MutableStateFlow(flags)

    override fun refresh() = Unit
}

private class ExperimentFakeSegmentProvider : SegmentProvider {
    override fun current(): UserSegment {
        return UserSegment(language = "en", region = "us", sdkInt = 34, deviceTier = "standard")
    }
}

private class RecordingAnalytics : AnalyticsTracker {
    var count: Int = 0

    override fun track(
        eventName: String,
        params: Map<String, String>,
    ) {
        count += 1
    }
}
