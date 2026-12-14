package com.moneymate.app.ui.screens.stats

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.moneymate.app.data.remote.StatisticsResponse
import com.moneymate.app.data.repository.MoneyMateRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class StatisticsUiState(
    val isLoading: Boolean = true,
    val selectedPeriod: String = "6M",
    val stats: StatisticsResponse? = null,
    val error: String? = null
)

class StatisticsViewModel(private val repository: MoneyMateRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(StatisticsUiState())
    val uiState: StateFlow<StatisticsUiState> = _uiState.asStateFlow()

    init {
        loadStats("6M")
        viewModelScope.launch {
            repository.dataChangedEvent.collect {
                loadStats(_uiState.value.selectedPeriod)
            }
        }
    }

    fun loadStats(period: String = _uiState.value.selectedPeriod) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, selectedPeriod = period, error = null)
            val res = repository.getStatistics(period)
            res.fold(
                onSuccess = { data ->
                    _uiState.value = StatisticsUiState(isLoading = false, selectedPeriod = period, stats = data)
                },
                onFailure = { err ->
                    _uiState.value = _uiState.value.copy(isLoading = false, error = err.message)
                }
            )
        }
    }
}
