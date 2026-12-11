package com.example.maharti.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.maharti.data.repository.MahartiRepository
import com.example.maharti.data.repository.ReceiverProfileSnapshot
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

sealed interface ReceiverProfileUiState {
    data object Loading : ReceiverProfileUiState
    data class Success(val profile: ReceiverProfileSnapshot) : ReceiverProfileUiState
    data object NotFound : ReceiverProfileUiState
    data object Error : ReceiverProfileUiState
}

class ReceiverProfileViewModel(
    private val repository: MahartiRepository,
    private val studentId: Long
) : ViewModel() {

    private val _uiState = MutableStateFlow<ReceiverProfileUiState>(ReceiverProfileUiState.Loading)
    val uiState: StateFlow<ReceiverProfileUiState> = _uiState.asStateFlow()

    init {
        loadProfile()
    }

    fun loadProfile() {
        _uiState.value = ReceiverProfileUiState.Loading
        viewModelScope.launch {
            repository.observeReceiverProfile(studentId)
                .catch { _uiState.value = ReceiverProfileUiState.Error }
                .collect { snapshot ->
                    _uiState.value = if (snapshot != null) {
                        ReceiverProfileUiState.Success(snapshot)
                    } else {
                        ReceiverProfileUiState.NotFound
                    }
                }
        }
    }

    class Factory(
        private val repository: MahartiRepository,
        private val studentId: Long
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return ReceiverProfileViewModel(repository, studentId) as T
        }
    }
}