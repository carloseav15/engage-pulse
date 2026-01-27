package com.example.engagepulse.ui.system.foundations

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp

object TypeTokens {
    val displayLarge: TextStyle @Composable get() = MaterialTheme.typography.displayLarge
    val displayMedium: TextStyle @Composable get() = MaterialTheme.typography.displayMedium
    val displaySmall: TextStyle @Composable get() = MaterialTheme.typography.displaySmall
    val headlineLarge: TextStyle @Composable get() = MaterialTheme.typography.headlineLarge
    val headlineMedium: TextStyle @Composable get() = MaterialTheme.typography.headlineMedium
    val headlineSmall: TextStyle @Composable get() = MaterialTheme.typography.headlineSmall
    val titleLarge: TextStyle @Composable get() = MaterialTheme.typography.titleLarge
    val titleMedium: TextStyle @Composable get() = MaterialTheme.typography.titleMedium
    val titleSmall: TextStyle @Composable get() = MaterialTheme.typography.titleSmall
    val bodyLarge: TextStyle @Composable get() = MaterialTheme.typography.bodyLarge
    val bodyMedium: TextStyle @Composable get() = MaterialTheme.typography.bodyMedium
    val bodySmall: TextStyle @Composable get() = MaterialTheme.typography.bodySmall

    val labelLarge: TextStyle @Composable get() = ensureMinLabel(MaterialTheme.typography.labelLarge)
    val labelMedium: TextStyle @Composable get() = ensureMinLabel(MaterialTheme.typography.labelMedium)
    val labelSmall: TextStyle @Composable get() = ensureMinLabel(MaterialTheme.typography.labelSmall)

    val sectionTitle: TextStyle
        @Composable get() = MaterialTheme.typography.titleSmall
    val storyTitleFeatured: TextStyle
        @Composable get() = MaterialTheme.typography.titleMedium
    val storyTitleList: TextStyle
        @Composable get() = MaterialTheme.typography.titleSmall
    val meta: TextStyle
        @Composable get() = ensureMinLabel(MaterialTheme.typography.labelMedium)

    @Composable
    private fun ensureMinLabel(
        style: TextStyle,
        min: TextUnit = 12.sp,
    ): TextStyle {
        return if (style.fontSize < min) style.copy(fontSize = min) else style
    }
}
