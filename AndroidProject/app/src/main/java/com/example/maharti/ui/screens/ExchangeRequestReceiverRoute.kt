package com.example.maharti.ui.screens

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.maharti.data.repository.MahartiRepository
import com.example.maharti.viewmodel.ExchangeRequestReceiverViewModel
import com.example.maharti.data.ExchangeTimeOption
import com.example.maharti.data.local.PendingRequestRow
import com.example.maharti.ui.components.ExchangePolicyDialog

private data class PendingAcceptance(
    val request: PendingRequestRow,
    val slot: ExchangeTimeOption?,
    val comment: String,
    val contactPreference: String
)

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
    var pendingAcceptance by remember { mutableStateOf<PendingAcceptance?>(null) }

    ExchangeRequestReceiverScreen(
        uiState = uiState,
        onBackClick = onBackClick,
        onAccept = { request, slot, comment, contactPreference ->
            pendingAcceptance = PendingAcceptance(request, slot, comment, contactPreference)
        },
        onDeclinePrompt = { request ->
            viewModel.promptDecline(request)
        },
        onDismissDecline = viewModel::dismissDecline,
        onConfirmDecline = viewModel::confirmDecline,
        onBottomNavClick = onBottomNavClick,
        modifier = modifier
    )

    ExchangePolicyDialog(
        visible = pendingAcceptance != null,
        isSender = false,
        onDismiss = { pendingAcceptance = null },
        onConfirmAgreement = {
            pendingAcceptance?.let { accepted ->
                pendingAcceptance = null
                viewModel.acceptRequest(
                    requestId = accepted.request.requestId,
                    agreedSlot = accepted.slot,
                    alternateScheduleComment = accepted.comment,
                    receiverContactPreference = accepted.contactPreference,
                    onAccepted = onAcceptExchangeClick
                )
            }
        }
    )
}
