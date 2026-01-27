package com.example.engagepulse.ui.system.components

import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.engagepulse.data.preferences.ReadingFont
import com.example.engagepulse.ui.system.foundations.TypeTokens
import com.example.engagepulse.ui.system.primitives.EpText

@Composable
fun EpFontSelector(
    selectedFont: ReadingFont,
    onFontSelected: (ReadingFont) -> Unit,
    modifier: Modifier = Modifier,
) {
    SingleChoiceSegmentedButtonRow(modifier = modifier) {
        SegmentedButton(
            selected = selectedFont == ReadingFont.Sans,
            onClick = { onFontSelected(ReadingFont.Sans) },
            shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
        ) {
            EpText("Sans")
        }
        SegmentedButton(
            selected = selectedFont == ReadingFont.Serif,
            onClick = { onFontSelected(ReadingFont.Serif) },
            shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
        ) {
            EpText("Serif")
        }
    }
}
