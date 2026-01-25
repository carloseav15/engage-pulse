package com.example.engagepulse.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

@Composable
fun PremiumScreen(
    onStartTrial: () -> Unit,
    onRestore: () -> Unit,
    isPremium: Boolean,
    isBusy: Boolean,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier =
            modifier
                .fillMaxSize()
                .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(
            text = "EngagePulse Premium",
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.semantics { heading() },
        )
        Text(
            text =
                if (isPremium) {
                    "You have Premium access on this device."
                } else {
                    "A calmer, more focused brief for high‑signal readers."
                },
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        PremiumFeatureCard(
            title = "Deep dives",
            body = "Long‑form summaries and expert context for top stories.",
        )
        PremiumFeatureCard(
            title = "Smart alerts",
            body = "Topic alerts tuned to your reading habits.",
        )
        PremiumFeatureCard(
            title = "Collections sync",
            body = "Your saved collections follow you across devices.",
        )

        Spacer(modifier = Modifier.weight(1f))
        Button(
            onClick = onStartTrial,
            enabled = !isPremium && !isBusy,
            modifier = Modifier.fillMaxWidth().height(52.dp),
        ) {
            Text(if (isPremium) "Premium active" else "Start free trial")
        }
        OutlinedButton(
            onClick = onRestore,
            enabled = !isBusy,
            modifier = Modifier.fillMaxWidth().height(48.dp),
        ) {
            Text("Restore purchase")
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Monthly • $4.99", style = MaterialTheme.typography.labelMedium)
            Text("Cancel anytime", style = MaterialTheme.typography.labelMedium)
        }
    }
}

@Composable
private fun PremiumFeatureCard(
    title: String,
    body: String,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(text = title, style = MaterialTheme.typography.titleMedium)
            Text(text = body, style = MaterialTheme.typography.bodySmall)
        }
    }
}
