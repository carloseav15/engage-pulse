package com.example.engagepulse.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "content_items")
data class ContentEntity(
    @PrimaryKey val id: String,
    val title: String,
    val body: String,
    val source: String,
    val section: String,
    val author: String,
    val publishedAt: String,
    val imageUrl: String,
    val linkUrl: String,
    val isFavorite: Boolean = false,
    val isRead: Boolean = false,
    val lastReadAt: Long = 0L,
    val lastUpdatedAt: Long = 0L,
)
