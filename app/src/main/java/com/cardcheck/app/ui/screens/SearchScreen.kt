package com.cardcheck.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.cardcheck.app.data.SearchMatch
import com.cardcheck.app.ui.CardCheckViewModel

@Composable
fun SearchScreen(viewModel: CardCheckViewModel, modifier: Modifier = Modifier) {
    val state by viewModel.searchState.collectAsState()
    val totalCards by viewModel.cards.collectAsState()

    Column(modifier = modifier.fillMaxSize().padding(16.dp)) {
        Text(
            text = "Is it sold here?",
            style = MaterialTheme.typography.headlineSmall
        )
        Text(
            text = "Type a product to check every saved card.",
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(top = 4.dp, bottom = 16.dp)
        )

        OutlinedTextField(
            value = state.query,
            onValueChange = viewModel::onQueryChanged,
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            label = { Text("Product name or type") },
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) }
        )

        Column(modifier = Modifier.padding(top = 16.dp)) {
            when {
                totalCards.isEmpty() -> Text(
                    "No cards saved yet. Add one from the Cards tab to start searching.",
                    style = MaterialTheme.typography.bodyMedium
                )
                !state.searched -> Text(
                    "Searching across ${totalCards.size} saved card(s).",
                    style = MaterialTheme.typography.bodyMedium
                )
                state.matches.isEmpty() -> Text(
                    "Not found. \"${state.query}\" doesn't appear on any saved card.",
                    style = MaterialTheme.typography.bodyMedium
                )
                else -> {
                    Text(
                        "Sold at ${state.matches.size} place(s):",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(state.matches, key = { it.card.id }) { match ->
                            MatchRow(match)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MatchRow(match: SearchMatch) {
    Card(colors = CardDefaults.cardColors()) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(match.card.companyName, style = MaterialTheme.typography.titleMedium)
            Text(
                "Distributor: ${match.card.distributorName}",
                style = MaterialTheme.typography.bodyMedium
            )
            Text(
                "\"${match.matchedLine}\"",
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
    }
}
