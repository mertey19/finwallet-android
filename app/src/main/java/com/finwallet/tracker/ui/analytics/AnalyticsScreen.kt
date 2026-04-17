package com.finwallet.tracker.ui.analytics

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.finwallet.tracker.ui.util.MoneyFormat

@Composable
fun AnalyticsScreen(
    viewModel: AnalyticsViewModel,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text("Analytics", style = MaterialTheme.typography.headlineSmall)
        state.monthSummary?.let { cur ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Current month total", style = MaterialTheme.typography.labelLarge)
                    Text(
                        MoneyFormat.formatMinor(cur.totalMinor, state.currencyCode),
                        style = MaterialTheme.typography.headlineSmall,
                    )
                    Text("${cur.transactionCount} transactions", style = MaterialTheme.typography.bodySmall)
                }
            }
        }
        state.previousMonthSummary?.let { prev ->
            val cur = state.monthSummary
            if (cur != null) {
                val delta = cur.totalMinor - prev.totalMinor
                val pct = if (prev.totalMinor == 0L) null else (delta * 100.0 / prev.totalMinor)
                Text(
                    buildString {
                        append("vs previous month: ")
                        append(MoneyFormat.formatMinor(delta, state.currencyCode))
                        if (pct != null) append(" (${"%.1f".format(pct)}%)")
                    },
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }
        Text("By category", style = MaterialTheme.typography.titleMedium)
        CategoryShareChart(
            slices = state.categorySlices,
            currencyCode = state.currencyCode,
            modifier = Modifier.fillMaxWidth(),
        )
        Text("Spending over time (daily)", style = MaterialTheme.typography.titleMedium)
        DailySpendingLineChart(
            points = state.dailySeries,
            currencyCode = state.currencyCode,
            modifier = Modifier.fillMaxWidth(),
        )
        state.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
    }
}
