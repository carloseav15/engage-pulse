package com.example.engagepulse

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import com.example.engagepulse.data.preferences.OnboardingManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class OnboardingManagerTest {
    @Test
    fun `complete stores interests and completion flag`() =
        runTest {
            val file = File.createTempFile("onboarding", ".preferences_pb").apply { delete() }
            val scope = CoroutineScope(SupervisorJob() + UnconfinedTestDispatcher(testScheduler))
            try {
                val dataStore: DataStore<Preferences> =
                    PreferenceDataStoreFactory.create(
                        scope = scope,
                        produceFile = { file },
                    )
                val manager = OnboardingManager(dataStore)

                manager.complete(listOf("Tech", "Science"))

                val completed = manager.onboardingCompleted.first()
                val interests = manager.interests.first()

                assertTrue(completed)
                assertEquals(listOf("Tech", "Science"), interests)
            } finally {
                scope.cancel()
            }
        }
}
