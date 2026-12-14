package com.moneymate.app.ui.screens.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.moneymate.app.data.repository.MoneyMateRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class AuthUiState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val isAuthenticated: Boolean = false
)

class AuthViewModel(private val repository: MoneyMateRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    fun login(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            _uiState.value = AuthUiState(error = "Please enter email and password")
            return
        }
        viewModelScope.launch {
            _uiState.value = AuthUiState(isLoading = true)
            val result = repository.login(email, password)
            _uiState.value = result.fold(
                onSuccess = { AuthUiState(isAuthenticated = true) },
                onFailure = { AuthUiState(error = it.message) }
            )
        }
    }

    fun register(fullName: String, email: String, password: String, monthlyIncome: String) {
        if (fullName.isBlank() || email.isBlank() || password.length < 6) {
            _uiState.value = AuthUiState(error = "Enter name, valid email, and password (6+ chars)")
            return
        }
        val targetIncome = monthlyIncome.toDoubleOrNull() ?: 5000.0
        viewModelScope.launch {
            _uiState.value = AuthUiState(isLoading = true)
            val result = repository.register(fullName, email, password, targetIncome)
            _uiState.value = result.fold(
                onSuccess = { AuthUiState(isAuthenticated = true) },
                onFailure = { AuthUiState(error = it.message) }
            )
        }
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }
}
