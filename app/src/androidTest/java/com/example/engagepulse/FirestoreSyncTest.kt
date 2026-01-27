package com.example.engagepulse

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.engagepulse.data.local.ContentDatabase
import com.example.engagepulse.data.sync.CloudSyncManager
import com.example.engagepulse.data.sync.UserSessionManager
import com.example.engagepulse.observability.CrashReporter
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeout
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assume.assumeTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class FirestoreSyncTest {
    private lateinit var database: ContentDatabase

    @Before
    fun setUp() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        FirebaseApp.initializeApp(context)
        database =
            Room.inMemoryDatabaseBuilder(
                context,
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
    fun syncDownPullsCollectionsAndFavoritesFromEmulator() =
        runBlocking {
            val auth = FirebaseAuth.getInstance()
            val firestore = FirebaseFirestore.getInstance()
            auth.useEmulator("10.0.2.2", 9099)
            firestore.useEmulator("10.0.2.2", 8080)

            val signedIn =
                try {
                    withTimeout(5_000) {
                        auth.signInAnonymously().await()
                        true
                    }
                } catch (_: Exception) {
                    false
                }
            assumeTrue("Firestore emulator not available", signedIn)

            val uid = auth.currentUser?.uid ?: return@runBlocking
            val userRef = firestore.collection("users").document(uid)
            userRef.collection("collections")
                .document("col1")
                .set(mapOf("name" to "My Collection", "createdAt" to 1L))
                .await()
            userRef.collection("collections")
                .document("col1")
                .collection("items")
                .document("content1")
                .set(mapOf("addedAt" to 1L))
                .await()
            userRef.collection("favorites")
                .document("content1")
                .set(mapOf("createdAt" to 1L))
                .await()

            val authManager = UserSessionManager(auth)
            val syncManager =
                CloudSyncManager(
                    authManager = authManager,
                    firestore = firestore,
                    database = database,
                    crashReporter = FakeCrashReporter(),
                )
            syncManager.syncDown()

            val collection = database.collectionDao().getCollection("col1")
            val itemCount = database.collectionDao().collectionItemCount("col1")
            val favoriteIds = database.favoriteDao().getFavoriteIds()

            assertNotNull(collection)
            assertEquals(1, itemCount)
            assertEquals(listOf("content1"), favoriteIds)
        }
}

private class FakeCrashReporter : CrashReporter {
    override fun setEnabled(enabled: Boolean) = Unit

    override fun log(message: String) = Unit

    override fun recordException(
        throwable: Throwable,
        context: Map<String, String>,
    ) = Unit
}
