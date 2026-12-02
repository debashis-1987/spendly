package com.debas.spendly.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.debas.spendly.data.Category
import com.debas.spendly.data.CurrencyOption
import com.debas.spendly.data.Expense
import com.debas.spendly.ui.MainViewModel
import com.debas.spendly.ui.components.CategoryBadge
import com.debas.spendly.ui.components.EmptyState
import com.debas.spendly.ui.components.ScreenHeader
import com.debas.spendly.ui.components.isCompactHeight
import com.debas.spendly.util.Money
import com.debas.spendly.util.formatDayHeader
import com.debas.spendly.util.formatMonth
import com.debas.spendly.util.monthFromKey
import com.debas.spendly.util.monthKey
import com.debas.spendly.util.month
import com.debas.spendly.util.summarize
import java.time.LocalDate
import java.time.YearMonth
import kotlinx.coroutines.launch

@Composable
fun HomeScreen(
    viewModel: MainViewModel,
    onAddExpense: () -> Unit,
    onEditExpense: (Long) -> Unit,
    onOpenSettings: () -> Unit,
) {
    val expenses by viewModel.expenses.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val currency = settings.currency

    var selectedMonthKey by rememberSaveable { mutableIntStateOf(monthKey(YearMonth.now())) }
    val month = monthFromKey(selectedMonthKey)
    val thisMonth = YearMonth.now()

    val monthExpenses = remember(expenses, selectedMonthKey) {
        expenses.filter { it.month() == month }
    }
    val summary = remember(monthExpenses) { summarize(monthExpenses, month) }
    val groups = remember(monthExpenses) {
        monthExpenses.groupBy { it.dateEpochDay }.toSortedMap(compareByDescending { it })
    }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val compactHeight = isCompactHeight()

    fun deleteWithUndo(expense: Expense) {
        viewModel.deleteExpense(expense.id)
        scope.launch {
            val result = snackbarHostState.showSnackbar(
                message = "Expense deleted",
                actionLabel = "Undo",
            )
            if (result == SnackbarResult.ActionPerformed) {
                viewModel.restoreExpense(expense)
            }
        }
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            if (!compactHeight) {
                ExtendedFloatingActionButton(
                    onClick = onAddExpense,
                    modifier = Modifier.testTag("add_expense_fab"),
                    icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                    text = { Text("Add expense") },
                )
            }
        },
    ) { scaffoldPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(scaffoldPadding),
        ) {
            if (compactHeight) {
                CompactHomeHeader(
                    month = month,
                    canGoForward = month < thisMonth,
                    onPrevious = { selectedMonthKey = monthKey(month.minusMonths(1)) },
                    onNext = { selectedMonthKey = monthKey(month.plusMonths(1)) },
                    onAddExpense = onAddExpense,
                    onOpenSettings = onOpenSettings,
                )
                Row(modifier = Modifier.fillMaxSize()) {
                    Column(
                        modifier = Modifier
                            .weight(0.42f)
                            .padding(start = 16.dp, end = 12.dp, top = 4.dp, bottom = 16.dp),
                    ) {
                        BudgetCard(
                            totalMinor = summary.totalMinor,
                            budgetMinor = settings.monthlyBudgetMinor,
                            month = month,
                            currency = currency,
                            onSetBudget = onOpenSettings,
                            compact = true,
                        )
                    }
                    LazyColumn(
                        modifier = Modifier
                            .weight(0.58f)
                            .fillMaxHeight(),
                        contentPadding = PaddingValues(end = 16.dp, top = 4.dp, bottom = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        expenseItems(
                            groups = groups,
                            month = month,
                            currency = currency,
                            onEditExpense = onEditExpense,
                            onDeleteExpense = { deleteWithUndo(it) },
                        )
                    }
                }
            } else {
                ScreenHeader(
                    title = "Spendly",
                    subtitle = "Every rupee, accounted for",
                    actions = {
                        IconButton(onClick = onOpenSettings) {
                            Icon(Icons.Filled.Settings, contentDescription = "Settings")
                        }
                    },
                )

                MonthSwitcher(
                    month = month,
                    canGoForward = month < thisMonth,
                    onPrevious = { selectedMonthKey = monthKey(month.minusMonths(1)) },
                    onNext = { selectedMonthKey = monthKey(month.plusMonths(1)) },
                )

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 96.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    item(key = "budget") {
                        BudgetCard(
                            totalMinor = summary.totalMinor,
                            budgetMinor = settings.monthlyBudgetMinor,
                            month = month,
                            currency = currency,
                            onSetBudget = onOpenSettings,
                            compact = false,
                        )
                    }
                    expenseItems(
                        groups = groups,
                        month = month,
                        currency = currency,
                        onEditExpense = onEditExpense,
                        onDeleteExpense = { deleteWithUndo(it) },
                    )
                }
            }
        }
    }
}

