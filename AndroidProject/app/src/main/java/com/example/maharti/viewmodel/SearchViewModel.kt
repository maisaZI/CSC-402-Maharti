package com.example.maharti.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.maharti.data.local.SkillType
import com.example.maharti.data.repository.MahartiRepository
import com.example.maharti.data.repository.SearchStudent
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update

data class SearchUiState(
    val query: String = "",
    val category: String = "All",
    val matchesOnly: Boolean = false,
    val rating: String = "Any",
    val sort: String = "Best match",
    val categories: List<String> = emptyList(),
    val results: List<SearchStudent> = emptyList(),
    val loading: Boolean = true
)

class SearchViewModel(repository: MahartiRepository, userId: Long) : ViewModel() {
    private val _uiState = MutableStateFlow(SearchUiState())
    val uiState: StateFlow<SearchUiState> = combine(
        _uiState, repository.observeSearch(userId)
    ) { state, snapshot ->
        val categoryId = snapshot.categories.firstOrNull { it.name == state.category }?.id
        val minimumRating = state.rating.removeSuffix("+").toDoubleOrNull()
        val query = state.query.trim()
        val results = snapshot.students.mapNotNull { student ->
            val matches = student.skills.count {
                it.type == SkillType.LEARN && it.skillId in snapshot.offeredSkillIds
            }
            val relevantSkills = student.skills.filter {
                categoryId == null || it.categoryId == categoryId
            }
            val matchesQuery = query.isEmpty() ||
                relevantSkills.any { it.name.contains(query, ignoreCase = true) } ||
                student.name.contains(query, ignoreCase = true)
            if (!matchesQuery || (categoryId != null && relevantSkills.isEmpty()) ||
                (state.matchesOnly && matches == 0) ||
                (minimumRating != null && (student.rating ?: 0.0) < minimumRating)
            ) return@mapNotNull null
            student.copy(skills = relevantSkills) to matches
        }
        val byRating = compareByDescending<Pair<SearchStudent, Int>> { it.first.rating }
        val order = if (state.sort == "Highest rated") byRating
            else compareByDescending<Pair<SearchStudent, Int>> { it.second }.then(byRating)
        state.copy(
            categories = snapshot.categories.map { it.name },
            results = results.sortedWith(order.thenBy { it.first.name }).map { it.first },
            loading = false
        )
    }.stateIn(viewModelScope, SharingStarted.Eagerly, SearchUiState())

    fun onQueryChanged(newQuery: String) {
        _uiState.update { it.copy(query = newQuery) }
    }

    fun onCategoryChanged(newCategory: String) {
        _uiState.update { it.copy(category = newCategory) }
    }

    fun onToggleMatchesOnly() {
        _uiState.update { it.copy(matchesOnly = !it.matchesOnly) }
    }

    fun updateFilters(category: String, matchesOnly: Boolean, rating: String, sort: String) {
        _uiState.update {
            it.copy(
                category = category,
                matchesOnly = matchesOnly,
                rating = rating,
                sort = sort
            )
        }
    }

    fun clearFilters() {
        _uiState.update {
            it.copy(
                query = "",
                category = "All",
                matchesOnly = false,
                rating = "Any",
                sort = "Best match"
            )
        }
    }
}
