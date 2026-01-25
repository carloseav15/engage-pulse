package com.example.engagepulse.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "topic_weights")
data class TopicWeight(
    @PrimaryKey val topic: String,
    val weight: Int,
)
