package com.example.engagepulse

import android.app.Application
import com.example.engagepulse.data.experiment.RemoteConfigManager
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

@HiltAndroidApp
class EngagePulseApplication : Application() {
    @Inject lateinit var remoteConfigManager: RemoteConfigManager

    override fun onCreate() {
        super.onCreate()
        remoteConfigManager.initialize()
    }
}
