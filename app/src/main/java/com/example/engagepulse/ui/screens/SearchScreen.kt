package com.example.engagepulse.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemKey
import com.example.engagepulse.ui.components.FeedCard
import com.example.engagepulse.ui.state.SearchViewModel

@Composable
fun SearchScreen(
    onOpenDetail: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SearchViewModel = hiltViewModel(),
) {
    val submittedQuery by viewModel.submittedQuery.collectAsState()
    val variant by viewModel.variantFlow.collectAsState()
    val results = viewModel.results.collectAsLazyPagingItems()
    var query by rememberSaveable { mutableStateOf(submittedQuery) }

    Column(
        modifier =
            modifier
                .fillMaxSize()
                .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = { Text("Search topics") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(onClick = { viewModel.submitQuery(query) }, modifier = Modifier.height(44.dp)) {
                Text("Search")
            }
            if (query.isNotBlank()) {
                Button(onClick = {
                    query = ""
                    viewModel.submitQuery("")
                }, modifier = Modifier.height(44.dp)) {
                    Text("Clear")
                }
            }
        }

        if (submittedQuery.isBlank()) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text("Search for topics, sources, or keywords.", style = MaterialTheme.typography.bodyMedium)
            }
        } else if (results.itemCount == 0) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text("No results for \"$submittedQuery\".", style = MaterialTheme.typography.bodyMedium)
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                items(
                    count = results.itemCount,
                    key = results.itemKey { it.id },
                ) { index ->
                    val item = results[index] ?: return@items
                    FeedCard(
                        item = item,
                        variant = variant,
                        onRead = onOpenDetail,
                        onToggleFavorite = { id, isFavorite ->
                            viewModel.toggleFavorite(id, isFavorite)
                        },
                    )
                }
            }
        }
    }
}
