package com.blackspadetechnologies.subscoutanalyze

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import java.util.Locale

@Composable
fun SubscriptionScreen(
    modifier: Modifier = Modifier,
    viewModel: SubscriptionViewModel = viewModel(),
) {
    val subscriptions by viewModel.subscriptions.collectAsStateWithLifecycle()
    val analysisText by viewModel.analysisText.collectAsState()

    Column(modifier = modifier.padding(16.dp)) {
        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(subscriptions, key = { it.name }) { sub ->
                SubscriptionRow(sub)
            }
        }
        Button(
            onClick = { viewModel.onAnalyze() },
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp),
        ) {
            Text("Analyze")
        }

        Text(text = analysisText)
    }
}

@Composable
private fun SubscriptionRow(sub: Subscription) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column {
                Text(sub.name, style = MaterialTheme.typography.titleMedium)
                Text(
                    "Last used ${sub.daysSinceLastUsed} days ago",
                    style = MaterialTheme.typography.bodySmall,
                )
            }
            Text(
                String.format(Locale.US, "$%.2f/mo", sub.monthlyPriceCents / 100.0),
                style = MaterialTheme.typography.titleMedium,
            )
        }
    }
}
