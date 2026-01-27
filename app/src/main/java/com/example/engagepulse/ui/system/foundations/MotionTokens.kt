package com.example.engagepulse.ui.system.foundations

import android.content.Context
import android.provider.Settings
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing

object MotionTokens {
    const val durationFastMillis: Int = 120
    const val durationMediumMillis: Int = 200
    const val durationSlowMillis: Int = 320

    val easingStandard: Easing = CubicBezierEasing(0.2f, 0.0f, 0.0f, 1.0f)
    val easingEmphasized: Easing = CubicBezierEasing(0.2f, 0.0f, 0.0f, 1.0f)

    fun shouldAnimate(context: Context): Boolean {
        return try {
            Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) != 0f
        } catch (exception: SecurityException) {
            true
        }
    }
}
