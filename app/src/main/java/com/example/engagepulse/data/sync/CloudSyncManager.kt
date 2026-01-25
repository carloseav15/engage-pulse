package com.example.engagepulse.data.sync

import androidx.room.withTransaction
import com.example.engagepulse.data.local.CollectionEntity
import com.example.engagepulse.data.local.ContentCollectionCrossRef
import com.example.engagepulse.data.local.ContentDatabase
import com.example.engagepulse.data.local.FavoriteEntity
import com.example.engagepulse.observability.AppLogger
import com.example.engagepulse.observability.CrashReporter
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CloudSyncManager
    @Inject
    constructor(
        private val authManager: UserSessionManager,
        private val firestore: FirebaseFirestore,
        private val database: ContentDatabase,
        private val crashReporter: CrashReporter,
    ) {
        private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        private val listeners = mutableListOf<ListenerRegistration>()
        private val collectionItemListeners = mutableMapOf<String, ListenerRegistration>()

        @Volatile
        private var isListening = false

        suspend fun syncDown() =
            withContext(Dispatchers.IO) {
                runCatching {
                    val uid = authManager.ensureSignedIn()
                    val userRef = firestore.collection(USERS_COLLECTION).document(uid)

                    val collectionsSnapshot = userRef.collection(COLLECTIONS_COLLECTION).get().await()
                    database.withTransaction {
                        collectionsSnapshot.documents.forEach { doc ->
                            val name = doc.getString("name").orEmpty().ifBlank { "Untitled" }
                            val createdAt = doc.getLong("createdAt") ?: System.currentTimeMillis()
                            database.collectionDao().insertCollection(
                                CollectionEntity(id = doc.id, name = name, createdAt = createdAt),
                            )
                        }
                    }

                    collectionsSnapshot.documents.forEach { doc ->
                        val itemsSnapshot = doc.reference.collection(COLLECTION_ITEMS_COLLECTION).get().await()
                        val refs =
                            itemsSnapshot.documents.map { itemDoc ->
                                ContentCollectionCrossRef(contentId = itemDoc.id, collectionId = doc.id)
                            }
                        database.withTransaction {
                            database.collectionDao().clearCollectionItems(doc.id)
                            if (refs.isNotEmpty()) {
                                database.collectionDao().addToCollections(refs)
                            }
                        }
                    }

                    val favoritesSnapshot = userRef.collection(FAVORITES_COLLECTION).get().await()
                    val favoriteIds = favoritesSnapshot.documents.map { it.id }
                    database.withTransaction {
                        val favoriteDao = database.favoriteDao()
                        favoriteDao.clearAll()
                        favoriteDao.insertAll(
                            favoriteIds.map { id -> FavoriteEntity(id = id, createdAt = System.currentTimeMillis()) },
                        )
                        database.contentDao().clearAllFavorites()
                        if (favoriteIds.isNotEmpty()) {
                            database.contentDao().updateFavorites(favoriteIds, true)
                        }
                    }
                }.onFailure { throwable ->
                    AppLogger.warn(
                        tag = "CloudSyncManager",
                        event = "sync_down_failure",
                        data = mapOf("source" to "firestore"),
                        throwable = throwable,
                    )
                    crashReporter.recordException(
                        throwable,
                        mapOf("layer" to "sync", "operation" to "sync_down"),
                    )
                }
            }

        suspend fun startRealtimeSync() {
            if (isListening) return
            isListening = true
            val uid = authManager.ensureSignedIn()
            val userRef = firestore.collection(USERS_COLLECTION).document(uid)
            val collectionsRef = userRef.collection(COLLECTIONS_COLLECTION)
            val favoritesRef = userRef.collection(FAVORITES_COLLECTION)

            listeners +=
                favoritesRef.addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        AppLogger.warn(
                            tag = "CloudSyncManager",
                            event = "favorites_listener_failure",
                            data = mapOf("source" to "firestore"),
                            throwable = error,
                        )
                        crashReporter.recordException(
                            error,
                            mapOf("layer" to "sync", "operation" to "favorites_listener"),
                        )
                        return@addSnapshotListener
                    }
                    if (snapshot == null) return@addSnapshotListener
                    scope.launch {
                        val favoriteIds = snapshot.documents.map { it.id }
                        database.withTransaction {
                            val favoriteDao = database.favoriteDao()
                            favoriteDao.clearAll()
                            favoriteDao.insertAll(
                                favoriteIds.map { id ->
                                    FavoriteEntity(id = id, createdAt = System.currentTimeMillis())
                                },
                            )
                            database.contentDao().clearAllFavorites()
                            if (favoriteIds.isNotEmpty()) {
                                database.contentDao().updateFavorites(favoriteIds, true)
                            }
                        }
                    }
                }

            listeners +=
                collectionsRef.addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        AppLogger.warn(
                            tag = "CloudSyncManager",
                            event = "collections_listener_failure",
                            data = mapOf("source" to "firestore"),
                            throwable = error,
                        )
                        crashReporter.recordException(
                            error,
                            mapOf("layer" to "sync", "operation" to "collections_listener"),
                        )
                        return@addSnapshotListener
                    }
                    if (snapshot == null) return@addSnapshotListener
                    scope.launch {
                        val currentIds = snapshot.documents.map { it.id }.toSet()
                        database.withTransaction {
                            snapshot.documents.forEach { doc ->
                                val name = doc.getString("name").orEmpty().ifBlank { "Untitled" }
                                val createdAt = doc.getLong("createdAt") ?: System.currentTimeMillis()
                                database.collectionDao().insertCollection(
                                    CollectionEntity(id = doc.id, name = name, createdAt = createdAt),
                                )
                            }
                        }
                        val toRemove = collectionItemListeners.keys - currentIds
                        toRemove.forEach { removedId ->
                            collectionItemListeners.remove(removedId)?.remove()
                            database.withTransaction {
                                database.collectionDao().clearCollectionItems(removedId)
                                database.collectionDao().deleteCollection(removedId)
                            }
                        }
                        currentIds.forEach { collectionId ->
                            if (!collectionItemListeners.containsKey(collectionId)) {
                                val itemsListener =
                                    collectionsRef
                                        .document(collectionId)
                                        .collection(COLLECTION_ITEMS_COLLECTION)
                                        .addSnapshotListener { itemsSnapshot, itemsError ->
                                            if (itemsError != null) {
                                                AppLogger.warn(
                                                    tag = "CloudSyncManager",
                                                    event = "collection_items_listener_failure",
                                                    data = mapOf("source" to "firestore"),
                                                    throwable = itemsError,
                                                )
                                                crashReporter.recordException(
                                                    itemsError,
                                                    mapOf("layer" to "sync", "operation" to "items_listener"),
                                                )
                                                return@addSnapshotListener
                                            }
                                            if (itemsSnapshot == null) return@addSnapshotListener
                                            scope.launch {
                                                val refs =
                                                    itemsSnapshot.documents.map { itemDoc ->
                                                        ContentCollectionCrossRef(
                                                            contentId = itemDoc.id,
                                                            collectionId = collectionId,
                                                        )
                                                    }
                                                database.withTransaction {
                                                    database.collectionDao().clearCollectionItems(collectionId)
                                                    if (refs.isNotEmpty()) {
                                                        database.collectionDao().addToCollections(refs)
                                                    }
                                                }
                                            }
                                        }
                                collectionItemListeners[collectionId] = itemsListener
                            }
                        }
                    }
                }
        }

        fun stopRealtimeSync() {
            listeners.forEach { it.remove() }
            listeners.clear()
            collectionItemListeners.values.forEach { it.remove() }
            collectionItemListeners.clear()
            isListening = false
        }

        suspend fun pushFavorite(
            id: String,
            isFavorite: Boolean,
        ) = withContext(Dispatchers.IO) {
            runCatching {
                val uid = authManager.ensureSignedIn()
                val favoriteRef =
                    firestore.collection(USERS_COLLECTION)
                        .document(uid)
                        .collection(FAVORITES_COLLECTION)
                        .document(id)
                if (isFavorite) {
                    favoriteRef.set(mapOf("createdAt" to System.currentTimeMillis())).await()
                } else {
                    favoriteRef.delete().await()
                }
            }.onFailure { throwable ->
                AppLogger.warn(
                    tag = "CloudSyncManager",
                    event = "push_favorite_failure",
                    data = mapOf("source" to "firestore"),
                    throwable = throwable,
                )
                crashReporter.recordException(
                    throwable,
                    mapOf("layer" to "sync", "operation" to "push_favorite"),
                )
            }
        }

        suspend fun pushCollection(entity: CollectionEntity) =
            withContext(Dispatchers.IO) {
                runCatching {
                    val uid = authManager.ensureSignedIn()
                    firestore.collection(USERS_COLLECTION)
                        .document(uid)
                        .collection(COLLECTIONS_COLLECTION)
                        .document(entity.id)
                        .set(
                            mapOf(
                                "name" to entity.name,
                                "createdAt" to entity.createdAt,
                            ),
                        )
                        .await()
                }.onFailure { throwable ->
                    AppLogger.warn(
                        tag = "CloudSyncManager",
                        event = "push_collection_failure",
                        data = mapOf("source" to "firestore"),
                        throwable = throwable,
                    )
                    crashReporter.recordException(
                        throwable,
                        mapOf("layer" to "sync", "operation" to "push_collection"),
                    )
                }
            }

        suspend fun pushCollectionItemAdded(
            contentId: String,
            collectionId: String,
        ) = withContext(Dispatchers.IO) {
            runCatching {
                val uid = authManager.ensureSignedIn()
                firestore.collection(USERS_COLLECTION)
                    .document(uid)
                    .collection(COLLECTIONS_COLLECTION)
                    .document(collectionId)
                    .collection(COLLECTION_ITEMS_COLLECTION)
                    .document(contentId)
                    .set(mapOf("addedAt" to System.currentTimeMillis()))
                    .await()
            }.onFailure { throwable ->
                AppLogger.warn(
                    tag = "CloudSyncManager",
                    event = "push_collection_item_added_failure",
                    data = mapOf("source" to "firestore"),
                    throwable = throwable,
                )
                crashReporter.recordException(
                    throwable,
                    mapOf("layer" to "sync", "operation" to "push_collection_item_added"),
                )
            }
        }

        suspend fun pushCollectionItemRemoved(
            contentId: String,
            collectionId: String,
        ) = withContext(Dispatchers.IO) {
            runCatching {
                val uid = authManager.ensureSignedIn()
                firestore.collection(USERS_COLLECTION)
                    .document(uid)
                    .collection(COLLECTIONS_COLLECTION)
                    .document(collectionId)
                    .collection(COLLECTION_ITEMS_COLLECTION)
                    .document(contentId)
                    .delete()
                    .await()
            }.onFailure { throwable ->
                AppLogger.warn(
                    tag = "CloudSyncManager",
                    event = "push_collection_item_removed_failure",
                    data = mapOf("source" to "firestore"),
                    throwable = throwable,
                )
                crashReporter.recordException(
                    throwable,
                    mapOf("layer" to "sync", "operation" to "push_collection_item_removed"),
                )
            }
        }

        companion object {
            private const val USERS_COLLECTION = "users"
            private const val COLLECTIONS_COLLECTION = "collections"
            private const val COLLECTION_ITEMS_COLLECTION = "items"
            private const val FAVORITES_COLLECTION = "favorites"
        }
    }
