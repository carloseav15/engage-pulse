package com.example.engagepulse

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.paging.PagingData
import com.example.engagepulse.analytics.AnalyticsEvents
import com.example.engagepulse.analytics.AnalyticsTracker
import com.example.engagepulse.data.billing.EntitlementManager
import com.example.engagepulse.data.experiment.ExperimentManager
import com.example.engagepulse.data.experiment.FeedCardDensity
import com.example.engagepulse.data.experiment.RemoteConfigFlags
import com.example.engagepulse.data.experiment.RemoteConfigRepository
import com.example.engagepulse.data.experiment.SegmentProvider
import com.example.engagepulse.data.experiment.UserSegment
import com.example.engagepulse.data.experiment.Variant
import com.example.engagepulse.data.growth.ReferralManager
import com.example.engagepulse.data.retention.ReadingStreakManager
import com.example.engagepulse.data.retention.RecentContentManager
import com.example.engagepulse.domain.model.ContentItem
import com.example.engagepulse.domain.repository.ContentRepository
import com.example.engagepulse.notifications.ReminderScheduler
import com.example.engagepulse.ui.state.HomeUiState
import com.example.engagepulse.ui.state.HomeViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.File
import java.util.UUID

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {
    private val dispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `when repository returns paging data, ui state becomes content`() =
        runTest {
            val repository =
                FakeRepository(
                    feed =
                        listOf(
                            ContentItem(
                                id = "1",
                                title = "Title",
                                body = "Body",
                                source = "Source",
                                section = "Technology",
                                author = "Author",
                                publishedAt = "Jan 1, 2026",
                                imageUrl = "https://example.com/1.jpg",
                                linkUrl = "https://example.com/1",
                            ),
                        ),
                )
            val analytics = FakeAnalytics()
            val tempDir = createTempDir(prefix = "engagepulse_test")
            val dataStoreFile = File(tempDir, "prefs_${UUID.randomUUID()}.preferences_pb")
            val scope = CoroutineScope(SupervisorJob() + UnconfinedTestDispatcher(testScheduler))
            try {
                val dataStore =
                    PreferenceDataStoreFactory.create(
                        scope = scope,
                        produceFile = { dataStoreFile },
                    )
                val entitlementManager = EntitlementManager(dataStore)
                val remoteConfig = FakeRemoteConfigRepository()
                val experimentManager =
                    ExperimentManager(dataStore, remoteConfig, FakeSegmentProvider())
                val recentManager = RecentContentManager(dataStore)
                val streakManager = ReadingStreakManager(dataStore)
                val reminderScheduler = FakeReminderScheduler()
                val referralManager = ReferralManager(dataStore)

                val viewModel =
                    HomeViewModel(
                        repository = repository,
                        analytics = analytics,
                        remoteConfigRepository = remoteConfig,
                        experimentManager = experimentManager,
                        recentContentManager = recentManager,
                        streakManager = streakManager,
                        entitlementManager = entitlementManager,
                        reminderScheduler = reminderScheduler,
                        referralManager = referralManager,
                    )

                advanceUntilIdle()

                assertTrue(viewModel.uiState.value is HomeUiState.Content)
            } finally {
                scope.cancel()
            }
        }

    @Test
    fun `when repository throws, ui state becomes error`() =
        runTest {
            val repository = ThrowingRepository()
            val analytics = FakeAnalytics()
            val tempDir = createTempDir(prefix = "engagepulse_test")
            val dataStoreFile = File(tempDir, "prefs_${UUID.randomUUID()}.preferences_pb")
            val scope = CoroutineScope(SupervisorJob() + UnconfinedTestDispatcher(testScheduler))
            try {
                val dataStore =
                    PreferenceDataStoreFactory.create(
                        scope = scope,
                        produceFile = { dataStoreFile },
                    )
                val entitlementManager = EntitlementManager(dataStore)
                val remoteConfig = FakeRemoteConfigRepository()
                val experimentManager =
                    ExperimentManager(dataStore, remoteConfig, FakeSegmentProvider())
                val recentManager = RecentContentManager(dataStore)
                val streakManager = ReadingStreakManager(dataStore)
                val reminderScheduler = FakeReminderScheduler()
                val referralManager = ReferralManager(dataStore)

                val viewModel =
                    HomeViewModel(
                        repository = repository,
                        analytics = analytics,
                        remoteConfigRepository = remoteConfig,
                        experimentManager = experimentManager,
                        recentContentManager = recentManager,
                        streakManager = streakManager,
                        entitlementManager = entitlementManager,
                        reminderScheduler = reminderScheduler,
                        referralManager = referralManager,
                    )

                val state = viewModel.uiState.value as HomeUiState.Content
                state.pagingData.first()
                advanceUntilIdle()

                assertTrue(viewModel.uiState.value is HomeUiState.Error)
            } finally {
                scope.cancel()
            }
        }

    @Test
    fun `trackFeedLoaded dispatches analytics event`() =
        runTest {
            val repository = FakeRepository(feed = emptyList())
            val analytics = HomeRecordingAnalytics()
            val tempDir = createTempDir(prefix = "engagepulse_test")
            val dataStoreFile = File(tempDir, "prefs_${UUID.randomUUID()}.preferences_pb")
            val scope = CoroutineScope(SupervisorJob() + UnconfinedTestDispatcher(testScheduler))
            try {
                val dataStore =
                    PreferenceDataStoreFactory.create(
                        scope = scope,
                        produceFile = { dataStoreFile },
                    )
                val entitlementManager = EntitlementManager(dataStore)
                val remoteConfig = FakeRemoteConfigRepository()
                val experimentManager =
                    ExperimentManager(dataStore, remoteConfig, FakeSegmentProvider())
                val recentManager = RecentContentManager(dataStore)
                val streakManager = ReadingStreakManager(dataStore)
                val reminderScheduler = FakeReminderScheduler()
                val referralManager = ReferralManager(dataStore)

                val viewModel =
                    HomeViewModel(
                        repository = repository,
                        analytics = analytics,
                        remoteConfigRepository = remoteConfig,
                        experimentManager = experimentManager,
                        recentContentManager = recentManager,
                        streakManager = streakManager,
                        entitlementManager = entitlementManager,
                        reminderScheduler = reminderScheduler,
                        referralManager = referralManager,
                    )

                viewModel.trackFeedLoaded(5)

                assertTrue(analytics.events.contains(AnalyticsEvents.CONTENT_IMPRESSION))
            } finally {
                scope.cancel()
            }
        }
}

