package com.example.engagepulse.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.engagepulse.data.monetization.PremiumCatalog
import com.example.engagepulse.data.monetization.PremiumTier

@Composable
fun PremiumScreen(
    onStartTrial: () -> Unit,
    onRestore: () -> Unit,
    isPremium: Boolean,
    isBusy: Boolean,
    modifier: Modifier = Modifier,
) {
    var selectedTierId by remember { mutableStateOf("annual") }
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
        PremiumTierSection(
            tiers = PremiumCatalog.tiers,
            selectedId = selectedTierId,
            onSelect = { selectedTierId = it },
        )

        Spacer(modifier = Modifier.weight(1f))
        Button(
            onClick = onStartTrial,
            enabled = !isPremium && !isBusy,
            modifier = Modifier.fillMaxWidth().height(52.dp),
        ) {
            val buttonLabel =
                if (isPremium) {
                    "Premium active"
                } else {
                    val tier = PremiumCatalog.tiers.firstOrNull { it.id == selectedTierId }
                    if (tier != null) {
                        "Start free trial • ${tier.price}/${tier.cadence}"
                    } else {
                        "Start free trial"
                    }
                }
            Text(buttonLabel)
        }
        OutlinedButton(
            onClick = onRestore,
            enabled = !isBusy,
            modifier = Modifier.fillMaxWidth().height(48.dp),
        ) {
            Text("Restore purchase")
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Cancel anytime", style = MaterialTheme.typography.labelMedium)
            Text("Secure checkout", style = MaterialTheme.typography.labelMedium)
        }
    }
}

@Composable
private fun PremiumTierSection(
    tiers: List<PremiumTier>,
    selectedId: String,
    onSelect: (String) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = "Choose your plan",
            style = MaterialTheme.typography.titleSmall,
        )
        tiers.forEach { tier ->
            PremiumTierCard(
                tier = tier,
                selected = tier.id == selectedId,
                onSelect = { onSelect(tier.id) },
            )
        }
    }
}

@Composable
private fun PremiumTierCard(
    tier: PremiumTier,
    selected: Boolean,
    onSelect: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val container =
        if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant
    Card(
        modifier =
            modifier
                .fillMaxWidth()
                .selectable(selected = selected, onClick = onSelect),
        colors = CardDefaults.cardColors(containerColor = container),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Text(text = tier.title, style = MaterialTheme.typography.titleMedium)
                if (tier.highlight != null) {
                    Text(
                        text = tier.highlight,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }
            Text("${tier.price} ${tier.cadence}", style = MaterialTheme.typography.bodyMedium)
            tier.perks.forEach { perk ->
                Text(text = "• $perk", style = MaterialTheme.typography.bodySmall)
            }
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
