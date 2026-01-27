package com.example.engagepulse.ui.screens

import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.engagepulse.data.preferences.ReadingFont
import com.example.engagepulse.data.preferences.ReadingPreferences
import com.example.engagepulse.data.preferences.ReadingTheme
import com.example.engagepulse.domain.model.ContentItem
import com.example.engagepulse.ui.components.AsyncImageCard
import com.example.engagepulse.ui.state.ContentCollectionsViewModel
import com.example.engagepulse.ui.state.DetailUiState
import com.example.engagepulse.ui.state.DetailViewModel
import com.example.engagepulse.ui.system.components.EpArticleBody
import com.example.engagepulse.ui.system.components.EpArticleHeader
import com.example.engagepulse.ui.system.components.EpReadingProgress
import com.example.engagepulse.ui.system.components.EpReadingSettingsSheet
import com.example.engagepulse.ui.system.components.EpReadingToolbar
import com.example.engagepulse.ui.system.layouts.DetailLayout

@Composable
fun DetailScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    onOpenLink: (String) -> Unit = {},
    onOpenSection: (String) -> Unit = {},
) {
    val viewModel: DetailViewModel = hiltViewModel()
    val collectionsViewModel: ContentCollectionsViewModel = hiltViewModel()
    val uiState by viewModel.uiState.collectAsState()
    val readingPrefs by viewModel.readingPreferences.collectAsState()
    val referralCode by viewModel.referralCode.collectAsState()

    when (val state = uiState) {
        DetailUiState.Loading -> DetailLoading(modifier)
        is DetailUiState.Error -> DetailError(state.message, onBack, modifier)
        is DetailUiState.Content ->
            DetailContent(
                state.item,
                modifier,
                viewModel::toggleFavorite,
                viewModel::trackShareClicked,
                onOpenLink,
                onOpenSection,
                referralCode,
                readingPrefs,
                viewModel::setTextScale,
                viewModel::setTheme,
                viewModel::setLineHeight,
                viewModel::setFont,
                viewModel::setImmersiveMode,
                viewModel::setContentPadding,
                collectionsViewModel,
                onBack,
            )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DetailContent(
    item: ContentItem,
    modifier: Modifier = Modifier,
    onToggleFavorite: () -> Unit,
    onShare: (String) -> Unit,
    onOpenLink: (String) -> Unit,
    onOpenSection: (String) -> Unit,
    referralCode: String?,
    readingPreferences: ReadingPreferences,
    onTextScaleChange: (Float) -> Unit,
    onThemeChange: (ReadingTheme) -> Unit,
    onLineHeightChange: (Float) -> Unit,
    onFontChange: (ReadingFont) -> Unit,
    onImmersiveChange: (Boolean) -> Unit,
    onContentPaddingChange: (Float) -> Unit,
    collectionsViewModel: ContentCollectionsViewModel,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    var showReadingSettings by remember { mutableStateOf(false) }

    // Theme Colors
    val surfaceColor =
        when (readingPreferences.theme) {
            ReadingTheme.Standard -> MaterialTheme.colorScheme.surface
            ReadingTheme.Sepia -> Color(0xFFF5E9D7)
            ReadingTheme.HighContrast -> Color(0xFF0E0E0E)
        }
    val onSurfaceColor =
        when (readingPreferences.theme) {
            ReadingTheme.Standard -> MaterialTheme.colorScheme.onSurface
            ReadingTheme.Sepia -> Color(0xFF2C2115)
            ReadingTheme.HighContrast -> Color(0xFFF4F4F4)
        }

    // Scroll State
    val scrollState = rememberScrollState()

    DetailLayout(
        backgroundColor = surfaceColor,
        hasTransparentStatusBar = readingPreferences.immersiveMode,
        content = {
            Box(modifier = Modifier.fillMaxSize()) {
                Column(
                    modifier =
                        Modifier
                            .fillMaxSize()
                            .verticalScroll(scrollState)
                            // Space for the bottom toolbar.
                            .padding(bottom = 80.dp),
                ) {
                    // Top Image
                    AsyncImageCard(
                        imageUrl = item.imageUrl,
                        contentDescription = item.title,
                        height = 250,
                        modifier = Modifier.fillMaxWidth(),
                    )

                    // Content with dynamic padding
                    Column(
                        modifier =
                            Modifier
                                .padding(horizontal = 16.dp * readingPreferences.contentPaddingScale)
                                .padding(top = 16.dp, bottom = 16.dp),
                    ) {
                        EpArticleHeader(
                            title = item.title,
                            source = item.source,
                            publishedAt = item.publishedAt,
                            author = item.author,
                            section = item.section,
                            textColor = onSurfaceColor,
                        )
                        Spacer(modifier = Modifier.height(24.dp))
                        EpArticleBody(
                            body = item.body,
                            readingPreferences = readingPreferences,
                            textColor = onSurfaceColor,
                        )
                    }
                }

                // Reading Progress (Top)
                val progress by remember {
                    derivedStateOf {
                        if (scrollState.maxValue > 0) {
                            scrollState.value.toFloat() / scrollState.maxValue.toFloat()
                        } else {
                            0f
                        }
                    }
                }
                if (!readingPreferences.immersiveMode) {
                    EpReadingProgress(
                        progress = progress,
                        modifier = Modifier.align(Alignment.TopCenter),
                        color =
                            if (readingPreferences.theme == ReadingTheme.Sepia) {
                                Color(
                                    0xFF8B4513,
                                )
                            } else {
                                MaterialTheme.colorScheme.primary
                            },
                    )
                }

                // Bottom Toolbar
                AnimatedVisibility(
                    // Always show when settings are open, otherwise follow immersive mode.
                    visible = !readingPreferences.immersiveMode || showReadingSettings,
                    modifier = Modifier.align(Alignment.BottomCenter),
                ) {
                    EpReadingToolbar(
                        onBack = onBack,
                        onToggleFavorite = onToggleFavorite,
                        isFavorite = item.isFavorite,
                        onShare = {
                            onShare(item.id)
                            shareContent(context, item, referralCode)
                        },
                        onShowSettings = { showReadingSettings = true },
                        containerColor = surfaceColor.copy(alpha = 0.95f),
                        contentColor = onSurfaceColor,
                    )
                }
            }
        },
    )

    // Premium Reading Settings Sheet
    if (showReadingSettings) {
        ModalBottomSheet(
            onDismissRequest = { showReadingSettings = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            // Match the current reading theme.
            containerColor = surfaceColor,
            contentColor = onSurfaceColor,
        ) {
            EpReadingSettingsSheet(
                readingPreferences = readingPreferences,
                onTextScaleChange = onTextScaleChange,
                onThemeChange = onThemeChange,
                onLineHeightChange = onLineHeightChange,
                onFontChange = onFontChange,
                onImmersiveChange = onImmersiveChange,
                onContentPaddingChange = onContentPaddingChange,
            )
        }
    }
}

@Composable
private fun DetailLoading(modifier: Modifier = Modifier) {
    Column(
        modifier =
            modifier
                .fillMaxSize()
                .padding(24.dp),
        verticalArrangement = androidx.compose.foundation.layout.Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        CircularProgressIndicator()
        Spacer(modifier = Modifier.height(12.dp))
        Text(text = "Loading story...")
    }
}

@Composable
private fun DetailError(
    message: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier =
            modifier
                .fillMaxSize()
                .padding(24.dp),
        verticalArrangement = androidx.compose.foundation.layout.Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(text = "Story unavailable", style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(8.dp))
        Text(text = message, style = MaterialTheme.typography.bodySmall)
        Spacer(modifier = Modifier.height(12.dp))
        OutlinedButton(onClick = onBack) {
            Text("Back")
        }
    }
}

private fun shareContent(
    context: android.content.Context,
    item: ContentItem,
    referralCode: String?,
) {
    val shareUrl = buildShareUrl(item.linkUrl, referralCode)
    val shareText = "${item.title}\n$shareUrl"
    val intent =
        Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, shareText)
        }
    context.startActivity(Intent.createChooser(intent, "Share via"))
}

private fun buildShareUrl(
    url: String,
    referralCode: String?,
): String {
    if (referralCode.isNullOrBlank()) return url
    val separator = if (url.contains("?")) "&" else "?"
    return "$url${separator}utm_source=app&utm_medium=share&utm_campaign=referral&ref=$referralCode"
}
