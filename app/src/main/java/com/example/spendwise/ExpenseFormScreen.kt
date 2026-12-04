package com.example.spendwise

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.UUID

class ExpenseFormState(initialExpense: Expense?) {
    private val editingId: String? = initialExpense?.id

    private val initialAmountText: String = initialExpense?.amount?.toString() ?: ""
    private val initialCurrency: String = initialExpense?.currency ?: "KHR"
    private val initialCategory: String = initialExpense?.category ?: ""
    private val initialDate: LocalDate = initialExpense?.date ?: LocalDate.now()
    private val initialRemark: String = initialExpense?.remark ?: ""

    var amountText by mutableStateOf(initialAmountText)
        private set
    var currency by mutableStateOf(initialCurrency)
        private set
    var category by mutableStateOf(initialCategory)
        private set
    var date by mutableStateOf(initialDate)
        private set
    var remark by mutableStateOf(initialRemark)
        private set

    var amountTouched by mutableStateOf(false)
        private set
    var categoryTouched by mutableStateOf(false)
        private set
    var remarkTouched by mutableStateOf(false)
        private set

    val isAmountValid: Boolean
        get() = (amountText.trim().toDoubleOrNull() ?: 0.0) > 0.0

    val isCategoryValid: Boolean
        get() = category.isNotBlank() && category in expenseCategories

    val isRemarkValid: Boolean
        get() = remark.length <= 60

    val isFormValid: Boolean
        get() = isAmountValid && isCategoryValid && isRemarkValid

    val hasChanges: Boolean
        get() = amountText != initialAmountText ||
                currency != initialCurrency ||
                category != initialCategory ||
                date != initialDate ||
                remark != initialRemark

    fun onAmountChange(value: String) {
        amountText = value
        amountTouched = true
    }

    fun onCurrencyChange(value: String) {
        currency = value
    }

    fun onCategorySelect(value: String) {
        category = value
        categoryTouched = true
    }

    fun onDateChange(value: LocalDate) {
        date = value
    }

    fun onRemarkChange(value: String) {
        remark = value
        remarkTouched = true
    }

    fun buildExpense(): Expense? {
        val parsedAmount = amountText.trim().toDoubleOrNull() ?: return null
        if (!isFormValid) return null
        return Expense(
            id = editingId ?: UUID.randomUUID().toString(),
            amount = parsedAmount,
            currency = currency,
            category = category,
            date = date,
            remark = remark.trim().ifEmpty { null }
        )
    }
}

