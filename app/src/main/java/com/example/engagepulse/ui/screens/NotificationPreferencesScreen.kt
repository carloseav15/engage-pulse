package com.example.engagepulse.ui.screens

import android.app.TimePickerDialog
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.engagepulse.ui.state.NotificationPreferencesViewModel

@Composable
fun NotificationPreferencesScreen(
    onDone: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: NotificationPreferencesViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsState()
    val context = LocalContext.current
    val timeLabel = "%02d:%02d".format(state.hour, state.minute)

    Column(
        modifier =
            modifier
                .fillMaxSize()
                .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text("Notification preferences", style = MaterialTheme.typography.titleLarge)
        Text("Choose topics to receive push updates.", style = MaterialTheme.typography.bodyMedium)

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(viewModel.topics) { topic ->
                FilterChip(
                    selected = state.selectedTopics.contains(topic),
                    onClick = { viewModel.toggleTopic(topic) },
                    label = { Text(topic) },
                )
            }
        }

        Text("Daily brief", style = MaterialTheme.typography.titleSmall)
        Text(
            text = if (state.enabled) "Enabled at $timeLabel" else "Disabled",
            style = MaterialTheme.typography.bodySmall,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(
                onClick = { viewModel.setEnabled(true) },
                modifier = Modifier.height(44.dp),
            ) {
                Text("Enable")
            }
            OutlinedButton(
                onClick = { viewModel.setEnabled(false) },
                modifier = Modifier.height(44.dp),
            ) {
                Text("Disable")
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedButton(
                onClick = {
                    TimePickerDialog(
                        context,
                        { _, hour, minute ->
                            viewModel.setTime(hour, minute)
                        },
                        state.hour,
                        state.minute,
                        false,
                    ).show()
                },
                modifier = Modifier.height(44.dp),
            ) {
                Text("Time: $timeLabel")
            }
        }

        Spacer(modifier = Modifier.weight(1f))
        Button(
            onClick = {
                viewModel.save()
                onDone()
            },
            modifier =
                Modifier
                    .fillMaxWidth()
                    .height(52.dp),
        ) {
            Text("Save")
        }
    }
}
