package com.example.engagepulse.ui.system.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Slider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.engagepulse.ui.system.primitives.EpText

@Composable
fun EpTextSettings(
    textScale: Float,
    onTextScaleChange: (Float) -> Unit,
    lineHeightScale: Float,
    onLineHeightChange: (Float) -> Unit,
    contentPaddingScale: Float,
    onContentPaddingChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // Text Size
        TextSettingRow(
            label = "Text Size",
            value = textScale,
            onValueChange = onTextScaleChange,
            range = 0.85f..1.5f,
        )

        // Line Height
        TextSettingRow(
            label = "Line Height",
            value = lineHeightScale,
            onValueChange = onLineHeightChange,
            range = 0.9f..1.5f,
        )

        // Margins
        TextSettingRow(
            label = "Margins",
            value = contentPaddingScale,
            onValueChange = onContentPaddingChange,
            range = 0f..2f,
        )
    }
}

@Composable
private fun TextSettingRow(
    label: String,
    value: Float,
    onValueChange: (Float) -> Unit,
    range: ClosedFloatingPointRange<Float>,
) {
    Column {
        EpText(text = label)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            EpText(text = "A", modifier = Modifier.padding(end = 8.dp)) // Small
            Slider(
                value = value,
                onValueChange = onValueChange,
                valueRange = range,
                steps = 6,
                modifier = Modifier.weight(1f),
            )
            EpText(text = "A", modifier = Modifier.padding(start = 8.dp)) // Large
        }
    }
}
