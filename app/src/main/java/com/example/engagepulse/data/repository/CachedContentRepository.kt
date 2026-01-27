package com.example.engagepulse.data.repository

import androidx.paging.ExperimentalPagingApi
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.map
import androidx.room.withTransaction
import com.example.engagepulse.BuildConfig
import com.example.engagepulse.data.local.ContentDatabase
import com.example.engagepulse.data.local.toDomain
import com.example.engagepulse.data.remote.GuardianApi
import com.example.engagepulse.data.remote.toEntity
import com.example.engagepulse.data.sync.CloudSyncManager
import com.example.engagepulse.domain.model.ContentItem
import com.example.engagepulse.domain.repository.ContentRepository
import com.example.engagepulse.observability.AppLogger
import com.example.engagepulse.observability.CrashReporter
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID
import java.util.concurrent.TimeUnit

class CachedContentRepository(
    private val api: GuardianApi,
    private val database: ContentDatabase,
    private val syncManager: CloudSyncManager,
    private val crashReporter: CrashReporter,
) : ContentRepository {
    private val cacheTtlMillis = TimeUnit.HOURS.toMillis(24)
    private val dao = database.contentDao()
    private val favoriteDao = database.favoriteDao()
    private val apiKey = BuildConfig.GUARDIAN_API_KEY

    @OptIn(ExperimentalPagingApi::class)
    override fun observeFeed(
        section: String?,
        query: String?,
    ): Flow<PagingData<ContentItem>> {
        val streamKey = buildStreamKey(section, query)
        return Pager(
            config =
                PagingConfig(
                    pageSize = 20,
                    initialLoadSize = 20,
                    prefetchDistance = 5,
                    enablePlaceholders = false,
                ),
            remoteMediator = ContentRemoteMediator(database, api, section, query, streamKey, crashReporter),
            pagingSourceFactory = { dao.pagingSource(streamKey) },
        ).flow.map { pagingData ->
            pagingData.map { entity -> entity.toDomain() }
        }
    }

    override fun observeFavorites(): Flow<PagingData<ContentItem>> {
        return Pager(
            config =
                PagingConfig(
                    pageSize = 20,
                    initialLoadSize = 20,
                    prefetchDistance = 5,
                    enablePlaceholders = false,
                ),
            pagingSourceFactory = { dao.favoritesPagingSource() },
        ).flow.map { pagingData ->
            pagingData.map { entity -> entity.toDomain() }
        }
    }

    override fun observePersonalizedFeed(): Flow<PagingData<ContentItem>> {
        return Pager(
            config =
                PagingConfig(
                    pageSize = 20,
                    initialLoadSize = 20,
                    prefetchDistance = 5,
                    enablePlaceholders = false,
                ),
            pagingSourceFactory = { dao.personalizedPagingSource() },
        ).flow.map { pagingData ->
            pagingData.map { entity -> entity.toDomain() }
        }
    }

    override fun observeSearch(query: String): Flow<PagingData<ContentItem>> {
        return Pager(
            config =
                PagingConfig(
                    pageSize = 20,
                    initialLoadSize = 20,
                    prefetchDistance = 5,
                    enablePlaceholders = false,
                ),
            pagingSourceFactory = { RemoteContentPagingSource(api, section = null, query = query, crashReporter) },
        ).flow
    }

    override fun observeHistory(): Flow<PagingData<ContentItem>> {
        return Pager(
            config =
                PagingConfig(
                    pageSize = 20,
                    initialLoadSize = 20,
                    prefetchDistance = 5,
                    enablePlaceholders = false,
                ),
            pagingSourceFactory = { dao.historyPagingSource() },
        ).flow.map { pagingData ->
            pagingData.map { entity -> entity.toDomain() }
        }
    }

    override fun observeCollections(): Flow<List<com.example.engagepulse.data.local.CollectionSummary>> {
        return database.collectionDao().observeCollections()
    }

    override fun observeCollectionItems(collectionId: String): Flow<PagingData<ContentItem>> {
        return Pager(
            config =
                PagingConfig(
                    pageSize = 20,
                    initialLoadSize = 20,
                    prefetchDistance = 5,
                    enablePlaceholders = false,
                ),
            pagingSourceFactory = { database.collectionDao().collectionPagingSource(collectionId) },
        ).flow.map { pagingData ->
            pagingData.map { entity -> entity.toDomain() }
        }
    }

    override suspend fun refresh(force: Boolean) {
        if (apiKey.isBlank()) return
        if (!force && isCacheFresh()) return
        val posts =
            runCatching {
                api.search(
                    page = 1,
                    pageSize = 40,
                    showFields = GuardianRequestDefaults.showFields,
                    section = null,
                    query = null,
                    orderBy = GuardianRequestDefaults.orderBy,
                    apiKey = apiKey,
                ).response.results
            }.getOrElse { throwable ->
                AppLogger.warn(
                    tag = "ContentRepository",
                    event = "refresh_network_failure",
                    data = mapOf("source" to "guardian"),
                    throwable = throwable,
                )
                crashReporter.recordException(
                    throwable,
                    mapOf("layer" to "repository", "operation" to "refresh"),
                )
                return
            }
        val favoriteIds = favoriteDao.getFavoriteIds().toSet()
        val readStates =
            if (posts.isEmpty()) {
                emptyMap()
            } else {
                dao.getReadStates(posts.map { it.id }).associateBy { it.id }
            }
        val entities =
            posts.mapNotNull { post ->
                val readState = readStates[post.id]
                runCatching {
                    post.toEntity(
                        isFavorite = favoriteIds.contains(post.id.toString()),
                        isRead = readState?.isRead ?: false,
                        lastReadAt = readState?.lastReadAt ?: 0L,
                    )
                }.getOrElse { throwable ->
                    AppLogger.warn(
                        tag = "ContentRepository",
                        event = "refresh_mapping_failure",
                        data = mapOf("source" to "guardian"),
                        throwable = throwable,
                    )
                    crashReporter.recordException(
                        throwable,
                        mapOf("layer" to "repository", "operation" to "refresh_map"),
                    )
                    null
                }
            }
        val latestStreamKey = buildStreamKey(section = null, query = null)
        dao.upsertAll(entities)
        if (entities.isNotEmpty()) {
            dao.insertStreamRefs(
                entities.map { entity ->
                    com.example.engagepulse.data.local.StreamContentCrossRef(
                        contentId = entity.id,
                        streamKey = latestStreamKey,
                    )
                },
            )
        }
        dao.updateLastUpdatedAt(
            ids = entities.map { it.id },
            timestamp = System.currentTimeMillis(),
        )
    }

    override suspend fun hasCachedContent(): Boolean = dao.count() > 0

    override suspend fun isCacheFresh(): Boolean {
        val latest = dao.latestUpdatedAt() ?: 0L
        return latest > 0 && System.currentTimeMillis() - latest < cacheTtlMillis
    }

    override suspend fun getById(id: String): ContentItem? {
        val cached = dao.getById(id)?.toDomain()
        if (cached != null && isCacheFresh()) return cached

        if (apiKey.isBlank()) return null
        val networkResult =
            runCatching {
                api.fetchItem(
                    id = id,
                    showFields = GuardianRequestDefaults.showFields,
                    apiKey = apiKey,
                )
            }.onFailure { throwable ->
                AppLogger.warn(
                    tag = "ContentRepository",
                    event = "detail_network_failure",
                    data = mapOf("source" to "guardian"),
                    throwable = throwable,
                )
                crashReporter.recordException(
                    throwable,
                    mapOf("layer" to "repository", "operation" to "fetch_detail"),
                )
            }.getOrNull()?.response?.content ?: return null
        val readState = dao.getReadStates(listOf(id)).firstOrNull()
        val isFavorite = favoriteDao.isFavorite(id)
        val entity =
            runCatching {
                networkResult.toEntity(
                    isFavorite = isFavorite,
                    isRead = readState?.isRead ?: false,
                    lastReadAt = readState?.lastReadAt ?: 0L,
                )
            }.getOrElse { throwable ->
                AppLogger.warn(
                    tag = "ContentRepository",
                    event = "detail_mapping_failure",
                    data = mapOf("source" to "guardian"),
                    throwable = throwable,
                )
                crashReporter.recordException(
                    throwable,
                    mapOf("layer" to "repository", "operation" to "detail_map"),
                )
                return null
            }
        dao.upsert(entity)
        dao.updateLastUpdatedAt(
            ids = listOf(entity.id),
            timestamp = System.currentTimeMillis(),
        )
        return entity.toDomain()
    }

    override suspend fun toggleFavorite(
        id: String,
        isFavorite: Boolean,
    ) {
        database.withTransaction {
            dao.updateFavorite(id, isFavorite)
            if (isFavorite) {
                favoriteDao.upsert(
                    com.example.engagepulse.data.local.FavoriteEntity(
                        id = id,
                        createdAt = System.currentTimeMillis(),
                    ),
                )
            } else {
                favoriteDao.delete(id)
            }
        }
        runCatching { syncManager.pushFavorite(id, isFavorite) }
            .onFailure {
                AppLogger.warn(
                    tag = "ContentRepository",
                    event = "favorite_sync_deferred",
                    data = mapOf("content_id" to id),
                )
            }
        val section = dao.getSectionById(id)
        if (section != null) {
            updateTopicWeight(section, if (isFavorite) 3 else -1)
        }
    }

    override suspend fun markRead(
        id: String,
        readAt: Long,
    ) {
        dao.updateRead(id, true, readAt)
        val section = dao.getSectionById(id)
        if (section != null) {
            updateTopicWeight(section, 1)
        }
    }

    override suspend fun createCollection(name: String): String {
        val id = UUID.randomUUID().toString()
        val entity =
            com.example.engagepulse.data.local.CollectionEntity(
                id = id,
                name = name.trim(),
                createdAt = System.currentTimeMillis(),
            )
        database.collectionDao().insertCollection(entity)
        runCatching { syncManager.pushCollection(entity) }
            .onFailure {
                AppLogger.warn(
                    tag = "ContentRepository",
                    event = "collection_sync_deferred",
                    data = mapOf("collection_id" to id),
                )
            }
        return id
    }

    override suspend fun addToCollection(
        contentId: String,
        collectionId: String,
    ) {
        database.collectionDao().addToCollection(
            com.example.engagepulse.data.local.ContentCollectionCrossRef(
                contentId = contentId,
                collectionId = collectionId,
            ),
        )
        runCatching { syncManager.pushCollectionItemAdded(contentId, collectionId) }
            .onFailure {
                AppLogger.warn(
                    tag = "ContentRepository",
                    event = "collection_item_sync_deferred",
                    data = mapOf("collection_id" to collectionId, "content_id" to contentId),
                )
            }
    }

    override suspend fun removeFromCollection(
        contentId: String,
        collectionId: String,
    ) {
        database.collectionDao().removeFromCollection(contentId, collectionId)
        runCatching { syncManager.pushCollectionItemRemoved(contentId, collectionId) }
            .onFailure {
                AppLogger.warn(
                    tag = "ContentRepository",
                    event = "collection_item_remove_sync_deferred",
                    data = mapOf("collection_id" to collectionId, "content_id" to contentId),
                )
            }
    }

    override suspend fun getCollectionsForContent(
        contentId: String,
    ): List<com.example.engagepulse.data.local.CollectionEntity> {
        return database.collectionDao().getCollectionsForContent(contentId)
    }

    private suspend fun updateTopicWeight(
        section: String,
        delta: Int,
    ) {
        val normalized = section.trim().lowercase()
        val current = database.topicWeightDao().getWeight(normalized) ?: 0
        database.topicWeightDao().upsert(
            com.example.engagepulse.data.local.TopicWeight(normalized, current + delta),
        )
    }

    private fun buildStreamKey(
        section: String?,
        query: String?,
    ): String {
        val normalizedSection = section?.trim()?.lowercase() ?: "latest"
        val normalizedQuery = query?.trim()?.lowercase().orEmpty()
        val computed = "feed|section=$normalizedSection|query=$normalizedQuery"
        return if (normalizedSection == "latest" && normalizedQuery.isEmpty()) {
            StreamKeys.DEFAULT_LATEST_STREAM_KEY
        } else {
            computed
        }
    }
}
