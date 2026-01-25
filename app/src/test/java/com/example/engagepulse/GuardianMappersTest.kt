package com.example.engagepulse

import com.example.engagepulse.data.remote.GuardianContent
import com.example.engagepulse.data.remote.GuardianFields
import com.example.engagepulse.data.remote.toDomain
import com.example.engagepulse.data.remote.toEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GuardianMappersTest {
    @Test
    fun `toDomain formats section date and strips html`() {
        val content =
            GuardianContent(
                id = "tech/2026/jan/01/sample",
                type = "article",
                sectionId = "technology",
                sectionName = "Data Science",
                webPublicationDate = "2026-01-01T10:00:00Z",
                webTitle = "Sample Story",
                webUrl = "https://example.com/story",
                fields =
                    GuardianFields(
                        bodyText = null,
                        trailText = "Hello <b>World</b>",
                        thumbnail = null,
                        byline = "Author",
                    ),
            )

        val domain = content.toDomain()

        assertEquals("data_science", domain.section)
        assertEquals("Jan 1, 2026", domain.publishedAt)
        assertEquals("Hello World", domain.body)
        assertTrue(domain.imageUrl.contains("picsum.photos"))
    }

    @Test
    fun `toEntity keeps iso date and preserves favorite flags`() {
        val content =
            GuardianContent(
                id = "tech/2026/jan/02/sample",
                type = "article",
                sectionId = "science",
                sectionName = "Science",
                webPublicationDate = "2026-01-02T08:00:00Z",
                webTitle = "Another Story",
                webUrl = "https://example.com/story2",
                fields = GuardianFields(bodyText = "Body", byline = ""),
            )

        val entity = content.toEntity(isFavorite = true, isRead = true, lastReadAt = 1234L)

        assertEquals("2026-01-02T08:00:00Z", entity.publishedAt)
        assertEquals(true, entity.isFavorite)
        assertEquals(true, entity.isRead)
        assertEquals(1234L, entity.lastReadAt)
    }
}
