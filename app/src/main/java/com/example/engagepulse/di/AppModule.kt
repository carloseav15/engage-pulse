package com.example.engagepulse.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.room.Room
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.engagepulse.analytics.AnalyticsPipeline
import com.example.engagepulse.analytics.AnalyticsTracker
import com.example.engagepulse.data.billing.BillingClient
import com.example.engagepulse.data.billing.FakeBillingClient
import com.example.engagepulse.data.experiment.ExperimentManager
import com.example.engagepulse.data.experiment.RemoteConfigManager
import com.example.engagepulse.data.experiment.RemoteConfigRepository
import com.example.engagepulse.data.experiment.SegmentProvider
import com.example.engagepulse.data.experiment.UserSegmentProvider
import com.example.engagepulse.data.growth.ReferralManager
import com.example.engagepulse.data.local.ContentDatabase
import com.example.engagepulse.data.local.TopicWeightManager
import com.example.engagepulse.data.preferences.NotificationPreferencesManager
import com.example.engagepulse.data.preferences.OnboardingManager
import com.example.engagepulse.data.preferences.ReadingPreferencesManager
import com.example.engagepulse.data.remote.GuardianApi
import com.example.engagepulse.data.repository.CachedContentRepository
import com.example.engagepulse.data.repository.StreamKeys
import com.example.engagepulse.data.retention.ReadingStreakManager
import com.example.engagepulse.data.retention.RecentContentManager
import com.example.engagepulse.data.sync.CloudSyncManager
import com.example.engagepulse.domain.repository.ContentRepository
import com.example.engagepulse.notifications.NotificationScheduler
import com.example.engagepulse.notifications.ReminderScheduler
import com.example.engagepulse.observability.CrashReporter
import com.example.engagepulse.observability.FirebaseCrashReporter
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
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
    fun provideOkHttpClient(loggingInterceptor: HttpLoggingInterceptor): OkHttpClient {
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
        val moshi =
            Moshi.Builder()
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
        @ApplicationContext context: Context,
    ): DataStore<Preferences> {
        return DataStoreFactory.provide(context)
    }

    @Provides
    @Singleton
    fun provideDatabase(
        @ApplicationContext context: Context,
    ): ContentDatabase {
        return Room.databaseBuilder(context, ContentDatabase::class.java, "engagepulse.db")
            .addMigrations(
                MIGRATION_1_2,
                MIGRATION_2_3,
                MIGRATION_3_4,
                MIGRATION_4_5,
                MIGRATION_5_6,
                MIGRATION_6_7,
                MIGRATION_7_8,
                MIGRATION_8_9,
                MIGRATION_9_10,
                MIGRATION_10_11,
                MIGRATION_11_12,
                MIGRATION_12_13,
            )
            .build()
    }

    @Provides
    @Singleton
    fun provideContentRepository(
        api: GuardianApi,
        database: ContentDatabase,
        syncManager: CloudSyncManager,
        crashReporter: CrashReporter,
    ): ContentRepository = CachedContentRepository(api, database, syncManager, crashReporter)

    @Provides
    @Singleton
    fun provideRecentContentManager(dataStore: DataStore<Preferences>): RecentContentManager =
        RecentContentManager(dataStore)

    @Provides
    @Singleton
    fun provideReadingStreakManager(dataStore: DataStore<Preferences>): ReadingStreakManager =
        ReadingStreakManager(dataStore)

    @Provides
    @Singleton
    fun provideOnboardingManager(dataStore: DataStore<Preferences>): OnboardingManager = OnboardingManager(dataStore)

    @Provides
    @Singleton
    fun provideReadingPreferencesManager(dataStore: DataStore<Preferences>): ReadingPreferencesManager =
        ReadingPreferencesManager(dataStore)

    @Provides
    @Singleton
    fun provideNotificationPreferencesManager(dataStore: DataStore<Preferences>): NotificationPreferencesManager =
        NotificationPreferencesManager(dataStore)

    @Provides
    @Singleton
    fun provideFirebaseRemoteConfig(): FirebaseRemoteConfig = FirebaseRemoteConfig.getInstance()

    @Provides
    @Singleton
    fun provideFirebaseAuth(): FirebaseAuth = FirebaseAuth.getInstance()

    @Provides
    @Singleton
    fun provideFirebaseFirestore(): FirebaseFirestore = FirebaseFirestore.getInstance()

    @Provides
    @Singleton
    fun provideRemoteConfigRepository(manager: RemoteConfigManager): RemoteConfigRepository = manager

    @Provides
    @Singleton
    fun provideExperimentManager(
        dataStore: DataStore<Preferences>,
        remoteConfigRepository: RemoteConfigRepository,
        segmentProvider: SegmentProvider,
    ): ExperimentManager = ExperimentManager(dataStore, remoteConfigRepository, segmentProvider)

    @Provides
    @Singleton
    fun provideSegmentProvider(provider: UserSegmentProvider): SegmentProvider = provider

    @Provides
    @Singleton
    fun provideAnalyticsTracker(pipeline: AnalyticsPipeline): AnalyticsTracker = pipeline

    @Provides
    @Singleton
    fun provideReferralManager(dataStore: DataStore<Preferences>): ReferralManager = ReferralManager(dataStore)

    @Provides
    @Singleton
    fun provideBillingClient(client: FakeBillingClient): BillingClient = client

    @Provides
    @Singleton
    fun provideCrashReporter(reporter: FirebaseCrashReporter): CrashReporter = reporter

    @Provides
    @Singleton
    fun provideNotificationScheduler(
        @ApplicationContext context: Context,
    ): NotificationScheduler = NotificationScheduler(context)

    @Provides
    @Singleton
    fun provideReminderScheduler(scheduler: NotificationScheduler): ReminderScheduler = scheduler

    @Provides
    @Singleton
    fun provideTopicWeightManager(database: ContentDatabase): TopicWeightManager =
        TopicWeightManager(database.topicWeightDao())
}

