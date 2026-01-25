package com.example.engagepulse.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface TopicWeightDao {
    @Query("SELECT weight FROM topic_weights WHERE topic = :topic")
    suspend fun getWeight(topic: String): Int?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(weight: TopicWeight)
}
