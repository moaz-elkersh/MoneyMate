package com.moneymate.app.ui.navigation

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.moneymate.app.AppViewModelFactory
import com.moneymate.app.ui.screens.auth.AuthScreen
import com.moneymate.app.ui.screens.auth.AuthViewModel
import com.moneymate.app.ui.screens.goals.GoalsAndBudgetScreen
import com.moneymate.app.ui.screens.goals.GoalsBudgetViewModel
import com.moneymate.app.ui.screens.home.HomeScreen
import com.moneymate.app.ui.screens.home.HomeViewModel
import com.moneymate.app.ui.screens.profile.ProfileScreen
import com.moneymate.app.ui.screens.profile.ProfileViewModel
import com.moneymate.app.ui.screens.stats.StatisticsScreen
import com.moneymate.app.ui.screens.stats.StatisticsViewModel
import com.moneymate.app.ui.screens.transactions.AddEditTransactionScreen
import com.moneymate.app.ui.screens.transactions.TransactionsScreen
import com.moneymate.app.ui.screens.transactions.TransactionsViewModel
import com.moneymate.app.ui.theme.EmeraldGreen
import com.moneymate.app.ui.theme.RoyalBlue

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MoneyMateNavGraph(
    factory: AppViewModelFactory,
    isLoggedIn: Boolean,
    currency: String,
    isDarkMode: Boolean,
    currentServerUrl: String
) {
    val navController = rememberNavController()
    val startDestination = if (isLoggedIn) Screen.Home.route else Screen.Auth.route
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    var showQuickAddSheet by remember { mutableStateOf(false) }

    val bottomBarRoutes = setOf(
        Screen.Home.route,
        Screen.Transactions.route,
        Screen.Goals.route,
        Screen.Stats.route
    )

    Scaffold(
        bottomBar = {
            if (currentRoute in bottomBarRoutes) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    tonalElevation = 4.dp
                ) {
                    NavigationBarItem(
                        selected = currentRoute == Screen.Home.route,
                        onClick = {
                            navController.navigate(Screen.Home.route) {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
                        label = { Text("Home") }
                    )

                    NavigationBarItem(
                        selected = currentRoute == Screen.Transactions.route,
                        onClick = {
                            navController.navigate(Screen.Transactions.route) {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(Icons.Default.ReceiptLong, contentDescription = "Transactions") },
                        label = { Text("Activity") }
                    )

                    // Center '+' Quick Add Button matching Page 3 & Page 5 UI
                    Box(
                        modifier = Modifier.padding(horizontal = 4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        FloatingActionButton(
                            onClick = { showQuickAddSheet = true },
                            shape = CircleShape,
                            containerColor = RoyalBlue,
                            contentColor = Color.White,
                            modifier = Modifier.size(50.dp)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = "Add Transaction")
                        }
                    }

                    NavigationBarItem(
                        selected = currentRoute == Screen.Goals.route,
                        onClick = {
                            navController.navigate(Screen.Goals.route) {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(Icons.Default.Savings, contentDescription = "Goals & Budgets") },
                        label = { Text("Goals") }
                    )

                    NavigationBarItem(
                        selected = currentRoute == Screen.Stats.route,
                        onClick = {
                            navController.navigate(Screen.Stats.route) {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(Icons.Default.BarChart, contentDescription = "Statistics") },
                        label = { Text("Stats") }
                    )
                }
            }
        }
    ) { _ ->
        NavHost(
            navController = navController,
            startDestination = startDestination
        ) {
            composable(Screen.Auth.route) {
                val vm: AuthViewModel = viewModel(factory = factory)
                AuthScreen(
                    viewModel = vm,
                    onAuthSuccess = {
                        navController.navigate(Screen.Home.route) {
                            popUpTo(Screen.Auth.route) { inclusive = true }
                        }
                    }
                )
            }

            composable(Screen.Home.route) {
                val vm: HomeViewModel = viewModel(factory = factory)
                HomeScreen(
                    viewModel = vm,
                    onNavigateToSearch = { navController.navigate(Screen.Transactions.route) },
                    onNavigateToAddIncome = { navController.navigate(Screen.AddTransaction.createRoute("income")) },
                    onNavigateToAddExpense = { navController.navigate(Screen.AddTransaction.createRoute("expense")) },
                    onNavigateToEditTransaction = { type, id ->
                        navController.navigate(Screen.AddTransaction.createRoute(type, id))
                    },
                    onNavigateToGoals = { navController.navigate(Screen.Goals.route) },
                    onNavigateToTransactions = { navController.navigate(Screen.Transactions.route) },
                    onNavigateToProfile = { navController.navigate(Screen.Profile.route) }
                )
            }

            composable(Screen.Transactions.route) {
                val vm: TransactionsViewModel = viewModel(factory = factory)
                TransactionsScreen(
                    viewModel = vm,
                    currency = currency,
                    onAddIncome = { navController.navigate(Screen.AddTransaction.createRoute("income")) },
                    onAddExpense = { navController.navigate(Screen.AddTransaction.createRoute("expense")) },
                    onEditTransaction = { type, id ->
                        navController.navigate(Screen.AddTransaction.createRoute(type, id))
                    }
                )
            }

            composable(
                route = Screen.AddTransaction.route,
                arguments = listOf(
                    navArgument("type") { type = NavType.StringType; defaultValue = "expense" },
                    navArgument("editId") { type = NavType.IntType; defaultValue = -1 }
                )
            ) { backStackEntry ->
                val type = backStackEntry.arguments?.getString("type") ?: "expense"
                val rawEditId = backStackEntry.arguments?.getInt("editId") ?: -1
                val editId = if (rawEditId > 0) rawEditId else null
                val vm: TransactionsViewModel = viewModel(factory = factory)
                AddEditTransactionScreen(
                    initialType = type,
                    editTransactionId = editId,
                    viewModel = vm,
                    currency = currency,
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(Screen.Goals.route) {
                val vm: GoalsBudgetViewModel = viewModel(factory = factory)
                GoalsAndBudgetScreen(viewModel = vm, currency = currency)
            }

            composable(Screen.Stats.route) {
                val vm: StatisticsViewModel = viewModel(factory = factory)
                StatisticsScreen(
                    viewModel = vm,
                    currency = currency,
                    onSeeAllTransactions = { navController.navigate(Screen.Transactions.route) }
                )
            }

            composable(Screen.Profile.route) {
                val vm: ProfileViewModel = viewModel(factory = factory)
                ProfileScreen(
                    viewModel = vm,
                    isDarkMode = isDarkMode,
                    currentServerUrl = currentServerUrl,
                    onNavigateBack = { navController.popBackStack() },
                    onLoggedOut = {
                        navController.navigate(Screen.Auth.route) {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                )
            }
        }
    }

    if (showQuickAddSheet) {
        ModalBottomSheet(onDismissRequest = { showQuickAddSheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Record Financial Operation", style = MaterialTheme.typography.titleLarge)
                Button(
                    onClick = {
                        showQuickAddSheet = false
                        navController.navigate(Screen.AddTransaction.createRoute("income"))
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreen),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                ) {
                    Icon(Icons.Default.AddCircleOutline, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Add Income", style = MaterialTheme.typography.titleMedium)
                }
                Button(
                    onClick = {
                        showQuickAddSheet = false
                        navController.navigate(Screen.AddTransaction.createRoute("expense"))
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                ) {
                    Icon(Icons.Default.RemoveCircleOutline, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Add Expense", style = MaterialTheme.typography.titleMedium)
                }
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}
