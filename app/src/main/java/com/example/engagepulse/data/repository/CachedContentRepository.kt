package com.example.engagepulse.data.repository

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.map
import androidx.paging.ExperimentalPagingApi
import com.example.engagepulse.data.local.ContentDatabase
import com.example.engagepulse.data.local.toDomain
import com.example.engagepulse.BuildConfig
import com.example.engagepulse.data.remote.GuardianApi
import com.example.engagepulse.data.remote.toEntity
import com.example.engagepulse.domain.model.ContentItem
import com.example.engagepulse.domain.repository.ContentRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class CachedContentRepository(
    private val api: GuardianApi,
    private val database: ContentDatabase
) : ContentRepository {
    private val dao = database.contentDao()
    private val apiKey = BuildConfig.GUARDIAN_API_KEY

    @OptIn(ExperimentalPagingApi::class)
    override fun observeFeed(section: String?): Flow<PagingData<ContentItem>> {
        return Pager(
            config = PagingConfig(
                pageSize = 20,
                initialLoadSize = 20,
                prefetchDistance = 5,
                enablePlaceholders = false
            ),
            remoteMediator = ContentRemoteMediator(database, api, section),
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
        if (apiKey.isBlank()) return
        val posts = api.search(
            page = 1,
            pageSize = 40,
            showFields = GuardianRequestDefaults.showFields,
            section = null,
            orderBy = GuardianRequestDefaults.orderBy,
            apiKey = apiKey
        ).response.results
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

        if (apiKey.isBlank()) return null
        val networkResult = runCatching {
            api.fetchItem(
                id = id,
                showFields = GuardianRequestDefaults.showFields,
                apiKey = apiKey
            )
        }.getOrNull()?.response?.content ?: return null
        val entity = networkResult.toEntity()
        dao.upsert(entity)
        return entity.toDomain()
    }

    override suspend fun toggleFavorite(id: String, isFavorite: Boolean) {
        dao.updateFavorite(id, isFavorite)
    }
}
