package com.moneymate.app.ui.screens.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.moneymate.app.data.remote.UserDto
import com.moneymate.app.data.repository.MoneyMateRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ProfileUiState(
    val isLoading: Boolean = true,
    val user: UserDto? = null,
    val message: String? = null,
    val error: String? = null
)

class ProfileViewModel(private val repository: MoneyMateRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    init {
        loadProfile()
    }

    fun loadProfile() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            repository.getProfile().fold(
                onSuccess = { u -> _uiState.value = ProfileUiState(isLoading = false, user = u) },
                onFailure = { e -> _uiState.value = ProfileUiState(isLoading = false, error = e.message) }
            )
        }
    }

    fun saveProfile(fullName: String, currency: String, incomeTarget: Double) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, message = null, error = null)
            repository.updateProfile(fullName, currency, incomeTarget).fold(
                onSuccess = { u ->
                    _uiState.value = ProfileUiState(isLoading = false, user = u, message = "Profile saved successfully")
                },
                onFailure = { e ->
                    _uiState.value = _uiState.value.copy(isLoading = false, error = e.message)
                }
            )
        }
    }

    fun resetDemoDatabase() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, message = null, error = null)
            repository.resetDemoData().fold(
                onSuccess = {
                    loadProfile()
                    _uiState.value = _uiState.value.copy(message = "Demo data reset to initial seed state")
                },
                onFailure = { e ->
                    _uiState.value = _uiState.value.copy(isLoading = false, error = e.message)
                }
            )
        }
    }

    fun updateServerUrl(url: String) {
        viewModelScope.launch {
            repository.tokenManager.setServerUrl(url)
            _uiState.value = _uiState.value.copy(message = "Server URL updated")
        }
    }

    fun toggleDarkMode(enabled: Boolean) {
        viewModelScope.launch {
            repository.tokenManager.setDarkMode(enabled)
        }
    }

    fun logout(onLoggedOut: () -> Unit) {
        viewModelScope.launch {
            repository.tokenManager.clearSession()
            onLoggedOut()
        }
    }
}
