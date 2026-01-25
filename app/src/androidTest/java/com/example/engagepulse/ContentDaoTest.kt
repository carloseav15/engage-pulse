package com.example.engagepulse

import androidx.paging.PagingSource
import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.engagepulse.data.local.ContentDatabase
import com.example.engagepulse.data.local.ContentEntity
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ContentDaoTest {
    private lateinit var database: ContentDatabase

    @Before
    fun setUp() {
        database =
            Room.inMemoryDatabaseBuilder(
                InstrumentationRegistry.getInstrumentation().targetContext,
                ContentDatabase::class.java,
            )
                .allowMainThreadQueries()
                .build()
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun `paging source orders by publishedAt desc`() =
        runBlocking {
            val dao = database.contentDao()
            val items =
                listOf(
                    buildEntity(id = "new", publishedAt = "2026-01-03T00:00:00Z"),
                    buildEntity(id = "mid", publishedAt = "2026-01-02T00:00:00Z"),
                    buildEntity(id = "old", publishedAt = "2026-01-01T00:00:00Z"),
                )
            dao.upsertAll(items)

            val pagingSource = dao.pagingSource()
            val result =
                pagingSource.load(
                    PagingSource.LoadParams.Refresh(
                        key = null,
                        loadSize = 3,
                        placeholdersEnabled = false,
                    ),
                )

            val page = result as PagingSource.LoadResult.Page
            assertEquals(listOf("new", "mid", "old"), page.data.map { it.id })
        }

    private fun buildEntity(
        id: String,
        publishedAt: String,
    ): ContentEntity {
        return ContentEntity(
            id = id,
            title = "Title $id",
            body = "Body $id",
            source = "Source",
            section = "general",
            author = "Author",
            publishedAt = publishedAt,
            imageUrl = "https://example.com/$id.jpg",
            linkUrl = "https://example.com/$id",
            isFavorite = false,
            isRead = false,
            lastReadAt = 0L,
        )
    }
}
