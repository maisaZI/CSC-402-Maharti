package com.example.maharti.ui.screens

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.maharti.navigation.MahartiExchangeFlow
import com.example.maharti.viewmodel.ExchangeViewModel

/**
 * Owns the state of the Exchange Skills and Session Scheduling screens.
 * The screens below it only draw the state and send events back up.
 */
@Composable
fun ExchangeFlowRoute(
    currentUserId: Long,
    partnerId: Long,
    partnerName: String,
    wantedSkills: List<String>,
    offeredSkills: List<String>,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ExchangeViewModel = viewModel(
        key = "exchange-$currentUserId-$partnerId",
        factory = ExchangeViewModel.factory(LocalContext.current.applicationContext, currentUserId, partnerId)
    )
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    MahartiExchangeFlow(
        status = state.status,
        request = state.request,
        partnerName = partnerName,
        wantedSkills = wantedSkills,
        offeredSkills = offeredSkills,
        availableDates = state.availableDates,
        availableTimes = state.availableTimes,
        onSend = viewModel::onSendRequest,
        onConfirm = viewModel::onConfirmSession,
        onReset = viewModel::onReset,
        onBack = onBack,
        modifier = modifier
    )
}
