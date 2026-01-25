package com.example.engagepulse.data.repository

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import com.example.engagepulse.BuildConfig
import com.example.engagepulse.data.remote.GuardianApi
import com.example.engagepulse.data.remote.toDomain
import com.example.engagepulse.domain.model.ContentItem
import com.example.engagepulse.domain.repository.ContentRepository
import kotlinx.coroutines.flow.Flow

class RemoteContentRepository(
    private val api: GuardianApi,
) : ContentRepository {
    private val apiKey = BuildConfig.GUARDIAN_API_KEY

    override fun observeFeed(
        section: String?,
        query: String?,
    ): Flow<PagingData<ContentItem>> {
        return Pager(
            config =
                PagingConfig(
                    pageSize = 10,
                    initialLoadSize = 10,
                    prefetchDistance = 2,
                    enablePlaceholders = false,
                ),
            pagingSourceFactory = { RemoteContentPagingSource(api, section, query) },
        ).flow
    }

    override fun observeSearch(query: String): Flow<PagingData<ContentItem>> {
        return Pager(
            config =
                PagingConfig(
                    pageSize = 10,
                    initialLoadSize = 10,
                    prefetchDistance = 2,
                    enablePlaceholders = false,
                ),
            pagingSourceFactory = { RemoteContentPagingSource(api, section = null, query = query) },
        ).flow
    }

    override fun observeFavorites(): Flow<PagingData<ContentItem>> {
        return Pager(
            config =
                PagingConfig(
                    pageSize = 10,
                    initialLoadSize = 10,
                    prefetchDistance = 2,
                    enablePlaceholders = false,
                ),
            pagingSourceFactory = { RemoteContentPagingSource(api, null, null) },
        ).flow
    }

    override fun observePersonalizedFeed(): Flow<PagingData<ContentItem>> = observeFeed(null, null)

    override fun observeHistory(): Flow<PagingData<ContentItem>> = observeFavorites()

    override fun observeCollections(): Flow<List<com.example.engagepulse.data.local.CollectionSummary>> =
        kotlinx.coroutines.flow.flowOf(emptyList())

    override fun observeCollectionItems(collectionId: String): Flow<PagingData<ContentItem>> = observeFavorites()

    override suspend fun refresh() = Unit

    override suspend fun hasCachedContent(): Boolean = false

    override suspend fun getById(id: String): ContentItem? {
        if (apiKey.isBlank()) return null
        val content =
            runCatching {
                api.fetchItem(
                    id = id,
                    showFields = GuardianRequestDefaults.showFields,
                    apiKey = apiKey,
                )
            }.getOrNull()?.response?.content ?: return null
        return content.toDomain()
    }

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
