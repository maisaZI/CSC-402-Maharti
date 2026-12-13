package com.example.maharti.ui.screens

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.maharti.data.repository.MahartiRepository
import com.example.maharti.viewmodel.ExchangeRequestReceiverViewModel

@Composable
fun ExchangeRequestReceiverRoute(
    repository: MahartiRepository,
    userId: Long,
    onBackClick: () -> Unit,
    onAcceptExchangeClick: () -> Unit,
    onBottomNavClick: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ExchangeRequestReceiverViewModel = viewModel(
        key = "exchange-requests-$userId",
        factory = ExchangeRequestReceiverViewModel.Factory(repository, userId)
    )
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    ExchangeRequestReceiverScreen(
        uiState = uiState,
        onBackClick = onBackClick,
        onAccept = { request ->
            viewModel.acceptRequest(request.requestId, onAcceptExchangeClick)
        },
        onDeclinePrompt = { request ->
            viewModel.promptDecline(request)
        },
        onDismissDecline = viewModel::dismissDecline,
        onConfirmDecline = viewModel::confirmDecline,
        onBottomNavClick = onBottomNavClick,
        modifier = modifier
    )
}
