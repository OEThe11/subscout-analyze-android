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
    val isAnalyzing by viewModel.isAnalyzing.collectAsStateWithLifecycle()
    val recommendations by viewModel.recommendations.collectAsStateWithLifecycle()
    val errorText by viewModel.errorText.collectAsStateWithLifecycle()

    Column(modifier = modifier.padding(16.dp)) {
        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(subscriptions, key = { it.name }) { sub ->
                SubscriptionRow(sub, recommendations[sub.name])
            }
        }
        Button(
            onClick = { viewModel.onAnalyze() },
            enabled = !isAnalyzing,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp),
        ) {
            Text(if (isAnalyzing) "Analyzing..." else "Analyze")
        }

        if (errorText.isNotEmpty()) {
            Text(text = errorText, color = MaterialTheme.colorScheme.error)
        }
    }
}

@Composable
private fun SubscriptionRow(sub: Subscription, recommendation: Recommendation?) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column {
                    Text(sub.name, style = MaterialTheme.typography.titleMedium)
                    Text(
                        "${sub.monthsActive} months · ${sub.cadence}",
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
                Text(
                    String.format(Locale.US, "$%.2f", sub.amountCents / 100.0),
                    style = MaterialTheme.typography.titleMedium,
                )
            }
            if (recommendation != null) {
                Text(
                    recommendation.decision,
                    style = MaterialTheme.typography.titleSmall,
                    modifier = Modifier.padding(top = 8.dp),
                )
                Text(recommendation.reason, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}
