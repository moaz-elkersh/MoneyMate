package com.moneymate.app.ui.screens.transactions

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.moneymate.app.data.remote.TransactionDto
import com.moneymate.app.data.remote.TransactionMutationRequest
import com.moneymate.app.data.repository.MoneyMateRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class TransactionsUiState(
    val isLoading: Boolean = true,
    val transactions: List<TransactionDto> = emptyList(),
    val searchQuery: String = "",
    val selectedType: String = "All", // All, Income, Expense
    val selectedCategory: String = "All",
    val error: String? = null,
    val mutationSuccess: Boolean = false,
    val isSaving: Boolean = false
)

class TransactionsViewModel(private val repository: MoneyMateRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(TransactionsUiState())
    val uiState: StateFlow<TransactionsUiState> = _uiState.asStateFlow()

    init {
        loadTransactions()
        viewModelScope.launch {
            repository.dataChangedEvent.collect {
                loadTransactions()
            }
        }
    }

    fun loadTransactions() {
        val state = _uiState.value
        viewModelScope.launch {
            _uiState.value = state.copy(isLoading = true, error = null)
            val result = repository.getTransactions(
                search = state.searchQuery,
                type = state.selectedType,
                category = state.selectedCategory
            )
            result.fold(
                onSuccess = { list ->
                    _uiState.value = _uiState.value.copy(isLoading = false, transactions = list, error = null)
                },
                onFailure = { err ->
                    _uiState.value = _uiState.value.copy(isLoading = false, error = err.message)
                }
            )
        }
    }

    fun onSearchChange(query: String) {
        _uiState.value = _uiState.value.copy(searchQuery = query)
        loadTransactions()
    }

    fun onTypeFilterChange(type: String) {
        _uiState.value = _uiState.value.copy(selectedType = type)
        loadTransactions()
    }

    fun onCategoryFilterChange(category: String) {
        _uiState.value = _uiState.value.copy(selectedCategory = category)
        loadTransactions()
    }

    fun saveTransaction(
        editId: Int?,
        title: String,
        type: String,
        category: String,
        amount: Double,
        status: String,
        paymentMethod: String,
        date: String,
        notes: String
    ) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isSaving = true, error = null, mutationSuccess = false)
            val request = TransactionMutationRequest(
                title = title,
                type = type,
                category = category,
                amount = amount,
                status = status,
                paymentMethod = paymentMethod,
                transactionDate = date,
                notes = notes
            )
            val res = if (editId != null) {
                repository.updateTransaction(editId, request)
            } else {
                repository.createTransaction(request)
            }
            res.fold(
                onSuccess = {
                    _uiState.value = _uiState.value.copy(isSaving = false, mutationSuccess = true)
                },
                onFailure = { err ->
                    _uiState.value = _uiState.value.copy(isSaving = false, error = err.message)
                }
            )
        }
    }

    fun deleteTransaction(id: Int) {
        viewModelScope.launch {
            repository.deleteTransaction(id)
        }
    }

    fun resetMutationState() {
        _uiState.value = _uiState.value.copy(mutationSuccess = false, error = null)
    }
}
