package com.example.engagepulse.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.paging.PagingSource

@Dao
interface ContentDao {
    @Query("SELECT * FROM content_items ORDER BY CAST(id AS INTEGER) DESC")
    fun pagingSource(): PagingSource<Int, ContentEntity>

    @Query("SELECT * FROM content_items WHERE isFavorite = 1 ORDER BY CAST(id AS INTEGER) DESC")
    fun favoritesPagingSource(): PagingSource<Int, ContentEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<ContentEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: ContentEntity)

    @Query("SELECT * FROM content_items WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): ContentEntity?

    @Query("SELECT id FROM content_items WHERE isFavorite = 1")
    suspend fun getFavoriteIds(): List<String>

    @Query("UPDATE content_items SET isFavorite = :isFavorite WHERE id = :id")
    suspend fun updateFavorite(id: String, isFavorite: Boolean)

    @Query("SELECT COUNT(*) FROM content_items")
    suspend fun count(): Int

    @Query("DELETE FROM content_items")
    suspend fun clearAll()
}
