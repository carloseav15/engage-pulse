package com.example.engagepulse.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.paging.LoadState
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemKey
import com.example.engagepulse.data.retention.RecentContent
import com.example.engagepulse.observability.StartupTimer
import com.example.engagepulse.ui.components.FeedSkeletonCard
import com.example.engagepulse.ui.system.components.EpEmptyState
import com.example.engagepulse.ui.system.components.EpErrorState
import com.example.engagepulse.ui.system.components.EpOfflineBanner
import com.example.engagepulse.ui.system.components.EpPremiumCard
import com.example.engagepulse.ui.system.components.EpSectionHeader
import com.example.engagepulse.ui.system.components.EpSponsoredCard
import com.example.engagepulse.ui.system.components.EpStoryRowCompact
import com.example.engagepulse.ui.system.components.EpStoryRowRich
import com.example.engagepulse.ui.system.components.EmptyStateModel
import com.example.engagepulse.ui.system.components.ErrorStateModel
import com.example.engagepulse.ui.system.components.HeroModel
import com.example.engagepulse.ui.system.components.StoryModel
import com.example.engagepulse.ui.system.foundations.SpacingTokens
import com.example.engagepulse.ui.system.layouts.HomeLayout
import com.example.engagepulse.ui.state.ConnectivityObserver
import com.example.engagepulse.ui.state.HomeUiState
import com.example.engagepulse.ui.state.HomeViewModel

@Composable
fun HomeScreen(
    onOpenDetail: (String) -> Unit,
    onOpenFavorites: () -> Unit,
    onOpenSearch: (String) -> Unit,
    onOpenNotificationPrefs: () -> Unit,
    onOpenCollections: () -> Unit,
    onOpenPremium: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsState()
    val recent by viewModel.recentFlow.collectAsState()
    val selectedSection by viewModel.section.collectAsState()
    val flags by viewModel.flagsFlow.collectAsState()
    val isPremium by viewModel.premiumFlow.collectAsState()
    val context = LocalContext.current
    val connectivityObserver =
        androidx.compose.runtime.remember {
            ConnectivityObserver(context)
        }
    val isOnline by connectivityObserver.isOnline.collectAsState()
    DisposableEffect(Unit) {
        onDispose { connectivityObserver.dispose() }
    }
    var offlineTracked by remember { mutableStateOf(false) }
    LaunchedEffect(isOnline, flags.offlineBannerEnabled) {
        if (!isOnline && flags.offlineBannerEnabled && !offlineTracked) {
            viewModel.trackOfflineBannerShown()
            offlineTracked = true
        }
        if (isOnline) offlineTracked = false
    }

    when (val state = uiState) {
        HomeUiState.Loading ->
            LoadingState(
                modifier,
                isOnline,
                onOpenFavorites,
                onOpenCollections,
                flags.offlineBannerEnabled,
            )
        is HomeUiState.Error ->
            ErrorState(
                state.message,
                modifier,
                isOnline,
                onRetry = null,
                onOpenFavorites = onOpenFavorites,
                onOpenNotificationPrefs = onOpenNotificationPrefs,
                onOpenCollections = onOpenCollections,
                flags.offlineBannerEnabled,
            )
        HomeUiState.Empty ->
            EmptyState(
                onOpenFavorites,
                onOpenNotificationPrefs,
                onOpenCollections,
                modifier,
                isOnline,
                flags.offlineBannerEnabled,
            )
        is HomeUiState.Content -> {
            val items = state.pagingData.collectAsLazyPagingItems()
            LaunchedEffect(items.itemCount) {
                if (items.itemCount > 0) {
                    viewModel.trackFeedLoaded(items.itemCount)
                    StartupTimer.markFirstContentRender("home_feed")
                }
            }
            HomeFeedContent(
                items = items,
                onOpenDetail = onOpenDetail,
                onOpenFavorites = onOpenFavorites,
                onOpenSearch = onOpenSearch,
                onOpenNotificationPrefs = onOpenNotificationPrefs,
                onOpenCollections = onOpenCollections,
                onOpenPremium = onOpenPremium,
                modifier = modifier,
                isOnline = isOnline,
                onOpenFavoritesFromBanner = onOpenFavorites,
                onToggleFavorite = { id, isFavorite ->
                    viewModel.toggleFavorite(id, isFavorite)
                },
                onPremiumClicked = {
                    viewModel.trackPremiumUpsellClicked()
                    onOpenPremium()
                },
                recent = recent,
                selectedSection = selectedSection,
                onSectionSelected = viewModel::selectSection,
                showSponsoredCard = flags.showSponsoredCard,
                showContinueChip = flags.showContinueChip,
                offlineBannerEnabled = flags.offlineBannerEnabled,
                showPremiumUpsell = flags.premiumUpsellEnabled && !isPremium,
                isPremium = isPremium,
            )
        }
    }
}

