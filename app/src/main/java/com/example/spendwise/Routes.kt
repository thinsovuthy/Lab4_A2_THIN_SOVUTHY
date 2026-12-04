package com.example.spendwise

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
data object DashboardRoute : NavKey

@Serializable
data class DetailRoute(val expenseId: String) : NavKey

@Serializable
data class ExpenseFormRoute(val expenseId: String? = null) : NavKey