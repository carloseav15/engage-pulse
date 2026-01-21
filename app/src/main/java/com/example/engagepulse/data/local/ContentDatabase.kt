package com.example.engagepulse.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [ContentEntity::class, RemoteKeys::class],
    version = 3,
    exportSchema = false
)
abstract class ContentDatabase : RoomDatabase() {
    abstract fun contentDao(): ContentDao
    abstract fun remoteKeysDao(): RemoteKeysDao
}
