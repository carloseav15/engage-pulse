package com.example.engagepulse.ui.system.components

import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.engagepulse.data.preferences.ReadingTheme
import com.example.engagepulse.ui.system.primitives.EpText

@Composable
fun EpThemeSelector(
    selectedTheme: ReadingTheme,
    onThemeSelected: (ReadingTheme) -> Unit,
    modifier: Modifier = Modifier,
) {
    SingleChoiceSegmentedButtonRow(modifier = modifier) {
        SegmentedButton(
            selected = selectedTheme == ReadingTheme.Standard,
            onClick = { onThemeSelected(ReadingTheme.Standard) },
            shape = SegmentedButtonDefaults.itemShape(index = 0, count = 3),
        ) {
            EpText("Standard")
        }
        SegmentedButton(
            selected = selectedTheme == ReadingTheme.Sepia,
            onClick = { onThemeSelected(ReadingTheme.Sepia) },
            shape = SegmentedButtonDefaults.itemShape(index = 1, count = 3),
        ) {
            EpText("Sepia")
        }
        SegmentedButton(
            selected = selectedTheme == ReadingTheme.HighContrast,
            onClick = { onThemeSelected(ReadingTheme.HighContrast) },
            shape = SegmentedButtonDefaults.itemShape(index = 2, count = 3),
        ) {
            EpText("Contrast")
        }
    }
}
