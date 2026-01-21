package com.example.engagepulse.ui.screens

import android.content.Intent
import android.net.Uri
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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.engagepulse.domain.model.ContentItem
import com.example.engagepulse.ui.state.DetailUiState
import com.example.engagepulse.ui.state.DetailViewModel
import com.example.engagepulse.ui.state.DetailViewModelFactory

@Composable
fun DetailScreen(
    itemId: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val viewModel: DetailViewModel = viewModel(factory = DetailViewModelFactory(itemId))
    val uiState by viewModel.uiState.collectAsState()

    when (val state = uiState) {
        DetailUiState.Loading -> DetailLoading(modifier)
        is DetailUiState.Error -> DetailError(state.message, onBack, modifier)
        is DetailUiState.Content -> DetailContent(
            state.item,
            onBack,
            modifier,
            viewModel::toggleFavorite,
            viewModel::trackShareClicked
        )
    }
}

@Composable
private fun DetailContent(
    item: ContentItem,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    onToggleFavorite: () -> Unit,
    onShare: (String) -> Unit
) {
    val context = LocalContext.current
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Card {
            Column(modifier = Modifier.padding(16.dp)) {
                AsyncImage(
                    model = item.imageUrl,
                    contentDescription = item.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(text = item.title, style = MaterialTheme.typography.titleLarge)
                Spacer(modifier = Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = item.source, style = MaterialTheme.typography.labelMedium)
                    Spacer(modifier = Modifier.size(8.dp))
                    Text(text = item.publishedAt, style = MaterialTheme.typography.bodySmall)
                }
                Spacer(modifier = Modifier.height(12.dp))
                Text(text = item.body, style = MaterialTheme.typography.bodyMedium)
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(onClick = onBack) {
                Text("Back")
            }
            Button(onClick = onToggleFavorite) {
                Text(if (item.isFavorite) "Unfavorite" else "Favorite")
            }
            Button(onClick = { onShare(item.id); shareContent(context, item) }) {
                Text("Share")
            }
            Button(onClick = { openLink(context, item.linkUrl) }) {
                Text("Open link")
            }
        }
    }
}

@Composable
private fun DetailLoading(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        CircularProgressIndicator()
        Spacer(modifier = Modifier.height(12.dp))
        Text(text = "Loading detail...")
    }
}

@Composable
private fun DetailError(message: String, onBack: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = "Detail unavailable", style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(8.dp))
        Text(text = message, style = MaterialTheme.typography.bodySmall)
        Spacer(modifier = Modifier.height(12.dp))
        Button(onClick = onBack) {
            Text("Back")
        }
    }
}

private fun shareContent(context: android.content.Context, item: ContentItem) {
    val shareText = "${item.title}\n${item.linkUrl}"
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, shareText)
    }
    context.startActivity(Intent.createChooser(intent, "Share via"))
}

private fun openLink(context: android.content.Context, url: String) {
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
    if (intent.resolveActivity(context.packageManager) != null) {
        context.startActivity(intent)
    }
}
