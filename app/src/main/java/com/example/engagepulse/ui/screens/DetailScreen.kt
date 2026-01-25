package com.example.engagepulse.ui.screens

import android.content.Intent
import android.net.Uri
import android.util.Log
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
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
                collectionsViewModel,
            )
    }
}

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
    collectionsViewModel: ContentCollectionsViewModel,
) {
    val context = LocalContext.current
    var showReadingSettings by remember { mutableStateOf(false) }
    var showCollections by remember { mutableStateOf(false) }
    val titleStyle =
        MaterialTheme.typography.titleLarge.copy(
            fontSize = MaterialTheme.typography.titleLarge.fontSize * readingPreferences.textScale,
            fontFamily =
                if (readingPreferences.font == ReadingFont.Serif) {
                    androidx.compose.ui.text.font.FontFamily.Serif
                } else {
                    androidx.compose.ui.text.font.FontFamily.SansSerif
                },
        )
    val bodyStyle =
        MaterialTheme.typography.bodyMedium.copy(
            fontSize = MaterialTheme.typography.bodyMedium.fontSize * readingPreferences.textScale,
            lineHeight =
                MaterialTheme.typography.bodyMedium.lineHeight *
                    readingPreferences.textScale * readingPreferences.lineHeightScale,
            fontFamily =
                if (readingPreferences.font == ReadingFont.Serif) {
                    androidx.compose.ui.text.font.FontFamily.Serif
                } else {
                    androidx.compose.ui.text.font.FontFamily.SansSerif
                },
        )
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
    Box(
        modifier =
            modifier
                .fillMaxSize()
                .padding(16.dp),
    ) {
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(bottom = if (readingPreferences.immersiveMode) 16.dp else 72.dp)
                    .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Card(
                colors = CardDefaults.cardColors(containerColor = surfaceColor),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    AsyncImageCard(
                        imageUrl = item.imageUrl,
                        contentDescription = item.title,
                        height = 200,
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(text = item.title, style = titleStyle, color = onSurfaceColor)
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        AssistChip(
                            onClick = { },
                            label = { Text(item.source) },
                            enabled = false,
                            colors = AssistChipDefaults.assistChipColors(),
                        )
                        if (item.section.isNotBlank()) {
                            AssistChip(
                                onClick = { onOpenSection(item.section) },
                                label = { Text("More in ${item.section.replace('_', ' ')}") },
                                colors = AssistChipDefaults.assistChipColors(),
                            )
                        }
                        Text(
                            text = item.publishedAt,
                            style = MaterialTheme.typography.bodySmall,
                            color = onSurfaceColor.copy(alpha = 0.7f),
                        )
                    }
                    if (item.author.isNotBlank()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "By ${item.author}",
                            style = MaterialTheme.typography.labelMedium,
                            color = onSurfaceColor.copy(alpha = 0.7f),
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(text = item.body, style = bodyStyle, color = onSurfaceColor)
                }
            }
        }
        if (!readingPreferences.immersiveMode) {
            BottomAppBar(
                modifier =
                    Modifier
                        .align(androidx.compose.ui.Alignment.BottomCenter)
                        .fillMaxWidth(),
                containerColor = MaterialTheme.colorScheme.surface,
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        IconButton(onClick = onToggleFavorite) {
                            Icon(
                                imageVector =
                                    if (item.isFavorite) {
                                        Icons.Rounded.Bookmark
                                    } else {
                                        Icons.Rounded.BookmarkBorder
                                    },
                                contentDescription = if (item.isFavorite) "Unfavorite" else "Save",
                            )
                        }
                        IconButton(onClick = { showReadingSettings = true }) {
                            Icon(
                                imageVector = Icons.Rounded.TextFields,
                                contentDescription = "Reading settings",
                            )
                        }
                        IconButton(onClick = {
                            collectionsViewModel.load(item.id)
                            showCollections = true
                        }) {
                            Icon(
                                imageVector = Icons.Rounded.Folder,
                                contentDescription = "Add to collection",
                            )
                        }
                        IconButton(onClick = {
                            onShare(item.id)
                            shareContent(context, item, referralCode)
                        }) {
                            Icon(
                                imageVector = Icons.Rounded.Share,
                                contentDescription = "Share",
                            )
                        }
                    }
                    OutlinedButton(onClick = { onOpenLink(item.linkUrl) }, modifier = Modifier.height(40.dp)) {
                        Text("Open original")
                    }
                }
            }
        }
    }

    if (showReadingSettings) {
        AlertDialog(
            onDismissRequest = { showReadingSettings = false },
            title = { Text("Reading mode") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Text size")
                    Slider(
                        value = readingPreferences.textScale,
                        onValueChange = { onTextScaleChange(it) },
                        valueRange = 0.85f..1.5f,
                        steps = 6,
                    )
                    Text("Theme")
                    SingleChoiceSegmentedButtonRow {
                        SegmentedButton(
                            selected = readingPreferences.theme == ReadingTheme.Standard,
                            onClick = { onThemeChange(ReadingTheme.Standard) },
                            shape = SegmentedButtonDefaults.itemShape(index = 0, count = 3),
                        ) { Text("Standard") }
                        SegmentedButton(
                            selected = readingPreferences.theme == ReadingTheme.Sepia,
                            onClick = { onThemeChange(ReadingTheme.Sepia) },
                            shape = SegmentedButtonDefaults.itemShape(index = 1, count = 3),
                        ) { Text("Sepia") }
                        SegmentedButton(
                            selected = readingPreferences.theme == ReadingTheme.HighContrast,
                            onClick = { onThemeChange(ReadingTheme.HighContrast) },
                            shape = SegmentedButtonDefaults.itemShape(index = 2, count = 3),
                        ) { Text("Contrast") }
                    }
                    Text("Line spacing")
                    Slider(
                        value = readingPreferences.lineHeightScale,
                        onValueChange = { onLineHeightChange(it) },
                        valueRange = 0.9f..1.5f,
                        steps = 6,
                    )
                    Text("Font")
                    SingleChoiceSegmentedButtonRow {
                        SegmentedButton(
                            selected = readingPreferences.font == ReadingFont.Sans,
                            onClick = { onFontChange(ReadingFont.Sans) },
                            shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                        ) { Text("Sans") }
                        SegmentedButton(
                            selected = readingPreferences.font == ReadingFont.Serif,
                            onClick = { onFontChange(ReadingFont.Serif) },
                            shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                        ) { Text("Serif") }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("Immersive mode")
                        Switch(
                            checked = readingPreferences.immersiveMode,
                            onCheckedChange = { onImmersiveChange(it) },
                        )
                    }
                    Text("Accessibility presets")
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = {
                            onTextScaleChange(1.0f)
                            onLineHeightChange(1.0f)
                            onThemeChange(ReadingTheme.Standard)
                            onFontChange(ReadingFont.Sans)
                        }) { Text("Standard") }
                        OutlinedButton(onClick = {
                            onTextScaleChange(1.2f)
                            onLineHeightChange(1.2f)
                            onThemeChange(ReadingTheme.Standard)
                            onFontChange(ReadingFont.Serif)
                        }) { Text("Large") }
                        OutlinedButton(onClick = {
                            onTextScaleChange(1.4f)
                            onLineHeightChange(1.4f)
                            onThemeChange(ReadingTheme.Standard)
                            onFontChange(ReadingFont.Serif)
                        }) { Text("XL") }
                        OutlinedButton(onClick = {
                            onTextScaleChange(1.2f)
                            onLineHeightChange(1.3f)
                            onThemeChange(ReadingTheme.HighContrast)
                            onFontChange(ReadingFont.Sans)
                        }) { Text("High contrast") }
                    }
                    Text(
                        text = "Preview: The quick brown fox jumps over the lazy dog.",
                        style = bodyStyle,
                    )
                }
            },
            confirmButton = {
                OutlinedButton(onClick = { showReadingSettings = false }) {
                    Text("Done")
                }
            },
        )
    }

    if (showCollections) {
        val collectionsState by collectionsViewModel.state.collectAsState()
        var newCollectionName by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showCollections = false },
            title = { Text("Save to collection") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    if (collectionsState.collections.isEmpty()) {
                        Text("No collections yet. Create one below.")
                    } else {
                        collectionsState.collections.forEach { collection ->
                            OutlinedButton(
                                onClick = {
                                    collectionsViewModel.addToCollection(item.id, collection.id) {
                                        showCollections = false
                                    }
                                },
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(collection.name)
                            }
                        }
                    }
                    OutlinedTextField(
                        value = newCollectionName,
                        onValueChange = { newCollectionName = it },
                        placeholder = { Text("New collection name") },
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Button(
                        onClick = {
                            collectionsViewModel.createAndAdd(item.id, newCollectionName) {
                                showCollections = false
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text("Create & add")
                    }
                }
            },
            confirmButton = {
                OutlinedButton(onClick = { showCollections = false }) {
                    Text("Close")
                }
            },
        )
    }
}

@Composable
private fun DetailLoading(modifier: Modifier = Modifier) {
    Column(
        modifier =
            modifier
                .fillMaxSize()
                .padding(24.dp),
        verticalArrangement = Arrangement.Center,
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
        verticalArrangement = Arrangement.Center,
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

private fun openLink(
    context: android.content.Context,
    url: String,
) {
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
    val canHandle = intent.resolveActivity(context.packageManager) != null
    Log.d("EngagePulse", "openLink url=$url canHandle=$canHandle")
    if (canHandle) {
        context.startActivity(intent)
    } else {
        Log.w("EngagePulse", "No activity found to handle url=$url")
    }
}
