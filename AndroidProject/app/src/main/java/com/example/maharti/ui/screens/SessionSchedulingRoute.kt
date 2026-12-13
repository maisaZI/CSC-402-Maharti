package com.example.maharti.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.maharti.data.ExchangeRequest
import com.example.maharti.data.repository.MahartiRepository
import com.example.maharti.viewmodel.SessionSchedulingViewModel
import java.time.LocalDate

@Composable
fun SessionSchedulingRoute(
    repository: MahartiRepository,
    userId: Long,
    requestId: Long,
    onBack: () -> Unit,
    viewModel: SessionSchedulingViewModel = viewModel(key = "session-$userId-$requestId") {
        SessionSchedulingViewModel(repository, userId, requestId)
    }
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val dates = remember { (1L..5L).map { LocalDate.now().plusDays(it).toString() } }

    if (uiState.isLoading) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
    } else {
        SessionSchedulingScreen(
            request = ExchangeRequest(requestId.toString(), uiState.wantedSkill, uiState.offeredSkill),
            dates = dates,
            times = listOf("09:00", "11:00", "13:00", "15:00", "17:00"),
            confirmed = uiState.confirmed,
            confirming = uiState.confirming,
            bookingFailed = uiState.failed,
            onBack = onBack,
            onConfirm = viewModel::confirm,
            onAnother = onBack,
            partnerName = uiState.partnerName,
            doneLabel = "Back to My Exchanges"
        )
    }
}