private class FakeRepository(
    private val feed: List<ContentItem>,
) : ContentRepository {
    override fun observeFeed(
        section: String?,
        query: String?,
    ): Flow<PagingData<ContentItem>> = flowOf(PagingData.from(feed))

    override fun observeSearch(query: String): Flow<PagingData<ContentItem>> = flowOf(PagingData.from(feed))

    override fun observePersonalizedFeed(): Flow<PagingData<ContentItem>> = flowOf(PagingData.from(feed))

    override fun observeFavorites(): Flow<PagingData<ContentItem>> = flowOf(PagingData.from(emptyList()))

    override fun observeHistory(): Flow<PagingData<ContentItem>> = flowOf(PagingData.from(emptyList()))

    override fun observeCollections(): Flow<List<com.example.engagepulse.data.local.CollectionSummary>> =
        flowOf(emptyList())

    override fun observeCollectionItems(collectionId: String): Flow<PagingData<ContentItem>> =
        flowOf(PagingData.from(emptyList()))

    override suspend fun refresh(force: Boolean) = Unit

    override suspend fun hasCachedContent(): Boolean = feed.isNotEmpty()

    override suspend fun isCacheFresh(): Boolean = feed.isNotEmpty()

    override suspend fun getById(id: String): ContentItem? = feed.firstOrNull { it.id == id }

    override suspend fun toggleFavorite(
        id: String,
        isFavorite: Boolean,
    ) = Unit

    override suspend fun markRead(
        id: String,
        readAt: Long,
    ) = Unit

    override suspend fun createCollection(name: String): String = ""

    override suspend fun addToCollection(
        contentId: String,
        collectionId: String,
    ) = Unit

    override suspend fun removeFromCollection(
        contentId: String,
        collectionId: String,
    ) = Unit

    override suspend fun getCollectionsForContent(
        contentId: String,
    ): List<com.example.engagepulse.data.local.CollectionEntity> = emptyList()
}

private class FakeAnalytics : AnalyticsTracker {
    override fun track(
        eventName: String,
        params: Map<String, String>,
    ) = Unit
}

private class HomeRecordingAnalytics : AnalyticsTracker {
    val events = mutableListOf<String>()

    override fun track(
        eventName: String,
        params: Map<String, String>,
    ) {
        events += eventName
    }
}

private class ThrowingRepository : ContentRepository {
    override fun observeFeed(
        section: String?,
        query: String?,
    ): Flow<PagingData<ContentItem>> = throw IllegalStateException("boom")

    override fun observeSearch(query: String): Flow<PagingData<ContentItem>> = flowOf(PagingData.empty())

    override fun observePersonalizedFeed(): Flow<PagingData<ContentItem>> = flowOf(PagingData.empty())

    override fun observeFavorites(): Flow<PagingData<ContentItem>> = flowOf(PagingData.empty())

    override fun observeHistory(): Flow<PagingData<ContentItem>> = flowOf(PagingData.empty())

    override fun observeCollections(): Flow<List<com.example.engagepulse.data.local.CollectionSummary>> =
        flowOf(emptyList())

    override fun observeCollectionItems(collectionId: String): Flow<PagingData<ContentItem>> =
        flowOf(PagingData.empty())

    override suspend fun refresh(force: Boolean) = Unit

    override suspend fun hasCachedContent(): Boolean = false

    override suspend fun isCacheFresh(): Boolean = false

    override suspend fun getById(id: String): ContentItem? = null

    override suspend fun toggleFavorite(
        id: String,
        isFavorite: Boolean,
    ) = Unit

    override suspend fun markRead(
        id: String,
        readAt: Long,
    ) = Unit

    override suspend fun createCollection(name: String): String = ""

    override suspend fun addToCollection(
        contentId: String,
        collectionId: String,
    ) = Unit

    override suspend fun removeFromCollection(
        contentId: String,
        collectionId: String,
    ) = Unit

    override suspend fun getCollectionsForContent(
        contentId: String,
    ): List<com.example.engagepulse.data.local.CollectionEntity> = emptyList()
}

private class FakeRemoteConfigRepository : RemoteConfigRepository {
    override val flagsFlow =
        MutableStateFlow(
            RemoteConfigFlags(
                experimentsEnabled = true,
                experimentsKillSwitch = false,
                homeVariantOverride = Variant.A,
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

private class FakeSegmentProvider : SegmentProvider {
    override fun current(): UserSegment {
        return UserSegment(language = "en", region = "us", sdkInt = 34, deviceTier = "standard")
    }
}

private class FakeReminderScheduler : ReminderScheduler {
    override fun scheduleSaveReminder(
        contentId: String,
        title: String,
    ) = Unit

    override fun cancelSaveReminder(contentId: String) = Unit
}
