package com.moneymate.app.ui.screens.stats

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.moneymate.app.ui.components.*
import com.moneymate.app.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatisticsScreen(
    viewModel: StatisticsViewModel,
    currency: String = "EGP",
    onSeeAllTransactions: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val stats = uiState.stats
    val periods = listOf("1W", "1M", "6M", "1Y")

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Statistics & Insights", fontWeight = FontWeight.Bold) }
            )
        }
    ) { innerPadding ->
        if (uiState.isLoading && stats == null) {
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

        if (uiState.error != null && stats == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                ErrorRetryCard(message = uiState.error ?: "Failed to load statistics") {
                    viewModel.loadStats()
                }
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
            // 1. Income & Expense Top Summary Cards (matching Page 5 left & right cards)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        tonalElevation = 1.dp,
                        shadowElevation = 2.dp,
                        modifier = Modifier.weight(1f)
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(SoftMintBg),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.ArrowDownward, contentDescription = null, tint = EmeraldGreen)
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text("Income", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(
                                    formatMoney(stats?.totalIncome ?: 0.0, currency),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        tonalElevation = 1.dp,
                        shadowElevation = 2.dp,
                        modifier = Modifier.weight(1f)
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(SkyTintStart),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.ArrowUpward, contentDescription = null, tint = RoyalBlue)
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text("Expense", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(
                                    formatMoney(stats?.totalExpenses ?: 0.0, currency),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            // 2. Timeframe Selector Tabs (1W / 1M / 6M / 1Y matching Page 5)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    periods.forEach { period ->
                        val selected = uiState.selectedPeriod == period
                        Surface(
                            onClick = { viewModel.loadStats(period) },
                            shape = RoundedCornerShape(12.dp),
                            color = if (selected) RoyalBlue else MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier.padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = period,
                                    fontWeight = FontWeight.Bold,
                                    color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            // 3. Category Donut Chart Card (matching Page 4 & Page 5 middle screen!)
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 1.dp,
                    shadowElevation = 2.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("Category Breakdown", style = MaterialTheme.typography.titleLarge)
                                Text(
                                    "Period expenses (${uiState.selectedPeriod})",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(
                                text = "-${formatMoney(stats?.totalExpenses ?: 0.0, currency)}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = CoralRed
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        CategoryDonutChart(
                            categories = stats?.categoryBreakdown ?: emptyList(),
                            centerLabel = "Available",
                            centerAmount = formatMoney(stats?.availableBalance ?: 0.0, currency)
                        )
                    }
                }
            }

            // 4. Income vs Expense Cashflow Curve & Grouped Bar Chart (matching Page 5 left & right)
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 1.dp,
                    shadowElevation = 2.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text("Income vs. Expense Comparison", style = MaterialTheme.typography.titleLarge)
                        Spacer(modifier = Modifier.height(12.dp))
                        IncomeExpenseBarChart(points = stats?.trendSeries ?: emptyList())
                        Spacer(modifier = Modifier.height(16.dp))
                        CashflowLineChart(points = stats?.trendSeries ?: emptyList(), currency = currency)
                    }
                }
            }

            // 5. Recent Expenses Section (matching Page 5 bottom list)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Recent Expenses", style = MaterialTheme.typography.titleLarge)
                    TextButton(onClick = onSeeAllTransactions) {
                        Text("See More", color = RoyalBlue)
                    }
                }
            }

            items(stats?.recentExpenses ?: emptyList(), key = { it.id }) { expense ->
                TransactionRowCard(
                    transaction = expense,
                    currency = currency,
                    onEdit = onSeeAllTransactions,
                    onDelete = onSeeAllTransactions
                )
            }
        }
    }
}
