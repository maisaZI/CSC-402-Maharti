package com.example.maharti.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val isSuccess: Boolean = false,
    val emailError: String? = null,
    val passwordError: String? = null,
    val message: String = "Ready to login",
    val isEmailError: Boolean = false,
    val isPasswordError: Boolean = false,
)

class LoginViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun onEmailChange(email: String) {
        _uiState.update {
            it.copy(
                email = email,
                emailError = null,
                isEmailError = false
            )
        }
    }

    fun onPasswordChange(password: String) {
        _uiState.update {
            it.copy(
                password = password,
                passwordError = null,
                isPasswordError = false
            )
        }
    }
    fun clearEmailError() {
        _uiState.update { it.copy(isEmailError = false) }
    }

    fun clearPasswordError() {
        _uiState.update { it.copy(isPasswordError = false) }
    }
    fun login(onSuccess: () -> Unit) {
        val currentState = _uiState.value
         val trimmedEmail = currentState.email.trim()

        val emailValid = trimmedEmail.endsWith(".edu", ignoreCase = true) || // <-- بدّلي currentState.email إلى trimmedEmail
                trimmedEmail.endsWith(".edu.sa", ignoreCase = true)

        val passwordValid = currentState.password.isNotBlank()

        if (trimmedEmail.isBlank() || !passwordValid) {
            _uiState.update {
                it.copy(
                    isLoading = false,
                    emailError = if (trimmedEmail.isBlank()) "Please enter your university email" else null,
                    passwordError = if (!passwordValid) "Please enter your password" else null,
                    isEmailError = trimmedEmail.isBlank(),
                    isPasswordError = !passwordValid,
                    message = "Please enter email and password"
                )
            }
            return
        }
        if (!emailValid) {
            _uiState.update {
                it.copy(
                    isLoading = false,
                    emailError = "Use a valid university email (@iau.edu.sa)",
                    isEmailError = true,
                    message = "Use a valid university email (@iau.edu.sa)"
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = true,
                    emailError = null,
                    passwordError = null,
                    isEmailError = false,
                    isPasswordError = false,
                    message = "Logging in..."
                )
            }

            delay(1000)

            _uiState.update {
                it.copy(
                    isLoading = false,
                    isSuccess = true,
                    message = "Login successful"
                )
            }
            onSuccess()
        }
    }
}
