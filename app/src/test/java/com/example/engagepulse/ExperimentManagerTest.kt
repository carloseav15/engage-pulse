package com.example.engagepulse

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.edit
import com.example.engagepulse.data.experiment.ExperimentManager
import com.example.engagepulse.data.experiment.Variant
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.CoroutineScope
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

            val manager = ExperimentManager(dataStore)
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
