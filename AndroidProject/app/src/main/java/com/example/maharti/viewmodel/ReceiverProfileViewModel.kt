package com.example.maharti.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.maharti.data.repository.MahartiRepository
import com.example.maharti.data.repository.UserProfileSnapshot
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ReceiverProfileUiState(
    val profile: UserProfileSnapshot? = null,
    val isLoading: Boolean = true,
    val hasError: Boolean = false
)

class ReceiverProfileViewModel(
    private val repository: MahartiRepository,
    private val studentId: Long
) : ViewModel() {
    private val _uiState = MutableStateFlow(ReceiverProfileUiState())
    val uiState: StateFlow<ReceiverProfileUiState> = _uiState.asStateFlow()

    init {
        loadProfile()
    }

    fun retry() {
        loadProfile()
    }

    private fun loadProfile() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, hasError = false) }
            repository.observeUserProfile(studentId)
                .catch {
                    _uiState.update { it.copy(isLoading = false, hasError = true) }
                }
                .collect { snapshot ->
                    _uiState.update {
                        ReceiverProfileUiState(
                            profile = snapshot,
                            isLoading = false
                        )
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
            if (modelClass.isAssignableFrom(ReceiverProfileViewModel::class.java)) {
                return ReceiverProfileViewModel(repository, studentId) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}
