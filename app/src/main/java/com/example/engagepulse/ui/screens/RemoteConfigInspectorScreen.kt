package com.example.engagepulse.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.engagepulse.data.experiment.RemoteConfigManager
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import java.text.DateFormat
import java.util.Date

private data class RemoteConfigEntry(
    val key: String,
    val type: String,
    val defaultValue: String,
    val readValue: (FirebaseRemoteConfig) -> String,
)

@Composable
fun RemoteConfigInspectorScreen(onBack: () -> Unit) {
    val remoteConfig = remember { FirebaseRemoteConfig.getInstance() }
    var refreshToken by remember { mutableStateOf(0) }
    var isFetching by remember { mutableStateOf(false) }
    var lastFetchTime by remember { mutableStateOf(remoteConfig.info.fetchTimeMillis) }
    var lastFetchStatus by remember { mutableStateOf(remoteConfig.info.lastFetchStatus) }
    var lastFetchError by remember { mutableStateOf<String?>(null) }

    val entries =
        remember {
            listOf(
                RemoteConfigEntry(
                    key = RemoteConfigManager.KEY_EXPERIMENTS_ENABLED,
                    type = "Boolean",
                    defaultValue = "true",
                    readValue = { rc -> rc.getBoolean(RemoteConfigManager.KEY_EXPERIMENTS_ENABLED).toString() },
                ),
                RemoteConfigEntry(
                    key = RemoteConfigManager.KEY_EXPERIMENTS_KILL_SWITCH,
                    type = "Boolean",
                    defaultValue = "false",
                    readValue = { rc -> rc.getBoolean(RemoteConfigManager.KEY_EXPERIMENTS_KILL_SWITCH).toString() },
                ),
                RemoteConfigEntry(
                    key = RemoteConfigManager.KEY_HOME_VARIANT,
                    type = "String",
                    defaultValue = "",
                    readValue = { rc -> rc.getString(RemoteConfigManager.KEY_HOME_VARIANT) },
                ),
                RemoteConfigEntry(
                    key = RemoteConfigManager.KEY_HOME_ROLLOUT_PERCENT,
                    type = "Number",
                    defaultValue = "100",
                    readValue = { rc -> rc.getLong(RemoteConfigManager.KEY_HOME_ROLLOUT_PERCENT).toString() },
                ),
                RemoteConfigEntry(
                    key = RemoteConfigManager.KEY_HOME_LOCALE_ALLOWLIST,
                    type = "String",
                    defaultValue = "",
                    readValue = { rc -> rc.getString(RemoteConfigManager.KEY_HOME_LOCALE_ALLOWLIST) },
                ),
                RemoteConfigEntry(
                    key = RemoteConfigManager.KEY_SHOW_SPONSORED,
                    type = "Boolean",
                    defaultValue = "false",
                    readValue = { rc -> rc.getBoolean(RemoteConfigManager.KEY_SHOW_SPONSORED).toString() },
                ),
                RemoteConfigEntry(
                    key = RemoteConfigManager.KEY_SHOW_CONTINUE,
                    type = "Boolean",
                    defaultValue = "true",
                    readValue = { rc -> rc.getBoolean(RemoteConfigManager.KEY_SHOW_CONTINUE).toString() },
                ),
                RemoteConfigEntry(
                    key = RemoteConfigManager.KEY_ENABLE_SEARCH,
                    type = "Boolean",
                    defaultValue = "true",
                    readValue = { rc -> rc.getBoolean(RemoteConfigManager.KEY_ENABLE_SEARCH).toString() },
                ),
                RemoteConfigEntry(
                    key = RemoteConfigManager.KEY_FEED_DENSITY,
                    type = "String",
                    defaultValue = "standard",
                    readValue = { rc -> rc.getString(RemoteConfigManager.KEY_FEED_DENSITY) },
                ),
                RemoteConfigEntry(
                    key = RemoteConfigManager.KEY_OFFLINE_BANNER,
                    type = "Boolean",
                    defaultValue = "true",
                    readValue = { rc -> rc.getBoolean(RemoteConfigManager.KEY_OFFLINE_BANNER).toString() },
                ),
                RemoteConfigEntry(
                    key = RemoteConfigManager.KEY_PREMIUM_UPSELL,
                    type = "Boolean",
                    defaultValue = "false",
                    readValue = { rc -> rc.getBoolean(RemoteConfigManager.KEY_PREMIUM_UPSELL).toString() },
                ),
            )
        }

    fun refreshInfo() {
        val info = remoteConfig.info
        lastFetchTime = info.fetchTimeMillis
        lastFetchStatus = info.lastFetchStatus
    }

    val lastFetchLabel =
        if (lastFetchTime <= 0L) {
            "Never"
        } else {
            DateFormat.getDateTimeInstance().format(Date(lastFetchTime))
        }
    val statusLabel =
        when (lastFetchStatus) {
            FirebaseRemoteConfig.LAST_FETCH_STATUS_SUCCESS -> "Success"
            FirebaseRemoteConfig.LAST_FETCH_STATUS_FAILURE -> "Failure"
            FirebaseRemoteConfig.LAST_FETCH_STATUS_THROTTLED -> "Throttled"
            FirebaseRemoteConfig.LAST_FETCH_STATUS_NO_FETCH_YET -> "No fetch yet"
            else -> "Unknown"
        }

    Column(
        modifier = Modifier.fillMaxWidth().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column {
                Text(
                    text = "Remote Config Inspector",
                    style = MaterialTheme.typography.titleLarge,
                )
                Text(
                    text = "Debug-only view of active values",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            TextButton(onClick = onBack) {
                Text("Close")
            }
        }

        Surface(tonalElevation = 1.dp, shape = MaterialTheme.shapes.medium) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(text = "Last fetch: $lastFetchLabel", style = MaterialTheme.typography.bodyMedium)
                Text(text = "Status: $statusLabel", style = MaterialTheme.typography.bodyMedium)
                if (!lastFetchError.isNullOrBlank()) {
                    Text(
                        text = "Error: ${lastFetchError.orEmpty()}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
                Button(
                    onClick = {
                        isFetching = true
                        lastFetchError = null
                        remoteConfig.fetchAndActivate().addOnCompleteListener { task ->
                            isFetching = false
                            refreshInfo()
                            refreshToken += 1
                            if (!task.isSuccessful) {
                                lastFetchError = task.exception?.message ?: "Fetch failed"
                            }
                        }
                    },
                    enabled = !isFetching,
                ) {
                    Text(if (isFetching) "Fetching..." else "Fetch & Activate")
                }
            }
        }

        Text(
            text = "Active parameters",
            style = MaterialTheme.typography.titleMedium,
        )

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(entries, key = { it.key }) { entry ->
                val value = entry.readValue(remoteConfig)
                RemoteConfigRow(
                    keyName = entry.key,
                    type = entry.type,
                    value = value,
                    defaultValue = entry.defaultValue,
                )
            }
        }
    }
}

@Composable
private fun RemoteConfigRow(
    keyName: String,
    type: String,
    value: String,
    defaultValue: String,
) {
    Surface(tonalElevation = 1.dp, shape = MaterialTheme.shapes.medium) {
        Column(modifier = Modifier.fillMaxWidth().padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(text = keyName, style = MaterialTheme.typography.bodyMedium)
                Text(text = type, style = MaterialTheme.typography.labelMedium)
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(text = "Value: $value", style = MaterialTheme.typography.bodySmall)
            Text(text = "Default: $defaultValue", style = MaterialTheme.typography.bodySmall)
            HorizontalDivider(modifier = Modifier.padding(top = 8.dp))
        }
    }
}
