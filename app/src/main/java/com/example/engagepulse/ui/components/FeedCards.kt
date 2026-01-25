package com.example.engagepulse.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.engagepulse.data.experiment.Variant
import com.example.engagepulse.domain.model.ContentItem

@Composable
fun FeedCard(
    item: ContentItem,
    variant: Variant,
    onRead: (String) -> Unit,
    onToggleFavorite: (String, Boolean) -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            AsyncImageCard(
                imageUrl = item.imageUrl,
                contentDescription = item.title,
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = item.title,
                style = MaterialTheme.typography.titleMedium,
            )
            Spacer(modifier = Modifier.height(6.dp))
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
                    AssistChip(
                        onClick = { },
                        label = { Text("Read") },
                        enabled = false,
                        colors = AssistChipDefaults.assistChipColors(),
                    )
                }
                if (item.isFavorite) {
                    Spacer(modifier = Modifier.size(8.dp))
                    AssistChip(
                        onClick = { },
                        label = { Text("Saved") },
                        enabled = false,
                        colors = AssistChipDefaults.assistChipColors(),
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = item.body,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                FilledTonalButton(
                    onClick = { onRead(item.id) },
                    modifier = Modifier.height(48.dp),
                ) {
                    Text("Read")
                }
                val nextFavorite = !item.isFavorite
                OutlinedButton(
                    onClick = { onToggleFavorite(item.id, nextFavorite) },
                    modifier = Modifier.height(48.dp),
                ) {
                    val verb =
                        when (variant) {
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
fun SponsoredCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Sponsored",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Premium insights and tools for high‑scale teams.",
                style = MaterialTheme.typography.titleSmall,
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Non‑intrusive placement that supports the free brief.",
                style = MaterialTheme.typography.bodySmall,
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Upgrade to Premium to remove sponsored cards.",
                style = MaterialTheme.typography.labelSmall,
            )
        }
    }
}

@Composable
fun PremiumUpsellCard(onLearnMore: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Premium Brief",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onTertiaryContainer,
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Unlock deeper analysis, saved collections, and topic alerts.",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onTertiaryContainer,
            )
            Spacer(modifier = Modifier.height(12.dp))
            FilledTonalButton(onClick = onLearnMore, modifier = Modifier.height(44.dp)) {
                Text("Learn more")
            }
        }
    }
}

@Composable
fun FeedSkeletonCard() {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            SkeletonBlock(height = 180)
            Spacer(modifier = Modifier.height(12.dp))
            SkeletonBlock(height = 20)
            Spacer(modifier = Modifier.height(8.dp))
            SkeletonBlock(height = 14, widthFraction = 0.6f)
            Spacer(modifier = Modifier.height(12.dp))
            SkeletonBlock(height = 14)
            Spacer(modifier = Modifier.height(6.dp))
            SkeletonBlock(height = 14, widthFraction = 0.8f)
            Spacer(modifier = Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                SkeletonBlock(height = 36, widthFraction = 0.25f)
                SkeletonBlock(height = 36, widthFraction = 0.25f)
            }
        }
    }
}

@Composable
private fun SkeletonBlock(
    height: Int,
    widthFraction: Float = 1f,
) {
    androidx.compose.foundation.layout.Box(
        modifier =
            Modifier
                .fillMaxWidth(widthFraction)
                .height(height.dp)
                .padding(vertical = 2.dp)
                .background(MaterialTheme.colorScheme.surfaceVariant),
    )
}
