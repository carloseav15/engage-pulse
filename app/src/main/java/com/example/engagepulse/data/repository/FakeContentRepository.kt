package com.example.engagepulse.data.repository

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import com.example.engagepulse.domain.model.ContentItem
import com.example.engagepulse.domain.repository.ContentRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

class FakeContentRepository : ContentRepository {
    private val items =
        List(24) { index ->
            val id = (index + 1).toString().padStart(2, '0')
            ContentItem(
                id = id,
                title = "EngagePulse Story #$id",
                body = "Offline-first insight for item $id. This is placeholder content for the feed.",
                source = listOf("ReachMobi Labs", "Pulse Desk", "Mobile Now")[index % 3],
                section = listOf("technology", "business", "science")[index % 3],
                author = listOf("Pulse Editorial", "Guest Author", "ReachMobi Research")[index % 3],
                publishedAt = "Jan ${10 + index}, 2026",
                imageUrl = "https://picsum.photos/seed/$id/800/500",
                linkUrl = "https://example.com/content/$id",
            )
        }

    override fun observeFeed(
        section: String?,
        query: String?,
    ): Flow<PagingData<ContentItem>> {
        return Pager(
            config =
                PagingConfig(
                    pageSize = 8,
                    initialLoadSize = 8,
                    prefetchDistance = 2,
                    enablePlaceholders = false,
                ),
            pagingSourceFactory = { FakeContentPagingSource(items) },
        ).flow
    }

    override fun observeSearch(query: String): Flow<PagingData<ContentItem>> {
        val filtered =
            items.filter {
                it.title.contains(query, ignoreCase = true) || it.body.contains(query, ignoreCase = true)
            }
        return Pager(
            config =
                PagingConfig(
                    pageSize = 8,
                    initialLoadSize = 8,
                    prefetchDistance = 2,
                    enablePlaceholders = false,
                ),
            pagingSourceFactory = { FakeContentPagingSource(filtered) },
        ).flow
    }

    override fun observeFavorites(): Flow<PagingData<ContentItem>> {
        val favorites = items.filter { it.isFavorite }
        return Pager(
            config =
                PagingConfig(
                    pageSize = 8,
                    initialLoadSize = 8,
                    prefetchDistance = 2,
                    enablePlaceholders = false,
                ),
            pagingSourceFactory = { FakeContentPagingSource(favorites) },
        ).flow
    }

    override fun observePersonalizedFeed(): Flow<PagingData<ContentItem>> = observeFeed(null, null)

    override fun observeHistory(): Flow<PagingData<ContentItem>> {
        val history = items.filter { it.isRead }
        return Pager(
            config =
                PagingConfig(
                    pageSize = 8,
                    initialLoadSize = 8,
                    prefetchDistance = 2,
                    enablePlaceholders = false,
                ),
            pagingSourceFactory = { FakeContentPagingSource(history) },
        ).flow
    }

    override fun observeCollections(): Flow<List<com.example.engagepulse.data.local.CollectionSummary>> =
        flowOf(emptyList())

    override fun observeCollectionItems(collectionId: String): Flow<PagingData<ContentItem>> =
        flowOf(PagingData.from(emptyList()))

    override suspend fun refresh(force: Boolean) = Unit

    override suspend fun hasCachedContent(): Boolean = items.isNotEmpty()

    override suspend fun isCacheFresh(): Boolean = items.isNotEmpty()

    override suspend fun getById(id: String): ContentItem? = items.firstOrNull { it.id == id }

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
