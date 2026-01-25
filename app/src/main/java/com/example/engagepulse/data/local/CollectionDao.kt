package com.example.engagepulse.data.local

import androidx.paging.PagingSource
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface CollectionDao {
    @Query(
        """
        SELECT collections.id, collections.name, collections.createdAt,
               COUNT(content_collections.contentId) AS itemCount
        FROM collections
        LEFT JOIN content_collections ON collections.id = content_collections.collectionId
        GROUP BY collections.id
        ORDER BY collections.createdAt DESC
        """,
    )
    fun observeCollections(): Flow<List<CollectionSummary>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCollection(entity: CollectionEntity)

    @Query("SELECT * FROM collections WHERE id = :collectionId LIMIT 1")
    suspend fun getCollection(collectionId: String): CollectionEntity?

    @Query("DELETE FROM collections WHERE id = :collectionId")
    suspend fun deleteCollection(collectionId: String)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addToCollection(crossRef: ContentCollectionCrossRef)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addToCollections(crossRefs: List<ContentCollectionCrossRef>)

    @Query("DELETE FROM content_collections WHERE contentId = :contentId AND collectionId = :collectionId")
    suspend fun removeFromCollection(
        contentId: String,
        collectionId: String,
    )

    @Query("DELETE FROM content_collections WHERE collectionId = :collectionId")
    suspend fun clearCollectionItems(collectionId: String)

    @Query("SELECT COUNT(*) FROM content_collections WHERE collectionId = :collectionId")
    suspend fun collectionItemCount(collectionId: String): Int

    @Query(
        """
        SELECT content_items.* FROM content_items
        INNER JOIN content_collections
        ON content_items.id = content_collections.contentId
        WHERE content_collections.collectionId = :collectionId
        ORDER BY content_items.publishedAt DESC
        """,
    )
    fun collectionPagingSource(collectionId: String): PagingSource<Int, ContentEntity>

    @Query(
        """
        SELECT collections.* FROM collections
        INNER JOIN content_collections
        ON collections.id = content_collections.collectionId
        WHERE content_collections.contentId = :contentId
        ORDER BY collections.createdAt DESC
        """,
    )
    suspend fun getCollectionsForContent(contentId: String): List<CollectionEntity>
}

data class CollectionSummary(
    val id: String,
    val name: String,
    val createdAt: Long,
    val itemCount: Int,
)
