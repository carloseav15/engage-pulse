package com.example.engagepulse

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import com.example.engagepulse.data.preferences.NotificationPreferencesManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import java.io.File

class NotificationPreferencesManagerTest {
    @Test
    fun `stores notification schedule`() =
        runTest {
            val file = File.createTempFile("notifications", ".preferences_pb").apply { delete() }
            val scope = CoroutineScope(SupervisorJob() + UnconfinedTestDispatcher(testScheduler))
            try {
                val dataStore: DataStore<Preferences> =
                    PreferenceDataStoreFactory.create(
                        scope = scope,
                        produceFile = { file },
                    )
                val manager = NotificationPreferencesManager(dataStore)

                manager.setEnabled(true)
                manager.setTime(6, 45)

                val prefs = manager.preferences.first()

                assertEquals(true, prefs.enabled)
                assertEquals(6, prefs.hour)
                assertEquals(45, prefs.minute)
            } finally {
                scope.cancel()
            }
        }
}