@Composable
private fun HomeFeedContent(
    items: LazyPagingItems<com.example.engagepulse.domain.model.ContentItem>,
    onOpenDetail: (String) -> Unit,
    onOpenFavorites: () -> Unit,
    onOpenSearch: (String) -> Unit,
    onOpenNotificationPrefs: () -> Unit,
    onOpenCollections: () -> Unit,
    onOpenPremium: () -> Unit,
    modifier: Modifier = Modifier,
    isOnline: Boolean,
    onOpenFavoritesFromBanner: () -> Unit,
    onToggleFavorite: (String, Boolean) -> Unit,
    onPremiumClicked: () -> Unit,
    recent: RecentContent?,
    selectedSection: String?,
    onSectionSelected: (String?) -> Unit,
    showSponsoredCard: Boolean,
    showContinueChip: Boolean,
    offlineBannerEnabled: Boolean,
    showPremiumUpsell: Boolean,
    isPremium: Boolean,
) {
    when (val refresh = items.loadState.refresh) {
        is LoadState.Loading ->
            LoadingState(
                modifier,
                isOnline,
                onOpenFavoritesFromBanner,
                onOpenCollections,
                offlineBannerEnabled,
            )
        is LoadState.Error ->
            ErrorState(
                errorMessageFor(refresh.error),
                modifier,
                isOnline,
                onRetry = { items.retry() },
                onOpenFavorites = onOpenFavoritesFromBanner,
                onOpenNotificationPrefs = onOpenNotificationPrefs,
                onOpenCollections = onOpenCollections,
                offlineBannerEnabled = offlineBannerEnabled,
            )
        else -> {
            if (items.itemCount == 0) {
                EmptyState(
                    onOpenFavorites,
                    onOpenNotificationPrefs,
                    onOpenCollections,
                    modifier,
                    isOnline,
                    offlineBannerEnabled,
                )
            } else {
                val heroModel =
                    if (showContinueChip && recent != null) {
                        HeroModel(
                            title = recent.title,
                            summary = "Pick up where you left off.",
                            progressLabel = "Continue reading",
                        )
                    } else {
                        null
                    }
                HomeLayout(
                    heroModel = heroModel,
                    onContinue = { if (recent != null) onOpenDetail(recent.id) },
                    onSearch = { onOpenSearch("") },
                    onOpenFavorites = onOpenFavorites,
                    onOpenCollections = onOpenCollections,
                    selectedSection = selectedSection,
                    onSectionSelected = onSectionSelected,
                    topStoriesCount = minOf(4, items.itemCount),
                    topHeaderContent = {
                        if (items.itemCount > 0) {
                            EpSectionHeader(title = "Top stories")
                        }
                    },
                    listHeaderContent = {
                        if (items.itemCount > 4) {
                            val label = if (selectedSection == "for_you") "For you" else "Latest"
                            EpSectionHeader(title = label)
                        }
                    },
                    itemCount = items.itemCount,
                    itemKey = items.itemKey { it.id },
                    itemContentType = { "story_row" },
                    itemContent = { index ->
                        // Paging snapshots can shrink between composition and item access.
                        if (index !in 0 until items.itemCount) return@HomeLayout
                        val item = items[index] ?: return@HomeLayout
                        if (!isPremium && showSponsoredCard && index != 0 && index % 8 == 0) {
                            EpSponsoredCard(
                                sponsorName = "EngagePulse",
                                headline = "Premium insights and tools for high‑scale teams.",
                                body = "Non‑intrusive placement that supports the free brief.",
                                ctaLabel = "Learn more",
                                onCta = { onPremiumClicked() },
                            )
                            Spacer(modifier = Modifier.height(SpacingTokens.homeModuleGap))
                        }
                        val storyModel = item.toStoryModel()
                        if (index < 4) {
                            EpStoryRowRich(
                                model = storyModel,
                                isSaved = item.isFavorite,
                                onOpen = { onOpenDetail(item.id) },
                                onSave = { next -> onToggleFavorite(item.id, next) },
                            )
                        } else {
                            EpStoryRowCompact(
                                model = storyModel,
                                isSaved = item.isFavorite,
                                onOpen = { onOpenDetail(item.id) },
                                onSave = { next -> onToggleFavorite(item.id, next) },
                            )
                        }
                    },
                    headerContent = {
                        AnimatedVisibility(visible = !isOnline && offlineBannerEnabled) {
                            EpOfflineBanner(
                                isOnline = isOnline,
                                onOpenFavorites = onOpenFavoritesFromBanner,
                                enabled = offlineBannerEnabled,
                            )
                        }
                    },
                    promoContent = {
                        AnimatedVisibility(visible = showPremiumUpsell) {
                            EpPremiumCard(onLearnMore = onPremiumClicked)
                        }
                    },
                    footerContent = {
                        if (items.loadState.append is LoadState.Loading) {
                            Row(
                                modifier = Modifier.padding(vertical = 8.dp),
                                horizontalArrangement = Arrangement.Center,
                            ) {
                                CircularProgressIndicator()
                            }
                        }
                        val appendError = items.loadState.append as? LoadState.Error
                        if (appendError != null) {
                            ErrorState(
                                message = errorMessageFor(appendError.error),
                                modifier = Modifier.fillMaxWidth(),
                                isOnline = isOnline,
                                onRetry = { items.retry() },
                                onOpenFavorites = onOpenFavoritesFromBanner,
                                onOpenNotificationPrefs = onOpenNotificationPrefs,
                                onOpenCollections = onOpenCollections,
                                offlineBannerEnabled = offlineBannerEnabled,
                            )
                        }
                    },
                )
            }
        }
    }
}

