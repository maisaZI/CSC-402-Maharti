package com.example.maharti.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.maharti.data.local.RequestStatus
import com.example.maharti.data.SessionChoice
import com.example.maharti.data.repository.ExchangeItem
import com.example.maharti.data.repository.MahartiRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class MyExchangesUiState(
    val exchanges: List<ExchangeItem> = emptyList(),
    val isLoading: Boolean = true
)

class MyExchangesViewModel(
    private val repository: MahartiRepository,
    private val userId: Long
) : ViewModel() {
    private val _uiState = MutableStateFlow(MyExchangesUiState())
    val uiState: StateFlow<MyExchangesUiState> = _uiState.asStateFlow()

    init {
        observeExchanges()
    }

    private fun observeExchanges() {
        viewModelScope.launch {
            repository.observeMyExchanges(userId)
                .catch { _ ->
                    _uiState.update { it.copy(isLoading = false) }
                }
                .collect { list ->
                    _uiState.update { it.copy(exchanges = list, isLoading = false) }
                }
        }
    }

    fun markCompleted(requestId: Long) {
        viewModelScope.launch {
            repository.updateRequestStatus(requestId, RequestStatus.COMPLETED)
        }
    }

    fun reschedule(requestId: Long, choice: SessionChoice) {
        viewModelScope.launch {
            repository.rescheduleExchange(requestId, choice)
        }
    }

    class Factory(
        private val repository: MahartiRepository,
        private val userId: Long
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(MyExchangesViewModel::class.java)) {
                return MyExchangesViewModel(repository, userId) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}
