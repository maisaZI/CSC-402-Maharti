package com.example.maharti.ui.screens

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.maharti.data.repository.MahartiRepository
import com.example.maharti.viewmodel.BuildProfileViewModel

/** Connects BuildProfileViewModel state to the screen and navigates after a successful save. */
@Composable
fun BuildProfileRoute(
    repository: MahartiRepository,
    userId: Long,
    onBack: () -> Unit,
    onSaved: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: BuildProfileViewModel = viewModel(
        key = "build-profile-$userId",
        factory = BuildProfileViewModel.Factory(repository, userId)
    )
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(uiState.isSaved) {
        if (uiState.isSaved) onSaved()
    }

    BuildProfileScreen(
        uiState = uiState,
        onBack = onBack,
        onRetry = viewModel::retry,
        onCategorySelected = viewModel::onCategorySelected,
        onSkillToggled = viewModel::onSkillToggled,
        onAddSkillTextChanged = viewModel::onAddSkillTextChanged,
        onAddSkillTypeSelected = viewModel::onAddSkillTypeSelected,
        onAddSkill = viewModel::addSkill,
        onSave = viewModel::saveProfile,
        modifier = modifier
    )
}
