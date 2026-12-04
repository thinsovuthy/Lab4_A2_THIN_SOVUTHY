package com.example.spendwise

import android.content.res.Configuration
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.example.spendwise.ui.theme.SpendWiseTheme
import kotlinx.coroutines.launch
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            var currentLang by remember { mutableStateOf("en") }
            val baseContext = LocalContext.current
            val localizedContext = remember(currentLang) {
                val locale = Locale(currentLang)
                Locale.setDefault(locale)
                val config = Configuration(baseContext.resources.configuration)
                config.setLocale(locale)
                baseContext.createConfigurationContext(config)
            }

            CompositionLocalProvider(LocalContext provides localizedContext) {
                SpendWiseTheme {
                    val expenses = remember {
                        mutableStateListOf<Expense>().apply { addAll(sampleExpenses) }
                    }
                    var deletedExpense by remember { mutableStateOf<Expense?>(null) }
                    val snackbarHostState = remember { SnackbarHostState() }
                    val coroutineScope = rememberCoroutineScope()
                    val savedMessage = stringResource(R.string.expense_saved)

                    val backStack = rememberNavBackStack(DashboardRoute)

                    Scaffold(
                        snackbarHost = { SnackbarHost(snackbarHostState) }
                    ) { innerPadding ->
                        Box(modifier = Modifier.padding(innerPadding)) {
                            NavDisplay(
                                backStack = backStack,
                                onBack = {
                                    if (backStack.size > 1) {
                                        backStack.removeLastOrNull()
                                    }
                                },
                                entryProvider = entryProvider {
                                    entry<DashboardRoute> {
                                        DashboardScreen(
                                            expenses = expenses,
                                            onAddExpense = {
                                                backStack.add(ExpenseFormRoute(expenseId = null))
                                            },
                                            onExpenseClick = { exp ->
                                                backStack.add(DetailRoute(expenseId = exp.id))
                                            },
                                            onDeleteExpense = { exp ->
                                                expenses.remove(exp)
                                                deletedExpense = exp
                                            },
                                            onUndoDelete = {
                                                deletedExpense?.let { exp ->
                                                    expenses.add(exp)
                                                    deletedExpense = null
                                                }
                                            },
                                            canUndo = deletedExpense != null,
                                            onToggleLanguage = {
                                                currentLang = if (currentLang == "en") "km" else "en"
                                            }
                                        )
                                    }

                                    entry<DetailRoute>(
                                        metadata = NavDisplay.transitionSpec {
                                            slideInHorizontally { fullWidth -> fullWidth } togetherWith
                                                    slideOutHorizontally { fullWidth -> fullWidth }
                                        } + NavDisplay.popTransitionSpec {
                                            slideInHorizontally { fullWidth -> fullWidth } togetherWith
                                                    slideOutHorizontally { fullWidth -> fullWidth }
                                        }
                                    ) { route ->
                                        val target = expenses.find { it.id == route.expenseId }
                                        DetailScreen(
                                            expense = target,
                                            onBack = {
                                                if (backStack.size > 1) {
                                                    backStack.removeLastOrNull()
                                                }
                                            },
                                            onEdit = { exp ->
                                                backStack.add(ExpenseFormRoute(expenseId = exp.id))
                                            },
                                            onDeleteConfirm = { exp ->
                                                expenses.removeAll { it.id == exp.id }
                                                deletedExpense = exp
                                                if (backStack.lastOrNull() is DetailRoute) {
                                                    backStack.removeLastOrNull()
                                                }
                                            }
                                        )
                                    }

                                    entry<ExpenseFormRoute> { route ->
                                        val isEditing = route.expenseId != null
                                        val existing = if (isEditing) {
                                            expenses.find { it.id == route.expenseId }
                                        } else {
                                            null
                                        }

                                        ExpenseFormScreen(
                                            expense = existing,
                                            expenseMissing = isEditing && existing == null,
                                            onNavigateBack = {
                                                if (backStack.size > 1) {
                                                    backStack.removeLastOrNull()
                                                }
                                            },
                                            onSaveExpense = { saved ->
                                                val idx = expenses.indexOfFirst { it.id == saved.id }
                                                if (idx >= 0) {
                                                    expenses[idx] = saved
                                                } else {
                                                    expenses.add(saved)
                                                }
                                                if (backStack.lastOrNull() is ExpenseFormRoute) {
                                                    backStack.removeLastOrNull()
                                                }
                                                coroutineScope.launch {
                                                    snackbarHostState.showSnackbar(savedMessage)
                                                }
                                            }
                                        )
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}