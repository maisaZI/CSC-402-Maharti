package com.example.maharti.ui.viewmodel

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class ForgotPasswordUiState(
    val email: String = "",
    val attempted: Boolean = false,
    val requested: Boolean = false
) {
    val isValid: Boolean
        get() = android.util.Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches() &&
                email.trim().endsWith("@iau.edu.sa", ignoreCase = true)
}

class ForgotPasswordViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(ForgotPasswordUiState())
    val uiState: StateFlow<ForgotPasswordUiState> = _uiState.asStateFlow()

    fun onEmailChanged(email: String) {
        _uiState.update { it.copy(email = email, attempted = false, requested = false) }
    }

    fun requestReset() {
        _uiState.update {
            val valid = it.isValid
            it.copy(
                attempted = true,
                requested = if (valid) true else it.requested
            )
        }
    }
}