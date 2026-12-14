package com.moneymate.app.ui.screens.transactions

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.moneymate.app.data.remote.TransactionDto
import com.moneymate.app.ui.components.ErrorRetryCard
import com.moneymate.app.ui.components.TransactionRowCard
import com.moneymate.app.ui.theme.RoyalBlue

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionsScreen(
    viewModel: TransactionsViewModel,
    currency: String = "EGP",
    onAddIncome: () -> Unit,
    onAddExpense: () -> Unit,
    onEditTransaction: (String, Int) -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    var pendingDeleteTx by remember { mutableStateOf<TransactionDto?>(null) }

    val categories = listOf(
        "All", "Food & Groceries", "Housing", "Utilities",
        "Transportation", "Healthcare", "Shopping", "Salary", "Freelance"
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Transactions", fontWeight = FontWeight.Bold) },
                actions = {
                    TextButton(onClick = onAddIncome) { Text("+ Income") }
                    TextButton(onClick = onAddExpense) { Text("+ Expense") }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp)
        ) {
            // Search Bar (matching Page 4 Transactions Search)
            OutlinedTextField(
                value = uiState.searchQuery,
                onValueChange = { viewModel.onSearchChange(it) },
                placeholder = { Text("Search by title, category, or note...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                trailingIcon = {
                    if (uiState.searchQuery.isNotEmpty()) {
                        IconButton(onClick = { viewModel.onSearchChange("") }) {
                            Icon(Icons.Default.Clear, contentDescription = "Clear search")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Type Filter Chips (All / Income / Expense)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("All", "Income", "Expense").forEach { typeOption ->
                    FilterChip(
                        selected = uiState.selectedType == typeOption,
                        onClick = { viewModel.onTypeFilterChange(typeOption) },
                        label = { Text(typeOption) }
                    )
                }
            }

            // Category Filter Chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                categories.forEach { cat ->
                    FilterChip(
                        selected = uiState.selectedCategory == cat,
                        onClick = { viewModel.onCategoryFilterChange(cat) },
                        label = { Text(cat) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            when {
                uiState.isLoading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = RoyalBlue)
                    }
                }
                uiState.error != null && uiState.transactions.isEmpty() -> {
                    ErrorRetryCard(message = uiState.error ?: "Failed to load") {
                        viewModel.loadTransactions()
                    }
                }
                uiState.transactions.isEmpty() -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                Icons.Default.ReceiptLong,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(48.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("No matching transactions found", style = MaterialTheme.typography.titleMedium)
                        }
                    }
                }
                else -> {
                    LazyColumn(
                        contentPadding = PaddingValues(top = 4.dp, bottom = 100.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(uiState.transactions, key = { it.id }) { tx ->
                            TransactionRowCard(
                                transaction = tx,
                                currency = currency,
                                onEdit = { onEditTransaction(tx.type, tx.id) },
                                onDelete = { pendingDeleteTx = tx }
                            )
                        }
                    }
                }
            }
        }
    }

    pendingDeleteTx?.let { tx ->
        AlertDialog(
            onDismissRequest = { pendingDeleteTx = null },
            title = { Text("Delete Transaction?") },
            text = { Text("Remove \"${tx.title}\" (${tx.amount} $currency)? This will immediately update your balances and budgets.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deleteTransaction(tx.id)
                        pendingDeleteTx = null
                    }
                ) {
                    Text("Delete", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDeleteTx = null }) {
                    Text("Cancel")
                }
            }
        )
    }
}
