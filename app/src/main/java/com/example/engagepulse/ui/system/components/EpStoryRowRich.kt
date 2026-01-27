package com.example.engagepulse.ui.system.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.engagepulse.ui.system.foundations.ColorTokens
import com.example.engagepulse.ui.system.foundations.SpacingTokens
import com.example.engagepulse.ui.system.foundations.TypeTokens
import com.example.engagepulse.ui.system.primitives.EpIcon
import com.example.engagepulse.ui.system.primitives.EpText

@Composable
fun EpStoryRowRich(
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
        if (model.imageUrl.isNotBlank()) {
            AsyncImage(
                model = model.imageUrl,
                contentDescription = null,
                modifier =
                    Modifier
                        .width(56.dp)
                        .height(56.dp)
                        .clip(MaterialTheme.shapes.small),
            )
        } else {
            Box(
                modifier =
                    Modifier
                        .width(6.dp)
                        .height(56.dp)
                        .clip(MaterialTheme.shapes.small)
                        .background(MaterialTheme.colorScheme.primaryContainer),
            )
        }
        Spacer(modifier = Modifier.width(SpacingTokens.sm))
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(SpacingTokens.xs),
        ) {
            EpText(
                text = model.title,
                style = TypeTokens.storyTitleFeatured,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            if (model.snippet.isNotBlank()) {
                EpText(
                    text = model.snippet,
                    style = TypeTokens.bodySmall,
                    color = ColorTokens.metaText,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            EpText(
                text = "${model.source} • ${model.publishedAt}",
                style = TypeTokens.meta,
                color = ColorTokens.metaText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(modifier = Modifier.width(SpacingTokens.sm))
        EpIcon(
            imageVector = if (isSaved) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
            contentDescription = if (isSaved) "Saved" else "Save",
            onClick = { onSave(!isSaved) },
        )
    }
}
