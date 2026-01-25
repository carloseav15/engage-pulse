package com.example.engagepulse.data.repository

import androidx.paging.ExperimentalPagingApi
import androidx.paging.LoadType
import androidx.paging.PagingState
import androidx.paging.RemoteMediator
import androidx.room.withTransaction
import com.example.engagepulse.BuildConfig
import com.example.engagepulse.data.local.ContentDatabase
import com.example.engagepulse.data.local.ContentEntity
import com.example.engagepulse.data.local.RemoteKeys
import com.example.engagepulse.data.remote.GuardianApi
import com.example.engagepulse.data.remote.toEntity
import retrofit2.HttpException
import java.io.IOException

@OptIn(ExperimentalPagingApi::class)
class ContentRemoteMediator(
    private val database: ContentDatabase,
    private val api: GuardianApi,
    private val section: String?,
    private val query: String?,
    private val streamKey: String,
) : RemoteMediator<Int, ContentEntity>() {
    private val apiKey = BuildConfig.GUARDIAN_API_KEY

    override suspend fun load(
        loadType: LoadType,
        state: PagingState<Int, ContentEntity>,
    ): MediatorResult {
        if (apiKey.isBlank()) {
            return MediatorResult.Error(IllegalStateException("Missing GUARDIAN_API_KEY"))
        }
        val page =
            when (loadType) {
                LoadType.REFRESH -> {
                    val remoteKeys = getRemoteKeyClosestToCurrentPosition(state)
                    remoteKeys?.nextKey?.minus(1) ?: 1
                }
                LoadType.PREPEND -> {
                    val remoteKeys = getRemoteKeyForFirstItem(state)
                    val prevKey = remoteKeys?.prevKey
                    prevKey ?: return MediatorResult.Success(endOfPaginationReached = true)
                }
                LoadType.APPEND -> {
                    val remoteKeys = getRemoteKeyForLastItem(state)
                    val nextKey = remoteKeys?.nextKey
                    nextKey ?: return MediatorResult.Success(endOfPaginationReached = true)
                }
            }

        return try {
            val response =
                api.search(
                    page = page,
                    pageSize = state.config.pageSize,
                    showFields = GuardianRequestDefaults.showFields,
                    section = section,
                    query = query,
                    orderBy = GuardianRequestDefaults.orderBy,
                    apiKey = apiKey,
                )
            val results = response.response.results
            val endOfPaginationReached = response.response.currentPage >= response.response.pages

            val favoriteIds = database.favoriteDao().getFavoriteIds().toSet()
            val readStates =
                if (results.isEmpty()) {
                    emptyMap()
                } else {
                    database.contentDao()
                        .getReadStates(results.map { it.id })
                        .associateBy { it.id }
                }

            database.withTransaction {
                if (loadType == LoadType.REFRESH) {
                    database.remoteKeysDao().clearRemoteKeys(streamKey)
                    database.contentDao().clearAll()
                }
                val entities =
                    results.map { post ->
                        val readState = readStates[post.id]
                        post.toEntity(
                            isFavorite = favoriteIds.contains(post.id.toString()),
                            isRead = readState?.isRead ?: false,
                            lastReadAt = readState?.lastReadAt ?: 0L,
                        )
                    }

                val keys =
                    entities.map { entity ->
                        RemoteKeys(
                            contentId = entity.id,
                            streamKey = streamKey,
                            prevKey = if (page == 1) null else page - 1,
                            nextKey = if (endOfPaginationReached) null else page + 1,
                        )
                    }

                database.remoteKeysDao().insertAll(keys)
                database.contentDao().upsertAll(entities)
            }

            MediatorResult.Success(endOfPaginationReached = endOfPaginationReached)
        } catch (exception: IOException) {
            MediatorResult.Error(exception)
        } catch (exception: HttpException) {
            MediatorResult.Error(exception)
        }
    }

    private suspend fun getRemoteKeyForLastItem(state: PagingState<Int, ContentEntity>): RemoteKeys? {
        val lastItem = state.lastItemOrNull() ?: return null
        return database.remoteKeysDao().remoteKeysById(lastItem.id, streamKey)
    }

    private suspend fun getRemoteKeyForFirstItem(state: PagingState<Int, ContentEntity>): RemoteKeys? {
        val firstItem = state.firstItemOrNull() ?: return null
        return database.remoteKeysDao().remoteKeysById(firstItem.id, streamKey)
    }

    private suspend fun getRemoteKeyClosestToCurrentPosition(state: PagingState<Int, ContentEntity>): RemoteKeys? {
        val anchorPosition = state.anchorPosition ?: return null
        val item = state.closestItemToPosition(anchorPosition) ?: return null
        return database.remoteKeysDao().remoteKeysById(item.id, streamKey)
    }
}
