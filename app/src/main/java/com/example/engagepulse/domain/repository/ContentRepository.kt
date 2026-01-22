package com.example.engagepulse.domain.repository

import androidx.paging.PagingData
import com.example.engagepulse.domain.model.ContentItem
import kotlinx.coroutines.flow.Flow

interface ContentRepository {
    fun observeFeed(section: String? = null): Flow<PagingData<ContentItem>>
    fun observeFavorites(): Flow<PagingData<ContentItem>>
    suspend fun refresh()
    suspend fun hasCachedContent(): Boolean
    suspend fun getById(id: String): ContentItem?
    suspend fun toggleFavorite(id: String, isFavorite: Boolean)
}
