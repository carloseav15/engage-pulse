package com.example.engagepulse.ui.system.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.engagepulse.ui.system.foundations.ColorTokens

@Composable
fun EpReadingProgress(
    progress: Float,
    modifier: Modifier = Modifier,
    color: Color = ColorTokens.primary,
    trackColor: Color = Color.Transparent,
) {
    LinearProgressIndicator(
        progress = { progress },
        modifier =
            modifier
                .fillMaxWidth()
                .height(2.dp),
        color = color,
        trackColor = trackColor,
    )
}
