package com.example.engagepulse.data.repository

import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.example.engagepulse.data.remote.JsonPlaceholderApi
import com.example.engagepulse.data.remote.toDomain
import com.example.engagepulse.domain.model.ContentItem
import retrofit2.HttpException
import java.io.IOException

class RemoteContentPagingSource(
    private val api: JsonPlaceholderApi
) : PagingSource<Int, ContentItem>() {
    override fun getRefreshKey(state: PagingState<Int, ContentItem>): Int? {
        return state.anchorPosition?.let { position ->
            state.closestPageToPosition(position)?.prevKey?.plus(1)
                ?: state.closestPageToPosition(position)?.nextKey?.minus(1)
        }
    }

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, ContentItem> {
        val page = params.key ?: 1
        return try {
            val response = api.fetchPosts(page = page, limit = params.loadSize)
            val items = response.map { it.toDomain() }
            LoadResult.Page(
                data = items,
                prevKey = if (page == 1) null else page - 1,
                nextKey = if (items.isEmpty()) null else page + 1
            )
        } catch (exception: IOException) {
            LoadResult.Error(exception)
        } catch (exception: HttpException) {
            LoadResult.Error(exception)
        }
    }
}
