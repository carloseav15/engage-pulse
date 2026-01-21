package com.example.engagepulse.domain.repository

import androidx.paging.PagingData
import com.example.engagepulse.domain.model.ContentItem
import kotlinx.coroutines.flow.Flow

interface ContentRepository {
    fun observeFeed(): Flow<PagingData<ContentItem>>
}
