package com.moneymate.app.ui.screens.transactions

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.moneymate.app.ui.theme.*
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AddEditTransactionScreen(
    initialType: String, // "income" or "expense"
    editTransactionId: Int?,
    viewModel: TransactionsViewModel,
    currency: String = "EGP",
    onNavigateBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val existingTx = remember(editTransactionId, uiState.transactions) {
        editTransactionId?.let { id -> uiState.transactions.find { it.id == id } }
    }

    var txType by remember(existingTx) { mutableStateOf(existingTx?.type ?: initialType) }
    var title by remember(existingTx) { mutableStateOf(existingTx?.title ?: "") }
    var amount by remember(existingTx) { mutableStateOf(existingTx?.amount?.toString() ?: "") }
    var selectedCategory by remember(existingTx, txType) {
        mutableStateOf(
            existingTx?.category ?: if (txType == "income") "Salary" else "Food & Groceries"
        )
    }
    var status by remember(existingTx) { mutableStateOf(existingTx?.status ?: "Paid") }
    var paymentMethod by remember(existingTx) { mutableStateOf(existingTx?.paymentMethod ?: "Bank Transfer") }
    var transactionDate by remember(existingTx) {
        mutableStateOf(existingTx?.transactionDate ?: LocalDate.now().toString())
    }
    var notes by remember(existingTx) { mutableStateOf(existingTx?.notes ?: "") }
    var showDatePicker by remember { mutableStateOf(false) }
    var validationError by remember { mutableStateOf<String?>(null) }

    val incomeCategories = listOf("Salary", "Freelance", "Bonus", "Investment", "Other")
    val expenseCategories = listOf(
        "Food & Groceries", "Housing", "Utilities",
        "Transportation", "Healthcare", "Shopping", "Entertainment"
    )
    val paymentMethods = listOf("Bank Transfer", "InstaPay", "Vodafone Cash", "Card", "Cash")

    LaunchedEffect(uiState.mutationSuccess) {
        if (uiState.mutationSuccess) {
            viewModel.resetMutationState()
            onNavigateBack()
        }
    }

    val isIncome = txType == "income"
    val screenTitle = when {
        editTransactionId != null -> "Edit Transaction"
        isIncome -> "Add Income"
        else -> "Add Expense"
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(screenTitle, fontWeight = FontWeight.Bold)
                        Text(
                            text = if (isIncome) "Add income details" else "Record your expense details",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.Close, contentDescription = "Close")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Switch between Income / Expense cleanly
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                FilterChip(
                    selected = isIncome,
                    onClick = {
                        txType = "income"
                        if (selectedCategory !in incomeCategories) selectedCategory = incomeCategories.first()
                    },
                    label = { Text("Income (+)") },
                    leadingIcon = { Icon(Icons.Default.ArrowDownward, contentDescription = null, modifier = Modifier.size(16.dp)) },
                    modifier = Modifier.weight(1f)
                )
                FilterChip(
                    selected = !isIncome,
                    onClick = {
                        txType = "expense"
                        if (selectedCategory !in expenseCategories) selectedCategory = expenseCategories.first()
                    },
                    label = { Text("Expense (-)") },
                    leadingIcon = { Icon(Icons.Default.ArrowUpward, contentDescription = null, modifier = Modifier.size(16.dp)) },
                    modifier = Modifier.weight(1f)
                )
            }

            // Title / Source Input (matching Page 3 "Project Name / Income Source")
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text(if (isIncome) "Income Source / Title" else "Expense Description") },
                placeholder = { Text(if (isIncome) "e.g., Monthly Salary, Freelance App" else "e.g., Carrefour Groceries, Electricity") },
                leadingIcon = { Icon(Icons.Default.Description, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )

            // Amount Input (matching Page 3 Amount field)
            OutlinedTextField(
                value = amount,
                onValueChange = { amount = it },
                label = { Text("Amount ($currency)") },
                placeholder = { Text("0.00") },
                leadingIcon = { Icon(Icons.Default.Payments, contentDescription = null) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )

            // Category Selection Chips
            Column {
                Text(
                    text = "Category",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(modifier = Modifier.height(8.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val list = if (isIncome) incomeCategories else expenseCategories
                    list.forEach { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = cat },
                            label = { Text(cat) }
                        )
                    }
                }
            }

            // Status Selector Pills (Paid / Pending - matching Page 3 screenshot!)
            Column {
                Text(
                    text = "Status",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    listOf("Paid", "Pending").forEach { st ->
                        FilterChip(
                            selected = status == st,
                            onClick = { status = st },
                            label = { Text(st) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Date Picker Field (matching Page 3 Date input)
            OutlinedTextField(
                value = transactionDate,
                onValueChange = { transactionDate = it },
                label = { Text("Date (YYYY-MM-DD)") },
                leadingIcon = { Icon(Icons.Default.CalendarToday, contentDescription = null) },
                trailingIcon = {
                    IconButton(onClick = { showDatePicker = true }) {
                        Icon(Icons.Default.EditCalendar, contentDescription = "Pick Date")
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )

            // Payment Method Selector (matching Page 3 Payment Method)
            Column {
                Text(
                    text = "Payment Method",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(modifier = Modifier.height(8.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    paymentMethods.forEach { method ->
                        FilterChip(
                            selected = paymentMethod == method,
                            onClick = { paymentMethod = method },
                            label = { Text(method) }
                        )
                    }
                }
            }

            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("Notes (Optional)") },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )

            val err = validationError ?: uiState.error
            if (err != null) {
                Surface(shape = RoundedCornerShape(10.dp), color = SoftRoseBg, modifier = Modifier.fillMaxWidth()) {
                    Text(err, color = Color(0xFF991B1B), modifier = Modifier.padding(12.dp))
                }
            }

            Button(
                onClick = {
                    val parsedAmount = amount.toDoubleOrNull()
                    if (title.isBlank()) {
                        validationError = "Please enter a title or source"
                        return@Button
                    }
                    if (parsedAmount == null || parsedAmount <= 0.0) {
                        validationError = "Please enter a valid positive amount"
                        return@Button
                    }
                    validationError = null
                    viewModel.saveTransaction(
                        editId = editTransactionId,
                        title = title,
                        type = txType,
                        category = selectedCategory,
                        amount = parsedAmount,
                        status = status,
                        paymentMethod = paymentMethod,
                        date = transactionDate,
                        notes = notes
                    )
                },
                enabled = !uiState.isSaving,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isIncome) EmeraldGreen else RoyalBlue
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
            ) {
                if (uiState.isSaving) {
                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(22.dp), strokeWidth = 2.dp)
                } else {
                    Text(
                        text = if (editTransactionId != null) "Save Changes" else if (isIncome) "Save Income" else "Save Expense",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White
                    )
                }
            }

            Spacer(modifier = Modifier.height(30.dp))
        }
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState()
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            val localDate = Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate()
                            transactionDate = localDate.toString()
                        }
                        showDatePicker = false
                    }
                ) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Cancel") }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}
