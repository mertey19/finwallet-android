package com.finwallet.tracker.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.finwallet.tracker.domain.model.Expense
import com.finwallet.tracker.ui.util.MoneyFormat
import java.time.format.DateTimeFormatter

@Composable
fun ExpenseRow(
    expense: Expense,
    currencyCode: String,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
) {
    val fmt = DateTimeFormatter.ofPattern("MMM d")
    Card(
        modifier = modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable { onClick() } else Modifier),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = expense.merchant ?: expense.categoryName,
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(
                    text = "${expense.categoryName} · ${expense.date.format(fmt)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Text(
                text = MoneyFormat.formatMinor(expense.amountMinor, currencyCode),
                style = MaterialTheme.typography.titleMedium,
            )
        }
    }
}
