package com.example.engagepulse.ui.system.layouts

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.example.engagepulse.ui.system.components.EpActionPill
import com.example.engagepulse.ui.system.components.EpHeroCard
import com.example.engagepulse.ui.system.components.HeroModel
import com.example.engagepulse.ui.system.foundations.MotionTokens
import com.example.engagepulse.ui.system.foundations.SpacingTokens

@Composable
fun HomeLayout(
    heroModel: HeroModel?,
    onContinue: () -> Unit,
    onSearch: () -> Unit,
    onOpenFavorites: () -> Unit,
    onOpenCollections: () -> Unit,
    selectedSection: String?,
    onSectionSelected: (String?) -> Unit,
    topStoriesCount: Int,
    topHeaderContent: @Composable () -> Unit,
    listHeaderContent: @Composable () -> Unit,
    itemCount: Int,
    itemKey: (Int) -> Any,
    itemContentType: (Int) -> Any,
    itemContent: @Composable (Int) -> Unit,
    headerContent: @Composable () -> Unit = {},
    promoContent: @Composable () -> Unit = {},
    footerContent: @Composable () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val listState = rememberLazyListState()
    val toggleIndex = (if (heroModel != null) 1 else 0) + 1 + 1 + 1
    val shouldStick by remember(listState) {
        derivedStateOf {
            listState.firstVisibleItemIndex > toggleIndex ||
                (listState.firstVisibleItemIndex == toggleIndex && listState.firstVisibleItemScrollOffset > 0)
        }
    }
    val context = LocalContext.current
    val animDuration = if (MotionTokens.shouldAnimate(context)) 180 else 1
    val overlayAlpha by animateFloatAsState(
        targetValue = if (shouldStick) 1f else 0f,
        animationSpec = tween(durationMillis = animDuration),
        label = "toggle_alpha",
    )
    val overlayElevation by animateDpAsState(
        targetValue = if (shouldStick) 2.dp else 0.dp,
        animationSpec = tween(durationMillis = animDuration),
        label = "toggle_elevation",
    )
    val hairlineColor by animateColorAsState(
        targetValue = if (shouldStick) MaterialTheme.colorScheme.outlineVariant else MaterialTheme.colorScheme.surface,
        animationSpec = tween(durationMillis = animDuration),
        label = "toggle_divider",
    )
    val toggleHeight = 56.dp
    val topCount = topStoriesCount.coerceAtMost(itemCount).coerceAtLeast(0)
    val restCount = (itemCount - topCount).coerceAtLeast(0)
    val safeKey: (Int) -> Any = { index ->
        if (index !in 0 until itemCount) {
            index
        } else {
            // Paging snapshots can shrink between count and key lookup; fall back safely.
            runCatching { itemKey(index) }.getOrElse { index }
        }
    }

    Box(modifier = modifier.fillMaxSize().testTag("home_root")) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            state = listState,
            contentPadding =
                androidx.compose.foundation.layout.PaddingValues(
                    start = SpacingTokens.homePagePadding,
                    end = SpacingTokens.homePagePadding,
                    top = SpacingTokens.homePagePadding,
                    bottom = SpacingTokens.xl,
                ),
            verticalArrangement = Arrangement.spacedBy(SpacingTokens.homeItemGap),
        ) {
            if (heroModel != null) {
                item(key = "hero") {
                    EpHeroCard(model = heroModel, onContinue = onContinue)
                }
            }
            item(key = "quick_actions") {
                QuickActionsRow(
                    onSearch = onSearch,
                    onOpenFavorites = onOpenFavorites,
                    onOpenCollections = onOpenCollections,
                )
            }
            item(key = "quick_actions_gap") {
                Spacer(modifier = Modifier.height(SpacingTokens.homeModuleGap))
            }
            item(key = "modules") {
                Column(verticalArrangement = Arrangement.spacedBy(SpacingTokens.homeModuleGap)) {
                    headerContent()
                    promoContent()
                }
            }
            item(key = "toggle_header") {
                ToggleHeader(
                    selectedSection = selectedSection,
                    onSectionSelected = onSectionSelected,
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .alpha(if (shouldStick) 0f else 1f)
                            .then(
                                if (shouldStick) {
                                    Modifier.clearAndSetSemantics { }
                                } else {
                                    Modifier
                                },
                            )
                            .padding(vertical = SpacingTokens.homeModuleGap),
                )
                if (shouldStick) {
                    Spacer(modifier = Modifier.height(toggleHeight))
                }
            }

            if (topCount > 0) {
                item(key = "top_header") {
                    Spacer(modifier = Modifier.height(SpacingTokens.homeSectionGap))
                    topHeaderContent()
                    Spacer(modifier = Modifier.height(SpacingTokens.homeHeaderGap))
                }
                items(
                    count = topCount,
                    key = { index -> safeKey(index) },
                    contentType = { index -> itemContentType(index) },
                ) { index ->
                    itemContent(index)
                }
            }
            if (topCount > 0 && restCount > 0) {
                item(key = "top_rest_divider") {
                    Spacer(modifier = Modifier.height(SpacingTokens.homeModuleGap))
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant, thickness = 1.dp)
                    Spacer(modifier = Modifier.height(SpacingTokens.homeModuleGap))
                }
            }
            if (restCount > 0) {
                item(key = "list_header") {
                    Spacer(modifier = Modifier.height(SpacingTokens.homeSectionGap))
                    listHeaderContent()
                    Spacer(modifier = Modifier.height(SpacingTokens.homeHeaderGap))
                }
                items(
                    count = restCount,
                    key = { index -> safeKey(index + topCount) },
                    contentType = { index -> itemContentType(index + topCount) },
                ) { index ->
                    itemContent(index + topCount)
                }
            }

            item(key = "footer_content") { footerContent() }
        }

        if (overlayAlpha > 0f) {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = overlayElevation,
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .alpha(overlayAlpha)
                        .zIndex(1f),
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    ToggleHeader(
                        selectedSection = selectedSection,
                        onSectionSelected = onSectionSelected,
                        modifier = Modifier.fillMaxWidth().padding(vertical = SpacingTokens.homeModuleGap),
                    )
                    HorizontalDivider(color = hairlineColor, thickness = 1.dp)
                }
            }
        }
    }
}

@Composable
private fun QuickActionsRow(
    onSearch: () -> Unit,
    onOpenFavorites: () -> Unit,
    onOpenCollections: () -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(SpacingTokens.sm),
    ) {
        EpActionPill(
            label = "Search",
            icon = Icons.Rounded.Search,
            onClick = onSearch,
            modifier = Modifier.fillMaxWidth(),
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(SpacingTokens.sm),
        ) {
            EpActionPill(
                label = "Saved",
                icon = Icons.Rounded.Bookmark,
                onClick = onOpenFavorites,
                modifier = Modifier.weight(1f),
            )
            EpActionPill(
                label = "Collections",
                icon = Icons.Rounded.Folder,
                onClick = onOpenCollections,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun ToggleHeader(
    selectedSection: String?,
    onSectionSelected: (String?) -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(color = MaterialTheme.colorScheme.surface, modifier = modifier) {
        Row(modifier = Modifier.fillMaxWidth()) {
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                SegmentedButton(
                    selected = selectedSection == "for_you",
                    onClick = { onSectionSelected("for_you") },
                    shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                ) { androidx.compose.material3.Text("For You", style = LocalTextStyle.current) }
                SegmentedButton(
                    selected = selectedSection == null,
                    onClick = { onSectionSelected(null) },
                    shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                ) { androidx.compose.material3.Text("Latest", style = LocalTextStyle.current) }
            }
        }
    }
}
