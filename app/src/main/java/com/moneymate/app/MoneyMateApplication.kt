package com.moneymate.app

import android.app.Application
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.moneymate.app.data.local.MoneyMateDatabase
import com.moneymate.app.data.local.TokenManager
import com.moneymate.app.data.remote.RetrofitClient
import com.moneymate.app.data.repository.MoneyMateRepository
import com.moneymate.app.ui.screens.auth.AuthViewModel
import com.moneymate.app.ui.screens.goals.GoalsBudgetViewModel
import com.moneymate.app.ui.screens.home.HomeViewModel
import com.moneymate.app.ui.screens.profile.ProfileViewModel
import com.moneymate.app.ui.screens.stats.StatisticsViewModel
import com.moneymate.app.ui.screens.transactions.TransactionsViewModel

class AppContainer(application: Application) {
    val tokenManager = TokenManager(application)
    val database = MoneyMateDatabase.getInstance(application)
    val apiService = RetrofitClient.create(tokenManager)
    val repository = MoneyMateRepository(apiService, database, tokenManager)
    val viewModelFactory = AppViewModelFactory(repository)
}

class AppViewModelFactory(private val repository: MoneyMateRepository) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(AuthViewModel::class.java) -> AuthViewModel(repository) as T
            modelClass.isAssignableFrom(HomeViewModel::class.java) -> HomeViewModel(repository) as T
            modelClass.isAssignableFrom(TransactionsViewModel::class.java) -> TransactionsViewModel(repository) as T
            modelClass.isAssignableFrom(GoalsBudgetViewModel::class.java) -> GoalsBudgetViewModel(repository) as T
            modelClass.isAssignableFrom(StatisticsViewModel::class.java) -> StatisticsViewModel(repository) as T
            modelClass.isAssignableFrom(ProfileViewModel::class.java) -> ProfileViewModel(repository) as T
            else -> throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}

class MoneyMateApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
