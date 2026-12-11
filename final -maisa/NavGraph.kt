package com.example.maharti.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.maharti.ui.screens.FiltersScreen
import com.example.maharti.ui.screens.ForgotPasswordScreen
import com.example.maharti.ui.screens.LoginHubScreen
import com.example.maharti.ui.screens.SearchScreen
import com.example.maharti.ui.viewmodel.FiltersViewModel
import com.example.maharti.ui.viewmodel.ForgotPasswordViewModel
import com.example.maharti.ui.viewmodel.SearchViewModel

@Composable
fun MahartiNavGraph() {
    val navController = rememberNavController()
    val searchViewModel: SearchViewModel = viewModel()
    val filtersViewModel: FiltersViewModel = viewModel()
    val forgotPasswordViewModel: ForgotPasswordViewModel = viewModel()

    NavHost(navController = navController, startDestination = ScreenRoute.Login.route) {
        composable(ScreenRoute.Login.route) {
            LoginHubScreen(
                onNavigateToSearch = { navController.navigate(ScreenRoute.Search.route) },
                onNavigateToForgotPassword = { navController.navigate(ScreenRoute.ForgotPassword.route) }
            )
        }
        composable(ScreenRoute.Search.route) {
            val searchState by searchViewModel.uiState.collectAsState()
            SearchScreen(
                state = searchState,
                onQueryChanged = { searchViewModel.onQueryChanged(it) },
                onCategoryChanged = { searchViewModel.onCategoryChanged(it) },
                onToggleMatchesOnly = { searchViewModel.onToggleMatchesOnly() },
                onOpenFilters = {
                    filtersViewModel.loadInitial(
                        category = searchState.category,
                        matchesOnly = searchState.matchesOnly,
                        rating = searchState.rating,
                        sort = searchState.sort
                    )
                    navController.navigate(ScreenRoute.Filters.route)
                },
                onOpenStudent = { studentId ->
                    // Student profile handling if needed
                },
                onClearFilters = {
                    searchViewModel.clearFilters()
                }
            )
        }
        composable(ScreenRoute.Filters.route) {
            val filtersState by filtersViewModel.uiState.collectAsState()
            FiltersScreen(
                state = filtersState,
                onCategoryChanged = { filtersViewModel.setCategory(it) },
                onMatchesOnlyChanged = { filtersViewModel.setMatchesOnly(it) },
                onRatingChanged = { filtersViewModel.setRating(it) },
                onSortChanged = { filtersViewModel.setSort(it) },
                onReset = { filtersViewModel.resetFilters() },
                onBack = { navController.popBackStack() },
                onApply = { category, matchesOnly, rating, sort ->
                    searchViewModel.updateFilters(category, matchesOnly, rating, sort)
                    navController.popBackStack()
                }
            )
        }
        composable(ScreenRoute.ForgotPassword.route) {
            val forgotState by forgotPasswordViewModel.uiState.collectAsState()
            ForgotPasswordScreen(
                state = forgotState,
                onEmailChanged = { forgotPasswordViewModel.onEmailChanged(it) },
                onRequestReset = { forgotPasswordViewModel.requestReset() },
                onBackToLogin = { navController.popBackStack() }
            )
        }
    }
}