private fun LazyListScope.expenseItems(
    groups: Map<Long, List<Expense>>,
    month: YearMonth,
    currency: CurrencyOption,
    onEditExpense: (Long) -> Unit,
    onDeleteExpense: (Expense) -> Unit,
) {
    if (groups.isEmpty()) {
        item(key = "empty") {
            EmptyState(
                title = "Nothing here yet",
                message = "Add your first expense for ${formatMonth(month)} and it will show up here.",
            )
        }
    }

    groups.forEach { (epochDay, dayExpenses) ->
        item(key = "day-$epochDay") {
            DayHeader(
                epochDay = epochDay,
                totalMinor = dayExpenses.sumOf { it.amountMinor },
                currency = currency,
            )
        }
        items(dayExpenses, key = { it.id }) { expense ->
            SwipeToDelete(onDelete = { onDeleteExpense(expense) }) {
                ExpenseRow(
                    expense = expense,
                    currency = currency,
                    onClick = { onEditExpense(expense.id) },
                )
            }
        }
    }
}

@Composable
private fun MonthSwitcher(
    month: YearMonth,
    canGoForward: Boolean,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = onPrevious) {
            Icon(Icons.Filled.KeyboardArrowLeft, contentDescription = "Previous month")
        }
        Text(
            text = formatMonth(month),
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center,
        )
        IconButton(onClick = onNext, enabled = canGoForward) {
            Icon(Icons.Filled.KeyboardArrowRight, contentDescription = "Next month")
        }
    }
}

@Composable
private fun CompactHomeHeader(
    month: YearMonth,
    canGoForward: Boolean,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onAddExpense: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(start = 16.dp, end = 4.dp, top = 4.dp, bottom = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = "Spendly",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
        )
        Spacer(modifier = Modifier.weight(1f))
        IconButton(onClick = onPrevious) {
            Icon(Icons.Filled.KeyboardArrowLeft, contentDescription = "Previous month")
        }
        Text(
            text = formatMonth(month),
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            textAlign = TextAlign.Center,
        )
        IconButton(onClick = onNext, enabled = canGoForward) {
            Icon(Icons.Filled.KeyboardArrowRight, contentDescription = "Next month")
        }
        IconButton(
            onClick = onAddExpense,
            modifier = Modifier.testTag("add_expense_fab"),
        ) {
            Icon(Icons.Filled.Add, contentDescription = "Add expense")
        }
        IconButton(onClick = onOpenSettings) {
            Icon(Icons.Filled.Settings, contentDescription = "Settings")
        }
    }
}

