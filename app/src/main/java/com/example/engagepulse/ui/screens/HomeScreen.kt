package com.example.engagepulse.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

private val placeholderItems = listOf(
    "Offline-first feed sync",
    "Favorites you can trust",
    "A/B feature flags ready",
    "Analytics-driven engagement"
)

@Composable
fun HomeScreen(
    onOpenDetail: (String) -> Unit,
    onOpenFavorites: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Content at scale, tuned for ReachMobi teams.",
            style = MaterialTheme.typography.titleMedium
        )
        LazyColumn(
            contentPadding = PaddingValues(vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(placeholderItems) { label ->
                Card {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(text = label, style = MaterialTheme.typography.bodyLarge)
                        Text(
                            text = "Tap to preview crash-safe detail UI.",
                            style = MaterialTheme.typography.bodySmall
                        )
                        Button(
                            onClick = { onOpenDetail(label.take(12).lowercase().replace(' ', '-')) },
                            modifier = Modifier.padding(top = 8.dp)
                        ) {
                            Text("Open detail")
                        }
                    }
                }
            }
        }
        Button(onClick = onOpenFavorites) {
            Text("View favorites")
        }
    }
}
