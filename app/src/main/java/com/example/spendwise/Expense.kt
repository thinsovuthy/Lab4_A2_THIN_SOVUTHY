package com.example.spendwise

import java.time.LocalDate
import java.util.UUID

const val USD_TO_KHR_RATE = 4000.0

val expenseCategories = listOf("Food", "Transport", "Study", "Entertainment")

data class Expense(
    val id: String = UUID.randomUUID().toString(),
    val amount: Double,
    val currency: String,
    val category: String,
    val date: LocalDate,
    val remark: String? = null
)

fun Expense.toKhr(): Double =
    if (currency.equals("USD", ignoreCase = true)) amount * USD_TO_KHR_RATE else amount

val sampleExpenses = listOf(
    Expense("1", 4.50, "USD", "Food", LocalDate.of(2026, 10, 8), "Iced coffee"),
    Expense("2", 12.00, "USD", "Food", LocalDate.of(2026, 10, 7), "Lunch with friends"),
    Expense("3", 2.50, "USD", "Transport", LocalDate.of(2026, 10, 7)),
    Expense("4", 35.00, "USD", "Study", LocalDate.of(2026, 10, 5), "Notebook + pens"),
    Expense("5", 9.99, "USD", "Entertainment", LocalDate.of(2026, 10, 4), "Streaming"),
    Expense("6", 6.00, "USD", "Transport", LocalDate.of(2026, 10, 3)),
    Expense("7", 15.50, "USD", "Food", LocalDate.of(2026, 10, 2), "Dinner"),
    Expense("8", 20.00, "USD", "Study", LocalDate.of(2026, 10, 1), "Online course"),
    Expense("9", 8.00, "USD", "Entertainment", LocalDate.of(2026, 9, 28), "Movie"),
    Expense("10", 3.00, "USD", "Transport", LocalDate.of(2026, 9, 27))
)