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
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.TextButton
import androidx.compose.material3.Text
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.paging.LoadState
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemKey
import com.example.engagepulse.data.experiment.Variant
import com.example.engagepulse.domain.model.ContentItem
import com.example.engagepulse.ui.state.ConnectivityObserver
import com.example.engagepulse.ui.state.HomeUiState
import com.example.engagepulse.ui.state.HomeViewModel
import coil.compose.AsyncImage

@Composable
fun HomeScreen(
    onOpenDetail: (String) -> Unit,
    onOpenFavorites: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val variant by viewModel.variantFlow.collectAsState()
    val context = LocalContext.current
    val connectivityObserver = androidx.compose.runtime.remember {
        ConnectivityObserver(context)
    }
    val isOnline by connectivityObserver.isOnline.collectAsState()
    DisposableEffect(Unit) {
        onDispose { connectivityObserver.dispose() }
    }

    when (val state = uiState) {
        HomeUiState.Loading -> LoadingState(modifier, isOnline)
        is HomeUiState.Error -> ErrorState(state.message, modifier, isOnline, onRetry = null)
        HomeUiState.Empty -> EmptyState(onOpenFavorites, modifier, isOnline)
        is HomeUiState.Content -> {
            val items = state.pagingData.collectAsLazyPagingItems()
            LaunchedEffect(items.itemCount) {
                if (items.itemCount > 0) {
                    viewModel.trackFeedLoaded(items.itemCount)
                }
            }
            HomeFeedContent(
                items = items,
                onOpenDetail = onOpenDetail,
                onOpenFavorites = onOpenFavorites,
                modifier = modifier,
                isOnline = isOnline,
                onToggleFavorite = { id, isFavorite ->
                    viewModel.toggleFavorite(id, isFavorite)
                },
                variant = variant
            )
        }
    }
}

@Composable
private fun HomeFeedContent(
    items: LazyPagingItems<ContentItem>,
    onOpenDetail: (String) -> Unit,
    onOpenFavorites: () -> Unit,
    modifier: Modifier = Modifier,
    isOnline: Boolean,
    onToggleFavorite: (String, Boolean) -> Unit,
    variant: Variant
) {
    when (val refresh = items.loadState.refresh) {
        is LoadState.Loading -> LoadingState(modifier, isOnline)
        is LoadState.Error -> ErrorState(
            errorMessageFor(refresh.error),
            modifier,
            isOnline,
            onRetry = { items.retry() }
        )
        else -> {
            if (items.itemCount == 0) {
                EmptyState(onOpenFavorites, modifier, isOnline)
            } else {
                androidx.compose.foundation.lazy.LazyColumn(
                    modifier = modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    item {
                        OfflineBanner(isOnline = isOnline)
                    }
                    items(
                        count = items.itemCount,
                        key = items.itemKey { it.id }
                    ) { index ->
                        val item = items[index] ?: return@items
                        ContentCard(
                            item = item,
                            onOpenDetail = onOpenDetail,
                            onToggleFavorite = onToggleFavorite,
                            variant = variant
                        )
                    }

                    item {
                        if (items.loadState.append is LoadState.Loading) {
                            Row(
                                modifier = Modifier.padding(vertical = 8.dp),
                                horizontalArrangement = Arrangement.Center
                            ) {
                                CircularProgressIndicator()
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ContentCard(
    item: ContentItem,
    onOpenDetail: (String) -> Unit,
    onToggleFavorite: (String, Boolean) -> Unit,
    variant: Variant
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onOpenDetail(item.id) }
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            AsyncImage(
                model = item.imageUrl,
                contentDescription = item.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(text = item.title, style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(text = item.source, style = MaterialTheme.typography.labelMedium)
                Spacer(modifier = Modifier.size(8.dp))
                Text(text = item.publishedAt, style = MaterialTheme.typography.bodySmall)
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = item.body, style = MaterialTheme.typography.bodyMedium)
            Spacer(modifier = Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                TextButton(onClick = { onOpenDetail(item.id) }) {
                    Text("Open")
                }
                val nextFavorite = !item.isFavorite
                TextButton(onClick = { onToggleFavorite(item.id, nextFavorite) }) {
                    val verb = when (variant) {
                        Variant.A -> if (item.isFavorite) "Saved" else "Save"
                        Variant.B -> if (item.isFavorite) "Liked" else "Like"
                    }
                    Text(verb)
                }
            }
        }
    }
}

@Composable
private fun LoadingState(modifier: Modifier = Modifier, isOnline: Boolean) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        OfflineBanner(isOnline = isOnline)
        CircularProgressIndicator()
        Spacer(modifier = Modifier.height(12.dp))
        Text(text = "Loading the EngagePulse feed...")
    }
}

@Composable
private fun ErrorState(
    message: String,
    modifier: Modifier = Modifier,
    isOnline: Boolean,
    onRetry: (() -> Unit)?
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        OfflineBanner(isOnline = isOnline)
        Text(text = "We hit a snag.", style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(8.dp))
        Text(text = message, style = MaterialTheme.typography.bodySmall)
        if (onRetry != null) {
            Spacer(modifier = Modifier.height(12.dp))
            Button(onClick = onRetry) {
                Text("Retry")
            }
        }
    }
}

private fun errorMessageFor(throwable: Throwable): String {
    return when (throwable) {
        is java.net.SocketTimeoutException -> "The feed timed out. Check your connection."
        is retrofit2.HttpException -> "Server error (${throwable.code()}). Please try again."
        else -> throwable.message ?: "Unable to load feed."
    }
}

@Composable
private fun EmptyState(onOpenFavorites: () -> Unit, modifier: Modifier = Modifier, isOnline: Boolean) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        OfflineBanner(isOnline = isOnline)
        Text(text = "No content yet.", style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(8.dp))
        Text(text = "Pull in your favorites to personalize the feed.")
        Spacer(modifier = Modifier.height(12.dp))
        Button(onClick = onOpenFavorites) {
            Text("Open favorites")
        }
    }
}

@Composable
private fun OfflineBanner(isOnline: Boolean) {
    if (isOnline) return
    Surface(
        color = MaterialTheme.colorScheme.errorContainer,
        tonalElevation = 2.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = "Offline mode: showing cached content.",
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.padding(12.dp),
            color = MaterialTheme.colorScheme.onErrorContainer
        )
    }
}
