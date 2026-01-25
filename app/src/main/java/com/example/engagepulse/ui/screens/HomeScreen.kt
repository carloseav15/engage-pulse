package com.example.engagepulse.ui.screens

import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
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
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.paging.LoadState
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemKey
import com.example.engagepulse.BuildConfig
import com.example.engagepulse.data.experiment.Variant
import com.example.engagepulse.data.retention.RecentContent
import com.example.engagepulse.observability.StartupTimer
import com.example.engagepulse.ui.components.FeedCard
import com.example.engagepulse.ui.components.FeedSkeletonCard
import com.example.engagepulse.ui.components.PremiumUpsellCard
import com.example.engagepulse.ui.components.SponsoredCard
import com.example.engagepulse.ui.state.ConnectivityObserver
import com.example.engagepulse.ui.state.HomeUiState
import com.example.engagepulse.ui.state.HomeViewModel

@Composable
fun HomeScreen(
    onOpenDetail: (String) -> Unit,
    onOpenFavorites: () -> Unit,
    onOpenHistory: () -> Unit = {},
    onOpenSearch: (String) -> Unit,
    onOpenNotificationPrefs: () -> Unit,
    onOpenCollections: () -> Unit,
    onOpenPremium: () -> Unit,
    onOpenRemoteConfigInspector: () -> Unit = {},
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val showDebugActions = BuildConfig.DEBUG
    val uiState by viewModel.uiState.collectAsState()
    val variant by viewModel.variantFlow.collectAsState()
    val recent by viewModel.recentFlow.collectAsState()
    val streak by viewModel.streakFlow.collectAsState()
    val referralCode by viewModel.referralCodeFlow.collectAsState()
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
                onOpenHistory,
                flags.offlineBannerEnabled,
                flags.showContinueChip,
                flags.enableSearch,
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
                onOpenHistory = onOpenHistory,
                onOpenSearch = onOpenSearch,
                onOpenNotificationPrefs = onOpenNotificationPrefs,
                onOpenCollections = onOpenCollections,
                onOpenPremium = onOpenPremium,
                onOpenRemoteConfigInspector = onOpenRemoteConfigInspector,
                onInvite = { shareInvite(context, referralCode) },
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
                variant = variant,
                recent = recent,
                streakCount = streak,
                selectedSection = selectedSection,
                onSectionSelected = viewModel::selectSection,
                showSponsoredCard = flags.showSponsoredCard,
                showContinueChip = flags.showContinueChip,
                enableSearch = flags.enableSearch,
                offlineBannerEnabled = flags.offlineBannerEnabled,
                showPremiumUpsell = flags.premiumUpsellEnabled && !isPremium,
                isPremium = isPremium,
                showDebugActions = showDebugActions,
            )
        }
    }
}

