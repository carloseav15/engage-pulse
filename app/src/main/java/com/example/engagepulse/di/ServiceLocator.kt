package com.example.engagepulse.di

import android.content.Context
import androidx.room.Room
import com.example.engagepulse.data.local.ContentDatabase
import com.example.engagepulse.data.remote.JsonPlaceholderApi
import com.example.engagepulse.data.repository.CachedContentRepository
import com.example.engagepulse.domain.repository.ContentRepository
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.util.concurrent.TimeUnit

object ServiceLocator {
    private lateinit var appContext: Context

    fun init(context: Context) {
        appContext = context.applicationContext
    }

    private val okHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .callTimeout(20, TimeUnit.SECONDS)
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .build()
    }

    private val moshi: Moshi by lazy {
        Moshi.Builder()
            .add(KotlinJsonAdapterFactory())
            .build()
    }

    private val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl("https://jsonplaceholder.typicode.com/")
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
    }

    private val api: JsonPlaceholderApi by lazy {
        retrofit.create(JsonPlaceholderApi::class.java)
    }

    private val database: ContentDatabase by lazy {
        check(::appContext.isInitialized) { "ServiceLocator.init(context) must be called first." }
        Room.databaseBuilder(appContext, ContentDatabase::class.java, "engagepulse.db").build()
    }

    val contentRepository: ContentRepository by lazy {
        CachedContentRepository(api, database.contentDao())
    }
}
