package com.example.engagepulse.domain.repository

import androidx.paging.PagingData
import com.example.engagepulse.domain.model.ContentItem
import kotlinx.coroutines.flow.Flow

interface ContentRepository {
    fun observeFeed(
        section: String? = null,
        query: String? = null,
    ): Flow<PagingData<ContentItem>>

    fun observeSearch(query: String): Flow<PagingData<ContentItem>>

    fun observePersonalizedFeed(): Flow<PagingData<ContentItem>>

    fun observeFavorites(): Flow<PagingData<ContentItem>>

    fun observeHistory(): Flow<PagingData<ContentItem>>

    fun observeCollections(): Flow<List<com.example.engagepulse.data.local.CollectionSummary>>

    fun observeCollectionItems(collectionId: String): Flow<PagingData<ContentItem>>

    suspend fun refresh(force: Boolean = false)

    suspend fun hasCachedContent(): Boolean

    suspend fun isCacheFresh(): Boolean

    suspend fun getById(id: String): ContentItem?

    suspend fun toggleFavorite(
        id: String,
        isFavorite: Boolean,
    )

    suspend fun markRead(
        id: String,
        readAt: Long = System.currentTimeMillis(),
    )

    suspend fun createCollection(name: String): String

    suspend fun addToCollection(
        contentId: String,
        collectionId: String,
    )

    suspend fun removeFromCollection(
        contentId: String,
        collectionId: String,
    )

    suspend fun getCollectionsForContent(contentId: String): List<com.example.engagepulse.data.local.CollectionEntity>
}
