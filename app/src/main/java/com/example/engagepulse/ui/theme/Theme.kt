package com.example.engagepulse.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme =
    darkColorScheme(
        primary = EmeraldGreen,
        onPrimary = DarkOnSurface,
        primaryContainer = EmeraldGreenDark,
        onPrimaryContainer = EmeraldGreenLight,
        secondary = WarmSecondaryContainer,
        onSecondary = DarkBackground,
        secondaryContainer = WarmSecondary,
        onSecondaryContainer = WarmSecondaryContainer,
        tertiary = WarmTertiaryContainer,
        onTertiary = DarkBackground,
        tertiaryContainer = WarmTertiary,
        onTertiaryContainer = WarmTertiaryContainer,
        background = DarkBackground,
        onBackground = DarkOnSurface,
        surface = DarkSurface,
        onSurface = DarkOnSurface,
        surfaceVariant = DarkSurfaceVariant,
        onSurfaceVariant = WarmOutlineVariant,
        outline = DarkOutline,
        outlineVariant = DarkOutlineVariant,
    )

private val LightColorScheme =
    lightColorScheme(
        primary = EmeraldGreen,
        onPrimary = WarmSurface,
        primaryContainer = EmeraldGreenLight,
        onPrimaryContainer = WarmOnSurface,
        secondary = WarmSecondary,
        onSecondary = WarmSurface,
        secondaryContainer = WarmSecondaryContainer,
        onSecondaryContainer = WarmOnSecondaryContainer,
        tertiary = WarmTertiary,
        onTertiary = WarmSurface,
        tertiaryContainer = WarmTertiaryContainer,
        onTertiaryContainer = WarmOnTertiaryContainer,
        background = WarmBackground,
        onBackground = WarmOnSurface,
        surface = WarmSurface,
        onSurface = WarmOnSurface,
        surfaceVariant = WarmSurfaceVariant,
        onSurfaceVariant = WarmOutline,
        outline = WarmOutline,
        outlineVariant = WarmOutlineVariant,
    )

@Composable
fun EngagePulseTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color is available on Android 12+
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colorScheme =
        when {
            dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
                val context = LocalContext.current
                if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
            }

            darkTheme -> DarkColorScheme
            else -> LightColorScheme
        }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = Shapes,
        content = content,
    )
}
