package com.example.engagepulse.data.repository

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import com.example.engagepulse.data.remote.JsonPlaceholderApi
import com.example.engagepulse.data.remote.toDomain
import com.example.engagepulse.domain.model.ContentItem
import com.example.engagepulse.domain.repository.ContentRepository
import kotlinx.coroutines.flow.Flow

class RemoteContentRepository(
    private val api: JsonPlaceholderApi
) : ContentRepository {
    override fun observeFeed(): Flow<PagingData<ContentItem>> {
        return Pager(
            config = PagingConfig(
                pageSize = 10,
                initialLoadSize = 10,
                prefetchDistance = 2,
                enablePlaceholders = false
            ),
            pagingSourceFactory = { RemoteContentPagingSource(api) }
        ).flow
    }

    override fun observeFavorites(): Flow<PagingData<ContentItem>> {
        return Pager(
            config = PagingConfig(
                pageSize = 10,
                initialLoadSize = 10,
                prefetchDistance = 2,
                enablePlaceholders = false
            ),
            pagingSourceFactory = { RemoteContentPagingSource(api) }
        ).flow
    }

    override suspend fun refresh() = Unit

    override suspend fun hasCachedContent(): Boolean = false

    override suspend fun getById(id: String): ContentItem? {
        val idInt = id.toIntOrNull() ?: return null
        val post = runCatching { api.fetchPost(idInt) }.getOrNull() ?: return null
        return post.toDomain()
    }

    override suspend fun toggleFavorite(id: String, isFavorite: Boolean) = Unit
}
