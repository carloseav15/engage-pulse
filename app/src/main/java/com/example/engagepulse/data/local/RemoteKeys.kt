package com.example.engagepulse.data.local

import androidx.room.Entity

@Entity(
    tableName = "remote_keys",
    primaryKeys = ["contentId", "streamKey"],
)
data class RemoteKeys(
    val contentId: String,
    val streamKey: String,
    val prevKey: Int?,
    val nextKey: Int?,
)
