package com.example.engagepulse.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun DetailScreen(
    itemId: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Detail: $itemId",
            style = MaterialTheme.typography.titleLarge
        )
        Text(
            text = "Placeholder for offline cache + analytics instrumentation.",
            style = MaterialTheme.typography.bodyMedium
        )
        Text(
            text = "Crash-safe UI guards go here (null-safe, loading-safe).",
            style = MaterialTheme.typography.bodySmall
        )
        Button(onClick = onBack) {
            Text("Back")
        }
    }
}
