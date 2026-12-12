package com.example.maharti.viewmodel

import androidx.lifecycle.ViewModel
import com.example.maharti.data.repository.SearchSnapshot
import com.example.maharti.data.repository.SearchStudent
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class SearchUiState(
    val query: String = "",
    val category: String = "All",
    val matchesOnly: Boolean = false,
    val rating: String = "Any",
    val sort: String = "Best match"
)

class SearchViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(SearchUiState())
    val uiState: StateFlow<SearchUiState> = _uiState.asStateFlow()

    fun results(snapshot: SearchSnapshot, state: SearchUiState): List<SearchStudent> {
        val query = state.query.trim()
        val minimumRating = state.rating.removeSuffix("+").toDoubleOrNull()
        val byRating = compareByDescending<SearchStudent> { it.rating ?: 0.0 }
        val order = if (state.sort == "Highest rated") {
            byRating
        } else {
            compareByDescending<SearchStudent> { it.matchCount }.then(byRating)
        }

        return snapshot.students.filter { student ->
            student.taughtSkills.any { skill ->
                (state.category == "All" || skill.categoryName == state.category) &&
                    (query.isEmpty() || skill.name.contains(query, ignoreCase = true) ||
                        student.name.contains(query, ignoreCase = true))
            } && (!state.matchesOnly || student.wantsOfferedSkill) &&
                (minimumRating == null || (student.rating ?: 0.0) >= minimumRating)
        }.sortedWith(order.thenBy { it.name.lowercase() })
    }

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