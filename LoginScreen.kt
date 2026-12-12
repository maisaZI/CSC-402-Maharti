package edu.iau.cshj.csc402.demo.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import edu.iau.cshj.csc402.demo.theme.*
import edu.iau.cshj.csc402.demo.viewmodel.AuthViewModel

@Composable
fun LoginScreen(
    viewModel: AuthViewModel,
    onSignUpClick: () -> Unit = {},
    onLoginSuccess: () -> Unit = {},
    onForgotPasswordClick: () -> Unit = {}
) {

    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }

    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(uiState.isLoggedIn) {
        if (uiState.isLoggedIn) {
            onLoginSuccess()
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(Cream)
    ) {

        val isLandscape = maxWidth > maxHeight

        Column(
            modifier = Modifier
                .widthIn(max = 430.dp)
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .verticalScroll(rememberScrollState())
                .padding(
                    horizontal = if (isLandscape) 48.dp else 28.dp,
                    vertical = if (isLandscape) 12.dp else 32.dp
                ),

            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Text(
                text = "Maharti",
                color = Purple,
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "Share Skills. Grow Together.",
                color = Gray
            )

            Spacer(modifier = Modifier.height(28.dp))

            Text(
                text = "Welcome Back!",
                color = DarkText,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "Login to continue your journey",
                color = Gray
            )

            Spacer(modifier = Modifier.height(28.dp))

            // Email
            Text(
                text = "University Email",
                color = DarkText,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = email,
                onValueChange = {
                    email = it
                    viewModel.clearEmailError()
                    if (uiState.message.isNotBlank()) viewModel.resetMessage()
                },
                isError = uiState.isEmailError,
                modifier = Modifier.fillMaxWidth(),
                placeholder = {
                    Text("Enter your university email")
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Email
                ),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Purple,
                    unfocusedBorderColor = LightPurple,
                    errorBorderColor = Red,
                    errorCursorColor = Red
                )
            )

            Spacer(modifier = Modifier.height(18.dp))

            // Password
            Text(
                text = "Password",
                color = DarkText,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = password,
                onValueChange = {
                    password = it
                    viewModel.clearPasswordError()
                    if (uiState.message.isNotBlank()) viewModel.resetMessage()
                },
                isError = uiState.isPasswordError,
                modifier = Modifier.fillMaxWidth(),
                placeholder = {
                    Text("Enter your password")
                },
                singleLine = true,
                visualTransformation =
                    if (passwordVisible)
                        VisualTransformation.None
                    else
                        PasswordVisualTransformation(),

                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password
                ),

                trailingIcon = {
                    TextButton(
                        onClick = {
                            passwordVisible = !passwordVisible
                        }
                    ) {
                        Text(
                            text = if (passwordVisible) "Hide" else "Show",
                            color = Purple
                        )
                    }
                },

                shape = RoundedCornerShape(12.dp),

                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Purple,
                    unfocusedBorderColor = LightPurple,
                    errorBorderColor = Red,
                    errorCursorColor = Red
                )
            )

            TextButton(
                onClick = {
                    viewModel.resetMessage()
                    onForgotPasswordClick()
                },
                modifier = Modifier.align(Alignment.End)
            ) {
                Text(
                    text = "Forgot Password?",
                    color = Purple
                )
            }

            // Error / Status message
            if (uiState.message.isNotBlank()) {

                Text(
                    text = uiState.message,
                    color = if (uiState.isLoggedIn)
                        Purple
                    else
                        MaterialTheme.colorScheme.error
                )
            }

            // Sign Up
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {

                Text(
                    text = "Don't have an account?",
                    color = Gray
                )

                TextButton(
                    onClick = {
                        viewModel.resetMessage()
                        onSignUpClick()
                    }
                ) {
                    Text(
                        text = "Sign Up",
                        color = Purple,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Login Button
            Button(
                onClick = {
                    viewModel.login(email, password)
                },

                enabled = !uiState.isLoading,

                modifier = Modifier
                    .fillMaxWidth()
                    .height(55.dp),

                shape = RoundedCornerShape(12.dp),

                colors = ButtonDefaults.buttonColors(
                    containerColor = Purple,
                    contentColor = White
                )
            ) {

                if (uiState.isLoading) {

                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = White
                    )

                } else {

                    Text(
                        text = "Login",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
