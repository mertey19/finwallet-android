package com.finwallet.tracker.ui.analytics

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.unit.dp
import com.finwallet.tracker.ui.util.MoneyFormat
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Composable
fun CategoryShareChart(
    slices: List<CategorySlice>,
    currencyCode: String,
    modifier: Modifier = Modifier,
) {
    val max = slices.maxOfOrNull { it.totalMinor }?.coerceAtLeast(1L) ?: 1L
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        slices.forEach { slice ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(slice.category.name, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                Text(
                    MoneyFormat.formatMinor(slice.totalMinor, currencyCode),
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
            LinearProgressIndicator(
                progress = { slice.totalMinor.toFloat() / max.toFloat() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp),
            )
        }
    }
}

@Composable
fun DailySpendingLineChart(
    points: List<Pair<LocalDate, Long>>,
    currencyCode: String,
    modifier: Modifier = Modifier,
    lineColor: Color = MaterialTheme.colorScheme.primary,
) {
    if (points.isEmpty()) {
        Text("No data in this range.", style = MaterialTheme.typography.bodyMedium)
        return
    }
    val maxY = points.maxOf { it.second }.coerceAtLeast(1L)
    val maxX = (points.size - 1).coerceAtLeast(1).toFloat()
    val fmt = DateTimeFormatter.ofPattern("MMM d")
    Column(modifier = modifier) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp),
        ) {
            val w = size.width
            val h = size.height
            val path = Path()
            points.forEachIndexed { index, (_, amount) ->
                val x = if (maxX == 0f) w / 2f else (index / maxX) * w
                val y = h - (amount.toFloat() / maxY.toFloat()) * h
                if (index == 0) {
                    path.moveTo(x, y)
                } else {
                    path.lineTo(x, y)
                }
            }
            drawPath(
                path = path,
                color = lineColor,
                style = androidx.compose.ui.graphics.drawscope.Stroke(width = 4f, cap = StrokeCap.Round),
            )
            points.forEachIndexed { index, (_, amount) ->
                val x = if (maxX == 0f) w / 2f else (index / maxX) * w
                val y = h - (amount.toFloat() / maxY.toFloat()) * h
                drawCircle(color = lineColor, radius = 6f, center = Offset(x, y))
            }
        }
        Text(
            "Latest: ${MoneyFormat.formatMinor(points.last().second, currencyCode)} on ${points.last().first.format(fmt)}",
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.padding(top = 8.dp),
        )
    }
}
