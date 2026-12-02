package com.debas.spendly.ui.stats

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.debas.spendly.data.Category
import com.debas.spendly.data.CurrencyOption
import com.debas.spendly.ui.MainViewModel
import com.debas.spendly.ui.components.CategoryBadge
import com.debas.spendly.ui.components.ScreenHeader
import com.debas.spendly.ui.components.SurfaceCard
import com.debas.spendly.ui.theme.accentColor
import com.debas.spendly.util.Money
import com.debas.spendly.util.formatMonth
import com.debas.spendly.util.monthlyTotals
import com.debas.spendly.util.summarize
import java.time.YearMonth
import java.time.format.DateTimeFormatter

@Composable
fun StatsScreen(viewModel: MainViewModel) {
    val expenses by viewModel.expenses.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val currency = settings.currency
    val currentMonth = YearMonth.now()

    val summary = remember(expenses) { summarize(expenses, currentMonth) }
    val totals = remember(expenses) { monthlyTotals(expenses, currentMonth, 6) }
    val categories = remember(summary) {
        summary.byCategory.entries.sortedByDescending { it.value }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
    ) {
        ScreenHeader(
            title = "Insights",
            subtitle = "Patterns from your spending",
        )

        Column(
            modifier = Modifier.padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            SurfaceCard {
                Text(
                    text = "Last 6 months",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Monthly spending",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(18.dp))
                MonthlyBars(totals = totals, currency = currency)
            }

            SurfaceCard {
                Text(
                    text = "By category",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = formatMonth(currentMonth),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(12.dp))
                if (categories.isEmpty()) {
                    Text(
                        text = "Add a few expenses to see where your money goes.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                } else {
                    categories.forEach { (category, amountMinor) ->
                        CategoryStatRow(
                            category = category,
                            amountMinor = amountMinor,
                            totalMinor = summary.totalMinor,
                            currency = currency,
                        )
                    }
                }
            }

            Spacer(Modifier.height(8.dp))
        }

        Spacer(Modifier.height(32.dp))
    }
}

@Composable
private fun MonthlyBars(totals: List<Pair<YearMonth, Long>>, currency: CurrencyOption) {
    val max = remember(totals) { (totals.maxOfOrNull { it.second } ?: 0L).coerceAtLeast(1L) }
    val currentMonth = YearMonth.now()

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        totals.forEach { (month, amountMinor) ->
            val fraction = amountMinor.toFloat() / max.toFloat()
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = Money.compact(amountMinor, currency.symbol),
                    style = MaterialTheme.typography.labelSmall,
                    maxLines = 1,
                )
                Spacer(Modifier.height(6.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(112.dp),
                    contentAlignment = Alignment.BottomCenter,
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.66f)
                            .height((112f * fraction).coerceAtLeast(4f).dp)
                            .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
                            .background(
                                if (month == currentMonth) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
                                },
                            ),
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = month.format(DateTimeFormatter.ofPattern("MMM")),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun CategoryStatRow(
    category: Category,
    amountMinor: Long,
    totalMinor: Long,
    currency: CurrencyOption,
) {
    val share = if (totalMinor <= 0L) 0f else amountMinor.toFloat() / totalMinor.toFloat()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CategoryBadge(category = category, size = 36.dp)
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = category.label,
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.titleSmall,
                )
                Text(
                    text = Money.format(amountMinor, currency.symbol),
                    style = MaterialTheme.typography.titleSmall,
                )
            }
            Spacer(Modifier.height(6.dp))
            LinearProgressIndicator(
                progress = { share },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = category.accentColor(),
                trackColor = category.accentColor().copy(alpha = 0.14f),
                drawStopIndicator = {},
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = "${(share * 100).toInt()}% of this month",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
