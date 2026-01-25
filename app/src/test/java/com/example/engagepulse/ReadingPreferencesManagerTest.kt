package com.example.engagepulse

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import com.example.engagepulse.data.preferences.ReadingFont
import com.example.engagepulse.data.preferences.ReadingPreferencesManager
import com.example.engagepulse.data.preferences.ReadingTheme
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import java.io.File

class ReadingPreferencesManagerTest {
    @Test
    fun `updates reading preferences`() =
        runTest {
            val file = File.createTempFile("reading", ".preferences_pb").apply { delete() }
            val scope = CoroutineScope(SupervisorJob() + UnconfinedTestDispatcher(testScheduler))
            try {
                val dataStore: DataStore<Preferences> =
                    PreferenceDataStoreFactory.create(
                        scope = scope,
                        produceFile = { file },
                    )
                val manager = ReadingPreferencesManager(dataStore)

                manager.setTextScale(1.2f)
                manager.setTheme(ReadingTheme.Sepia)
                manager.setLineHeight(1.3f)
                manager.setFont(ReadingFont.Serif)

                val prefs = manager.preferences.first()

                assertEquals(1.2f, prefs.textScale)
                assertEquals(ReadingTheme.Sepia, prefs.theme)
                assertEquals(1.3f, prefs.lineHeightScale)
                assertEquals(ReadingFont.Serif, prefs.font)
            } finally {
                scope.cancel()
            }
        }
}
