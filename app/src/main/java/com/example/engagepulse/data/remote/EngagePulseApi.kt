package com.example.engagepulse.data.remote

import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface JsonPlaceholderApi {
    @GET("posts")
    suspend fun fetchPosts(): List<PostDto>

    @GET("posts/{id}")
    suspend fun fetchPost(@Path("id") id: Int): PostDto

    @GET("posts")
    suspend fun fetchPosts(
        @Query("_page") page: Int,
        @Query("_limit") limit: Int
    ): List<PostDto>
}