@Composable
private fun BudgetCard(
    totalMinor: Long,
    budgetMinor: Long,
    month: YearMonth,
    currency: CurrencyOption,
    onSetBudget: () -> Unit,
    compact: Boolean,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.primaryContainer,
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
    ) {
        if (compact) {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Spent in ${formatMonth(month)}",
                            style = MaterialTheme.typography.labelSmall,
                        )
                        Text(
                            text = Money.format(totalMinor, currency.symbol),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    if (budgetMinor > 0) {
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "of ${Money.format(budgetMinor, currency.symbol)}",
                                style = MaterialTheme.typography.bodySmall,
                            )
                            val remaining = budgetMinor - totalMinor
                            Text(
                                text = if (remaining >= 0) {
                                    "${Money.format(remaining, currency.symbol)} left this month"
                                } else {
                                    "${Money.format(-remaining, currency.symbol)} over budget"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                maxLines = 2,
                            )
                        }
                    }
                }
                if (budgetMinor > 0) {
                    Spacer(modifier = Modifier.height(8.dp))
                    BudgetProgress(totalMinor, budgetMinor, height = 6.dp)
                } else {
                    TextButton(
                        onClick = onSetBudget,
                        contentPadding = PaddingValues(0.dp),
                    ) {
                        Text(
                            text = "Set a monthly budget",
                            style = MaterialTheme.typography.labelMedium,
                        )
                    }
                }
            }
        } else {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    text = "Spent in ${formatMonth(month)}",
                    style = MaterialTheme.typography.labelLarge,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = Money.format(totalMinor, currency.symbol),
                        style = MaterialTheme.typography.headlineMedium,
                    )
                    if (budgetMinor > 0) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "of ${Money.format(budgetMinor, currency.symbol)}",
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(bottom = 4.dp),
                        )
                    }
                }

                if (budgetMinor > 0) {
                    Spacer(modifier = Modifier.height(14.dp))
                    BudgetProgress(totalMinor, budgetMinor, height = 8.dp)
                    Spacer(modifier = Modifier.height(8.dp))
                    val remaining = budgetMinor - totalMinor
                    Text(
                        text = if (remaining >= 0) {
                            "${Money.format(remaining, currency.symbol)} left this month"
                        } else {
                            "${Money.format(-remaining, currency.symbol)} over budget"
                        },
                        style = MaterialTheme.typography.bodySmall,
                    )
                } else {
                    Spacer(modifier = Modifier.height(8.dp))
                    TextButton(
                        onClick = onSetBudget,
                        contentPadding = PaddingValues(0.dp),
                    ) {
                        Text("Set a monthly budget")
                    }
                }
            }
        }
    }
}

@Composable
private fun BudgetProgress(totalMinor: Long, budgetMinor: Long, height: Dp) {
    val fraction = if (budgetMinor <= 0L) {
        0f
    } else {
        (totalMinor.toFloat() / budgetMinor.toFloat()).coerceIn(0f, 1f)
    }
    LinearProgressIndicator(
        progress = { fraction },
        modifier = Modifier
            .fillMaxWidth()
            .height(height)
            .clip(CircleShape),
        color = if (totalMinor > budgetMinor) {
            MaterialTheme.colorScheme.error
        } else {
            MaterialTheme.colorScheme.primary
        },
        trackColor = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.12f),
        drawStopIndicator = {},
    )
}

@Composable
private fun DayHeader(epochDay: Long, totalMinor: Long, currency: CurrencyOption) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 16.dp, bottom = 2.dp, start = 4.dp, end = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = formatDayHeader(LocalDate.ofEpochDay(epochDay)),
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = Money.format(totalMinor, currency.symbol),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun ExpenseRow(expense: Expense, currency: CurrencyOption, onClick: () -> Unit) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            CategoryBadge(category = expense.category)
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 12.dp),
            ) {
                Text(
                    text = expense.category.label,
                    style = MaterialTheme.typography.titleSmall,
                )
                if (expense.note.isNotBlank()) {
                    Text(
                        text = expense.note,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                    )
                }
            }
            Text(
                text = Money.format(expense.amountMinor, currency.symbol),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SwipeToDelete(onDelete: () -> Unit, content: @Composable () -> Unit) {
    val dismissState = rememberSwipeToDismissBoxState(
        confirmValueChange = { value ->
            if (value == SwipeToDismissBoxValue.EndToStart) {
                onDelete()
                true
            } else {
                false
            }
        },
    )

    SwipeToDismissBox(
        state = dismissState,
        enableDismissFromStartToEnd = false,
        backgroundContent = {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(18.dp))
                    .background(MaterialTheme.colorScheme.errorContainer),
                contentAlignment = Alignment.CenterEnd,
            ) {
                Icon(
                    Icons.Filled.Delete,
                    contentDescription = "Delete",
                    tint = MaterialTheme.colorScheme.onErrorContainer,
                    modifier = Modifier.padding(end = 24.dp),
                )
            }
        },
    ) {
        content()
    }
}
