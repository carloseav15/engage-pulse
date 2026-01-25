package com.example.engagepulse.data.remote

import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface GuardianApi {
    @GET("search")
    suspend fun search(
        @Query("page") page: Int,
        @Query("page-size") pageSize: Int,
        @Query("show-fields") showFields: String,
        @Query("section") section: String?,
        @Query("q") query: String?,
        @Query("order-by") orderBy: String,
        @Query("api-key") apiKey: String,
    ): GuardianSearchResponse

    @GET("{id}")
    suspend fun fetchItem(
        @Path(value = "id", encoded = true) id: String,
        @Query("show-fields") showFields: String,
        @Query("api-key") apiKey: String,
    ): GuardianItemResponse
}
