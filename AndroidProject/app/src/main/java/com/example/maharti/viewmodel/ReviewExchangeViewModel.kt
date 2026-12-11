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
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class ReviewValidationError {
    MISSING_RATING,
    COMMENT_TOO_LONG,
    SUBMIT_FAILED
}

data class ReviewFormState(
    val selectedRating: Int = 0,
    val comment: String = "",
    val isSubmitting: Boolean = false,
    val isSubmitted: Boolean = false,
    val validationError: ReviewValidationError? = null
)

sealed interface ReviewExchangeUiState {
    data object Loading : ReviewExchangeUiState
    data class Ready(
        val exchange: ReviewExchangeSnapshot,
        val form: ReviewFormState
    ) : ReviewExchangeUiState
    data object NotFound : ReviewExchangeUiState
    data object Error : ReviewExchangeUiState
}

class ReviewExchangeViewModel(
    private val repository: MahartiRepository,
    private val exchangeId: Long,
    private val reviewerId: Long
) : ViewModel() {

    companion object {
        const val MAX_COMMENT_LENGTH = 250
    }

    private val _uiState = MutableStateFlow<ReviewExchangeUiState>(ReviewExchangeUiState.Loading)
    val uiState: StateFlow<ReviewExchangeUiState> = _uiState.asStateFlow()

    private var formState = ReviewFormState()
    private var latestSnapshot: ReviewExchangeSnapshot? = null

    init {
        loadExchange()
    }

    fun loadExchange() {
        _uiState.value = ReviewExchangeUiState.Loading
        viewModelScope.launch {
            repository.observeReviewExchange(exchangeId, reviewerId)
                .catch { _uiState.value = ReviewExchangeUiState.Error }
                .collect { snapshot ->
                    latestSnapshot = snapshot
                    if (snapshot == null) {
                        _uiState.value = ReviewExchangeUiState.NotFound
                    } else {
                        _uiState.value = ReviewExchangeUiState.Ready(
                            exchange = snapshot,
                            form = formState
                        )
                    }
                }
        }
    }

    fun onRatingSelected(rating: Int) {
        formState = formState.copy(
            selectedRating = rating.coerceIn(1, 5),
            validationError = null
        )
        emitReady()
    }

    fun onCommentChanged(newText: String) {
        formState = formState.copy(
            comment = newText,
            validationError = if (newText.length > MAX_COMMENT_LENGTH) {
                ReviewValidationError.COMMENT_TOO_LONG
            } else {
                null
            }
        )
        emitReady()
    }

    fun submitReview(onSuccess: () -> Unit) {
        val snapshot = latestSnapshot ?: return
        if (formState.isSubmitting) return

        if (formState.selectedRating !in 1..5) {
            formState = formState.copy(validationError = ReviewValidationError.MISSING_RATING)
            emitReady()
            return
        }

        if (formState.comment.length > MAX_COMMENT_LENGTH) {
            formState = formState.copy(validationError = ReviewValidationError.COMMENT_TOO_LONG)
            emitReady()
            return
        }

        formState = formState.copy(isSubmitting = true, validationError = null)
        emitReady()

        viewModelScope.launch {
            try {
                repository.submitReview(
                    requestId = snapshot.requestId,
                    reviewerId = reviewerId,
                    reviewedUserId = snapshot.partnerId,
                    ratingValue = formState.selectedRating.toDouble(),
                    reviewText = formState.comment
                )
                formState = formState.copy(
                    isSubmitting = false,
                    isSubmitted = true,
                    validationError = null
                )
                emitReady()
                onSuccess()
            } catch (_: Exception) {
                formState = formState.copy(
                    isSubmitting = false,
                    validationError = ReviewValidationError.SUBMIT_FAILED
                )
                emitReady()
            }
        }
    }

    private fun emitReady() {
        val snapshot = latestSnapshot ?: return
        _uiState.update {
            ReviewExchangeUiState.Ready(exchange = snapshot, form = formState)
        }
    }

    class Factory(
        private val repository: MahartiRepository,
        private val exchangeId: Long,
        private val reviewerId: Long
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return ReviewExchangeViewModel(repository, exchangeId, reviewerId) as T
        }
    }
}