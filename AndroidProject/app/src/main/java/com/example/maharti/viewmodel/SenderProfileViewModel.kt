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
import kotlinx.coroutines.launch

data class SenderProfileUiState(
    val profile: UserProfileSnapshot? = null,
    val isLoading: Boolean = true,
    val hasError: Boolean = false
)

class SenderProfileViewModel(
    private val repository: MahartiRepository,
    private val userId: Long
) : ViewModel() {
    private val _uiState = MutableStateFlow(SenderProfileUiState())
    val uiState: StateFlow<SenderProfileUiState> = _uiState.asStateFlow()

    init {
        loadProfile()
    }

    fun retry() {
        loadProfile()
    }

    private fun loadProfile() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, hasError = false)
            repository.observeUserProfile(userId)
                .catch {
                    _uiState.value = _uiState.value.copy(isLoading = false, hasError = true)
                }
                .collect { snapshot ->
                    _uiState.value = SenderProfileUiState(
                        profile = snapshot,
                        isLoading = false
                    )
                }
        }
    }

    class Factory(
        private val repository: MahartiRepository,
        private val userId: Long
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(SenderProfileViewModel::class.java)) {
                return SenderProfileViewModel(repository, userId) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}