private val MIGRATION_1_2 =
    object : Migration(1, 2) {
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
                    "ALTER TABLE content_items ADD COLUMN isFavorite INTEGER NOT NULL DEFAULT 0",
                )
            }
        }
    }

private val MIGRATION_2_3 =
    object : Migration(2, 3) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS remote_keys (
                    contentId TEXT NOT NULL PRIMARY KEY,
                    prevKey INTEGER,
                    nextKey INTEGER
                )
                """.trimIndent(),
            )
        }
    }

private val MIGRATION_3_4 =
    object : Migration(3, 4) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("DELETE FROM content_items")
            db.execSQL("DELETE FROM remote_keys")
        }
    }

private val MIGRATION_4_5 =
    object : Migration(4, 5) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL(
                "ALTER TABLE content_items ADD COLUMN author TEXT NOT NULL DEFAULT ''",
            )
        }
    }

private val MIGRATION_5_6 =
    object : Migration(5, 6) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL(
                "ALTER TABLE content_items ADD COLUMN isRead INTEGER NOT NULL DEFAULT 0",
            )
            db.execSQL(
                "ALTER TABLE content_items ADD COLUMN lastReadAt INTEGER NOT NULL DEFAULT 0",
            )
        }
    }

private val MIGRATION_6_7 =
    object : Migration(6, 7) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL(
                "ALTER TABLE content_items ADD COLUMN section TEXT NOT NULL DEFAULT 'general'",
            )
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS topic_weights (
                    topic TEXT NOT NULL PRIMARY KEY,
                    weight INTEGER NOT NULL
                )
                """.trimIndent(),
            )
        }
    }

private val MIGRATION_7_8 =
    object : Migration(7, 8) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS collections (
                    id TEXT NOT NULL PRIMARY KEY,
                    name TEXT NOT NULL,
                    createdAt INTEGER NOT NULL
                )
                """.trimIndent(),
            )
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS content_collections (
                    contentId TEXT NOT NULL,
                    collectionId TEXT NOT NULL,
                    PRIMARY KEY(contentId, collectionId)
                )
                """.trimIndent(),
            )
        }
    }

private val MIGRATION_8_9 =
    object : Migration(8, 9) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS remote_keys_new (
                    contentId TEXT NOT NULL,
                    streamKey TEXT NOT NULL DEFAULT 'feed|section=latest|query=',
                    prevKey INTEGER,
                    nextKey INTEGER,
                    PRIMARY KEY(contentId, streamKey)
                )
                """.trimIndent(),
            )
            db.execSQL(
                """
                INSERT INTO remote_keys_new (contentId, streamKey, prevKey, nextKey)
                SELECT contentId, 'feed|section=latest|query=', prevKey, nextKey FROM remote_keys
                """.trimIndent(),
            )
            db.execSQL("DROP TABLE remote_keys")
            db.execSQL("ALTER TABLE remote_keys_new RENAME TO remote_keys")
        }
    }

private val MIGRATION_9_10 =
    object : Migration(9, 10) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS favorite_ids (
                    id TEXT NOT NULL PRIMARY KEY,
                    createdAt INTEGER NOT NULL DEFAULT 0
                )
                """.trimIndent(),
            )
            db.execSQL(
                """
                INSERT OR IGNORE INTO favorite_ids (id, createdAt)
                SELECT id, lastReadAt FROM content_items WHERE isFavorite = 1
                """.trimIndent(),
            )
        }
    }

private val MIGRATION_10_11 =
    object : Migration(10, 11) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL(
                "ALTER TABLE content_items ADD COLUMN lastUpdatedAt INTEGER NOT NULL DEFAULT 0",
            )
        }
    }

private val MIGRATION_11_12 =
    object : Migration(11, 12) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS stream_content (
                    contentId TEXT NOT NULL,
                    streamKey TEXT NOT NULL,
                    PRIMARY KEY(contentId, streamKey)
                )
                """.trimIndent(),
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS index_stream_content_streamKey ON stream_content(streamKey)",
            )
            db.execSQL(
                """
                INSERT OR IGNORE INTO stream_content (contentId, streamKey)
                SELECT id, '${StreamKeys.DEFAULT_LATEST_STREAM_KEY}'
                FROM content_items
                """.trimIndent(),
            )
        }
    }

private val MIGRATION_12_13 =
    object : Migration(12, 13) {
        override fun migrate(db: SupportSQLiteDatabase) {
            // Room expects no indices on stream_content because the entity does not declare any.
            db.execSQL(
                "DROP INDEX IF EXISTS index_stream_content_streamKey",
            )
        }
    }
