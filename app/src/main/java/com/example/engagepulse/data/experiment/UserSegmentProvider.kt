package com.example.engagepulse.data.experiment

import android.app.ActivityManager
import android.content.Context
import android.os.Build
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

data class UserSegment(
    val language: String,
    val region: String,
    val sdkInt: Int,
    val deviceTier: String,
) {
    val key: String = "lang=$language|region=$region|sdk=$sdkInt|tier=$deviceTier"
}

interface SegmentProvider {
    fun current(): UserSegment
}

@Singleton
class UserSegmentProvider
    @Inject
    constructor(
        @ApplicationContext private val context: Context,
    ) : SegmentProvider {
        override fun current(): UserSegment {
            val locale = Locale.getDefault()
            val language = locale.language.lowercase()
            val region = locale.country.lowercase()
            val activityManager = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
            val deviceTier = if (activityManager.isLowRamDevice) "low" else "standard"
            return UserSegment(language, region, Build.VERSION.SDK_INT, deviceTier)
        }
    }
