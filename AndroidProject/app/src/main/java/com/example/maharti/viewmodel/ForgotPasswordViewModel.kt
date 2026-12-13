package com.example.maharti.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.maharti.data.repository.MahartiRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class ForgotPasswordUiState(
    val email: String = "",
    val attempted: Boolean = false,
    val requested: Boolean = false,
    val submitting: Boolean = false,
    val failed: Boolean = false
) {
    val isValid: Boolean
        get() = android.util.Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches() &&
                email.trim().endsWith("@iau.edu.sa", ignoreCase = true)
}

class ForgotPasswordViewModel(private val repository: MahartiRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(ForgotPasswordUiState())
    val uiState: StateFlow<ForgotPasswordUiState> = _uiState.asStateFlow()

    fun onEmailChanged(email: String) {
        _uiState.update { it.copy(email = email, attempted = false, requested = false, failed = false) }
    }

    fun requestReset() {
        val state = _uiState.value
        if (state.submitting) return
        _uiState.value = state.copy(attempted = true, submitting = state.isValid, failed = false)
        if (!state.isValid) return

        viewModelScope.launch {
            try {
                repository.requestPasswordReset(state.email)
                _uiState.update { it.copy(submitting = false, requested = true) }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                _uiState.update { it.copy(submitting = false, failed = true) }
            }
        }
    }
}