@Composable
private fun HomeFeedContent(
    items: LazyPagingItems<com.example.engagepulse.domain.model.ContentItem>,
    onOpenDetail: (String) -> Unit,
    onOpenFavorites: () -> Unit,
    onOpenHistory: () -> Unit,
    onOpenSearch: (String) -> Unit,
    onOpenNotificationPrefs: () -> Unit,
    onOpenCollections: () -> Unit,
    onOpenPremium: () -> Unit,
    onOpenRemoteConfigInspector: () -> Unit,
    onInvite: () -> Unit,
    modifier: Modifier = Modifier,
    isOnline: Boolean,
    onOpenFavoritesFromBanner: () -> Unit,
    onToggleFavorite: (String, Boolean) -> Unit,
    onPremiumClicked: () -> Unit,
    variant: Variant,
    recent: RecentContent?,
    streakCount: Int,
    selectedSection: String?,
    onSectionSelected: (String?) -> Unit,
    showSponsoredCard: Boolean,
    showContinueChip: Boolean,
    enableSearch: Boolean,
    offlineBannerEnabled: Boolean,
    showPremiumUpsell: Boolean,
    isPremium: Boolean,
    showDebugActions: Boolean,
) {
    when (val refresh = items.loadState.refresh) {
        is LoadState.Loading ->
            LoadingState(
                modifier,
                isOnline,
                onOpenFavoritesFromBanner,
                onOpenHistory,
                offlineBannerEnabled,
                showContinueChip,
                enableSearch,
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
                androidx.compose.foundation.lazy.LazyColumn(
                    modifier =
                        modifier
                            .fillMaxSize()
                            .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    item {
                        FeedHeader(
                            onOpenFavorites = onOpenFavorites,
                            onOpenHistory = onOpenHistory,
                            onOpenSearch = onOpenSearch,
                            onOpenNotificationPrefs = onOpenNotificationPrefs,
                            onOpenCollections = onOpenCollections,
                            onInvite = onInvite,
                            onOpenRemoteConfigInspector = onOpenRemoteConfigInspector,
                            recent = recent,
                            onContinue = onOpenDetail,
                            streakCount = streakCount,
                            selectedSection = selectedSection,
                            onSectionSelected = onSectionSelected,
                            showContinueChip = showContinueChip,
                            enableSearch = enableSearch,
                            showDebugActions = showDebugActions,
                        )
                    }
                    item {
                        AnimatedVisibility(visible = !isOnline && offlineBannerEnabled) {
                            OfflineBanner(
                                isOnline = isOnline,
                                onOpenFavorites = onOpenFavoritesFromBanner,
                                enabled = offlineBannerEnabled,
                            )
                        }
                    }
                    item {
                        AnimatedVisibility(visible = showPremiumUpsell) {
                            PremiumUpsellCard(onLearnMore = onPremiumClicked)
                        }
                    }
                    items(
                        count = items.itemCount,
                        key = items.itemKey { it.id },
                        contentType = { "feed_item" },
                    ) { index ->
                        val item = items[index] ?: return@items
                        if (!isPremium && showSponsoredCard && index != 0 && index % 8 == 0) {
                            SponsoredCard()
                        }
                        FeedCard(
                            item = item,
                            variant = variant,
                            onRead = onOpenDetail,
                            onToggleFavorite = onToggleFavorite,
                        )
                    }

                    item {
                        if (items.loadState.append is LoadState.Loading) {
                            Row(
                                modifier = Modifier.padding(vertical = 8.dp),
                                horizontalArrangement = Arrangement.Center,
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
                                onOpenFavorites = onOpenFavoritesFromBanner,
                                onOpenNotificationPrefs = onOpenNotificationPrefs,
                                onOpenCollections = onOpenCollections,
                                offlineBannerEnabled = offlineBannerEnabled,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LoadingState(
    modifier: Modifier = Modifier,
    isOnline: Boolean,
    onOpenFavorites: () -> Unit,
    onOpenHistory: () -> Unit,
    offlineBannerEnabled: Boolean,
    showContinueChip: Boolean,
    enableSearch: Boolean,
) {
    androidx.compose.foundation.lazy.LazyColumn(
        modifier =
            modifier
                .fillMaxSize()
                .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            FeedHeader(
                onOpenFavorites = { },
                onOpenHistory = { },
                onOpenSearch = { },
                onOpenNotificationPrefs = { },
                onOpenCollections = { },
                onInvite = { },
                onOpenRemoteConfigInspector = { },
                recent = null,
                onContinue = { },
                streakCount = 0,
                selectedSection = null,
                onSectionSelected = { },
                showContinueChip = showContinueChip,
                enableSearch = enableSearch,
                showDebugActions = false,
            )
        }
        item {
            OfflineBanner(
                isOnline = isOnline,
                onOpenFavorites = onOpenFavorites,
                enabled = offlineBannerEnabled,
            )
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
        OfflineBanner(
            isOnline = isOnline,
            onOpenFavorites = onOpenFavorites,
            enabled = offlineBannerEnabled,
        )
        Text(text = "We couldn’t refresh your brief.", style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(8.dp))
        Text(text = message, style = MaterialTheme.typography.bodySmall)
        Spacer(modifier = Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedButton(onClick = onOpenNotificationPrefs) {
                Text("Notifications")
            }
            OutlinedButton(onClick = onOpenCollections) {
                Text("Collections")
            }
        }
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

private fun shareInvite(
    context: android.content.Context,
    referralCode: String?,
) {
    val baseUrl = "https://engagepulse.app/invite"
    val url =
        if (referralCode.isNullOrBlank()) {
            baseUrl
        } else {
            "$baseUrl?ref=$referralCode"
        }
    val shareText = "Join EngagePulse and build your daily brief.\n$url"
    val intent =
        Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, shareText)
        }
    context.startActivity(Intent.createChooser(intent, "Invite via"))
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
        OfflineBanner(
            isOnline = isOnline,
            onOpenFavorites = onOpenFavorites,
            enabled = offlineBannerEnabled,
        )
        Text(text = "Your brief is empty.", style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(8.dp))
        Text(text = "Save a few stories to shape what appears here.")
        Spacer(modifier = Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(onClick = onOpenFavorites) {
                Text("Open favorites")
            }
            OutlinedButton(onClick = onOpenNotificationPrefs) {
                Text("Notifications")
            }
            OutlinedButton(onClick = onOpenCollections) {
                Text("Collections")
            }
        }
    }
}

@Composable
private fun OfflineBanner(
    isOnline: Boolean,
    onOpenFavorites: () -> Unit,
    enabled: Boolean,
) {
    if (isOnline || !enabled) return
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant,
        tonalElevation = 2.dp,
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                androidx.compose.material3.Icon(
                    imageVector = Icons.Rounded.CloudOff,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.size(8.dp))
                Text(
                    text = "You’re offline. Showing cached stories.",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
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
    onOpenHistory: () -> Unit,
    onOpenSearch: (String) -> Unit,
    onOpenNotificationPrefs: () -> Unit,
    onOpenCollections: () -> Unit,
    onInvite: () -> Unit,
    onOpenRemoteConfigInspector: () -> Unit,
    recent: RecentContent?,
    onContinue: (String) -> Unit,
    streakCount: Int,
    selectedSection: String?,
    onSectionSelected: (String?) -> Unit,
    showContinueChip: Boolean,
    enableSearch: Boolean,
    showDebugActions: Boolean,
) {
    val sectionOptions =
        remember {
            listOf(
                "Technology" to "technology",
                "Business" to "business",
                "Culture" to "culture",
                "Science" to "science",
                "Environment" to "environment",
            )
        }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = "EngagePulse Brief",
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.semantics { heading() },
        )
        Text(
            text = "Your personalized news pulse for the day.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Column(
            modifier = Modifier.animateContentSize(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            AnimatedVisibility(visible = showContinueChip && recent != null) {
                AssistChip(
                    onClick = { if (recent != null) onContinue(recent.id) },
                    label = { Text("Continue: ${recent?.title?.take(28).orEmpty()}") },
                    colors = AssistChipDefaults.assistChipColors(),
                )
            }
            AnimatedVisibility(visible = streakCount > 0) {
                AssistChip(
                    onClick = { },
                    label = { Text("Streak: $streakCount day${if (streakCount == 1) "" else "s"}") },
                    colors = AssistChipDefaults.assistChipColors(),
                )
            }
        }
        SingleChoiceSegmentedButtonRow {
            SegmentedButton(
                selected = selectedSection == "for_you",
                onClick = { onSectionSelected("for_you") },
                shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
            ) { Text("For You") }
            SegmentedButton(
                selected = selectedSection == null,
                onClick = { onSectionSelected(null) },
                shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
            ) { Text("Latest") }
        }
        TextButton(onClick = onOpenNotificationPrefs) {
            Text("Notification preferences")
        }
        TextButton(onClick = onInvite) {
            Text("Invite a teammate")
        }
        if (showDebugActions) {
            TextButton(onClick = onOpenRemoteConfigInspector) {
                Text("Remote Config Inspector")
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            AssistChip(
                onClick = onOpenFavorites,
                label = { Text("Saved") },
                colors = AssistChipDefaults.assistChipColors(),
            )
            AssistChip(
                onClick = onOpenCollections,
                label = { Text("Collections") },
                colors = AssistChipDefaults.assistChipColors(),
            )
            AssistChip(
                onClick = onOpenHistory,
                label = { Text("History") },
                colors = AssistChipDefaults.assistChipColors(),
            )
        }
        if (enableSearch) {
            androidx.compose.foundation.layout.Box(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .clickable { onOpenSearch("") },
            ) {
                OutlinedTextField(
                    value = "",
                    onValueChange = { },
                    readOnly = true,
                    leadingIcon = {
                        androidx.compose.material3.Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = null,
                        )
                    },
                    placeholder = { Text("Search topics") },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = false,
                )
            }
        }
        androidx.compose.foundation.lazy.LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(sectionOptions.size) { index ->
                val (label, value) = sectionOptions[index]
                FilterChip(
                    selected = selectedSection == value,
                    onClick = { onSectionSelected(value) },
                    label = { Text(label) },
                    colors = FilterChipDefaults.filterChipColors(),
                )
            }
        }
    }
}
