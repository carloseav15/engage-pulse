package com.example.engagepulse.data.remote

import retrofit2.http.GET

interface EngagePulseApi {
    @GET("feed")
    suspend fun fetchFeed(): List<ContentDto>
}
