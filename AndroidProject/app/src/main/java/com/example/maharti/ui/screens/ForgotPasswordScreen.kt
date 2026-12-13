package com.example.maharti.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.maharti.ui.theme.*
import com.example.maharti.viewmodel.ForgotPasswordUiState

import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType

@Composable
fun ForgotPasswordScreen(
    state: ForgotPasswordUiState,
    onEmailChanged: (String) -> Unit,
    onRequestReset: () -> Unit,
    onBackToLogin: () -> Unit
) {
    Column(Modifier.fillMaxSize().background(Cream).padding(horizontal = 28.dp)) {
        Spacer(Modifier.height(24.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Surface(onClick = onBackToLogin, shape = RoundedCornerShape(13.dp), color = LightPurple) {
                Box(Modifier.size(46.dp), contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Purple)
                }
            }
            Spacer(Modifier.width(25.dp))
            Text("Maharti", color = Purple, fontSize = 23.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(22.dp))
        Text("Forgot your password?", color = DarkText, fontSize = 28.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(14.dp))
        Text("Enter your university email to request a password reset.", color = Gray, fontSize = 14.sp, lineHeight = 20.sp)
        Spacer(Modifier.height(18.dp))
        Text("University Email", color = DarkText, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
        Spacer(Modifier.height(5.dp))
        OutlinedTextField(
            value = state.email,
            enabled = !state.submitting,
            onValueChange = onEmailChanged,
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            placeholder = { Text("student@iau.edu.sa") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            isError = state.attempted && !state.isValid,
            shape = RoundedCornerShape(15.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White,
                focusedBorderColor = Purple,
                unfocusedBorderColor = LightPurple
            )
        )
        if (state.attempted && !state.isValid) {
            Text("Enter a valid @iau.edu.sa university email.", color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
        }
        Spacer(Modifier.height(16.dp))
        Button(
            onClick = onRequestReset,
            enabled = !state.submitting && !state.requested,
            modifier = Modifier.fillMaxWidth().height(53.dp),
            shape = RoundedCornerShape(15.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Purple)
        ) {
            Text("Request Password Reset", fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(18.dp))
        if (state.requested) {
            Text("If an account exists, the request was recorded on this device. Email delivery requires a connected service.", color = Purple)
        }
        if (state.failed) {
            Text("Could not save the request. Please try again.", color = MaterialTheme.colorScheme.error)
        }
    }
}
