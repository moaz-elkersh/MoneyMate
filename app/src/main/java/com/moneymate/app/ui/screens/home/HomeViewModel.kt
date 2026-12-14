package com.moneymate.app.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.moneymate.app.data.remote.DashboardResponse
import com.moneymate.app.data.remote.NotificationDto
import com.moneymate.app.data.repository.MoneyMateRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class HomeUiState(
    val isLoading: Boolean = true,
    val dashboard: DashboardResponse? = null,
    val notifications: List<NotificationDto> = emptyList(),
    val error: String? = null
)

class HomeViewModel(private val repository: MoneyMateRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        loadDashboard()
        viewModelScope.launch {
            repository.dataChangedEvent.collect {
                loadDashboard()
            }
        }
    }

    fun loadDashboard() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = _uiState.value.dashboard == null, error = null)
            val result = repository.getDashboard()
            val notifRes = repository.getNotifications()
            result.fold(
                onSuccess = { data ->
                    _uiState.value = HomeUiState(
                        isLoading = false,
                        dashboard = data,
                        notifications = notifRes.getOrDefault(emptyList()),
                        error = null
                    )
                },
                onFailure = { err ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = err.message
                    )
                }
            )
        }
    }

    fun deleteTransaction(id: Int) {
        viewModelScope.launch {
            repository.deleteTransaction(id)
        }
    }

    fun markNotificationsRead() {
        viewModelScope.launch {
            repository.markAllNotificationsRead()
        }
    }
}