@Composable
private fun LoadingState(
    modifier: Modifier = Modifier,
    isOnline: Boolean,
    onOpenFavorites: () -> Unit,
    onOpenCollections: () -> Unit,
    offlineBannerEnabled: Boolean,
) {
    HomeLayout(
        heroModel = null,
        onContinue = { },
        onSearch = { },
        onOpenFavorites = onOpenFavorites,
        onOpenCollections = onOpenCollections,
        selectedSection = null,
        onSectionSelected = { },
        topStoriesCount = 0,
        topHeaderContent = { },
        listHeaderContent = { },
        itemCount = 3,
        itemKey = { index -> "skeleton_$index" },
        itemContentType = { "skeleton_row" },
        itemContent = { FeedSkeletonCard() },
        headerContent = {
            AnimatedVisibility(visible = !isOnline && offlineBannerEnabled) {
                EpOfflineBanner(
                    isOnline = isOnline,
                    onOpenFavorites = onOpenFavorites,
                    enabled = offlineBannerEnabled,
                )
            }
        },
        modifier = modifier,
    )
}

@Composable
private fun ErrorState(
    message: String,
    modifier: Modifier = Modifier,
    isOnline: Boolean,
    onRetry: (() -> Unit)?,
    onOpenFavorites: () -> Unit,
    onOpenNotificationPrefs: () -> Unit,
    onOpenCollections: () -> Unit,
    offlineBannerEnabled: Boolean,
) {
    Column(
        modifier =
            modifier
                .fillMaxSize()
                .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        EpOfflineBanner(
            isOnline = isOnline,
            onOpenFavorites = onOpenFavorites,
            enabled = offlineBannerEnabled,
        )
        EpErrorState(
            model =
                ErrorStateModel(
                    title = "We couldn’t refresh your brief.",
                    body = message,
                    primaryLabel = if (onRetry != null) "Retry" else "Notifications",
                ),
            onPrimary = { if (onRetry != null) onRetry() else onOpenNotificationPrefs() },
        )
        Spacer(modifier = Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedButton(onClick = onOpenNotificationPrefs) {
                Text("Notifications")
            }
            OutlinedButton(onClick = onOpenCollections) {
                Text("Collections")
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

private fun com.example.engagepulse.domain.model.ContentItem.toStoryModel(): StoryModel {
    return StoryModel(
        id = id,
        title = title,
        source = source,
        publishedAt = publishedAt,
        snippet = body,
        imageUrl = imageUrl,
        isRead = isRead,
    )
}

@Composable
private fun EmptyState(
    onOpenFavorites: () -> Unit,
    onOpenNotificationPrefs: () -> Unit,
    onOpenCollections: () -> Unit,
    modifier: Modifier = Modifier,
    isOnline: Boolean,
    offlineBannerEnabled: Boolean,
) {
    Column(
        modifier =
            modifier
                .fillMaxSize()
                .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        EpOfflineBanner(
            isOnline = isOnline,
            onOpenFavorites = onOpenFavorites,
            enabled = offlineBannerEnabled,
        )
        EpEmptyState(
            model =
                EmptyStateModel(
                    title = "Your brief is empty.",
                    body = "Save a few stories to shape what appears here.",
                    primaryLabel = "Open favorites",
                ),
            onPrimary = onOpenFavorites,
        )
        Spacer(modifier = Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedButton(onClick = onOpenNotificationPrefs) {
                Text("Notifications")
            }
            OutlinedButton(onClick = onOpenCollections) {
                Text("Collections")
            }
        }
    }
}
