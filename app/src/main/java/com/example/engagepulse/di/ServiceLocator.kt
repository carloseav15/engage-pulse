package com.example.engagepulse.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.preferencesDataStoreFile
import androidx.room.Room
import com.example.engagepulse.analytics.AnalyticsTracker
import com.example.engagepulse.analytics.LogcatAnalyticsTracker
import com.example.engagepulse.data.experiment.ExperimentManager
import com.example.engagepulse.data.retention.RecentContentManager
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.engagepulse.data.local.ContentDatabase
import com.example.engagepulse.data.remote.GuardianApi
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
            .baseUrl("https://content.guardianapis.com/")
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
    }

    private val api: GuardianApi by lazy {
        retrofit.create(GuardianApi::class.java)
    }

    private val dataStore: DataStore<Preferences> by lazy {
        check(::appContext.isInitialized) { "ServiceLocator.init(context) must be called first." }
        PreferenceDataStoreFactory.create(
            produceFile = { appContext.preferencesDataStoreFile("engagepulse_prefs") }
        )
    }

    private val database: ContentDatabase by lazy {
        check(::appContext.isInitialized) { "ServiceLocator.init(context) must be called first." }
        Room.databaseBuilder(appContext, ContentDatabase::class.java, "engagepulse.db")
            .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5)
            .build()
    }

    private val MIGRATION_1_2 = object : Migration(1, 2) {
        override fun migrate(db: SupportSQLiteDatabase) {
            val cursor = db.query("PRAGMA table_info(content_items)")
            var hasColumn = false
            cursor.use {
                val nameIndex = it.getColumnIndex("name")
                while (it.moveToNext()) {
                    if (nameIndex >= 0 && it.getString(nameIndex) == "isFavorite") {
                        hasColumn = true
                        break
                    }
                }
            }
            if (!hasColumn) {
                db.execSQL(
                    "ALTER TABLE content_items ADD COLUMN isFavorite INTEGER NOT NULL DEFAULT 0"
                )
            }
        }
    }

    private val MIGRATION_2_3 = object : Migration(2, 3) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS remote_keys (
                    contentId TEXT NOT NULL PRIMARY KEY,
                    prevKey INTEGER,
                    nextKey INTEGER
                )
                """.trimIndent()
            )
        }
    }

    private val MIGRATION_3_4 = object : Migration(3, 4) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("DELETE FROM content_items")
            db.execSQL("DELETE FROM remote_keys")
        }
    }

    private val MIGRATION_4_5 = object : Migration(4, 5) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL(
                "ALTER TABLE content_items ADD COLUMN author TEXT NOT NULL DEFAULT ''"
            )
        }
    }

    val contentRepository: ContentRepository by lazy {
        CachedContentRepository(api, database)
    }

    val experimentManager: ExperimentManager by lazy {
        ExperimentManager(dataStore)
    }

    val recentContentManager: RecentContentManager by lazy {
        RecentContentManager(dataStore)
    }

    val analyticsTracker: AnalyticsTracker by lazy {
        LogcatAnalyticsTracker()
    }
}
