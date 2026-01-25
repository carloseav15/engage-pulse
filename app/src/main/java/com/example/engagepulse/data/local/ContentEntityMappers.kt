package com.example.engagepulse.data.local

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

fun ContentEntity.toDomain(): ContentItem {
    return ContentItem(
        id = id,
        title = title,
        body = body,
        source = source,
        section = section,
        author = author,
        publishedAt = formatDate(publishedAt),
        imageUrl = imageUrl,
        linkUrl = linkUrl,
        isFavorite = isFavorite,
        isRead = isRead,
        lastReadAt = lastReadAt,
    )
}
