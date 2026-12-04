package com.example.spendwise

import android.content.res.Configuration
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.spendwise.ui.theme.SpendWiseTheme
import java.time.LocalDate
import java.util.Locale

private const val TAG = "SpendWise"

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        Log.d(TAG, "onCreate")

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
                        mutableStateListOf<Expense>().apply {
                            addAll(sampleExpenses)
                        }
                    }

                    var deletedExpense by remember {
                        mutableStateOf<Expense?>(null)
                    }

                    var showAddDialog by remember {
                        mutableStateOf(false)
                    }

                    val deleteExpense: (Expense) -> Unit = { expense ->
                        expenses.remove(expense)
                        deletedExpense = expense
                        Log.d(TAG, "Expense deleted")
                    }

                    val undoDelete: () -> Unit = {
                        deletedExpense?.let { expense ->
                            expenses.add(expense)
                            deletedExpense = null
                        }
                    }

                    DashboardScreen(
                        expenses = expenses,
                        onAddExpense = { showAddDialog = true },
                        onDeleteExpense = deleteExpense,
                        onUndoDelete = undoDelete,
                        canUndo = deletedExpense != null,
                        onToggleLanguage = {
                            currentLang = if (currentLang == "en") "km" else "en"
                        }
                    )

                    if (showAddDialog) {
                        AddExpenseDialog(
                            onDismiss = { showAddDialog = false },
                            onConfirm = { amount, currency, category, remark ->
                                val newExpense = Expense(
                                    id = (expenses.maxOfOrNull { it.id } ?: 0) + 1,
                                    amount = amount,
                                    currency = currency,
                                    category = category,
                                    date = LocalDate.now(),
                                    remark = remark.ifBlank { null }
                                )
                                expenses.add(newExpense)
                                showAddDialog = false
                                Log.d(TAG, "Expense added: $newExpense")
                            }
                        )
                    }
                }
            }
        }
    }

    override fun onStart() { super.onStart(); Log.d(TAG, "onStart") }
    override fun onResume() { super.onResume(); Log.d(TAG, "onResume") }
    override fun onPause() { super.onPause(); Log.d(TAG, "onPause") }
    override fun onStop() { super.onStop(); Log.d(TAG, "onStop") }
    override fun onDestroy() { super.onDestroy(); Log.d(TAG, "onDestroy") }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddExpenseDialog(
    onDismiss: () -> Unit,
    onConfirm: (amount: Double, currency: String, category: String, remark: String) -> Unit
) {
    var amountText by remember { mutableStateOf("") }
    var currency by remember { mutableStateOf("USD") }
    var category by remember { mutableStateOf("Food") }
    var remark by remember { mutableStateOf("") }
    var showError by remember { mutableStateOf(false) }

    val currencies = listOf("USD", "KHR")
    val categories = listOf("Food", "Transport", "Study", "Entertainment")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.add_expense)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = amountText,
                    onValueChange = {
                        amountText = it
                        showError = false
                    },
                    label = { Text(stringResource(R.string.amount)) },
                    singleLine = true,
                    isError = showError,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth()
                )

                if (showError) {
                    Text(
                        text = stringResource(R.string.amount_error),
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                Text(stringResource(R.string.currency), style = MaterialTheme.typography.labelMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    currencies.forEach { curr ->
                        FilterChip(
                            selected = currency == curr,
                            onClick = { currency = curr },
                            label = { Text(curr) }
                        )
                    }
                }

                Text(stringResource(R.string.category), style = MaterialTheme.typography.labelMedium)
                @OptIn(ExperimentalLayoutApi::class)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    categories.forEach { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = { Text(cat) }
                        )
                    }
                }

                OutlinedTextField(
                    value = remark,
                    onValueChange = { remark = it },
                    label = { Text(stringResource(R.string.remark_optional)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val parsedAmount = amountText.toDoubleOrNull()
                    if (parsedAmount != null && parsedAmount > 0) {
                        onConfirm(parsedAmount, currency, category, remark.trim())
                    } else {
                        showError = true
                    }
                }
            ) {
                Text(stringResource(R.string.add))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.cancel))
            }
        }
    )
}