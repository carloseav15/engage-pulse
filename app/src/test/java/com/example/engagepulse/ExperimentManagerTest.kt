package com.example.engagepulse

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.edit
import com.example.engagepulse.data.experiment.ExperimentManager
import com.example.engagepulse.data.experiment.FeedCardDensity
import com.example.engagepulse.data.experiment.RemoteConfigFlags
import com.example.engagepulse.data.experiment.RemoteConfigRepository
import com.example.engagepulse.data.experiment.Variant
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import org.junit.Assert.assertEquals
import org.junit.Test
import java.io.File

@OptIn(ExperimentalCoroutinesApi::class)
class ExperimentManagerTest {
    @Test
    fun `assigns same variant for same stored user id`() = runTest {
        val file = File.createTempFile("experiment", ".preferences_pb").apply { delete() }
        val scope = CoroutineScope(SupervisorJob() + UnconfinedTestDispatcher(testScheduler))
        try {
            val dataStore: DataStore<Preferences> = PreferenceDataStoreFactory.create(
                scope = scope,
                produceFile = { file }
            )

            val manager = ExperimentManager(dataStore, FakeRemoteConfigRepository())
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
}

private class FakeRemoteConfigRepository : RemoteConfigRepository {
    override val flagsFlow = MutableStateFlow(
        RemoteConfigFlags(
            homeVariantOverride = null,
            showSponsoredCard = true,
            showContinueChip = true,
            enableSearch = false,
            feedCardDensity = FeedCardDensity.Standard,
            offlineBannerEnabled = true
        )
    )

    override fun refresh() = Unit
}
