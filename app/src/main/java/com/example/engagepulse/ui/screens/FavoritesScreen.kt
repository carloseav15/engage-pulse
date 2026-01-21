package com.example.engagepulse.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun FavoritesScreen(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Favorites",
            style = MaterialTheme.typography.titleLarge
        )
        Text(
            text = "Offline-first favorites with optimistic updates.",
            style = MaterialTheme.typography.bodyMedium
        )
        Text(
            text = "Feature-flag toggles and experiments will surface here.",
            style = MaterialTheme.typography.bodySmall
        )
    }
}
