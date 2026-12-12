package com.example.maharti.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.maharti.R
import com.example.maharti.ui.theme.CardLavender
import com.example.maharti.ui.theme.MahartiTheme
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

@Composable
fun SignUpScreen(
    modifier: Modifier = Modifier,
    viewModel: SignUpViewModel = viewModel(),
    onBackClick: () -> Unit = {},
    onSignUpSuccess: () -> Unit = {},
    onLoginClick: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(uiState.isSignUpSuccess) {
        if (uiState.isSignUpSuccess) {
            viewModel.consumeNavigationEvent()
            onSignUpSuccess()
        }
    }

    SignUpContent(
        uiState = uiState,
        onBackClick = onBackClick,
        onFullNameChange = viewModel::onFullNameChange,
        onUniversityEmailChange = viewModel::onUniversityEmailChange,
        onMajorSelected = viewModel::onMajorSelected,
        onPasswordChange = viewModel::onPasswordChange,
        onConfirmPasswordChange = viewModel::onConfirmPasswordChange,
        onCreateAccountClick = viewModel::onCreateAccountClick,
        onLoginClick = onLoginClick,
        modifier = modifier
    )
}

@Composable
fun SignUpContent(
    uiState: SignUpUiState,
    onBackClick: () -> Unit,
    onFullNameChange: (String) -> Unit,
    onUniversityEmailChange: (String) -> Unit,
    onMajorSelected: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onConfirmPasswordChange: (String) -> Unit,
    onCreateAccountClick: () -> Unit,
    onLoginClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var majorMenuExpanded by remember { mutableStateOf(false) }
    val scrollState = rememberScrollState()
    val colorScheme = MaterialTheme.colorScheme

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colorScheme.background)
            .statusBarsPadding()
            .verticalScroll(scrollState)
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                onClick = onBackClick,
                modifier = Modifier.size(44.dp),
                shape = RoundedCornerShape(12.dp),
                color = CardLavender
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.cd_navigate_back),
                        tint = colorScheme.primary
                    )
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = stringResource(R.string.signup_title),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = colorScheme.onBackground,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = stringResource(R.string.signup_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }

            Spacer(modifier = Modifier.size(44.dp))
        }

        Spacer(modifier = Modifier.height(24.dp))

        SignUpFieldLabel(text = stringResource(R.string.label_full_name))
        Spacer(modifier = Modifier.height(6.dp))
        OutlinedTextField(
            value = uiState.fullName,
            onValueChange = onFullNameChange,
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            placeholder = {
                Text(
                    text = stringResource(R.string.hint_full_name),
                    style = MaterialTheme.typography.bodyMedium,
                    color = colorScheme.onSurfaceVariant
                )
            },
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = colorScheme.surface,
                unfocusedContainerColor = colorScheme.surface,
                focusedBorderColor = colorScheme.primary,
                unfocusedBorderColor = colorScheme.outlineVariant,
                focusedTextColor = colorScheme.onSurface,
                unfocusedTextColor = colorScheme.onSurface
            )
        )

        Spacer(modifier = Modifier.height(14.dp))

        SignUpFieldLabel(text = stringResource(R.string.label_university_email))
        Spacer(modifier = Modifier.height(6.dp))
        OutlinedTextField(
            value = uiState.universityEmail,
            onValueChange = onUniversityEmailChange,
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            placeholder = {
                Text(
                    text = stringResource(R.string.hint_university_email),
                    style = MaterialTheme.typography.bodyMedium,
                    color = colorScheme.onSurfaceVariant
                )
            },
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = colorScheme.surface,
                unfocusedContainerColor = colorScheme.surface,
                focusedBorderColor = colorScheme.primary,
                unfocusedBorderColor = colorScheme.outlineVariant,
                focusedTextColor = colorScheme.onSurface,
                unfocusedTextColor = colorScheme.onSurface
            )
        )

        Spacer(modifier = Modifier.height(14.dp))

        SignUpFieldLabel(text = stringResource(R.string.label_major))
        Spacer(modifier = Modifier.height(6.dp))
        Box(modifier = Modifier.fillMaxWidth()) {
            OutlinedTextField(
                value = uiState.selectedMajor,
                onValueChange = {},
                modifier = Modifier.fillMaxWidth(),
                enabled = false,
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                trailingIcon = {
                    Icon(
                        imageVector = Icons.Default.ArrowDropDown,
                        contentDescription = stringResource(R.string.cd_select_major),
                        tint = colorScheme.onSurfaceVariant
                    )
                },
                colors = OutlinedTextFieldDefaults.colors(
                    disabledContainerColor = colorScheme.surface,
                    disabledBorderColor = colorScheme.outlineVariant,
                    disabledTextColor = colorScheme.onSurface
                )
            )

            Box(
                modifier = Modifier
                    .matchParentSize()
                    .clickable { majorMenuExpanded = true }
            )

            DropdownMenu(
                expanded = majorMenuExpanded,
                onDismissRequest = { majorMenuExpanded = false },
                modifier = Modifier.background(colorScheme.surface)
            ) {
                uiState.majors.forEach { majorOption ->
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = majorOption,
                                style = MaterialTheme.typography.bodyMedium,
                                color = colorScheme.onSurface
                            )
                        },
                        onClick = {
                            onMajorSelected(majorOption)
                            majorMenuExpanded = false
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        SignUpFieldLabel(text = stringResource(R.string.label_password))
        Spacer(modifier = Modifier.height(6.dp))
        OutlinedTextField(
            value = uiState.password,
            onValueChange = onPasswordChange,
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            visualTransformation = PasswordVisualTransformation(),
            placeholder = {
                Text(
                    text = stringResource(R.string.hint_password),
                    style = MaterialTheme.typography.bodyMedium,
                    color = colorScheme.onSurfaceVariant
                )
            },
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = colorScheme.surface,
                unfocusedContainerColor = colorScheme.surface,
                focusedBorderColor = colorScheme.primary,
                unfocusedBorderColor = colorScheme.outlineVariant,
                focusedTextColor = colorScheme.onSurface,
                unfocusedTextColor = colorScheme.onSurface
            )
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = stringResource(R.string.password_requirements),
            style = MaterialTheme.typography.bodySmall,
            color = colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(14.dp))

        SignUpFieldLabel(text = stringResource(R.string.label_confirm_password))
        Spacer(modifier = Modifier.height(6.dp))
        OutlinedTextField(
            value = uiState.confirmPassword,
            onValueChange = onConfirmPasswordChange,
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            visualTransformation = PasswordVisualTransformation(),
            placeholder = {
                Text(
                    text = stringResource(R.string.hint_confirm_password),
                    style = MaterialTheme.typography.bodyMedium,
                    color = colorScheme.onSurfaceVariant
                )
            },
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = colorScheme.surface,
                unfocusedContainerColor = colorScheme.surface,
                focusedBorderColor = colorScheme.primary,
                unfocusedBorderColor = colorScheme.outlineVariant,
                focusedTextColor = colorScheme.onSurface,
                unfocusedTextColor = colorScheme.onSurface
            )
        )

        if (uiState.errorMessageResId != null) {
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = stringResource(uiState.errorMessageResId),
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Medium,
                color = colorScheme.error
            )
        }

        Spacer(modifier = Modifier.height(22.dp))

        Button(
            onClick = onCreateAccountClick,
            enabled = !uiState.isLoading,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = colorScheme.primary,
                contentColor = colorScheme.onPrimary
            ),
            contentPadding = PaddingValues(horizontal = 16.dp)
        ) {
            if (uiState.isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(22.dp),
                    color = colorScheme.onPrimary,
                    strokeWidth = 2.dp
                )
            } else {
                Text(
                    text = stringResource(R.string.btn_create_account),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            horizontalArrangement = Arrangement.Start,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.already_have_account_prefix) + " ",
                style = MaterialTheme.typography.bodyMedium,
                color = colorScheme.primary
            )
            Text(
                text = stringResource(R.string.action_log_in),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                color = colorScheme.primary,
                modifier = Modifier.clickable(onClick = onLoginClick)
            )
        }
    }
}

@Composable
private fun SignUpFieldLabel(
    text: String,
    modifier: Modifier = Modifier
) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyMedium,
        fontWeight = FontWeight.Medium,
        color = MaterialTheme.colorScheme.onBackground,
        modifier = modifier
    )
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun SignUpScreenPreview() {
    MahartiTheme {
        SignUpContent(
            uiState = SignUpUiState(
                majors = listOf(
                    "Computer Science",
                    "Information Technology",
                    "Software Engineering",
                    "Cybersecurity"
                ),
                selectedMajor = "Computer Science"
            ),
            onBackClick = {},
            onFullNameChange = {},
            onUniversityEmailChange = {},
            onMajorSelected = {},
            onPasswordChange = {},
            onConfirmPasswordChange = {},
            onCreateAccountClick = {},
            onLoginClick = {}
        )
    }
}
