package com.example.engagepulse.ui.system.layouts

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.example.engagepulse.ui.system.foundations.ColorTokens

@Composable
fun DetailLayout(
    modifier: Modifier = Modifier,
    backgroundColor: Color = ColorTokens.surface,
    hasTransparentStatusBar: Boolean = false,
    topBar: @Composable () -> Unit = {},
    bottomBar: @Composable () -> Unit = {},
    floatingActionButton: @Composable () -> Unit = {},
    content: @Composable () -> Unit,
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = backgroundColor,
        topBar = topBar,
        bottomBar = bottomBar,
        floatingActionButton = floatingActionButton,
        contentWindowInsets = WindowInsets(0, 0, 0, 0), // Handle insets manually for immersive feel
    ) { innerPadding ->
        Box(
            modifier =
                Modifier
                    .fillMaxSize()
                    .let {
                        if (!hasTransparentStatusBar) {
                            it.windowInsetsPadding(WindowInsets.statusBars)
                        } else {
                            it
                        }
                    },
        ) {
            // We ignore innerPadding here to allow full control (immersive),
            // but we might need to pass it down if strictly required.
            // For this design, we want full control.
            content()
        }
    }
}
