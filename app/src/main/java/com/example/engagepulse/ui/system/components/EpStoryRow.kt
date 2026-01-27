package com.example.engagepulse.ui.system.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.engagepulse.ui.system.foundations.SpacingTokens
import com.example.engagepulse.ui.system.foundations.ColorTokens
import com.example.engagepulse.ui.system.foundations.TypeTokens
import com.example.engagepulse.ui.system.primitives.EpIcon
import com.example.engagepulse.ui.system.primitives.EpText

@Composable
fun EpStoryRow(
    model: StoryModel,
    isSaved: Boolean,
    onOpen: () -> Unit,
    onSave: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .clickable(role = Role.Button, onClick = onOpen)
                .semantics(mergeDescendants = true) { },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(SpacingTokens.xs),
        ) {
            EpText(
                text = model.title,
                style = TypeTokens.storyTitleList,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(SpacingTokens.xs)) {
                EpText(
                    text = model.source,
                    style = TypeTokens.meta,
                    color = ColorTokens.metaText,
                )
                EpText(
                    text = model.publishedAt,
                    style = TypeTokens.meta,
                    color = ColorTokens.metaText,
                )
            }
            if (model.snippet.isNotBlank()) {
                EpText(
                    text = model.snippet,
                    style = TypeTokens.bodySmall,
                    color = ColorTokens.metaText,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        Spacer(modifier = Modifier.width(SpacingTokens.sm))
        EpIcon(
            imageVector = if (isSaved) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
            contentDescription = if (isSaved) "Saved" else "Save",
            onClick = { onSave(!isSaved) },
        )
    }
}
