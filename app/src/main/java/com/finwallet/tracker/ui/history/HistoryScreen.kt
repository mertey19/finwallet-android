package com.finwallet.tracker.ui.history

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import com.finwallet.tracker.domain.model.PaymentType
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.finwallet.tracker.ui.components.ExpenseRow
import java.time.LocalDate
import java.time.temporal.ChronoUnit

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HistoryScreen(
    viewModel: HistoryViewModel,
    onOpenExpense: (Long) -> Unit,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val filter = state.filter

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
    ) {
        Text("Filters", style = MaterialTheme.typography.titleMedium)
        FlowRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            FilterChip(
                selected = ChronoUnit.DAYS.between(filter.from, filter.to) <= 31L &&
                    filter.from == LocalDate.now().withDayOfMonth(1),
                onClick = {
                    val today = LocalDate.now()
                    viewModel.setRange(today.withDayOfMonth(1), today)
                },
                label = { Text("This month") },
            )
            FilterChip(
                selected = false,
                onClick = {
                    val end = LocalDate.now()
                    viewModel.setRange(end.minusDays(30), end)
                },
                label = { Text("Last 30 days") },
            )
        }
        FlowRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            FilterChip(
                selected = filter.categoryId == null,
                onClick = { viewModel.setCategory(null) },
                label = { Text("All categories") },
            )
            state.categories.forEach { cat ->
                FilterChip(
                    selected = filter.categoryId == cat.id,
                    onClick = { viewModel.setCategory(cat.id) },
                    label = { Text(cat.name) },
                )
            }
        }
        FlowRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            FilterChip(
                selected = filter.paymentType == null,
                onClick = { viewModel.setPaymentType(null) },
                label = { Text("All payments") },
            )
            PaymentType.entries.forEach { type ->
                FilterChip(
                    selected = filter.paymentType == type,
                    onClick = { viewModel.setPaymentType(type) },
                    label = { Text(type.name.replace('_', ' ')) },
                )
            }
        }
        Text(
            "${filter.from} → ${filter.to}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        LazyColumn(
            contentPadding = PaddingValues(vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (state.items.isEmpty()) {
                item {
                    Text(
                        "No expenses match these filters.",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            } else {
                items(state.items, key = { it.id }) { exp ->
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
