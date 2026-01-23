package com.example.engagepulse.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.preferencesDataStoreFile
import androidx.room.Room
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.engagepulse.analytics.AnalyticsTracker
import com.example.engagepulse.analytics.FirebaseAnalyticsTracker
import com.example.engagepulse.data.experiment.ExperimentManager
import com.example.engagepulse.data.experiment.RemoteConfigManager
import com.example.engagepulse.data.experiment.RemoteConfigRepository
import com.example.engagepulse.data.local.ContentDatabase
import com.example.engagepulse.data.remote.GuardianApi
import com.example.engagepulse.data.repository.CachedContentRepository
import com.example.engagepulse.domain.repository.ContentRepository
import com.example.engagepulse.data.retention.RecentContentManager
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.hilt.android.qualifiers.ApplicationContext
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {
    @Provides
    @Singleton
    fun provideLoggingInterceptor(): HttpLoggingInterceptor {
        return HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BASIC
        }
    }

    @Provides
    @Singleton
    fun provideOkHttpClient(
        loggingInterceptor: HttpLoggingInterceptor
    ): OkHttpClient {
        return OkHttpClient.Builder()
            .addInterceptor(loggingInterceptor)
            .callTimeout(20, TimeUnit.SECONDS)
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .build()
    }

    @Provides
    @Singleton
    fun provideRetrofit(okHttpClient: OkHttpClient): Retrofit {
        val moshi = Moshi.Builder()
            .add(KotlinJsonAdapterFactory())
            .build()
        return Retrofit.Builder()
            .baseUrl("https://content.guardianapis.com/")
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
    }

    @Provides
    @Singleton
    fun provideGuardianApi(retrofit: Retrofit): GuardianApi {
        return retrofit.create(GuardianApi::class.java)
    }

    @Provides
    @Singleton
    fun provideDataStore(
        @ApplicationContext context: Context
    ): DataStore<Preferences> {
        return PreferenceDataStoreFactory.create(
            produceFile = { context.preferencesDataStoreFile("engagepulse_prefs") }
        )
    }

    @Provides
    @Singleton
    fun provideDatabase(
        @ApplicationContext context: Context
    ): ContentDatabase {
        return Room.databaseBuilder(context, ContentDatabase::class.java, "engagepulse.db")
            .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5, MIGRATION_5_6)
            .build()
    }

    @Provides
    @Singleton
    fun provideContentRepository(
        api: GuardianApi,
        database: ContentDatabase
    ): ContentRepository = CachedContentRepository(api, database)

    @Provides
    @Singleton
    fun provideRecentContentManager(
        dataStore: DataStore<Preferences>
    ): RecentContentManager = RecentContentManager(dataStore)

    @Provides
    @Singleton
    fun provideFirebaseRemoteConfig(): FirebaseRemoteConfig = FirebaseRemoteConfig.getInstance()

    @Provides
    @Singleton
    fun provideRemoteConfigRepository(
        manager: RemoteConfigManager
    ): RemoteConfigRepository = manager

    @Provides
    @Singleton
    fun provideExperimentManager(
        dataStore: DataStore<Preferences>,
        remoteConfigRepository: RemoteConfigRepository
    ): ExperimentManager = ExperimentManager(dataStore, remoteConfigRepository)

    @Provides
    @Singleton
    fun provideAnalyticsTracker(
        tracker: FirebaseAnalyticsTracker
    ): AnalyticsTracker = tracker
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

private val MIGRATION_5_6 = object : Migration(5, 6) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "ALTER TABLE content_items ADD COLUMN isRead INTEGER NOT NULL DEFAULT 0"
        )
        db.execSQL(
            "ALTER TABLE content_items ADD COLUMN lastReadAt INTEGER NOT NULL DEFAULT 0"
        )
    }
}
