package com.example.engagepulse

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.paging.PagingData
import com.example.engagepulse.analytics.AnalyticsTracker
import com.example.engagepulse.data.experiment.ExperimentManager
import com.example.engagepulse.data.experiment.FeedCardDensity
import com.example.engagepulse.data.experiment.RemoteConfigFlags
import com.example.engagepulse.data.experiment.RemoteConfigRepository
import com.example.engagepulse.data.experiment.Variant
import com.example.engagepulse.data.retention.RecentContentManager
import com.example.engagepulse.domain.model.ContentItem
import com.example.engagepulse.domain.repository.ContentRepository
import com.example.engagepulse.ui.state.HomeUiState
import com.example.engagepulse.ui.state.HomeViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.File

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
    fun `when repository returns paging data, ui state becomes content`() = runTest {
        val repository = FakeRepository(
            feed = listOf(
                ContentItem(
                    id = "1",
                    title = "Title",
                    body = "Body",
                    source = "Source",
                    author = "Author",
                    publishedAt = "Jan 1, 2026",
                    imageUrl = "https://example.com/1.jpg",
                    linkUrl = "https://example.com/1"
                )
            )
        )
        val analytics = FakeAnalytics()
        val dataStore = PreferenceDataStoreFactory.create(
            produceFile = {
                File.createTempFile("engagepulse_test", ".preferences")
            }
        )
        val remoteConfig = FakeRemoteConfigRepository()
        val experimentManager = ExperimentManager(dataStore, remoteConfig)
        val recentManager = RecentContentManager(dataStore)

        val viewModel = HomeViewModel(
            repository = repository,
            analytics = analytics,
            remoteConfigRepository = remoteConfig,
            experimentManager = experimentManager,
            recentContentManager = recentManager
        )

        advanceUntilIdle()

        assertTrue(viewModel.uiState.value is HomeUiState.Content)
    }
}

private class FakeRepository(
    private val feed: List<ContentItem>
) : ContentRepository {
    override fun observeFeed(section: String?, query: String?): Flow<PagingData<ContentItem>> =
        flowOf(PagingData.from(feed))

    override fun observeSearch(query: String): Flow<PagingData<ContentItem>> =
        flowOf(PagingData.from(feed))

    override fun observeFavorites(): Flow<PagingData<ContentItem>> = flowOf(PagingData.from(emptyList()))

    override fun observeHistory(): Flow<PagingData<ContentItem>> = flowOf(PagingData.from(emptyList()))

    override suspend fun refresh() = Unit

    override suspend fun hasCachedContent(): Boolean = feed.isNotEmpty()

    override suspend fun getById(id: String): ContentItem? = feed.firstOrNull { it.id == id }

    override suspend fun toggleFavorite(id: String, isFavorite: Boolean) = Unit

    override suspend fun markRead(id: String, readAt: Long) = Unit
}

private class FakeAnalytics : AnalyticsTracker {
    override fun track(eventName: String, params: Map<String, String>) = Unit
}

private class FakeRemoteConfigRepository : RemoteConfigRepository {
    override val flagsFlow = MutableStateFlow(
        RemoteConfigFlags(
            homeVariantOverride = Variant.A,
            showSponsoredCard = true,
            showContinueChip = true,
            enableSearch = false,
            feedCardDensity = FeedCardDensity.Standard,
            offlineBannerEnabled = true
        )
    )

    override fun refresh() = Unit
}
