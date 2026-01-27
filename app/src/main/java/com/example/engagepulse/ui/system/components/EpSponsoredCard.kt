package com.example.engagepulse.ui.system.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.engagepulse.ui.system.foundations.SpacingTokens
import com.example.engagepulse.ui.system.foundations.TypeTokens
import com.example.engagepulse.ui.system.primitives.EpText

@Composable
fun EpSponsoredCard(
    sponsorName: String,
    headline: String,
    body: String,
    ctaLabel: String,
    onCta: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
    ) {
        Column(
            modifier = Modifier.padding(SpacingTokens.md),
            verticalArrangement = Arrangement.spacedBy(SpacingTokens.sm),
        ) {
            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                EpText(
                    text = "Sponsored",
                    style = TypeTokens.labelLarge,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                )
                EpText(
                    text = sponsorName,
                    style = TypeTokens.meta,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                )
            }
            EpText(text = headline, style = TypeTokens.storyTitleFeatured)
            EpText(text = body, style = TypeTokens.bodySmall, color = MaterialTheme.colorScheme.onSecondaryContainer)
            Spacer(modifier = Modifier.height(4.dp))
            FilledTonalButton(onClick = onCta, modifier = Modifier.height(48.dp)) {
                EpText(text = ctaLabel, style = TypeTokens.labelLarge)
            }
        }
    }
}
