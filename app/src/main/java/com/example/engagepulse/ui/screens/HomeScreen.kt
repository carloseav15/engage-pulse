package com.example.engagepulse.ui.screens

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
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.paging.LoadState
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemKey
import com.example.engagepulse.data.experiment.Variant
import com.example.engagepulse.data.retention.RecentContent
import com.example.engagepulse.ui.state.ConnectivityObserver
import com.example.engagepulse.ui.state.HomeUiState
import com.example.engagepulse.ui.state.HomeViewModel
import com.example.engagepulse.ui.components.FeedCard
import com.example.engagepulse.ui.components.FeedSkeletonCard
import com.example.engagepulse.ui.components.SponsoredCard
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.Search

@Composable
fun HomeScreen(
    onOpenDetail: (String) -> Unit,
    onOpenFavorites: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val variant by viewModel.variantFlow.collectAsState()
    val recent by viewModel.recentFlow.collectAsState()
    val selectedSection by viewModel.section.collectAsState()
    val context = LocalContext.current
    val connectivityObserver = androidx.compose.runtime.remember {
        ConnectivityObserver(context)
    }
    val isOnline by connectivityObserver.isOnline.collectAsState()
    DisposableEffect(Unit) {
        onDispose { connectivityObserver.dispose() }
    }

    when (val state = uiState) {
        HomeUiState.Loading -> LoadingState(modifier, isOnline, onOpenFavorites)
        is HomeUiState.Error -> ErrorState(state.message, modifier, isOnline, onRetry = null, onOpenFavorites = onOpenFavorites)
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
                onOpenFavoritesFromBanner = onOpenFavorites,
                onToggleFavorite = { id, isFavorite ->
                    viewModel.toggleFavorite(id, isFavorite)
                },
                variant = variant,
                recent = recent,
                selectedSection = selectedSection,
                onSectionSelected = viewModel::selectSection
            )
        }
    }
}

@Composable
private fun HomeFeedContent(
    items: LazyPagingItems<com.example.engagepulse.domain.model.ContentItem>,
    onOpenDetail: (String) -> Unit,
    onOpenFavorites: () -> Unit,
    modifier: Modifier = Modifier,
    isOnline: Boolean,
    onOpenFavoritesFromBanner: () -> Unit,
    onToggleFavorite: (String, Boolean) -> Unit,
    variant: Variant,
    recent: RecentContent?,
    selectedSection: String?,
    onSectionSelected: (String?) -> Unit
) {
    when (val refresh = items.loadState.refresh) {
        is LoadState.Loading -> LoadingState(modifier, isOnline, onOpenFavoritesFromBanner)
        is LoadState.Error -> ErrorState(
            errorMessageFor(refresh.error),
            modifier,
            isOnline,
            onRetry = { items.retry() },
            onOpenFavorites = onOpenFavoritesFromBanner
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
                        FeedHeader(
                            onOpenFavorites = onOpenFavorites,
                            recent = recent,
                            onContinue = onOpenDetail,
                            selectedSection = selectedSection,
                            onSectionSelected = onSectionSelected
                        )
                    }
                    item {
                        OfflineBanner(isOnline = isOnline, onOpenFavorites = onOpenFavoritesFromBanner)
                    }
                    items(
                        count = items.itemCount,
                        key = items.itemKey { it.id }
                    ) { index ->
                        val item = items[index] ?: return@items
                        if (index != 0 && index % 8 == 0) {
                            SponsoredCard()
                        }
                        FeedCard(
                            item = item,
                            variant = variant,
                            onRead = onOpenDetail,
                            onToggleFavorite = onToggleFavorite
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

                    item {
                        val appendError = items.loadState.append as? LoadState.Error
                        if (appendError != null) {
                            ErrorState(
                                message = errorMessageFor(appendError.error),
                                modifier = Modifier.fillMaxWidth(),
                                isOnline = isOnline,
                                onRetry = { items.retry() },
                                onOpenFavorites = onOpenFavoritesFromBanner
                            )
                        }
                    }
                }
            }
        }
    }
}


