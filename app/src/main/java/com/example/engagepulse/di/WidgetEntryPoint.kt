package com.example.engagepulse.di

import com.example.engagepulse.data.retention.RecentContentManager
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@EntryPoint
@InstallIn(SingletonComponent::class)
interface WidgetEntryPoint {
    fun recentContentManager(): RecentContentManager
}
