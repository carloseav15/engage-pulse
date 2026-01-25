package com.example.engagepulse

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.paging.PagingData
import androidx.test.ext.junit.runners.AndroidJUnit4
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
import com.example.engagepulse.ui.screens.HomeScreen
import com.example.engagepulse.ui.state.HomeViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.util.UUID

@RunWith(AndroidJUnit4::class)
class HomeScreenSmokeTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun homeScreenShowsFeedItemTitle() {
        val item =
            ContentItem(
                id = "1",
                title = "Smoke Test Title",
                body = "Body",
                source = "Source",
                section = "general",
                author = "Author",
                publishedAt = "Jan 1, 2026",
                imageUrl = "https://example.com/1.jpg",
                linkUrl = "https://example.com/1",
            )

        val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        val dataStoreFile =
            File(composeRule.activity.cacheDir, "prefs_${UUID.randomUUID()}.preferences_pb")
        val dataStore =
            PreferenceDataStoreFactory.create(
                scope = scope,
                produceFile = { dataStoreFile },
            )
        val entitlementManager = EntitlementManager(dataStore)
        val remoteConfig = FakeRemoteConfigRepository()
        val experimentManager = ExperimentManager(dataStore, remoteConfig, FakeSegmentProvider())
        val recentManager = RecentContentManager(dataStore)
        val streakManager = ReadingStreakManager(dataStore)
        val reminderScheduler = FakeReminderScheduler()
        val referralManager = ReferralManager(dataStore)
        val viewModel =
            HomeViewModel(
                repository = FakeRepository(listOf(item)),
                analytics = FakeAnalytics(),
                remoteConfigRepository = remoteConfig,
                experimentManager = experimentManager,
                recentContentManager = recentManager,
                streakManager = streakManager,
                entitlementManager = entitlementManager,
                reminderScheduler = reminderScheduler,
                referralManager = referralManager,
            )

        composeRule.setContent {
            HomeScreen(
                onOpenDetail = {},
                onOpenFavorites = {},
                onOpenSearch = {},
                onOpenNotificationPrefs = {},
                onOpenCollections = {},
                onOpenPremium = {},
                viewModel = viewModel,
            )
        }

        composeRule.onNodeWithText("Smoke Test Title").assertIsDisplayed()
        scope.cancel()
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

private class FakeRemoteConfigRepository : RemoteConfigRepository {
    override val flagsFlow =
        MutableStateFlow(
            RemoteConfigFlags(
                experimentsEnabled = true,
                experimentsKillSwitch = false,
                homeVariantOverride = Variant.A,
                homeExperimentRolloutPercent = 100,
                homeExperimentLocaleAllowlist = emptySet(),
                showSponsoredCard = false,
                showContinueChip = false,
                enableSearch = false,
                feedCardDensity = FeedCardDensity.Standard,
                offlineBannerEnabled = false,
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
