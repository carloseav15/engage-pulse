package com.example.engagepulse.data.repository

import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.example.engagepulse.domain.model.ContentItem

class FakeContentPagingSource(
    private val items: List<ContentItem>,
) : PagingSource<Int, ContentItem>() {
    override fun getRefreshKey(state: PagingState<Int, ContentItem>): Int? {
        return state.anchorPosition?.let { position ->
            state.closestPageToPosition(position)?.prevKey?.plus(1)
                ?: state.closestPageToPosition(position)?.nextKey?.minus(1)
        }
    }

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, ContentItem> {
        val page = params.key ?: 0
        val pageSize = params.loadSize
        val fromIndex = page * pageSize
        val toIndex = (fromIndex + pageSize).coerceAtMost(items.size)

        if (fromIndex >= items.size) {
            return LoadResult.Page(
                data = emptyList(),
                prevKey = if (page == 0) null else page - 1,
                nextKey = null,
            )
        }

        val pageItems = items.subList(fromIndex, toIndex)
        return LoadResult.Page(
            data = pageItems,
            prevKey = if (page == 0) null else page - 1,
            nextKey = if (toIndex == items.size) null else page + 1,
        )
    }
}
