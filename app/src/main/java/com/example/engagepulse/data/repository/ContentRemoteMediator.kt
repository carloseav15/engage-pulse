package com.example.engagepulse.data.repository

import androidx.paging.ExperimentalPagingApi
import androidx.paging.LoadType
import androidx.paging.PagingState
import androidx.paging.RemoteMediator
import androidx.room.withTransaction
import com.example.engagepulse.data.local.ContentDatabase
import com.example.engagepulse.data.local.ContentEntity
import com.example.engagepulse.data.local.RemoteKeys
import com.example.engagepulse.data.remote.JsonPlaceholderApi
import com.example.engagepulse.data.remote.toEntity
import retrofit2.HttpException
import java.io.IOException

@OptIn(ExperimentalPagingApi::class)
class ContentRemoteMediator(
    private val database: ContentDatabase,
    private val api: JsonPlaceholderApi
) : RemoteMediator<Int, ContentEntity>() {
    override suspend fun load(
        loadType: LoadType,
        state: PagingState<Int, ContentEntity>
    ): MediatorResult {
        val page = when (loadType) {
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
            val response = api.fetchPosts(page = page, limit = state.config.pageSize)
            val endOfPaginationReached = response.isEmpty()

            val favoriteIds = database.contentDao().getFavoriteIds().toSet()

            database.withTransaction {
                if (loadType == LoadType.REFRESH) {
                    database.remoteKeysDao().clearRemoteKeys()
                    database.contentDao().clearAll()
                }
                val entities = response.map { post ->
                    post.toEntity(isFavorite = favoriteIds.contains(post.id.toString()))
                }

                val keys = entities.map { entity ->
                    RemoteKeys(
                        contentId = entity.id,
                        prevKey = if (page == 1) null else page - 1,
                        nextKey = if (endOfPaginationReached) null else page + 1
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

    private suspend fun getRemoteKeyForLastItem(
        state: PagingState<Int, ContentEntity>
    ): RemoteKeys? {
        val lastItem = state.lastItemOrNull() ?: return null
        return database.remoteKeysDao().remoteKeysById(lastItem.id)
    }

    private suspend fun getRemoteKeyForFirstItem(
        state: PagingState<Int, ContentEntity>
    ): RemoteKeys? {
        val firstItem = state.firstItemOrNull() ?: return null
        return database.remoteKeysDao().remoteKeysById(firstItem.id)
    }

    private suspend fun getRemoteKeyClosestToCurrentPosition(
        state: PagingState<Int, ContentEntity>
    ): RemoteKeys? {
        val anchorPosition = state.anchorPosition ?: return null
        val item = state.closestItemToPosition(anchorPosition) ?: return null
        return database.remoteKeysDao().remoteKeysById(item.id)
    }
}
