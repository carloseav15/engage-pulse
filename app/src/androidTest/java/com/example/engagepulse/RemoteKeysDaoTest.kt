package com.example.engagepulse

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.engagepulse.data.local.ContentDatabase
import com.example.engagepulse.data.local.RemoteKeys
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class RemoteKeysDaoTest {
    private lateinit var database: ContentDatabase

    @Before
    fun setUp() {
        database =
            Room.inMemoryDatabaseBuilder(
                InstrumentationRegistry.getInstrumentation().targetContext,
                ContentDatabase::class.java,
            )
                .allowMainThreadQueries()
                .build()
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun `remote keys are isolated by stream key`() =
        runBlocking {
            val keysDao = database.remoteKeysDao()
            val keyA =
                RemoteKeys(
                    contentId = "id1",
                    streamKey = "feed|section=latest|query=",
                    prevKey = null,
                    nextKey = 2,
                )
            val keyB =
                RemoteKeys(
                    contentId = "id1",
                    streamKey = "feed|section=tech|query=",
                    prevKey = null,
                    nextKey = 3,
                )

            keysDao.insertAll(listOf(keyA, keyB))

            val latest = keysDao.remoteKeysById("id1", "feed|section=latest|query=")
            val tech = keysDao.remoteKeysById("id1", "feed|section=tech|query=")

            assertEquals(2, latest?.nextKey)
            assertEquals(3, tech?.nextKey)
        }

    @Test
    fun `clearRemoteKeys clears only the requested stream`() =
        runBlocking {
            val keysDao = database.remoteKeysDao()
            keysDao.insertAll(
                listOf(
                    RemoteKeys("id1", "feed|section=latest|query=", null, 2),
                    RemoteKeys("id2", "feed|section=tech|query=", null, 2),
                ),
            )

            keysDao.clearRemoteKeys("feed|section=latest|query=")

            assertNull(keysDao.remoteKeysById("id1", "feed|section=latest|query="))
            assertEquals(2, keysDao.remoteKeysById("id2", "feed|section=tech|query=")?.nextKey)
        }
}
