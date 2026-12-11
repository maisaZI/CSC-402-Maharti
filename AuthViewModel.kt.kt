package edu.iau.cshj.csc402.demo.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import edu.iau.cshj.csc402.demo.data.UserEntity
import edu.iau.cshj.csc402.demo.repository.UserRepository
import edu.iau.cshj.csc402.demo.util.PasswordHasher
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AuthUiState(
    val isLoading: Boolean = false,
    val message: String = "",
    val isLoggedIn: Boolean = false,
    val currentUser: UserEntity? = null
)

class AuthViewModel(
    private val repository: UserRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())

    val uiState: StateFlow<AuthUiState> =
        _uiState.asStateFlow()

    private fun isValidUniversityEmail(email: String): Boolean {
        return email.endsWith(".edu", true) ||
                email.endsWith(".edu.sa", true)
    }

    fun registerUser(
        fullName: String,
        email: String,
        password: String,
        major: String,
        availability: String? = null
    ) {
        viewModelScope.launch {
            try {
                if (
                    fullName.isBlank() ||
                    email.isBlank() ||
                    password.isBlank() ||
                    major.isBlank()
                ) {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            message = "Please fill in all required fields"
                        )
                    }
                    return@launch
                }

                if (!isValidUniversityEmail(email)) {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            message = "Use a valid university email"
                        )
                    }
                    return@launch
                }

                if (password.length < 8) {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            message = "Password must be at least 8 characters"
                        )
                    }
                    return@launch
                }

                val existingUser = repository.getByEmail(email)
                if (existingUser != null) {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            message = "This email is already registered"
                        )
                    }
                    return@launch
                }

                val user = UserEntity(
                    fullName = fullName,
                    email = email,
                    passwordHash = PasswordHasher.hash(password),
                    major = major,
                    isVerified = false,
                    availability = availability
                )

                repository.insert(user)

                _uiState.update {
                    it.copy(
                        isLoading = false,
                        message = "Registration successful!"
                    )
                }

            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        message = "Registration failed"
                    )
                }
            }
        }
    }

    fun login(email: String, password: String) {
        viewModelScope.launch {
            try {
                if (email.isBlank() || password.isBlank()) {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            message = "Please enter email and password"
                        )
                    }
                    return@launch
                }

                if (!isValidUniversityEmail(email)) {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            message = "Invalid university email"
                        )
                    }
                    return@launch
                }

                _uiState.update {
                    it.copy(
                        isLoading = true,
                        message = "Logging in..."
                    )
                }

                val user = repository.getByEmail(email)
                val inputHash = PasswordHasher.hash(password)

                if (user != null && user.passwordHash == inputHash) {
                    if (!user.isVerified) {
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                message = "Account is not verified. Please verify your email."
                            )
                        }
                    } else {
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                isLoggedIn = true,
                                currentUser = user,
                                message = "Login successful!"
                            )
                        }
                    }
                } else {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            message = "Incorrect email or password"
                        )
                    }
                }

            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        message = "Login failed"
                    )
                }
            }
        }
    }

    fun resetMessage() {
        _uiState.update {
            it.copy(message = "")
        }
    }

    fun logout() {
        _uiState.update { AuthUiState() }
    }
}
