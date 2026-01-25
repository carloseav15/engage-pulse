package com.example.engagepulse

import android.app.Application
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import com.example.engagepulse.data.experiment.RemoteConfigManager
import com.example.engagepulse.data.sync.CloudSyncManager
import com.example.engagepulse.data.sync.UserSessionManager
import com.example.engagepulse.observability.CrashReporter
import com.example.engagepulse.observability.StartupTimer
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltAndroidApp
class EngagePulseApplication : Application(), Configuration.Provider {
    @Inject lateinit var remoteConfigManager: RemoteConfigManager

    @Inject lateinit var userSessionManager: UserSessionManager

    @Inject lateinit var cloudSyncManager: CloudSyncManager

    @Inject lateinit var crashReporter: CrashReporter

    @Inject lateinit var workerFactory: HiltWorkerFactory

    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        StartupTimer.markAppStart()
        crashReporter.setEnabled(!BuildConfig.DEBUG)
        remoteConfigManager.initialize()
        applicationScope.launch {
            runCatching { userSessionManager.ensureSignedIn() }
            runCatching { cloudSyncManager.syncDown() }
            runCatching { cloudSyncManager.startRealtimeSync() }
        }
    }

    override val workManagerConfiguration: Configuration
        get() =
            Configuration.Builder()
                .setWorkerFactory(workerFactory)
                .build()
}
