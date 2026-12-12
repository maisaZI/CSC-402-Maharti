package com.example.maharti.navigation

import androidx.compose.runtime.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.maharti.viewmodel.FiltersUiState
import com.example.maharti.viewmodel.FiltersViewModel
import com.example.maharti.viewmodel.ForgotPasswordViewModel
import com.example.maharti.viewmodel.SearchViewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.maharti.data.ExchangeRequest
import com.example.maharti.data.ExchangeStatus
import com.example.maharti.data.sampleExchanges
import com.example.maharti.data.repository.MahartiDemoAccount
import com.example.maharti.data.repository.MahartiRepository
import com.example.maharti.ui.screens.BuildProfileRoute
import com.example.maharti.ui.screens.ExchangeRequestReceiverScreen
import com.example.maharti.ui.screens.FiltersScreen
import com.example.maharti.ui.screens.ForgotPasswordScreen
import com.example.maharti.ui.screens.HomeRoute
import com.example.maharti.ui.screens.LoginScreen
import com.example.maharti.ui.screens.MyExchangesScreen
import com.example.maharti.ui.screens.NotificationsScreen
import com.example.maharti.ui.screens.ReceiverProfileScreen
import com.example.maharti.ui.screens.ReviewExchangeScreen
import com.example.maharti.ui.screens.SearchScreen
import com.example.maharti.ui.screens.SenderProfileScreen
import com.example.maharti.ui.screens.SignUpScreen

