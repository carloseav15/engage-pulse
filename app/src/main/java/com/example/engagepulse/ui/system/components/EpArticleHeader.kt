package com.example.engagepulse.ui.system.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.engagepulse.ui.system.foundations.ColorTokens
import com.example.engagepulse.ui.system.foundations.TypeTokens
import com.example.engagepulse.ui.system.primitives.EpText

@Composable
fun EpArticleHeader(
    title: String,
    source: String,
    publishedAt: String,
    modifier: Modifier = Modifier,
    author: String? = null,
    section: String? = null,
    textColor: Color = ColorTokens.onSurface,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
    ) {
        EpText(
            text = title,
            style = TypeTokens.displaySmall,
            color = textColor,
        )
        Spacer(modifier = Modifier.height(16.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (section != null) {
                EpActionPill(
                    label = section.replace('_', ' '),
                    onClick = {}, // Action handled elsewhere or pure display
                )
            }
            EpText(
                text = source,
                style = TypeTokens.labelMedium,
                color = textColor.copy(alpha = 0.7f),
            )
            EpText(
                text = "•",
                style = TypeTokens.labelMedium,
                color = textColor.copy(alpha = 0.4f),
            )
            EpText(
                text = publishedAt,
                style = TypeTokens.labelMedium,
                color = textColor.copy(alpha = 0.7f),
            )
        }
        if (!author.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(8.dp))
            EpText(
                text = "By $author",
                style = TypeTokens.labelMedium,
                color = textColor.copy(alpha = 0.7f),
            )
        }
    }
}
