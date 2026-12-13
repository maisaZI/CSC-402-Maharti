package com.example.maharti.ui.screens

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.maharti.data.repository.MahartiRepository
import com.example.maharti.viewmodel.HomeViewModel

/** Connects HomeViewModel state and navigation events to the stateless HomeScreen. */
@Composable
fun HomeRoute(
    repository: MahartiRepository,
    userId: Long,
    onNavigateToSearch: () -> Unit,
    onNotificationsClick: () -> Unit,
    onEditSkillsClick: () -> Unit,
    onStudentClick: (Long) -> Unit,
    pendingRequestCount: Int = 0,
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = viewModel(
        key = "home-$userId",
        factory = HomeViewModel.Factory(repository, userId)
    )
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    HomeScreen(
        uiState = uiState,
        onRetry = viewModel::retry,
        onNavigateToSearch = onNavigateToSearch,
        onNotificationsClick = onNotificationsClick,
        onEditSkillsClick = onEditSkillsClick,
        onStudentClick = onStudentClick,
        pendingRequestCount = pendingRequestCount,
        modifier = modifier
    )
}
