package com.example.engagepulse.data.local

import androidx.room.Entity

@Entity(
    tableName = "stream_content",
    primaryKeys = ["contentId", "streamKey"],
)
data class StreamContentCrossRef(
    val contentId: String,
    val streamKey: String,
)

