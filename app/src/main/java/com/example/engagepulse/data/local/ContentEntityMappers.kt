package com.example.engagepulse.data.local

import com.example.engagepulse.domain.model.ContentItem

fun ContentEntity.toDomain(): ContentItem {
    return ContentItem(
        id = id,
        title = title,
        body = body,
        source = source,
        publishedAt = publishedAt,
        imageUrl = imageUrl,
        linkUrl = linkUrl,
        isFavorite = isFavorite
    )
}
