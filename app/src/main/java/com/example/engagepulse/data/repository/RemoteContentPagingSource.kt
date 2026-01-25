package com.example.engagepulse.data.repository

import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.example.engagepulse.BuildConfig
import com.example.engagepulse.data.remote.GuardianApi
import com.example.engagepulse.data.remote.toDomain
import com.example.engagepulse.domain.model.ContentItem
import com.example.engagepulse.observability.AppLogger
import com.example.engagepulse.observability.CrashReporter
import retrofit2.HttpException
import java.io.IOException

class RemoteContentPagingSource(
    private val api: GuardianApi,
    private val section: String?,
    private val query: String?,
    private val crashReporter: CrashReporter,
) : PagingSource<Int, ContentItem>() {
    private val apiKey = BuildConfig.GUARDIAN_API_KEY

    override fun getRefreshKey(state: PagingState<Int, ContentItem>): Int? {
        return state.anchorPosition?.let { position ->
            state.closestPageToPosition(position)?.prevKey?.plus(1)
                ?: state.closestPageToPosition(position)?.nextKey?.minus(1)
        }
    }

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, ContentItem> {
        val page = params.key ?: 1
        return try {
            if (apiKey.isBlank()) {
                return LoadResult.Error(IllegalStateException("Missing GUARDIAN_API_KEY"))
            }
            val response =
                api.search(
                    page = page,
                    pageSize = params.loadSize,
                    showFields = GuardianRequestDefaults.showFields,
                    section = section,
                    query = query,
                    orderBy = GuardianRequestDefaults.orderBy,
                    apiKey = apiKey,
                )
            val items =
                response.response.results.mapNotNull { result ->
                    runCatching { result.toDomain() }.getOrElse { throwable ->
                        AppLogger.warn(
                            tag = "RemoteContentPagingSource",
                            event = "paging_mapping_failure",
                            data = mapOf("source" to "guardian"),
                            throwable = throwable,
                        )
                        crashReporter.recordException(
                            throwable,
                            mapOf("layer" to "paging", "operation" to "map_domain"),
                        )
                        null
                    }
                }
            val endReached = response.response.currentPage >= response.response.pages
            LoadResult.Page(
                data = items,
                prevKey = if (page == 1) null else page - 1,
                nextKey = if (endReached) null else page + 1,
            )
        } catch (exception: IOException) {
            AppLogger.warn(
                tag = "RemoteContentPagingSource",
                event = "paging_io_failure",
                data = mapOf("section" to (section ?: "latest")),
                throwable = exception,
            )
            crashReporter.recordException(
                exception,
                mapOf("layer" to "paging", "operation" to "load", "type" to "io"),
            )
            LoadResult.Error(exception)
        } catch (exception: HttpException) {
            AppLogger.warn(
                tag = "RemoteContentPagingSource",
                event = "paging_http_failure",
                data = mapOf("section" to (section ?: "latest"), "code" to exception.code().toString()),
                throwable = exception,
            )
            crashReporter.recordException(
                exception,
                mapOf("layer" to "paging", "operation" to "load", "type" to "http"),
            )
            LoadResult.Error(exception)
        }
    }
}
