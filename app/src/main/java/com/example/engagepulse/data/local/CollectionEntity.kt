package com.example.engagepulse.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "collections")
data class CollectionEntity(
    @PrimaryKey val id: String,
    val name: String,
    val createdAt: Long,
)

@Entity(tableName = "content_collections", primaryKeys = ["contentId", "collectionId"])
data class ContentCollectionCrossRef(
    val contentId: String,
    val collectionId: String,
)
