package com.moneymate.app.data.remote

import com.google.gson.annotations.SerializedName

data class AuthRequest(
    val email: String,
    val password: String,
    @SerializedName("full_name") val fullName: String? = null,
    @SerializedName("monthly_income_target") val monthlyIncomeTarget: Double? = null
)

data class AuthResponse(
    val success: Boolean,
    val message: String? = null,
    val token: String? = null,
    val user: UserDto? = null
)

data class UserDto(
    val id: Int,
    @SerializedName("full_name") val fullName: String,
    val email: String,
    val currency: String = "EGP",
    @SerializedName("monthly_income_target") val monthlyIncomeTarget: Double = 5000.0
)

data class DashboardResponse(
    val success: Boolean,
    val user: UserDto,
    val summary: DashboardSummaryDto,
    @SerializedName("cashflow_series") val cashflowSeries: List<CashflowPointDto>,
    @SerializedName("savings_goals") val savingsGoals: List<SavingsGoalDto>,
    @SerializedName("recent_transactions") val recentTransactions: List<TransactionDto>,
    @SerializedName("unread_notifications") val unreadNotifications: Int
)

data class DashboardSummaryDto(
    @SerializedName("total_balance") val totalBalance: Double,
    @SerializedName("monthly_income") val monthlyIncome: Double,
    @SerializedName("monthly_expenses") val monthlyExpenses: Double,
    @SerializedName("total_savings") val totalSavings: Double,
    @SerializedName("net_monthly_flow") val netMonthlyFlow: Double,
    @SerializedName("monthly_budget_limit") val monthlyBudgetLimit: Double,
    @SerializedName("remaining_budget") val remainingBudget: Double,
    @SerializedName("income_change_pct") val incomeChangePct: Double,
    @SerializedName("expense_change_pct") val expenseChangePct: Double
)

data class CashflowPointDto(
    @SerializedName("month_key") val monthKey: String? = null,
    val label: String,
    val income: Double,
    val expense: Double
)

data class TransactionDto(
    val id: Int,
    val title: String,
    val type: String, // "income" or "expense"
    val category: String,
    val amount: Double,
    val status: String,
    @SerializedName("payment_method") val paymentMethod: String,
    @SerializedName("transaction_date") val transactionDate: String,
    val notes: String = ""
)

data class TransactionsListResponse(
    val success: Boolean,
    val transactions: List<TransactionDto>
)

data class TransactionMutationRequest(
    val title: String,
    val type: String,
    val category: String,
    val amount: Double,
    val status: String,
    @SerializedName("payment_method") val paymentMethod: String,
    @SerializedName("transaction_date") val transactionDate: String,
    val notes: String
)

data class TransactionMutationResponse(
    val success: Boolean,
    val message: String? = null,
    val transaction: TransactionDto? = null
)

data class GenericResponse(
    val success: Boolean,
    val message: String? = null
)

data class BudgetItemDto(
    val id: Int,
    val category: String,
    @SerializedName("monthly_limit") val monthlyLimit: Double,
    @SerializedName("spent_amount") val spentAmount: Double,
    @SerializedName("remaining_amount") val remainingAmount: Double,
    @SerializedName("progress_percent") val progressPercent: Int,
    @SerializedName("is_exceeded") val isExceeded: Boolean,
    @SerializedName("month_key") val monthKey: String
)

data class BudgetsResponse(
    val success: Boolean,
    @SerializedName("month_key") val monthKey: String,
    val budgets: List<BudgetItemDto>
)

data class UpsertBudgetRequest(
    val category: String,
    @SerializedName("monthly_limit") val monthlyLimit: Double
)

data class SavingsGoalDto(
    val id: Int,
    val title: String,
    @SerializedName("category_icon") val categoryIcon: String,
    @SerializedName("color_hex") val colorHex: String,
    @SerializedName("target_amount") val targetAmount: Double,
    @SerializedName("saved_amount") val savedAmount: Double,
    @SerializedName("remaining_amount") val remainingAmount: Double = 0.0,
    @SerializedName("progress_percent") val progressPercent: Int = 0,
    val deadline: String = ""
)

data class GoalsResponse(
    val success: Boolean,
    val goals: List<SavingsGoalDto>
)

data class CreateGoalRequest(
    val title: String,
    @SerializedName("category_icon") val categoryIcon: String,
    @SerializedName("color_hex") val colorHex: String,
    @SerializedName("target_amount") val targetAmount: Double,
    @SerializedName("saved_amount") val savedAmount: Double,
    val deadline: String
)

data class ContributeGoalRequest(
    val amount: Double
)

data class GoalMutationResponse(
    val success: Boolean,
    val message: String? = null,
    val goal: SavingsGoalDto? = null
)

data class CategoryBreakdownDto(
    val category: String,
    val amount: Double,
    val percentage: Double,
    @SerializedName("color_hex") val colorHex: String
)

data class StatisticsResponse(
    val success: Boolean,
    val period: String,
    @SerializedName("total_income") val totalIncome: Double,
    @SerializedName("total_expenses") val totalExpenses: Double,
    @SerializedName("available_balance") val availableBalance: Double,
    @SerializedName("category_breakdown") val categoryBreakdown: List<CategoryBreakdownDto>,
    @SerializedName("trend_series") val trendSeries: List<CashflowPointDto>,
    @SerializedName("recent_expenses") val recentExpenses: List<TransactionDto>
)

data class NotificationDto(
    val id: Int,
    val title: String,
    val message: String,
    val type: String,
    @SerializedName("is_read") val isRead: Int,
    @SerializedName("created_at") val createdAt: String
)

data class NotificationsResponse(
    val success: Boolean,
    val notifications: List<NotificationDto>
)

data class UpdateProfileRequest(
    @SerializedName("full_name") val fullName: String,
    val currency: String,
    @SerializedName("monthly_income_target") val monthlyIncomeTarget: Double
)

data class ProfileResponse(
    val success: Boolean,
    val message: String? = null,
    val user: UserDto? = null
)
