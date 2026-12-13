package com.example.maharti.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.maharti.data.repository.CategoryOption
import com.example.maharti.data.repository.MahartiRepository
import com.example.maharti.data.repository.RecommendedStudent
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

data class HomeUiState(
    val userName: String? = null,
    val categories: List<CategoryOption> = emptyList(),
    val teachSkills: List<String> = emptyList(),
    val learnSkills: List<String> = emptyList(),
    val recommendations: List<RecommendedStudent> = emptyList(),
    val isLoading: Boolean = true,
    val hasLoadError: Boolean = false
)

class HomeViewModel(
    private val repository: MahartiRepository,
    private val userId: Long
) : ViewModel() {
    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private var observationJob: Job? = null

    init {
        observeHome()
    }

    fun retry() {
        observeHome()
    }

    private fun observeHome() {
        observationJob?.cancel()
        observationJob = viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, hasLoadError = false)
            repository.observeHome(userId)
                .catch {
                    _uiState.value = _uiState.value.copy(isLoading = false, hasLoadError = true)
                }
                .collect { snapshot ->
                    _uiState.value = HomeUiState(
                        userName = snapshot.userName,
                        categories = snapshot.categories,
                        teachSkills = snapshot.teachSkills,
                        learnSkills = snapshot.learnSkills,
                        recommendations = snapshot.recommendations,
                        isLoading = false
                    )
                }
        }
    }

    class Factory(
        private val repository: MahartiRepository,
        private val userId: Long
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(HomeViewModel::class.java)) {
                return HomeViewModel(repository, userId) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}
