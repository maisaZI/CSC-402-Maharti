package com.example.maharti.ui.screens

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.maharti.data.repository.MahartiRepository
import com.example.maharti.viewmodel.ReviewExchangeViewModel

@Composable
fun ReviewExchangeRoute(
    repository: MahartiRepository,
    requestId: Long,
    reviewerId: Long,
    onBackClick: () -> Unit,
    viewModel: ReviewExchangeViewModel = viewModel(
        key = "review-$requestId-$reviewerId",
        factory = ReviewExchangeViewModel.Factory(repository, requestId, reviewerId)
    )
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    ReviewExchangeScreen(
        snapshot = state.snapshot,
        isLoading = state.isLoading,
        isSubmitting = state.isSubmitting,
        errorMessage = state.errorMessage,
        onBackClick = onBackClick,
        onReviewSubmitted = viewModel::submit
    )
}
