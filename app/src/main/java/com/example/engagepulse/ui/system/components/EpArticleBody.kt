package com.example.engagepulse.ui.system.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import com.example.engagepulse.data.preferences.ReadingFont
import com.example.engagepulse.data.preferences.ReadingPreferences
import com.example.engagepulse.ui.system.foundations.TypeTokens
import com.example.engagepulse.ui.system.primitives.EpText

@Composable
fun EpArticleBody(
    body: String,
    readingPreferences: ReadingPreferences,
    modifier: Modifier = Modifier,
    textColor: Color,
) {
    val baseStyle = TypeTokens.bodyLarge
    
    val fontFamily = when (readingPreferences.font) {
        ReadingFont.Serif -> FontFamily.Serif
        ReadingFont.Sans -> FontFamily.SansSerif
    }

    val dynamicStyle = baseStyle.copy(
        fontSize = baseStyle.fontSize * readingPreferences.textScale,
        lineHeight = baseStyle.lineHeight * readingPreferences.textScale * readingPreferences.lineHeightScale,
        fontFamily = fontFamily
    )

    EpText(
        text = body,
        style = dynamicStyle,
        color = textColor,
        modifier = modifier.fillMaxWidth(),
    )
}
