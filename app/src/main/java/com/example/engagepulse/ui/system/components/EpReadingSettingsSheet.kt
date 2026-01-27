package com.example.engagepulse.ui.system.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Switch
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.engagepulse.data.preferences.ReadingFont
import com.example.engagepulse.data.preferences.ReadingPreferences
import com.example.engagepulse.data.preferences.ReadingTheme
import com.example.engagepulse.ui.system.layouts.ReadingModeLayout
import com.example.engagepulse.ui.system.primitives.EpText

@Composable
fun EpReadingSettingsSheet(
    readingPreferences: ReadingPreferences,
    onTextScaleChange: (Float) -> Unit,
    onThemeChange: (ReadingTheme) -> Unit,
    onLineHeightChange: (Float) -> Unit,
    onFontChange: (ReadingFont) -> Unit,
    onImmersiveChange: (Boolean) -> Unit,
    onContentPaddingChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
) {
    ReadingModeLayout(title = "Reading Settings", modifier = modifier) {
        Column(verticalArrangement = Arrangement.spacedBy(24.dp)) {
            // Theme
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                EpText("Theme")
                EpThemeSelector(
                    selectedTheme = readingPreferences.theme,
                    onThemeSelected = onThemeChange,
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            // Font
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                EpText("Font")
                EpFontSelector(
                    selectedFont = readingPreferences.font,
                    onFontSelected = onFontChange,
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            // Sliders
            EpTextSettings(
                textScale = readingPreferences.textScale,
                onTextScaleChange = onTextScaleChange,
                lineHeightScale = readingPreferences.lineHeightScale,
                onLineHeightChange = onLineHeightChange,
                contentPaddingScale = readingPreferences.contentPaddingScale,
                onContentPaddingChange = onContentPaddingChange,
            )

            // Immersive Mode
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                EpText("Immersive Mode")
                Switch(
                    checked = readingPreferences.immersiveMode,
                    onCheckedChange = { onImmersiveChange(it) },
                )
            }
        }
    }
}
