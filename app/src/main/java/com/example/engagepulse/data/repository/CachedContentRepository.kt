package com.example.engagepulse.data.repository

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.map
import androidx.paging.ExperimentalPagingApi
import com.example.engagepulse.data.local.ContentDatabase
import com.example.engagepulse.data.local.toDomain
import com.example.engagepulse.data.remote.JsonPlaceholderApi
import com.example.engagepulse.data.remote.toEntity
import com.example.engagepulse.domain.model.ContentItem
import com.example.engagepulse.domain.repository.ContentRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class CachedContentRepository(
    private val api: JsonPlaceholderApi,
    private val database: ContentDatabase
) : ContentRepository {
    private val dao = database.contentDao()

    @OptIn(ExperimentalPagingApi::class)
    override fun observeFeed(): Flow<PagingData<ContentItem>> {
        return Pager(
            config = PagingConfig(
                pageSize = 20,
                initialLoadSize = 20,
                prefetchDistance = 5,
                enablePlaceholders = false
            ),
            remoteMediator = ContentRemoteMediator(database, api),
            pagingSourceFactory = { dao.pagingSource() }
        ).flow.map { pagingData ->
            pagingData.map { entity -> entity.toDomain() }
        }
    }

    override fun observeFavorites(): Flow<PagingData<ContentItem>> {
        return Pager(
            config = PagingConfig(
                pageSize = 20,
                initialLoadSize = 20,
                prefetchDistance = 5,
                enablePlaceholders = false
            ),
            pagingSourceFactory = { dao.favoritesPagingSource() }
        ).flow.map { pagingData ->
            pagingData.map { entity -> entity.toDomain() }
        }
    }

    override suspend fun refresh() {
        val posts = api.fetchPosts()
        val favoriteIds = dao.getFavoriteIds().toSet()
        val entities = posts.map { post ->
            post.toEntity(isFavorite = favoriteIds.contains(post.id.toString()))
        }
        dao.upsertAll(entities)
    }

    override suspend fun hasCachedContent(): Boolean = dao.count() > 0

    override suspend fun getById(id: String): ContentItem? {
        val cached = dao.getById(id)?.toDomain()
        if (cached != null) return cached

        val idInt = id.toIntOrNull() ?: return null
        val networkResult = runCatching { api.fetchPost(idInt) }.getOrNull() ?: return null
        val entity = networkResult.toEntity()
        dao.upsert(entity)
        return entity.toDomain()
    }

    override suspend fun toggleFavorite(id: String, isFavorite: Boolean) {
        dao.updateFavorite(id, isFavorite)
    }
}
