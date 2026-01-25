package com.example.engagepulse.data.remote

data class GuardianSearchResponse(
    val response: GuardianSearchData,
)

data class GuardianSearchData(
    val status: String,
    val total: Int,
    val startIndex: Int,
    val pageSize: Int,
    val currentPage: Int,
    val pages: Int,
    val results: List<GuardianContent>,
)

data class GuardianItemResponse(
    val response: GuardianItemData,
)

data class GuardianItemData(
    val status: String,
    val content: GuardianContent?,
)

data class GuardianContent(
    val id: String,
    val type: String?,
    val sectionId: String?,
    val sectionName: String?,
    val webPublicationDate: String,
    val webTitle: String,
    val webUrl: String,
    val fields: GuardianFields? = null,
)

data class GuardianFields(
    val bodyText: String? = null,
    val trailText: String? = null,
    val thumbnail: String? = null,
    val byline: String? = null,
)
