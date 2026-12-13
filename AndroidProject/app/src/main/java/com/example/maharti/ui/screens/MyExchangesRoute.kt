package com.example.maharti.ui.screens

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.maharti.data.repository.MahartiRepository
import com.example.maharti.viewmodel.MyExchangesViewModel

@Composable
fun MyExchangesRoute(
    repository: MahartiRepository,
    userId: Long,
    onExploreSkills: () -> Unit,
    onExchangeClick: (ExchangeListItem) -> Unit,
    onEmailPartner: (ExchangeListItem) -> Unit = {},
    modifier: Modifier = Modifier,
    viewModel: MyExchangesViewModel = viewModel(
        key = "my-exchanges-$userId",
        factory = MyExchangesViewModel.Factory(repository, userId)
    )
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    MyExchangesScreen(
        exchanges = uiState.exchanges.map { item ->
            ExchangeListItem(
                studentName = item.partnerName,
                wantedSkill = item.wantedSkill,
                offeredSkill = item.offeredSkill,
                description = item.description,
                status = item.status,
                requestId = item.requestId,
                partnerEmail = item.partnerEmail,
                proposedSlots = item.proposedSlots,
                contactPreference = item.contactPreference,
                scheduledDate = item.scheduledDate,
                scheduledTime = item.scheduledTime,
                alternateScheduleComment = item.alternateScheduleComment,
                alreadyReviewed = item.alreadyReviewed
            )
        },
        isLoading = uiState.isLoading,
        onExploreSkills = onExploreSkills,
        onExchangeClick = onExchangeClick,
        onMarkCompleted = viewModel::markCompleted,
        onEmailPartner = onEmailPartner,
        onReschedule = viewModel::reschedule,
        modifier = modifier
    )
}
