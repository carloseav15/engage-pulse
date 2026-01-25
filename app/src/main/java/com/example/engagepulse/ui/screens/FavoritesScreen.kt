package com.example.engagepulse.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import com.example.engagepulse.ui.components.AsyncImageCard
import com.example.engagepulse.ui.state.FavoritesViewModel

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
        verticalArrangement = Arrangement.spacedBy(16.dp),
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
    Card(
        modifier =
            Modifier
                .fillMaxWidth()
                .clickable { onOpenDetail(item.id) },
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            AsyncImageCard(
                imageUrl = item.imageUrl,
                contentDescription = item.title,
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(text = item.title, style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(text = item.source, style = MaterialTheme.typography.labelMedium)
                Spacer(modifier = Modifier.size(8.dp))
                Text(
                    text = item.publishedAt,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (item.isRead) {
                    Spacer(modifier = Modifier.size(8.dp))
                    Text(
                        text = "Read",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = item.body, style = MaterialTheme.typography.bodyMedium)
            Spacer(modifier = Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                FilledTonalButton(
                    onClick = { onOpenDetail(item.id) },
                    modifier = Modifier.height(48.dp),
                ) {
                    Text("Open")
                }
                OutlinedButton(
                    onClick = { onToggleFavorite(item.id, false) },
                    modifier = Modifier.height(48.dp),
                ) {
                    Text("Unfavorite")
                }
            }
        }
    }
}
