package com.example.spendwise

import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

fun money(amount: Double, currency: String) =
    String.format(Locale.US, "%.2f %s", amount, currency)

// ---------- Whole screen ----------
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    expenses: List<Expense>,
    onAddExpense: () -> Unit,
    onDeleteExpense: (Expense) -> Unit,
    onUndoDelete: () -> Unit,
    canUndo: Boolean,
    onToggleLanguage: () -> Unit = {}
) {
    val month = expenses.maxOfOrNull { it.date }
        ?.let { YearMonth.from(it) }

    val monthExpenses = expenses.filter {
        YearMonth.from(it.date) == month
    }

    val total = monthExpenses.sumOf { it.amount }

    val byCategory = monthExpenses
        .groupBy { it.category }
        .mapValues { (_, list) ->
            list.sumOf { it.amount }
        }

    val recent = expenses.sortedByDescending { it.date }

    val monthLabel = month?.format(
        DateTimeFormatter.ofPattern("MMMM yyyy")
    ) ?: ""

    val isEmpty = remember {
        derivedStateOf { expenses.isEmpty() }
    }

    // Clean Midnight Slate + Emerald Mint palette
    val isDark = isSystemInDarkTheme()
    val slateStart = if (isDark) Color(0xFF0F172A) else Color(0xFF1E293B)
    val slateEnd = if (isDark) Color(0xFF020617) else Color(0xFF0F172A)
    val emeraldAccent = Color(0xFF10B981)
    val emeraldPillBg = Color(0x2610B981) // 15% translucent emerald tint

    Scaffold(
        topBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(slateStart, slateEnd)
                        )
                    )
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
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.Transparent
                    ),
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
                Text(
                    "+",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            TotalCard(
                total = total,
                monthLabel = monthLabel
            )

            CategoryBreakdown(
                totals = byCategory
            )

            if (isEmpty.value) {
                Text(stringResource(R.string.no_expenses))
            } else {
                RecentExpensesList(
                    expenses = recent,
                    onDeleteExpense = onDeleteExpense,
                    modifier = Modifier.weight(1f)
                )
            }

            if (canUndo) {
                Button(
                    onClick = onUndoDelete
                ) {
                    Text(stringResource(R.string.undo))
                }
            }
        }
    }
}

// ---------- 1. Total ----------
@Composable
fun TotalCard(
    total: Double,
    monthLabel: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(
                stringResource(R.string.total_spent, monthLabel),
                style = MaterialTheme.typography.labelLarge
            )

            Text(
                money(total, "USD"),
                style = MaterialTheme.typography.headlineLarge
            )
        }
    }
}

// ---------- 2. Category view ----------
@Composable
fun CategoryBreakdown(
    totals: Map<String, Double>,
    modifier: Modifier = Modifier
) {
    val max = totals.values.maxOrNull() ?: 1.0

    Column(
        modifier,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            stringResource(R.string.spending_by_category),
            style = MaterialTheme.typography.titleMedium
        )

        totals.entries.sortedByDescending { it.value }
            .forEach { (category, amount) ->

                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        category,
                        modifier = Modifier.width(100.dp)
                    )

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(20.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(
                                    (amount / max).toFloat()
                                )
                                .fillMaxHeight()
                                .background(
                                    MaterialTheme.colorScheme.primary,
                                    RoundedCornerShape(4.dp)
                                )
                        )
                    }

                    Text(
                        money(amount, "USD"),
                        modifier = Modifier.width(90.dp),
                        textAlign = TextAlign.End,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
    }
}

// ---------- 3. Recent list ----------
@Composable
fun RecentExpensesList(
    expenses: List<Expense>,
    onDeleteExpense: (Expense) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier) {
        Text(
            stringResource(R.string.recent_expenses),
            style = MaterialTheme.typography.titleMedium
        )

        Spacer(Modifier.height(8.dp))

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(expenses, key = { it.id }) { expense ->
                ExpenseRow(
                    expense = expense,
                    onDelete = {
                        onDeleteExpense(expense)
                    }
                )
            }
        }
    }
}

// ---------- ExpenseRow ----------
@Composable
fun ExpenseRow(
    expense: Expense,
    modifier: Modifier = Modifier,
    onDelete: () -> Unit = {}
) {
    Card(
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    expense.category,
                    style = MaterialTheme.typography.titleMedium
                )

                Text(
                    expense.date.format(
                        DateTimeFormatter.ofPattern("d MMM yyyy")
                    ),
                    style = MaterialTheme.typography.bodySmall
                )

                expense.remark?.let {
                    Text(
                        it,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }

            Column(
                horizontalAlignment = Alignment.End
            ) {
                Text(
                    money(expense.amount, expense.currency),
                    style = MaterialTheme.typography.titleMedium
                )

                TextButton(
                    onClick = onDelete
                ) {
                    Text(stringResource(R.string.delete_expense))
                }
            }
        }
    }
}

// ---------- Previews ----------
@Preview(showBackground = true)
@Composable
fun ExpenseRowPreview() {
    MaterialTheme {
        ExpenseRow(
            sampleExpenses[0],
            Modifier.padding(8.dp)
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun DashboardPreview() {
    MaterialTheme {
        DashboardScreen(
            expenses = sampleExpenses,
            onAddExpense = {},
            onDeleteExpense = {},
            onUndoDelete = {},
            canUndo = false
        )
    }
}