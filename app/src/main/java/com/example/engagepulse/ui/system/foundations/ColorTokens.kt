package com.example.engagepulse.ui.system.foundations

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

object ColorTokens {
    val primary: Color @Composable get() = MaterialTheme.colorScheme.primary
    val onPrimary: Color @Composable get() = MaterialTheme.colorScheme.onPrimary
    val primaryContainer: Color @Composable get() = MaterialTheme.colorScheme.primaryContainer
    val onPrimaryContainer: Color @Composable get() = MaterialTheme.colorScheme.onPrimaryContainer
    val secondary: Color @Composable get() = MaterialTheme.colorScheme.secondary
    val onSecondary: Color @Composable get() = MaterialTheme.colorScheme.onSecondary
    val secondaryContainer: Color @Composable get() = MaterialTheme.colorScheme.secondaryContainer
    val onSecondaryContainer: Color @Composable get() = MaterialTheme.colorScheme.onSecondaryContainer
    val tertiary: Color @Composable get() = MaterialTheme.colorScheme.tertiary
    val onTertiary: Color @Composable get() = MaterialTheme.colorScheme.onTertiary
    val tertiaryContainer: Color @Composable get() = MaterialTheme.colorScheme.tertiaryContainer
    val onTertiaryContainer: Color @Composable get() = MaterialTheme.colorScheme.onTertiaryContainer
    val background: Color @Composable get() = MaterialTheme.colorScheme.background
    val onBackground: Color @Composable get() = MaterialTheme.colorScheme.onBackground
    val surface: Color @Composable get() = MaterialTheme.colorScheme.surface
    val onSurface: Color @Composable get() = MaterialTheme.colorScheme.onSurface
    val surfaceVariant: Color @Composable get() = MaterialTheme.colorScheme.surfaceVariant
    val onSurfaceVariant: Color @Composable get() = MaterialTheme.colorScheme.onSurfaceVariant
    val metaText: Color
        @Composable get() = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.68f)
    val outline: Color @Composable get() = MaterialTheme.colorScheme.outline
    val outlineVariant: Color @Composable get() = MaterialTheme.colorScheme.outlineVariant
}
