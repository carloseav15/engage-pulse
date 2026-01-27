package com.example.engagepulse.ui.screens

import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BugReport
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import com.example.engagepulse.BuildConfig
import com.example.engagepulse.ui.system.components.EpActionPill
import com.example.engagepulse.ui.system.components.EpSectionHeader
import com.example.engagepulse.ui.system.foundations.SpacingTokens

@Composable
fun SettingsScreen(
    onOpenNotifications: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var showDebug by remember { mutableStateOf(false) }
    Column(
        modifier =
            modifier
                .fillMaxSize()
                .padding(SpacingTokens.homePagePadding),
        verticalArrangement = Arrangement.spacedBy(SpacingTokens.homeModuleGap),
    ) {
        EpSectionHeader(
            title = "Preferences",
            modifier =
                if (BuildConfig.DEBUG) {
                    Modifier.pointerInput(Unit) {
                        detectTapGestures(onLongPress = { showDebug = true })
                    }
                } else {
                    Modifier
                },
        )
        EpActionPill(
            label = "Notifications",
            icon = Icons.Rounded.Notifications,
            onClick = onOpenNotifications,
            modifier = Modifier.fillMaxWidth(),
        )

        if (BuildConfig.DEBUG && showDebug) {
            Spacer(modifier = Modifier.height(SpacingTokens.homeSectionGap))
            EpSectionHeader(title = "Debug")
            EpActionPill(
                label = "Falla de prueba",
                icon = Icons.Rounded.BugReport,
                onClick = { throw RuntimeException("Test Crash") },
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}
