package com.example.maharti.ui.screens

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.maharti.data.repository.MahartiRepository
import com.example.maharti.viewmodel.SenderProfileViewModel

@Composable
fun SenderProfileRoute(
    repository: MahartiRepository,
    userId: Long,
    onEditProfile: () -> Unit,
    onLogOut: () -> Unit,
    onSeeAllReviews: () -> Unit = {},
    modifier: Modifier = Modifier,
    viewModel: SenderProfileViewModel = viewModel(
        key = "sender-profile-$userId",
        factory = SenderProfileViewModel.Factory(repository, userId)
    )
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    SenderProfileScreen(
        uiState = uiState,
        onRetry = viewModel::retry,
        onEditProfile = onEditProfile,
        onLogOut = onLogOut,
        onSeeAllReviews = onSeeAllReviews,
        modifier = modifier
    )
}
