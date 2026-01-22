package com.example.engagepulse

import androidx.paging.PagingData
import com.example.engagepulse.analytics.AnalyticsTracker
import com.example.engagepulse.data.experiment.Variant
import com.example.engagepulse.domain.model.ContentItem
import com.example.engagepulse.domain.repository.ContentRepository
import com.example.engagepulse.ui.state.HomeUiState
import com.example.engagepulse.ui.state.HomeViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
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

        val viewModel = HomeViewModel(
            repository = repository,
            analytics = analytics,
            variantSource = flowOf(Variant.A),
            recentSource = flowOf(null)
        )

        advanceUntilIdle()

        assertTrue(viewModel.uiState.value is HomeUiState.Content)
    }
}

private class FakeRepository(
    private val feed: List<ContentItem>
) : ContentRepository {
    override fun observeFeed(section: String?): Flow<PagingData<ContentItem>> =
        flowOf(PagingData.from(feed))

    override fun observeFavorites(): Flow<PagingData<ContentItem>> = flowOf(PagingData.from(emptyList()))

    override suspend fun refresh() = Unit

    override suspend fun hasCachedContent(): Boolean = feed.isNotEmpty()

    override suspend fun getById(id: String): ContentItem? = feed.firstOrNull { it.id == id }

    override suspend fun toggleFavorite(id: String, isFavorite: Boolean) = Unit
}

private class FakeAnalytics : AnalyticsTracker {
    override fun track(eventName: String, params: Map<String, String>) = Unit
}