@Composable
fun rememberExpenseFormState(expense: Expense?): ExpenseFormState =
    remember(expense?.id) { ExpenseFormState(expense) }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExpenseFormScreen(
    expense: Expense?,
    expenseMissing: Boolean,
    onNavigateBack: () -> Unit,
    onSaveExpense: (Expense) -> Unit
) {
    val formState = rememberExpenseFormState(expense)
    var showDiscardDialog by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }

    val handleBack = {
        if (formState.hasChanges) {
            showDiscardDialog = true
        } else {
            onNavigateBack()
        }
    }

    BackHandler(enabled = !expenseMissing, onBack = handleBack)

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        stringResource(
                            if (expense == null) R.string.add_expense else R.string.edit_expense
                        )
                    )
                },
                navigationIcon = {
                    IconButton(onClick = {
                        if (expenseMissing) onNavigateBack() else handleBack()
                    }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.back)
                        )
                    }
                }
            )
        },
        bottomBar = {
            if (!expenseMissing) {
                Surface(shadowElevation = 4.dp) {
                    Button(
                        onClick = {
                            formState.buildExpense()?.let(onSaveExpense)
                        },
                        enabled = formState.isFormValid,
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(16.dp)
                    ) {
                        Text(stringResource(R.string.save))
                    }
                }
            }
        }
    ) { padding ->
        if (expenseMissing) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(24.dp)
            ) {
                Text(
                    text = stringResource(R.string.expense_not_found),
                    style = MaterialTheme.typography.titleMedium
                )
            }
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    OutlinedTextField(
                        value = formState.amountText,
                        onValueChange = formState::onAmountChange,
                        label = { Text(stringResource(R.string.amount)) },
                        singleLine = true,
                        isError = formState.amountTouched && !formState.isAmountValid,
                        supportingText = {
                            AnimatedVisibility(
                                visible = formState.amountTouched && !formState.isAmountValid
                            ) {
                                Text(stringResource(R.string.error_amount_gt_zero))
                            }
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.padding(top = 8.dp)
                ) {
                    listOf("KHR", "USD").forEach { curr ->
                        FilterChip(
                            selected = formState.currency == curr,
                            onClick = { formState.onCurrencyChange(curr) },
                            label = { Text(curr) }
                        )
                    }
                }
            }

            Text(
                text = stringResource(R.string.category),
                style = MaterialTheme.typography.labelLarge
            )
            @OptIn(ExperimentalLayoutApi::class)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                expenseCategories.forEach { cat ->
                    FilterChip(
                        selected = formState.category == cat,
                        onClick = { formState.onCategorySelect(cat) },
                        label = { Text(cat) }
                    )
                }
            }
            AnimatedVisibility(
                visible = formState.categoryTouched && !formState.isCategoryValid
            ) {
                Text(
                    text = stringResource(R.string.error_choose_category),
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            OutlinedTextField(
                value = formState.date.format(DateTimeFormatter.ofPattern("d MMM yyyy")),
                onValueChange = {},
                readOnly = true,
                enabled = false,
                label = { Text(stringResource(R.string.date)) },
                trailingIcon = {
                    Icon(
                        imageVector = Icons.Default.CalendarToday,
                        contentDescription = stringResource(R.string.date)
                    )
                },
                colors = OutlinedTextFieldDefaults.colors(
                    disabledTextColor = MaterialTheme.colorScheme.onSurface,
                    disabledBorderColor = MaterialTheme.colorScheme.outline,
                    disabledLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    disabledTrailingIconColor = MaterialTheme.colorScheme.onSurfaceVariant
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { showDatePicker = true }
            )

            OutlinedTextField(
                value = formState.remark,
                onValueChange = formState::onRemarkChange,
                label = { Text(stringResource(R.string.remark_optional)) },
                singleLine = true,
                isError = formState.remarkTouched && !formState.isRemarkValid,
                supportingText = {
                    AnimatedVisibility(
                        visible = formState.remarkTouched && !formState.isRemarkValid
                    ) {
                        Text(stringResource(R.string.error_remark_max_60))
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )
        }

        if (showDatePicker) {
            val initialMillis = formState.date
                .atStartOfDay(ZoneOffset.UTC)
                .toInstant()
                .toEpochMilli()
            val datePickerState = rememberDatePickerState(initialSelectedDateMillis = initialMillis)

            DatePickerDialog(
                onDismissRequest = { showDatePicker = false },
                confirmButton = {
                    TextButton(
                        onClick = {
                            datePickerState.selectedDateMillis?.let { millis ->
                                val picked = Instant.ofEpochMilli(millis)
                                    .atZone(ZoneOffset.UTC)
                                    .toLocalDate()
                                formState.onDateChange(picked)
                            }
                            showDatePicker = false
                        }
                    ) {
                        Text(stringResource(R.string.ok))
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showDatePicker = false }) {
                        Text(stringResource(R.string.cancel))
                    }
                }
            ) {
                DatePicker(state = datePickerState)
            }
        }

        if (showDiscardDialog) {
            AlertDialog(
                onDismissRequest = { showDiscardDialog = false },
                title = { Text(stringResource(R.string.discard_changes_title)) },
                confirmButton = {
                    TextButton(
                        onClick = {
                            showDiscardDialog = false
                            onNavigateBack()
                        }
                    ) {
                        Text(stringResource(R.string.discard))
                    }
                },
                dismissButton = {
                    Button(onClick = { showDiscardDialog = false }) {
                        Text(stringResource(R.string.keep_editing))
                    }
                }
            )
        }
    }
}