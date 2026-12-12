package com.example.maharti.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.maharti.R
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SignUpUserRecord(
    val fullName: String,
    val email: String,
    val major: String,
    val password: String,
    val isVerified: Boolean = true,
    val availability: String = ""
)

fun interface SignUpRepository {
    suspend fun registerUser(record: SignUpUserRecord): Result<Long>
}

data class SignUpUiState(
    val fullName: String = "",
    val universityEmail: String = "",
    val majors: List<String> = emptyList(),
    val selectedMajor: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val isLoading: Boolean = false,
    val errorMessageResId: Int? = null,
    val isSignUpSuccess: Boolean = false
)

class SignUpViewModel(
    private val repository: SignUpRepository? = null,
    initialMajors: List<String> = listOf(
        "Computer Science",
        "Information Technology",
        "Software Engineering",
        "Cybersecurity"
    )
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        SignUpUiState(
            majors = initialMajors,
            selectedMajor = initialMajors.firstOrNull().orEmpty()
        )
    )
    val uiState: StateFlow<SignUpUiState> = _uiState.asStateFlow()

    fun onFullNameChange(value: String) {
        _uiState.update { it.copy(fullName = value, errorMessageResId = null) }
    }

    fun onUniversityEmailChange(value: String) {
        _uiState.update { it.copy(universityEmail = value, errorMessageResId = null) }
    }

    fun onMajorSelected(major: String) {
        _uiState.update { it.copy(selectedMajor = major, errorMessageResId = null) }
    }

    fun onPasswordChange(value: String) {
        _uiState.update { it.copy(password = value, errorMessageResId = null) }
    }

    fun onConfirmPasswordChange(value: String) {
        _uiState.update { it.copy(confirmPassword = value, errorMessageResId = null) }
    }

    fun onCreateAccountClick() {
        val current = _uiState.value
        val trimmedName = current.fullName.trim()
        val trimmedEmail = current.universityEmail.trim()

        if (trimmedName.isBlank() || trimmedEmail.isBlank() ||
            current.password.isBlank() || current.confirmPassword.isBlank()
        ) {
            _uiState.update { it.copy(errorMessageResId = R.string.err_signup_empty_fields) }
            return
        }

        if (!trimmedEmail.contains("@") || !trimmedEmail.contains(".")) {
            _uiState.update { it.copy(errorMessageResId = R.string.err_signup_invalid_email) }
            return
        }

        val hasMinLength = current.password.length >= 8
        val hasDigit = current.password.any { it.isDigit() }
        val hasUpper = current.password.any { it.isUpperCase() }
        if (!hasMinLength || !hasDigit || !hasUpper) {
            _uiState.update { it.copy(errorMessageResId = R.string.err_signup_weak_password) }
            return
        }

        if (current.password != current.confirmPassword) {
            _uiState.update { it.copy(errorMessageResId = R.string.err_signup_password_mismatch) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessageResId = null) }
            val record = SignUpUserRecord(
                fullName = trimmedName,
                email = trimmedEmail,
                major = current.selectedMajor,
                password = current.password
            )

            val result = if (repository != null) {
                repository.registerUser(record)
            } else {
                delay(400)
                Result.success(1L)
            }

            result.fold(
                onSuccess = {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isSignUpSuccess = true,
                            errorMessageResId = null
                        )
                    }
                },
                onFailure = {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessageResId = R.string.err_signup_save_failed
                        )
                    }
                }
            )
        }
    }

    fun consumeNavigationEvent() {
        _uiState.update { it.copy(isSignUpSuccess = false) }
    }
}
