package com.moneymate.app.ui.navigation

sealed class Screen(val route: String) {
    data object Auth : Screen("auth")
    data object Home : Screen("home")
    data object Transactions : Screen("transactions")
    data object AddTransaction : Screen("add_transaction/{type}?editId={editId}") {
        fun createRoute(type: String, editId: Int? = null): String {
            return if (editId != null) {
                "add_transaction/$type?editId=$editId"
            } else {
                "add_transaction/$type"
            }
        }
    }
    data object Goals : Screen("goals")
    data object Stats : Screen("stats")
    data object Profile : Screen("profile")
}