@Composable
private fun LoadingState(modifier: Modifier = Modifier, isOnline: Boolean, onOpenFavorites: () -> Unit) {
    androidx.compose.foundation.lazy.LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            FeedHeader(
                onOpenFavorites = { },
                recent = null,
                onContinue = { },
                selectedSection = null,
                onSectionSelected = { }
            )
        }
        item {
            OfflineBanner(isOnline = isOnline, onOpenFavorites = onOpenFavorites)
        }
        items(3) {
            FeedSkeletonCard()
        }
    }
}

@Composable
private fun ErrorState(
    message: String,
    modifier: Modifier = Modifier,
    isOnline: Boolean,
    onRetry: (() -> Unit)?,
    onOpenFavorites: () -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        OfflineBanner(isOnline = isOnline, onOpenFavorites = onOpenFavorites)
        Text(text = "We couldn’t refresh your brief.", style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(8.dp))
        Text(text = message, style = MaterialTheme.typography.bodySmall)
        if (onRetry != null) {
            Spacer(modifier = Modifier.height(12.dp))
            Button(onClick = onRetry, modifier = Modifier.height(48.dp)) {
                Text("Retry")
            }
        }
    }
}

private fun errorMessageFor(throwable: Throwable): String {
    return when (throwable) {
        is java.net.SocketTimeoutException -> "The feed timed out. Check your connection."
        is retrofit2.HttpException -> "Server error (${throwable.code()}). Please try again."
        is IllegalStateException -> throwable.message ?: "Configuration error."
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
        OfflineBanner(isOnline = isOnline, onOpenFavorites = onOpenFavorites)
        Text(text = "Your brief is empty.", style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(8.dp))
        Text(text = "Save a few stories to shape what appears here.")
        Spacer(modifier = Modifier.height(12.dp))
        Button(onClick = onOpenFavorites) {
            Text("Open favorites")
        }
    }
}

@Composable
private fun OfflineBanner(isOnline: Boolean, onOpenFavorites: () -> Unit) {
    if (isOnline) return
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant,
        tonalElevation = 2.dp,
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                androidx.compose.material3.Icon(
                    imageVector = Icons.Rounded.CloudOff,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.size(8.dp))
                Text(
                    text = "You’re offline. Showing cached stories.",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            TextButton(onClick = onOpenFavorites) {
                Text("View saved")
            }
        }
    }
}

@Composable
private fun FeedHeader(
    onOpenFavorites: () -> Unit,
    recent: RecentContent?,
    onContinue: (String) -> Unit,
    selectedSection: String?,
    onSectionSelected: (String?) -> Unit
) {
    val sectionOptions = listOf(
        "Latest" to null,
        "Technology" to "technology",
        "Business" to "business",
        "Culture" to "culture",
        "Science" to "science",
        "Environment" to "environment"
    )
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = "Daily brief",
            style = MaterialTheme.typography.titleLarge
        )
        Text(
            text = "Editorial picks tailored for mobile engagement.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        if (recent != null) {
            AssistChip(
                onClick = { onContinue(recent.id) },
                label = { Text("Continue: ${recent.title.take(28)}") },
                colors = AssistChipDefaults.assistChipColors()
            )
        }
        OutlinedTextField(
            value = "",
            onValueChange = { },
            readOnly = true,
            leadingIcon = {
                androidx.compose.material3.Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = null
                )
            },
            placeholder = { Text("Search topics") },
            supportingText = { Text("Coming soon") },
            modifier = Modifier.fillMaxWidth()
        )
        androidx.compose.foundation.lazy.LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(sectionOptions.size) { index ->
                val (label, value) = sectionOptions[index]
                FilterChip(
                    selected = selectedSection == value,
                    onClick = { onSectionSelected(value) },
                    label = { Text(label) },
                    colors = FilterChipDefaults.filterChipColors()
                )
            }
            item {
                FilterChip(
                    selected = false,
                    onClick = onOpenFavorites,
                    label = { Text("Saved") },
                    colors = FilterChipDefaults.filterChipColors()
                )
            }
        }
    }
}
