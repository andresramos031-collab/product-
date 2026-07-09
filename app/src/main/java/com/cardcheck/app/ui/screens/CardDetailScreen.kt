package com.cardcheck.app.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.cardcheck.app.ui.CardCheckViewModel

@Composable
fun CardDetailScreen(
    viewModel: CardCheckViewModel,
    cardId: Long,
    onDeleted: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cards by viewModel.cards.collectAsState()
    val card = cards.firstOrNull { it.id == cardId }

    if (card == null) {
        Text("Card not found", modifier = modifier.padding(16.dp))
        return
    }

    Column(modifier = modifier.fillMaxSize().padding(16.dp).verticalScroll(rememberScrollState())) {
        Text(card.companyName, style = MaterialTheme.typography.headlineSmall)
        Text("Distributor: ${card.distributorName}", style = MaterialTheme.typography.bodyMedium)

        Spacer(modifier = Modifier.height(12.dp))
        AsyncImage(
            model = card.imagePath,
            contentDescription = "Card photo",
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))
        Text("Recognized text", style = MaterialTheme.typography.titleMedium)
        Text(card.ocrText.ifBlank { "(no text detected)" }, modifier = Modifier.padding(top = 4.dp))

        Spacer(modifier = Modifier.height(24.dp))
        Button(
            onClick = {
                viewModel.deleteCard(card)
                onDeleted()
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Delete card")
        }
    }
}