@Composable
fun MahartiNavGraph(
    navController: NavHostController,
    repository: MahartiRepository,
    // Replace the sample ID with the authenticated user's ID when login is connected to Room.
    currentUserId: Long = MahartiDemoAccount.USER_ID
) {

    val searchViewModel: SearchViewModel = viewModel(key = "search-$currentUserId") {
        SearchViewModel(repository, currentUserId)
    }
    val searchState by searchViewModel.uiState.collectAsStateWithLifecycle()

    var exchangeStatus by remember { mutableStateOf(ExchangeStatus.IDLE) }
    var exchangeRequest by remember { mutableStateOf<ExchangeRequest?>(null) }

    NavHost(navController = navController, startDestination = Routes.LOGIN) {

        composable(Routes.LOGIN) {
            LoginScreen(
                onLoginSuccess = {
                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                    }
                },
                onForgotPasswordClick = { navController.navigate(Routes.FORGOT_PASSWORD) },
                onSignUpClick = { navController.navigate(Routes.SIGN_UP) }
            )
        }

        composable(Routes.SIGN_UP) {
            SignUpScreen(
                onBackClick = { navController.popBackStack() },
                onCreateAccountClick = { _, _, _, _, _ ->
                    navController.navigate(Routes.BUILD_PROFILE) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                    }
                },
                onLoginClick = { navController.popBackStack(Routes.LOGIN, inclusive = false) }
            )
        }

        composable(Routes.FORGOT_PASSWORD) {
            val model: ForgotPasswordViewModel = viewModel { ForgotPasswordViewModel(repository) }
            val state by model.uiState.collectAsStateWithLifecycle()
            ForgotPasswordScreen(
                state = state,
                onEmailChanged = model::onEmailChanged,
                onRequestReset = model::requestReset,
                onBackToLogin = { navController.popBackStack() }
            )
        }

        composable(Routes.BUILD_PROFILE) {
            BuildProfileRoute(
                repository = repository,
                userId = currentUserId,
                onBack = {
                    if (!navController.popBackStack()) navController.navigate(Routes.HOME)
                },
                onSaved = {
                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.BUILD_PROFILE) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(Routes.HOME) {
            HomeRoute(
                repository = repository,
                userId = currentUserId,
                onNavigateToSearch = { navController.navigateToTab(Routes.SEARCH) },
                onNotificationsClick = { navController.navigate(Routes.NOTIFICATIONS) },
                onEditSkillsClick = { navController.navigate(Routes.BUILD_PROFILE) },
                onStudentClick = { studentId ->
                    navController.navigate(Routes.receiverProfile(studentId.toString()))
                }
            )
        }

        composable(Routes.SEARCH) {
            SearchScreen(
                state = searchState,
                onQueryChanged = searchViewModel::onQueryChanged,
                onCategoryChanged = searchViewModel::onCategoryChanged,
                onToggleMatchesOnly = searchViewModel::onToggleMatchesOnly,
                onClearFilters = searchViewModel::clearFilters,
                onOpenFilters = { navController.navigate(Routes.FILTERS) },
                onOpenStudent = { studentId -> navController.navigate(Routes.receiverProfile(studentId)) }
            )
        }

        composable(Routes.FILTERS) {
            val model: FiltersViewModel = viewModel {
                FiltersViewModel(
                    FiltersUiState(searchState.category, searchState.matchesOnly, searchState.rating, searchState.sort)
                )
            }
            val state by model.uiState.collectAsStateWithLifecycle()
            FiltersScreen(
                state = state,
                categories = searchState.categories,
                onCategoryChanged = model::setCategory,
                onMatchesOnlyChanged = model::setMatchesOnly,
                onRatingChanged = model::setRating,
                onSortChanged = model::setSort,
                onReset = model::resetFilters,
                onBack = { navController.popBackStack() },
                onApply = { category, matchesOnly, rating, sort ->
                    searchViewModel.updateFilters(category, matchesOnly, rating, sort)
                    navController.popBackStack()
                }
            )
        }

        composable(
            route = Routes.RECEIVER_PROFILE,
            arguments = listOf(navArgument("studentId") { type = NavType.StringType })
        ) {
            ReceiverProfileScreen(
                onBackClick = { navController.popBackStack() },
                onRequestExchange = { navController.navigate(Routes.EXCHANGE) }
            )
        }

        composable(Routes.EXCHANGE) {
            MahartiExchangeFlow(
                status = exchangeStatus,
                request = exchangeRequest,
                wantedSkills = listOf("Logo Design", "Python", "Public Speaking"),
                offeredSkills = listOf("PowerPoint", "Excel", "Photography"),
                availableDates = listOf("October 4, 2026", "October 5, 2026", "October 6, 2026"),
                availableTimes = listOf("4:00 PM", "5:30 PM", "7:00 PM"),
                onSend = { wanted, offered ->
                    exchangeRequest = ExchangeRequest(id = "request-1", wanted = wanted, offered = offered)
                    exchangeStatus = ExchangeStatus.PENDING
                },
                onConfirm = { _, _, onResult -> onResult(true) },
                onReset = {
                    exchangeRequest = null
                    exchangeStatus = ExchangeStatus.IDLE
                },
                onBack = { navController.popBackStack() }
            )
        }

        composable(Routes.EXCHANGE_REQUEST) {
            ExchangeRequestReceiverScreen(
                onBackClick = { navController.popBackStack() },
                onAcceptExchangeClick = {
                    if (exchangeRequest == null) {
                        exchangeRequest = ExchangeRequest(id = "request-1", wanted = "Logo Design", offered = "PowerPoint")
                    }
                    exchangeStatus = ExchangeStatus.ACCEPTED
                    navController.navigate(Routes.EXCHANGE)
                },
                onConfirmDeclineClick = { navController.popBackStack() },
                onBottomNavClick = { tabName ->
                    navController.navigateToTab(Routes.tabToRoute(tabName.replaceFirstChar { it.uppercase() }))
                }
            )
        }

        composable(Routes.MY_EXCHANGES) {
            MyExchangesScreen(
                exchanges = sampleExchanges,
                onExploreSkills = { navController.navigateToTab(Routes.SEARCH) },
                onExchangeClick = { item -> navController.navigate(Routes.review(sampleExchanges.indexOf(item).toString())) }
            )
        }

        composable(Routes.MY_PROFILE) {
            SenderProfileScreen(
                onEditProfile = { navController.navigate(Routes.BUILD_PROFILE) }
            )
        }

        composable(Routes.NOTIFICATIONS) {
            NotificationsScreen(
                onBackClick = { navController.popBackStack() },
                onExchangeRequestClick = { navController.navigate(Routes.EXCHANGE_REQUEST) },
                onReviewClick = { navController.navigate(Routes.review("2")) }
            )
        }

        composable(
            route = Routes.REVIEW,
            arguments = listOf(navArgument("exchangeId") { type = NavType.StringType })
        ) {
            ReviewExchangeScreen(
                onBackClick = { navController.popBackStack() },
                onReviewSubmitted = { navController.popBackStack() }
            )
        }
    }
}
