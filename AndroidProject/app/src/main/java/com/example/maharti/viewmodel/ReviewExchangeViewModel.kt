package com.example.maharti.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.maharti.data.repository.MahartiRepository
import com.example.maharti.data.repository.ReviewExchangeSnapshot
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

data class ReviewExchangeUiState(
    val snapshot: ReviewExchangeSnapshot? = null,
    val isLoading: Boolean = true,
    val isSubmitting: Boolean = false,
    val errorMessage: String? = null
)

class ReviewExchangeViewModel(
    private val repository: MahartiRepository,
    private val requestId: Long,
    private val reviewerId: Long
) : ViewModel() {
    private val _uiState = MutableStateFlow(ReviewExchangeUiState())
    val uiState: StateFlow<ReviewExchangeUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.observeReviewExchange(requestId, reviewerId)
                .catch { error ->
                    _uiState.value = _uiState.value.copy(isLoading = false, errorMessage = error.message)
                }
                .collect { snapshot ->
                    _uiState.value = _uiState.value.copy(snapshot = snapshot, isLoading = false)
                }
        }
    }

    fun submit(rating: Int, comment: String) {
        if (_uiState.value.isSubmitting) return
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isSubmitting = true, errorMessage = null)
            runCatching { repository.submitReview(requestId, reviewerId, rating, comment) }
                .onSuccess { _uiState.value = _uiState.value.copy(isSubmitting = false) }
                .onFailure { error ->
                    _uiState.value = _uiState.value.copy(isSubmitting = false, errorMessage = error.message ?: "Review could not be saved.")
                }
        }
    }

    class Factory(
        private val repository: MahartiRepository,
        private val requestId: Long,
        private val reviewerId: Long
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(ReviewExchangeViewModel::class.java)) {
                return ReviewExchangeViewModel(repository, requestId, reviewerId) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}
