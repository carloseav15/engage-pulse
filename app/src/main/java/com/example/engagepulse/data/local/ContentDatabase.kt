package com.example.engagepulse.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [
        ContentEntity::class,
        FavoriteEntity::class,
        RemoteKeys::class,
        TopicWeight::class,
        CollectionEntity::class,
        ContentCollectionCrossRef::class,
        StreamContentCrossRef::class,
    ],
    version = 13,
    exportSchema = false,
)
abstract class ContentDatabase : RoomDatabase() {
    abstract fun contentDao(): ContentDao

    abstract fun favoriteDao(): FavoriteDao

    abstract fun remoteKeysDao(): RemoteKeysDao

    abstract fun topicWeightDao(): TopicWeightDao

    abstract fun collectionDao(): CollectionDao
}
