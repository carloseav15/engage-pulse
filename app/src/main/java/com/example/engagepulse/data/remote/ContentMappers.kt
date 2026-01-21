package com.example.engagepulse.data.remote

import com.example.engagepulse.data.local.ContentEntity
import com.example.engagepulse.domain.model.ContentItem

private const val SOURCE_NAME = "JSONPlaceholder"

fun PostDto.toDomain(): ContentItem {
    val idString = id.toString()
    val day = 1 + (id % 28)
    return ContentItem(
        id = idString,
        title = title.replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() },
        body = body,
        source = SOURCE_NAME,
        publishedAt = "Jan $day, 2026",
        imageUrl = "https://picsum.photos/seed/$idString/600/400",
        linkUrl = "https://jsonplaceholder.typicode.com/posts/$idString",
        isFavorite = false
    )
}

fun PostDto.toEntity(isFavorite: Boolean = false): ContentEntity {
    val idString = id.toString()
    val day = 1 + (id % 28)
    return ContentEntity(
        id = idString,
        title = title.replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() },
        body = body,
        source = SOURCE_NAME,
        publishedAt = "Jan $day, 2026",
        imageUrl = "https://picsum.photos/seed/$idString/600/400",
        linkUrl = "https://jsonplaceholder.typicode.com/posts/$idString",
        isFavorite = isFavorite
    )
}
