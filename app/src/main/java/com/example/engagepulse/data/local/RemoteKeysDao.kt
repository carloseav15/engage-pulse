package com.example.engagepulse.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface RemoteKeysDao {
    @Query("SELECT * FROM remote_keys WHERE contentId = :contentId AND streamKey = :streamKey")
    suspend fun remoteKeysById(
        contentId: String,
        streamKey: String,
    ): RemoteKeys?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(keys: List<RemoteKeys>)

    @Query("DELETE FROM remote_keys WHERE streamKey = :streamKey")
    suspend fun clearRemoteKeys(streamKey: String)
}
