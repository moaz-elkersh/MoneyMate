package com.moneymate.app.data.remote

import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface MoneyMateApiService {
    @POST("api/auth/login")
    suspend fun login(@Body request: AuthRequest): AuthResponse

    @POST("api/auth/register")
    suspend fun register(@Body request: AuthRequest): AuthResponse

    @GET("api/auth/me")
    suspend fun getMe(): AuthResponse

    @GET("api/dashboard")
    suspend fun getDashboard(): DashboardResponse

    @GET("api/transactions")
    suspend fun getTransactions(
        @Query("search") search: String? = null,
        @Query("type") type: String? = null,
        @Query("category") category: String? = null
    ): TransactionsListResponse

    @POST("api/transactions")
    suspend fun createTransaction(@Body request: TransactionMutationRequest): TransactionMutationResponse

    @PUT("api/transactions/{id}")
    suspend fun updateTransaction(
        @Path("id") id: Int,
        @Body request: TransactionMutationRequest
    ): TransactionMutationResponse

    @DELETE("api/transactions/{id}")
    suspend fun deleteTransaction(@Path("id") id: Int): GenericResponse

    @GET("api/budgets")
    suspend fun getBudgets(): BudgetsResponse

    @POST("api/budgets")
    suspend fun saveBudget(@Body request: UpsertBudgetRequest): GenericResponse

    @GET("api/goals")
    suspend fun getGoals(): GoalsResponse

    @POST("api/goals")
    suspend fun createGoal(@Body request: CreateGoalRequest): GoalMutationResponse

    @POST("api/goals/{id}/contribute")
    suspend fun contributeToGoal(
        @Path("id") id: Int,
        @Body request: ContributeGoalRequest
    ): GoalMutationResponse

    @PUT("api/goals/{id}")
    suspend fun updateGoal(
        @Path("id") id: Int,
        @Body request: CreateGoalRequest
    ): GoalMutationResponse

    @DELETE("api/goals/{id}")
    suspend fun deleteGoal(@Path("id") id: Int): GenericResponse

    @GET("api/statistics")
    suspend fun getStatistics(@Query("period") period: String = "6M"): StatisticsResponse

    @GET("api/notifications")
    suspend fun getNotifications(): NotificationsResponse

    @PUT("api/notifications/read-all")
    suspend fun markAllNotificationsRead(): GenericResponse

    @PUT("api/profile")
    suspend fun updateProfile(@Body request: UpdateProfileRequest): ProfileResponse

    @POST("api/profile/reset-demo")
    suspend fun resetDemoData(): GenericResponse
}
