package com.example.maharti.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.maharti.data.repository.MahartiRepository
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
    val message: String = "Ready to login"
)

class LoginViewModel(
    private val repository: MahartiRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun onEmailChange(email: String) {
        _uiState.update {
            it.copy(
                email = email,
                emailError = null
            )
        }
    }

    fun onPasswordChange(password: String) {
        _uiState.update {
            it.copy(
                password = password,
                passwordError = null
            )
        }
    }

    private fun isValidUniversityEmail(email: String): Boolean {
        val regex = Regex("^\\d{10}@iau\\.edu\\.sa$", RegexOption.IGNORE_CASE)
        return regex.matches(email.trim())
    }

    fun login(onSuccess: (Long) -> Unit) {
        val currentState = _uiState.value

        val emailValid = isValidUniversityEmail(currentState.email)
        val passwordValid = currentState.password.isNotBlank()

        if (!emailValid || !passwordValid) {
            _uiState.update {
                it.copy(
                    emailError = if (!emailValid) "Email must be 10 digits followed by @iau.edu.sa" else null,
                    passwordError = if (!passwordValid) "Password is required" else null,
                    message = "Please check your information"
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = true,
                    message = "Logging in..."
                )
            }

            val email = currentState.email.trim()
            var userId = repository.findUserByEmail(email)
            if (userId == null) {
                val name = email.substringBefore('@').replace('.', ' ').replaceFirstChar { it.uppercase() }
                userId = repository.registerUser(name, email, "General")
            }

            delay(600)

            _uiState.update {
                it.copy(
                    isLoading = false,
                    isSuccess = true,
                    message = "Login successful"
                )
            }
            onSuccess(userId)
        }
    }

    class Factory(
        private val repository: MahartiRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(LoginViewModel::class.java)) {
                return LoginViewModel(repository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}
