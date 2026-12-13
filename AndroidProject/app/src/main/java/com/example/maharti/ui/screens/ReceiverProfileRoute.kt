package com.example.maharti.ui.screens

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.maharti.data.repository.MahartiRepository
import com.example.maharti.viewmodel.ReceiverProfileViewModel

@Composable
fun ReceiverProfileRoute(
    repository: MahartiRepository,
    studentId: Long,
    onBackClick: () -> Unit,
    onRequestExchange: () -> Unit,
    onSeeAllReviews: () -> Unit = {},
    modifier: Modifier = Modifier,
    viewModel: ReceiverProfileViewModel = viewModel(
        key = "receiver-profile-$studentId",
        factory = ReceiverProfileViewModel.Factory(repository, studentId)
    )
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    ReceiverProfileScreen(
        uiState = uiState,
        onRetry = viewModel::retry,
        onBackClick = onBackClick,
        onRequestExchange = onRequestExchange,
        onSeeAllReviews = onSeeAllReviews,
        modifier = modifier
    )
}
