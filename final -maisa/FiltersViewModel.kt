package com.example.maharti.ui.viewmodel

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class FiltersUiState(
    val category: String = "Design",
    val matchesOnly: Boolean = true,
    val rating: String = "4.0+",
    val sort: String = "Best match"
)

class FiltersViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(FiltersUiState())
    val uiState: StateFlow<FiltersUiState> = _uiState.asStateFlow()

    fun setCategory(category: String) {
        _uiState.update { it.copy(category = category) }
    }

    fun setMatchesOnly(matchesOnly: Boolean) {
        _uiState.update { it.copy(matchesOnly = matchesOnly) }
    }

    fun setRating(rating: String) {
        _uiState.update { it.copy(rating = rating) }
    }

    fun setSort(sort: String) {
        _uiState.update { it.copy(sort = sort) }
    }

    fun resetFilters() {
        _uiState.value = FiltersUiState(category = "All", matchesOnly = false, rating = "Any", sort = "Best match")
    }

    fun loadInitial(category: String, matchesOnly: Boolean, rating: String, sort: String) {
        _uiState.value = FiltersUiState(
            category = if (category.isBlank()) "All" else category,
            matchesOnly = matchesOnly,
            rating = rating,
            sort = sort
        )
    }
}