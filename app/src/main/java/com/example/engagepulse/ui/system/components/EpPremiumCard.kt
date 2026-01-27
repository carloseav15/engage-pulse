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
fun EpPremiumCard(
    onLearnMore: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors =
            CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.tertiaryContainer,
            ),
    ) {
        Column(
            modifier = Modifier.padding(SpacingTokens.md),
            verticalArrangement = Arrangement.spacedBy(SpacingTokens.sm),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                EpText(
                    text = "Premium Brief",
                    style = TypeTokens.labelMedium,
                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                )
                EpText(
                    text = "Upgrade",
                    style = TypeTokens.labelMedium,
                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                )
            }
            EpText(
                text = "Deeper context for high‑signal readers.",
                style = TypeTokens.titleSmall,
                color = MaterialTheme.colorScheme.onTertiaryContainer,
            )
            Column(
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                EpText(
                    text = "• Long‑form summaries",
                    style = TypeTokens.bodySmall,
                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                )
                EpText(
                    text = "• Smart topic alerts",
                    style = TypeTokens.bodySmall,
                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                )
                EpText(
                    text = "• Collections sync",
                    style = TypeTokens.bodySmall,
                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            FilledTonalButton(
                onClick = onLearnMore,
                modifier = Modifier.height(48.dp),
            ) {
                EpText(
                    text = "Learn more",
                    style = TypeTokens.labelLarge,
                )
            }
        }
    }
}
