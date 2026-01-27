package com.example.engagepulse.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemKey
import com.example.engagepulse.domain.model.ContentItem
import com.example.engagepulse.ui.state.FavoritesViewModel
import com.example.engagepulse.ui.system.components.EpStoryRowCompact
import com.example.engagepulse.ui.system.components.StoryModel

@Composable
fun FavoritesScreen(
    onOpenDetail: (String) -> Unit,
    onBrowseFeed: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: FavoritesViewModel = hiltViewModel(),
) {
    val favorites = viewModel.favoritesFlow.collectAsLazyPagingItems()

    if (favorites.itemCount == 0) {
        Column(
            modifier =
                modifier
                    .fillMaxSize()
                    .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = "Nothing saved yet.",
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.semantics { heading() },
            )
            Text(text = "Save a story and it will live here for later.")
            Spacer(modifier = Modifier.height(12.dp))
            TextButton(
                onClick = onBrowseFeed,
                modifier = Modifier.height(48.dp),
            ) {
                Text("Browse feed")
            }
        }
        return
    }

    androidx.compose.foundation.lazy.LazyColumn(
        modifier =
            modifier
                .fillMaxSize()
                .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items(
            count = favorites.itemCount,
            key = favorites.itemKey { it.id },
        ) { index ->
            val item = favorites[index] ?: return@items
            FavoriteCard(
                item = item,
                onOpenDetail = onOpenDetail,
                onToggleFavorite = { id, isFavorite -> viewModel.toggleFavorite(id, isFavorite) },
            )
        }
    }
}

@Composable
private fun FavoriteCard(
    item: ContentItem,
    onOpenDetail: (String) -> Unit,
    onToggleFavorite: (String, Boolean) -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface,
        shape = MaterialTheme.shapes.medium,
    ) {
        EpStoryRowCompact(
            model = item.toStoryModel(),
            isSaved = true,
            onOpen = { onOpenDetail(item.id) },
            onSave = { next -> onToggleFavorite(item.id, next) },
            modifier =
                Modifier
                    .padding(horizontal = 12.dp, vertical = 4.dp)
                    .clickable { onOpenDetail(item.id) },
        )
    }
}

private fun ContentItem.toStoryModel(): StoryModel =
    StoryModel(
        id = id,
        title = title,
        source = source,
        publishedAt = publishedAt,
        snippet = body,
        imageUrl = imageUrl,
        isRead = isRead,
    )
