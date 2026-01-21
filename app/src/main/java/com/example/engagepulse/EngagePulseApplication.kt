package com.example.engagepulse

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class EngagePulseApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        com.example.engagepulse.di.ServiceLocator.init(this)
    }
}
