package com.example.engagepulse.data.remote

import com.example.engagepulse.data.local.ContentEntity
import com.example.engagepulse.domain.model.ContentItem
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

private val inputFormat =
    SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US).apply {
        timeZone = TimeZone.getTimeZone("UTC")
    }
private val outputFormat = SimpleDateFormat("MMM d, yyyy", Locale.US)

private fun formatDate(iso: String): String {
    return runCatching { outputFormat.format(inputFormat.parse(iso)!!) }.getOrDefault(iso)
}

private fun stripHtml(text: String): String {
    return text.replace(Regex("<[^>]*>"), " ").replace(Regex("\\s+"), " ").trim()
}

fun GuardianContent.toDomain(): ContentItem {
    return ContentItem(
        id = id,
        title = webTitle,
        body =
            fields?.bodyText?.takeIf { it.isNotBlank() }
                ?: fields?.trailText?.let { stripHtml(it) }
                ?: "",
        source = sectionName?.takeIf { it.isNotBlank() } ?: "The Guardian",
        section =
            sectionName
                ?.takeIf { it.isNotBlank() }
                ?.lowercase()
                ?.replace(" ", "_")
                ?: "general",
        author = fields?.byline?.takeIf { it.isNotBlank() } ?: "",
        publishedAt = formatDate(webPublicationDate),
        imageUrl =
            fields?.thumbnail
                ?: "https://picsum.photos/seed/${id.hashCode()}/600/400",
        linkUrl = webUrl,
        isFavorite = false,
        isRead = false,
        lastReadAt = 0L,
    )
}

fun GuardianContent.toEntity(
    isFavorite: Boolean = false,
    isRead: Boolean = false,
    lastReadAt: Long = 0L,
): ContentEntity {
    return ContentEntity(
        id = id,
        title = webTitle,
        body =
            fields?.bodyText?.takeIf { it.isNotBlank() }
                ?: fields?.trailText?.let { stripHtml(it) }
                ?: "",
        source = sectionName?.takeIf { it.isNotBlank() } ?: "The Guardian",
        section =
            sectionName
                ?.takeIf { it.isNotBlank() }
                ?.lowercase()
                ?.replace(" ", "_")
                ?: "general",
        author = fields?.byline?.takeIf { it.isNotBlank() } ?: "",
        publishedAt = webPublicationDate,
        imageUrl =
            fields?.thumbnail
                ?: "https://picsum.photos/seed/${id.hashCode()}/600/400",
        linkUrl = webUrl,
        isFavorite = isFavorite,
        isRead = isRead,
        lastReadAt = lastReadAt,
        lastUpdatedAt = System.currentTimeMillis(),
    )
}
