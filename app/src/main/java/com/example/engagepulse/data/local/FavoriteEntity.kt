package com.example.engagepulse.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "favorite_ids")
data class FavoriteEntity(
    @PrimaryKey val id: String,
    val createdAt: Long,
)
