package com.moneymate.app.ui.screens.goals

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.moneymate.app.data.remote.BudgetItemDto
import com.moneymate.app.data.remote.SavingsGoalDto
import com.moneymate.app.ui.components.ErrorRetryCard
import com.moneymate.app.ui.components.formatMoney
import com.moneymate.app.ui.components.goalIcon
import com.moneymate.app.ui.components.parseHexColor
import com.moneymate.app.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GoalsAndBudgetScreen(
    viewModel: GoalsBudgetViewModel,
    currency: String = "EGP"
) {
    val uiState by viewModel.uiState.collectAsState()
    var showCreateGoalDialog by remember { mutableStateOf(false) }
    var contributeTargetGoal by remember { mutableStateOf<SavingsGoalDto?>(null) }
    var editBudgetTarget by remember { mutableStateOf<BudgetItemDto?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Savings & Budgets", fontWeight = FontWeight.Bold) },
                actions = {
                    FilledTonalButton(
                        onClick = { showCreateGoalDialog = true },
                        modifier = Modifier.padding(end = 12.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("New Goal")
                    }
                }
            )
        }
    ) { innerPadding ->
        if (uiState.isLoading && uiState.goals.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = RoyalBlue)
            }
            return@Scaffold
        }

        if (uiState.error != null && uiState.goals.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                ErrorRetryCard(message = uiState.error ?: "Error") { viewModel.loadAll() }
            }
            return@Scaffold
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 100.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Section 1: Saving Goals 2x2 Grid (matching Page 4 UI screenshot!)
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 1.dp,
                    shadowElevation = 2.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Saving Goals",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "${uiState.goals.size} Active",
                                style = MaterialTheme.typography.labelMedium,
                                color = RoyalBlue
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        uiState.goals.chunked(2).forEach { rowGoals ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                rowGoals.forEach { goal ->
                                    GoalGridCard(
                                        goal = goal,
                                        currency = currency,
                                        onAddFunds = { contributeTargetGoal = goal },
                                        onDelete = { viewModel.deleteGoal(goal.id) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                if (rowGoals.size == 1) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                        }
                    }
                }
            }

            // Section 2: Monthly Budget Management (Requirement #5: إدارة الميزانية)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Monthly Budgets",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "Tap any budget limit to customize (${uiState.monthKey})",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            items(uiState.budgets, key = { it.id }) { budget ->
                BudgetProgressCard(
                    budget = budget,
                    currency = currency,
                    onEditLimit = { editBudgetTarget = budget }
                )
            }
        }
    }

    // Create New Savings Goal Dialog
    if (showCreateGoalDialog) {
        var title by remember { mutableStateOf("") }
        var target by remember { mutableStateOf("") }
        var initialSaved by remember { mutableStateOf("0") }
        var selectedIcon by remember { mutableStateOf("flight") }
        var selectedColor by remember { mutableStateOf("#2563EB") }

        val iconChoices = listOf(
            "flight" to "Travel",
            "school" to "Education",
            "laptop" to "Tech",
            "shield" to "Emergency",
            "car" to "Car",
            "home" to "Home"
        )
        val colorChoices = listOf("#2563EB", "#06B6D4", "#8B5CF6", "#10B981")

        AlertDialog(
            onDismissRequest = { showCreateGoalDialog = false },
            title = { Text("Create Savings Goal") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Goal Name") },
                        placeholder = { Text("e.g., Vacation, New Laptop") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = target,
                        onValueChange = { target = it },
                        label = { Text("Target Amount ($currency)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = initialSaved,
                        onValueChange = { initialSaved = it },
                        label = { Text("Initial Saved ($currency)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        iconChoices.take(4).forEach { (key, label) ->
                            FilterChip(
                                selected = selectedIcon == key,
                                onClick = { selectedIcon = key },
                                label = { Text(label) }
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        colorChoices.forEachIndexed { idx, hex ->
                            FilterChip(
                                selected = selectedColor == hex,
                                onClick = { selectedColor = hex },
                                label = { Text("Theme ${idx + 1}") }
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val tVal = target.toDoubleOrNull() ?: 0.0
                        val sVal = initialSaved.toDoubleOrNull() ?: 0.0
                        if (title.isNotBlank() && tVal > 0) {
                            viewModel.createGoal(title, selectedIcon, selectedColor, tVal, sVal, "2027-12-31")
                            showCreateGoalDialog = false
                        }
                    }
                ) { Text("Create") }
            },
            dismissButton = {
                TextButton(onClick = { showCreateGoalDialog = false }) { Text("Cancel") }
            }
        )
    }

    // Add Funds to Savings Goal Dialog
    contributeTargetGoal?.let { goal ->
        var amountText by remember { mutableStateOf("500") }
        AlertDialog(
            onDismissRequest = { contributeTargetGoal = null },
            title = { Text("Add Funds to ${goal.title}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "Saved: ${formatMoney(goal.savedAmount, currency)} / ${formatMoney(goal.targetAmount, currency)}",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    OutlinedTextField(
                        value = amountText,
                        onValueChange = { amountText = it },
                        label = { Text("Deposit Amount ($currency)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val amt = amountText.toDoubleOrNull() ?: 0.0
                        if (amt > 0) {
                            viewModel.contributeToGoal(goal.id, amt)
                            contributeTargetGoal = null
                        }
                    }
                ) { Text("Deposit") }
            },
            dismissButton = {
                TextButton(onClick = { contributeTargetGoal = null }) { Text("Cancel") }
            }
        )
    }

    // Edit Monthly Budget Limit Dialog
    editBudgetTarget?.let { budget ->
        var limitText by remember { mutableStateOf(budget.monthlyLimit.toInt().toString()) }
        AlertDialog(
            onDismissRequest = { editBudgetTarget = null },
            title = { Text("Edit ${budget.category} Budget") },
            text = {
                OutlinedTextField(
                    value = limitText,
                    onValueChange = { limitText = it },
                    label = { Text("Monthly Limit ($currency)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val newLimit = limitText.toDoubleOrNull()
                        if (newLimit != null && newLimit >= 0.0) {
                            viewModel.saveBudget(budget.category, newLimit)
                            editBudgetTarget = null
                        }
                    }
                ) { Text("Save Limit") }
            },
            dismissButton = {
                TextButton(onClick = { editBudgetTarget = null }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun GoalGridCard(
    goal: SavingsGoalDto,
    currency: String,
    onAddFunds: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = parseHexColor(goal.colorHex, RoyalBlue)
    val progress = (goal.progressPercent / 100f).coerceIn(0f, 1f)

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(RoundedCornerShape(9.dp))
                        .background(accent),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = goalIcon(goal.categoryIcon),
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }

                IconButton(onClick = onDelete, modifier = Modifier.size(24.dp)) {
                    Icon(
                        Icons.Default.DeleteOutline,
                        contentDescription = "Delete Goal",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = goal.title,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Progress bar with percentage label matching Page 4 cards
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "${goal.progressPercent}%",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = accent
                )
                Text(
                    text = formatMoney(goal.targetAmount, currency),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            LinearProgressIndicator(
                progress = { progress },
                color = accent,
                trackColor = accent.copy(alpha = 0.18f),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp))
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "${formatMoney(goal.savedAmount, currency)} saved so far",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(8.dp))

            FilledTonalButton(
                onClick = onAddFunds,
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(32.dp)
            ) {
                Text("+ Add Funds", style = MaterialTheme.typography.labelSmall)
            }
        }
    }
}

@Composable
private fun BudgetProgressCard(
    budget: BudgetItemDto,
    currency: String,
    onEditLimit: () -> Unit
) {
    val barColor = when {
        budget.isExceeded -> CoralRed
        budget.progressPercent >= 80 -> AmberGold
        else -> EmeraldGreen
    }
    val progress = (budget.progressPercent / 100f).coerceIn(0f, 1f)

    Surface(
        onClick = onEditLimit,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        shadowElevation = 1.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = if (budget.category == "Overall") "Overall Monthly Budget" else budget.category,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        Icons.Default.Edit,
                        contentDescription = "Edit Limit",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(15.dp)
                    )
                }

                Text(
                    text = "${budget.progressPercent}%",
                    style = MaterialTheme.typography.labelLarge,
                    color = barColor
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            LinearProgressIndicator(
                progress = { progress },
                color = barColor,
                trackColor = barColor.copy(alpha = 0.16f),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(9.dp)
                    .clip(RoundedCornerShape(5.dp))
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Spent: ${formatMoney(budget.spentAmount, currency)}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "Limit: ${formatMoney(budget.monthlyLimit, currency)}",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}
