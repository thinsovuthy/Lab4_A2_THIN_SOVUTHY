package com.example.spendwise

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.format.DateTimeFormatter
import java.util.Locale

fun money(amount: Double, currency: String) =
    String.format(Locale.US, "%.2f %s", amount, currency)

fun khrMoney(amountKhr: Double) =
    String.format(Locale.US, "%,.0f KHR", amountKhr)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    expenses: List<Expense>,
    onAddExpense: () -> Unit,
    onExpenseClick: (Expense) -> Unit,
    onDeleteExpense: (Expense) -> Unit,
    onUndoDelete: () -> Unit,
    canUndo: Boolean,
    onToggleLanguage: () -> Unit = {}
) {
    var selectedCategory by rememberSaveable { mutableStateOf("All") }

    val filteredExpenses: List<Expense> = if (selectedCategory == "All") {
        expenses
    } else {
        expenses.filter { it.category == selectedCategory }
    }

    val targetTotalKhr = filteredExpenses.sumOf { it.toKhr() }.toFloat()
    val animatedTotalKhr by animateFloatAsState(
        targetValue = targetTotalKhr,
        animationSpec = tween(durationMillis = 500, easing = FastOutSlowInEasing),
        label = "khr_total"
    )

    val byCategory = filteredExpenses
        .groupBy { it.category }
        .mapValues { (_, list) -> list.sumOf { it.toKhr() } }

    val recent = filteredExpenses.sortedByDescending { it.date }

    val isDark = isSystemInDarkTheme()
    val slateStart = if (isDark) Color(0xFF0F172A) else Color(0xFF1E293B)
    val slateEnd = if (isDark) Color(0xFF020617) else Color(0xFF0F172A)
    val emeraldAccent = Color(0xFF10B981)
    val emeraldPillBg = Color(0x2610B981)

    Scaffold(
        topBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.horizontalGradient(colors = listOf(slateStart, slateEnd)))
            ) {
                TopAppBar(
                    title = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(4.dp)
                                    .height(22.dp)
                                    .background(emeraldAccent, RoundedCornerShape(2.dp))
                            )
                            Text(
                                text = stringResource(R.string.dashboard_title),
                                color = Color.White,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
                    actions = {
                        TextButton(
                            onClick = onToggleLanguage,
                            colors = ButtonDefaults.textButtonColors(
                                containerColor = emeraldPillBg,
                                contentColor = Color(0xFF6EE7B7)
                            ),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.padding(end = 8.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.switch_language),
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                )
            }
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddExpense,
                containerColor = emeraldAccent,
                contentColor = Color(0xFF022C22)
            ) {
                Text("+", fontSize = 24.sp, fontWeight = FontWeight.Bold)
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val filterOptions = listOf("All") + expenseCategories
                items(filterOptions) { option ->
                    val label = if (option == "All") stringResource(R.string.all) else option
                    FilterChip(
                        selected = selectedCategory == option,
                        onClick = { selectedCategory = option },
                        label = { Text(label) }
                    )
                }
            }

            TotalCardKhr(totalKhr = animatedTotalKhr.toDouble())

            CategoryBreakdownKhr(totalsKhr = byCategory)

            if (filteredExpenses.isEmpty()) {
                Text(stringResource(R.string.no_expenses))
            } else {
                RecentExpensesList(
                    expenses = recent,
                    onExpenseClick = onExpenseClick,
                    onDeleteExpense = onDeleteExpense,
                    modifier = Modifier.weight(1f)
                )
            }

            if (canUndo) {
                Button(onClick = onUndoDelete) {
                    Text(stringResource(R.string.undo))
                }
            }
        }
    }
}

@Composable
fun TotalCardKhr(totalKhr: Double, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(
                text = stringResource(R.string.total_spent_khr),
                style = MaterialTheme.typography.labelLarge
            )
            Text(
                text = khrMoney(totalKhr),
                style = MaterialTheme.typography.headlineLarge
            )
        }
    }
}

@Composable
fun CategoryBreakdownKhr(totalsKhr: Map<String, Double>, modifier: Modifier = Modifier) {
    val max = totalsKhr.values.maxOrNull() ?: 1.0

    Column(modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = stringResource(R.string.spending_by_category),
            style = MaterialTheme.typography.titleMedium
        )

        totalsKhr.entries.sortedByDescending { it.value }.forEach { (category, amountKhr) ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(category, modifier = Modifier.width(100.dp))
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(20.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth((amountKhr / max).toFloat().coerceIn(0f, 1f))
                            .fillMaxHeight()
                            .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(4.dp))
                    )
                }
                Text(
                    text = khrMoney(amountKhr),
                    modifier = Modifier.width(110.dp),
                    textAlign = TextAlign.End,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}

@Composable
fun RecentExpensesList(
    expenses: List<Expense>,
    onExpenseClick: (Expense) -> Unit,
    onDeleteExpense: (Expense) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier) {
        Text(
            text = stringResource(R.string.recent_expenses),
            style = MaterialTheme.typography.titleMedium
        )
        Spacer(Modifier.height(8.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(expenses, key = { it.id }) { expense ->
                ExpenseRow(
                    expense = expense,
                    onClick = { onExpenseClick(expense) },
                    onDelete = { onDeleteExpense(expense) }
                )
            }
        }
    }
}

@Composable
fun ExpenseRow(
    expense: Expense,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {},
    onDelete: () -> Unit = {}
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(expense.category, style = MaterialTheme.typography.titleMedium)
                Text(
                    expense.date.format(DateTimeFormatter.ofPattern("d MMM yyyy")),
                    style = MaterialTheme.typography.bodySmall
                )
                expense.remark?.let {
                    Text(it, style = MaterialTheme.typography.bodySmall)
                }
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    money(expense.amount, expense.currency),
                    style = MaterialTheme.typography.titleMedium
                )
                TextButton(onClick = onDelete) {
                    Text(stringResource(R.string.delete_expense))
                }
            }
        }
    }
}