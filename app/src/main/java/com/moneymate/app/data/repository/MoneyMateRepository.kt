package com.moneymate.app.data.repository

import com.google.gson.Gson
import com.moneymate.app.data.local.CachedGoalEntity
import com.moneymate.app.data.local.CachedTransactionEntity
import com.moneymate.app.data.local.MoneyMateDatabase
import com.moneymate.app.data.local.TokenManager
import com.moneymate.app.data.remote.*
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import retrofit2.HttpException
import java.io.IOException

class MoneyMateRepository(
    private val api: MoneyMateApiService,
    private val db: MoneyMateDatabase,
    val tokenManager: TokenManager
) {
    private val _dataChangedEvent = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val dataChangedEvent: SharedFlow<Unit> = _dataChangedEvent.asSharedFlow()

    private fun notifyDataChanged() {
        _dataChangedEvent.tryEmit(Unit)
    }

    private fun parseError(e: Throwable): String {
        return when (e) {
            is HttpException -> {
                try {
                    val body = e.response()?.errorBody()?.string()
                    val parsed = Gson().fromJson(body, GenericResponse::class.java)
                    parsed?.message ?: "Server error (${e.code()})"
                } catch (_: Exception) {
                    "Server error (${e.code()})"
                }
            }
            is IOException -> "Cannot connect to MoneyMate server. Check that backend is running on port 5000."
            else -> e.localizedMessage ?: "Unexpected error occurred"
        }
    }

    suspend fun login(email: String, password: String): Result<UserDto> {
        return try {
            val res = api.login(AuthRequest(email = email, password = password))
            if (res.success && res.token != null && res.user != null) {
                tokenManager.saveSession(res.token, res.user.fullName, res.user.email, res.user.currency)
                Result.success(res.user)
            } else {
                Result.failure(Exception(res.message ?: "Login failed"))
            }
        } catch (e: Exception) {
            Result.failure(Exception(parseError(e)))
        }
    }

    suspend fun register(fullName: String, email: String, password: String, monthlyIncome: Double): Result<UserDto> {
        return try {
            val res = api.register(
                AuthRequest(
                    email = email,
                    password = password,
                    fullName = fullName,
                    monthlyIncomeTarget = monthlyIncome
                )
            )
            if (res.success && res.token != null && res.user != null) {
                tokenManager.saveSession(res.token, res.user.fullName, res.user.email, res.user.currency)
                Result.success(res.user)
            } else {
                Result.failure(Exception(res.message ?: "Registration failed"))
            }
        } catch (e: Exception) {
            Result.failure(Exception(parseError(e)))
        }
    }

    suspend fun getDashboard(): Result<DashboardResponse> {
        return try {
            val res = api.getDashboard()
            // Update local Room cache
            db.transactionDao().insertAll(
                res.recentTransactions.map {
                    CachedTransactionEntity(
                        id = it.id,
                        title = it.title,
                        type = it.type,
                        category = it.category,
                        amount = it.amount,
                        status = it.status,
                        paymentMethod = it.paymentMethod,
                        transactionDate = it.transactionDate,
                        notes = it.notes
                    )
                }
            )
            db.goalDao().insertAll(
                res.savingsGoals.map {
                    CachedGoalEntity(
                        id = it.id,
                        title = it.title,
                        categoryIcon = it.categoryIcon,
                        colorHex = it.colorHex,
                        targetAmount = it.targetAmount,
                        savedAmount = it.savedAmount,
                        remainingAmount = it.remainingAmount,
                        progressPercent = it.progressPercent,
                        deadline = it.deadline
                    )
                }
            )
            Result.success(res)
        } catch (e: Exception) {
            Result.failure(Exception(parseError(e)))
        }
    }

    suspend fun getTransactions(search: String = "", type: String = "All", category: String = "All"): Result<List<TransactionDto>> {
        return try {
            val typeParam = when (type.lowercase()) {
                "income" -> "income"
                "expense", "expenses" -> "expense"
                else -> null
            }
            val catParam = if (category == "All") null else category
            val searchParam = search.ifBlank { null }
            val res = api.getTransactions(search = searchParam, type = typeParam, category = catParam)
            if (typeParam == null && catParam == null && searchParam == null) {
                db.transactionDao().clearAll()
                db.transactionDao().insertAll(
                    res.transactions.map {
                        CachedTransactionEntity(
                            id = it.id,
                            title = it.title,
                            type = it.type,
                            category = it.category,
                            amount = it.amount,
                            status = it.status,
                            paymentMethod = it.paymentMethod,
                            transactionDate = it.transactionDate,
                            notes = it.notes
                        )
                    }
                )
            }
            Result.success(res.transactions)
        } catch (e: Exception) {
            val cached = db.transactionDao().getAll()
            if (cached.isNotEmpty()) {
                val mapped = cached.map {
                    TransactionDto(
                        id = it.id,
                        title = it.title,
                        type = it.type,
                        category = it.category,
                        amount = it.amount,
                        status = it.status,
                        paymentMethod = it.paymentMethod,
                        transactionDate = it.transactionDate,
                        notes = it.notes
                    )
                }.filter { tx ->
                    (type == "All" || tx.type.equals(type, ignoreCase = true)) &&
                    (category == "All" || tx.category == category) &&
                    (search.isBlank() || tx.title.contains(search, ignoreCase = true) || tx.category.contains(search, ignoreCase = true))
                }
                Result.success(mapped)
            } else {
                Result.failure(Exception(parseError(e)))
            }
        }
    }

    suspend fun createTransaction(request: TransactionMutationRequest): Result<TransactionDto> {
        return try {
            val res = api.createTransaction(request)
            if (res.success && res.transaction != null) {
                notifyDataChanged()
                Result.success(res.transaction)
            } else {
                Result.failure(Exception(res.message ?: "Failed to add transaction"))
            }
        } catch (e: Exception) {
            Result.failure(Exception(parseError(e)))
        }
    }

    suspend fun updateTransaction(id: Int, request: TransactionMutationRequest): Result<TransactionDto> {
        return try {
            val res = api.updateTransaction(id, request)
            if (res.success && res.transaction != null) {
                notifyDataChanged()
                Result.success(res.transaction)
            } else {
                Result.failure(Exception(res.message ?: "Failed to update transaction"))
            }
        } catch (e: Exception) {
            Result.failure(Exception(parseError(e)))
        }
    }

    suspend fun deleteTransaction(id: Int): Result<Unit> {
        return try {
            val res = api.deleteTransaction(id)
            if (res.success) {
                notifyDataChanged()
                Result.success(Unit)
            } else {
                Result.failure(Exception(res.message ?: "Failed to delete transaction"))
            }
        } catch (e: Exception) {
            Result.failure(Exception(parseError(e)))
        }
    }

    suspend fun getBudgets(): Result<BudgetsResponse> {
        return try {
            Result.success(api.getBudgets())
        } catch (e: Exception) {
            Result.failure(Exception(parseError(e)))
        }
    }

    suspend fun saveBudget(category: String, monthlyLimit: Double): Result<Unit> {
        return try {
            val res = api.saveBudget(UpsertBudgetRequest(category = category, monthlyLimit = monthlyLimit))
            if (res.success) {
                notifyDataChanged()
                Result.success(Unit)
            } else {
                Result.failure(Exception(res.message ?: "Failed to save budget"))
            }
        } catch (e: Exception) {
            Result.failure(Exception(parseError(e)))
        }
    }

    suspend fun getGoals(): Result<List<SavingsGoalDto>> {
        return try {
            val res = api.getGoals()
            db.goalDao().clearAll()
            db.goalDao().insertAll(
                res.goals.map {
                    CachedGoalEntity(
                        id = it.id,
                        title = it.title,
                        categoryIcon = it.categoryIcon,
                        colorHex = it.colorHex,
                        targetAmount = it.targetAmount,
                        savedAmount = it.savedAmount,
                        remainingAmount = it.remainingAmount,
                        progressPercent = it.progressPercent,
                        deadline = it.deadline
                    )
                }
            )
            Result.success(res.goals)
        } catch (e: Exception) {
            val cached = db.goalDao().getAll()
            if (cached.isNotEmpty()) {
                Result.success(cached.map {
                    SavingsGoalDto(
                        id = it.id,
                        title = it.title,
                        categoryIcon = it.categoryIcon,
                        colorHex = it.colorHex,
                        targetAmount = it.targetAmount,
                        savedAmount = it.savedAmount,
                        remainingAmount = it.remainingAmount,
                        progressPercent = it.progressPercent,
                        deadline = it.deadline
                    )
                })
            } else {
                Result.failure(Exception(parseError(e)))
            }
        }
    }

    suspend fun createGoal(request: CreateGoalRequest): Result<SavingsGoalDto> {
        return try {
            val res = api.createGoal(request)
            if (res.success && res.goal != null) {
                notifyDataChanged()
                Result.success(res.goal)
            } else {
                Result.failure(Exception(res.message ?: "Failed to create goal"))
            }
        } catch (e: Exception) {
            Result.failure(Exception(parseError(e)))
        }
    }

    suspend fun contributeToGoal(id: Int, amount: Double): Result<SavingsGoalDto> {
        return try {
            val res = api.contributeToGoal(id, ContributeGoalRequest(amount))
            if (res.success && res.goal != null) {
                notifyDataChanged()
                Result.success(res.goal)
            } else {
                Result.failure(Exception(res.message ?: "Failed to add funds"))
            }
        } catch (e: Exception) {
            Result.failure(Exception(parseError(e)))
        }
    }

    suspend fun deleteGoal(id: Int): Result<Unit> {
        return try {
            val res = api.deleteGoal(id)
            if (res.success) {
                notifyDataChanged()
                Result.success(Unit)
            } else {
                Result.failure(Exception(res.message ?: "Failed to delete goal"))
            }
        } catch (e: Exception) {
            Result.failure(Exception(parseError(e)))
        }
    }

    suspend fun getStatistics(period: String = "6M"): Result<StatisticsResponse> {
        return try {
            Result.success(api.getStatistics(period))
        } catch (e: Exception) {
            Result.failure(Exception(parseError(e)))
        }
    }

    suspend fun getNotifications(): Result<List<NotificationDto>> {
        return try {
            Result.success(api.getNotifications().notifications)
        } catch (e: Exception) {
            Result.failure(Exception(parseError(e)))
        }
    }

    suspend fun markAllNotificationsRead(): Result<Unit> {
        return try {
            api.markAllNotificationsRead()
            notifyDataChanged()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(Exception(parseError(e)))
        }
    }

    suspend fun getProfile(): Result<UserDto> {
        return try {
            val res = api.getMe()
            if (res.success && res.user != null) {
                Result.success(res.user)
            } else {
                Result.failure(Exception("Profile not found"))
            }
        } catch (e: Exception) {
            Result.failure(Exception(parseError(e)))
        }
    }

    suspend fun updateProfile(fullName: String, currency: String, monthlyIncomeTarget: Double): Result<UserDto> {
        return try {
            val res = api.updateProfile(UpdateProfileRequest(fullName, currency, monthlyIncomeTarget))
            if (res.success && res.user != null) {
                tokenManager.updateUserProfile(res.user.fullName, res.user.currency)
                notifyDataChanged()
                Result.success(res.user)
            } else {
                Result.failure(Exception(res.message ?: "Failed to update profile"))
            }
        } catch (e: Exception) {
            Result.failure(Exception(parseError(e)))
        }
    }

    suspend fun resetDemoData(): Result<Unit> {
        return try {
            val res = api.resetDemoData()
            if (res.success) {
                notifyDataChanged()
                Result.success(Unit)
            } else {
                Result.failure(Exception(res.message ?: "Failed to reset demo data"))
            }
        } catch (e: Exception) {
            Result.failure(Exception(parseError(e)))
        }
    }
}
