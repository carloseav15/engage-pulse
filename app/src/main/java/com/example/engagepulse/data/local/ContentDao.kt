package com.example.engagepulse.data.local

import androidx.paging.PagingSource
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface ContentDao {
    @Query("SELECT * FROM content_items ORDER BY publishedAt DESC")
    fun pagingSource(): PagingSource<Int, ContentEntity>

    @Query(
        """
        SELECT content_items.* FROM content_items
        LEFT JOIN topic_weights ON lower(content_items.section) = topic_weights.topic
        ORDER BY (
            (CASE WHEN isFavorite = 1 THEN 100 ELSE 0 END) +
            (CASE WHEN isRead = 0 THEN 15 ELSE 0 END) +
            (IFNULL(topic_weights.weight, 0) * 2) +
            (CASE
                WHEN (strftime('%s','now') - strftime('%s', content_items.publishedAt)) <= 21600 THEN 30
                WHEN (strftime('%s','now') - strftime('%s', content_items.publishedAt)) <= 86400 THEN 15
                WHEN (strftime('%s','now') - strftime('%s', content_items.publishedAt)) <= 259200 THEN 5
                ELSE 0
            END)
        ) DESC, publishedAt DESC
        """,
    )
    fun personalizedPagingSource(): PagingSource<Int, ContentEntity>

    @Query("SELECT * FROM content_items WHERE isFavorite = 1 ORDER BY publishedAt DESC")
    fun favoritesPagingSource(): PagingSource<Int, ContentEntity>

    @Query("SELECT * FROM content_items WHERE isRead = 1 ORDER BY lastReadAt DESC")
    fun historyPagingSource(): PagingSource<Int, ContentEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<ContentEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: ContentEntity)

    @Query("SELECT * FROM content_items WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): ContentEntity?

    @Query("SELECT id, isRead, lastReadAt FROM content_items WHERE id IN (:ids)")
    suspend fun getReadStates(ids: List<String>): List<ContentReadState>

    @Query("UPDATE content_items SET isFavorite = :isFavorite WHERE id = :id")
    suspend fun updateFavorite(
        id: String,
        isFavorite: Boolean,
    )

    @Query("UPDATE content_items SET isFavorite = 0")
    suspend fun clearAllFavorites()

    @Query("UPDATE content_items SET isFavorite = :isFavorite WHERE id IN (:ids)")
    suspend fun updateFavorites(
        ids: List<String>,
        isFavorite: Boolean,
    )

    @Query("SELECT section FROM content_items WHERE id = :id")
    suspend fun getSectionById(id: String): String?

    @Query("UPDATE content_items SET isRead = :isRead, lastReadAt = :lastReadAt WHERE id = :id")
    suspend fun updateRead(
        id: String,
        isRead: Boolean,
        lastReadAt: Long,
    )

    @Query("UPDATE content_items SET lastUpdatedAt = :timestamp WHERE id IN (:ids)")
    suspend fun updateLastUpdatedAt(
        ids: List<String>,
        timestamp: Long,
    )

    @Query("SELECT COUNT(*) FROM content_items")
    suspend fun count(): Int

    @Query("SELECT MAX(lastUpdatedAt) FROM content_items")
    suspend fun latestUpdatedAt(): Long?

    @Query("DELETE FROM content_items")
    suspend fun clearAll()
}

data class ContentReadState(
    val id: String,
    val isRead: Boolean,
    val lastReadAt: Long,
)
