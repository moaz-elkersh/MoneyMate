package com.moneymate.app.ui.screens.goals

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.moneymate.app.data.remote.BudgetItemDto
import com.moneymate.app.data.remote.CreateGoalRequest
import com.moneymate.app.data.remote.SavingsGoalDto
import com.moneymate.app.data.repository.MoneyMateRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class GoalsBudgetUiState(
    val isLoading: Boolean = true,
    val goals: List<SavingsGoalDto> = emptyList(),
    val budgets: List<BudgetItemDto> = emptyList(),
    val monthKey: String = "",
    val error: String? = null
)

class GoalsBudgetViewModel(private val repository: MoneyMateRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(GoalsBudgetUiState())
    val uiState: StateFlow<GoalsBudgetUiState> = _uiState.asStateFlow()

    init {
        loadAll()
        viewModelScope.launch {
            repository.dataChangedEvent.collect {
                loadAll()
            }
        }
    }

    fun loadAll() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = _uiState.value.goals.isEmpty(), error = null)
            val goalsRes = repository.getGoals()
            val budgetsRes = repository.getBudgets()
            if (goalsRes.isSuccess && budgetsRes.isSuccess) {
                val bData = budgetsRes.getOrThrow()
                _uiState.value = GoalsBudgetUiState(
                    isLoading = false,
                    goals = goalsRes.getOrDefault(emptyList()),
                    budgets = bData.budgets,
                    monthKey = bData.monthKey,
                    error = null
                )
            } else {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = goalsRes.exceptionOrNull()?.message ?: budgetsRes.exceptionOrNull()?.message
                )
            }
        }
    }

    fun createGoal(title: String, icon: String, colorHex: String, target: Double, initialSaved: Double, deadline: String) {
        viewModelScope.launch {
            repository.createGoal(
                CreateGoalRequest(
                    title = title,
                    categoryIcon = icon,
                    colorHex = colorHex,
                    targetAmount = target,
                    savedAmount = initialSaved,
                    deadline = deadline
                )
            )
        }
    }

    fun contributeToGoal(goalId: Int, amount: Double) {
        viewModelScope.launch {
            repository.contributeToGoal(goalId, amount)
        }
    }

    fun deleteGoal(goalId: Int) {
        viewModelScope.launch {
            repository.deleteGoal(goalId)
        }
    }

    fun saveBudget(category: String, limit: Double) {
        viewModelScope.launch {
            repository.saveBudget(category, limit)
        }
    }
}
