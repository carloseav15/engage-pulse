package com.example.engagepulse.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "remote_keys")
data class RemoteKeys(
    @PrimaryKey val contentId: String,
    val prevKey: Int?,
    val nextKey: Int?
)
