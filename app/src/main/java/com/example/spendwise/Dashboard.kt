package com.example.spendwise

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

fun money(amount: Double, currency: String) =
    String.format(Locale.US, "%.2f %s", amount, currency)

// ---------- Whole screen ----------
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(expenses: List<Expense>) {
    // "this month" = month of the newest expense, so the total is never empty
    val month = expenses.maxOfOrNull { it.date }?.let { YearMonth.from(it) }
    val monthExpenses = expenses.filter { YearMonth.from(it.date) == month }

    val total = monthExpenses.sumOf { it.amount }                       // computed, not typed
    val byCategory = monthExpenses.groupBy { it.category }
        .mapValues { (_, list) -> list.sumOf { it.amount } }
    val recent = expenses.sortedByDescending { it.date }
    val monthLabel = month?.format(DateTimeFormatter.ofPattern("MMMM yyyy")) ?: ""

    Scaffold(
        topBar = { TopAppBar(title = { Text("SpendWise") }) }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            TotalCard(total = total, monthLabel = monthLabel)           // D1
            CategoryBreakdown(totals = byCategory)                      // D2
            RecentExpensesList(expenses = recent, modifier = Modifier.weight(1f)) // D3
        }
    }
}

// ---------- 1. Total ----------
@Composable
fun TotalCard(total: Double, monthLabel: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Column(Modifier.padding(16.dp)) {
            Text("Total spent in $monthLabel", style = MaterialTheme.typography.labelLarge)
            Text(
                money(total, "USD"),
                style = MaterialTheme.typography.headlineLarge
            )
        }
    }
}

// ---------- 2. Category view (bigger spending = longer bar) ----------
@Composable
fun CategoryBreakdown(totals: Map<String, Double>, modifier: Modifier = Modifier) {
    val max = totals.values.maxOrNull() ?: 1.0
    Column(modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Spending by category", style = MaterialTheme.typography.titleMedium)
        totals.entries.sortedByDescending { it.value }.forEach { (category, amount) ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(category, modifier = Modifier.width(100.dp))
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(20.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth((amount / max).toFloat())     // bar length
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

// ---------- 3. Recent list (LazyColumn) ----------
@Composable
fun RecentExpensesList(expenses: List<Expense>, modifier: Modifier = Modifier) {
    Column(modifier) {
        Text("Recent expenses", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(8.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(expenses, key = { it.id }) { expense ->
                ExpenseRow(expense)                                      // every row uses it
            }
        }
    }
}

// ---------- ExpenseRow ----------
@Composable
fun ExpenseRow(expense: Expense, modifier: Modifier = Modifier) {
    Card(modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text(expense.category, style = MaterialTheme.typography.titleMedium)
                Text(
                    expense.date.format(DateTimeFormatter.ofPattern("d MMM yyyy")),
                    style = MaterialTheme.typography.bodySmall
                )
                expense.remark?.let {                                    // nullable remark
                    Text(it, style = MaterialTheme.typography.bodySmall)
                }
            }
            Text(
                money(expense.amount, expense.currency),
                style = MaterialTheme.typography.titleMedium
            )
        }
    }
}

// ---------- Previews ----------
@Preview(showBackground = true)
@Composable
fun ExpenseRowPreview() {
    MaterialTheme {
        ExpenseRow(sampleExpenses[0], Modifier.padding(8.dp))
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun DashboardPreview() {
    MaterialTheme {
        DashboardScreen(sampleExpenses)
    }
}