package com.finwallet.tracker.ui.dashboard

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.finwallet.tracker.ui.components.ExpenseRow
import com.finwallet.tracker.ui.util.MoneyFormat

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    viewModel: DashboardViewModel,
    onAddExpense: () -> Unit,
    onScanReceipt: () -> Unit,
    onOpenExpense: (Long) -> Unit,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("FinWallet") },
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onAddExpense) {
                Icon(Icons.Filled.Add, contentDescription = "Add expense")
            }
        },
    ) { padding ->
        if (state.isLoading) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                CircularProgressIndicator()
            }
            return@Scaffold
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Text("Overview", style = MaterialTheme.typography.headlineSmall)
                Spacer(Modifier.height(8.dp))
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedButton(
                        onClick = onScanReceipt,
                        modifier = Modifier.weight(1f),
                    ) {
                        Icon(Icons.Filled.CameraAlt, contentDescription = null)
                        Text("Scan receipt", modifier = Modifier.padding(start = 8.dp))
                    }
                    Button(
                        onClick = onAddExpense,
                        modifier = Modifier.weight(1f),
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = null)
                        Text("Add", modifier = Modifier.padding(start = 8.dp))
                    }
                }
            }
            item {
                state.monthSummary?.let { summary ->
                    SummaryCard(
                        title = "This month",
                        amount = MoneyFormat.formatMinor(summary.totalMinor, state.currencyCode),
                        subtitle = "${summary.transactionCount} transactions",
                    )
                }
            }
            item {
                AnimatedVisibility(state.previousMonthSummary != null && state.monthSummary != null) {
                    val prev = state.previousMonthSummary ?: return@AnimatedVisibility
                    val cur = state.monthSummary ?: return@AnimatedVisibility
                    val delta = cur.totalMinor - prev.totalMinor
                    val trend = if (delta == 0L) "Flat vs last month" else if (delta > 0) "Up vs last month" else "Down vs last month"
                    SummaryCard(
                        title = "Last month",
                        amount = MoneyFormat.formatMinor(prev.totalMinor, state.currencyCode),
                        subtitle = trend,
                    )
                }
            }
            item {
                Spacer(Modifier.height(8.dp))
                Text("Recent activity", style = MaterialTheme.typography.titleLarge)
            }
            if (state.recent.isEmpty()) {
                item {
                    Text(
                        "No expenses yet. Add one or scan a receipt to get started.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            } else {
                items(state.recent, key = { it.id }) { exp ->
                    ExpenseRow(
                        expense = exp,
                        currencyCode = state.currencyCode,
                        onClick = { onOpenExpense(exp.id) },
                    )
                }
            }
        }
    }
}

@Composable
private fun SummaryCard(title: String, amount: String, subtitle: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(title, style = MaterialTheme.typography.labelLarge)
            Text(amount, style = MaterialTheme.typography.headlineSmall)
            Text(subtitle, style = MaterialTheme.typography.bodySmall)
        }
    }
}
