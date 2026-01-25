package com.example.engagepulse

import android.app.Application
import com.example.engagepulse.data.experiment.RemoteConfigManager
import com.example.engagepulse.data.sync.CloudSyncManager
import com.example.engagepulse.data.sync.UserSessionManager
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltAndroidApp
class EngagePulseApplication : Application() {
    @Inject lateinit var remoteConfigManager: RemoteConfigManager

    @Inject lateinit var userSessionManager: UserSessionManager

    @Inject lateinit var cloudSyncManager: CloudSyncManager

    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        remoteConfigManager.initialize()
        applicationScope.launch {
            runCatching { userSessionManager.ensureSignedIn() }
            runCatching { cloudSyncManager.syncDown() }
            runCatching { cloudSyncManager.startRealtimeSync() }
        }
    }
}
