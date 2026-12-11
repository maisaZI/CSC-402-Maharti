package com.example.maharti.ui.viewmodel

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class SearchUiState(
    val query: String = "UI Design",
    val category: String = "All",
    val matchesOnly: Boolean = false,
    val rating: String = "Any",
    val sort: String = "Best match"
)

class SearchViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(SearchUiState())
    val uiState: StateFlow<SearchUiState> = _uiState.asStateFlow()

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