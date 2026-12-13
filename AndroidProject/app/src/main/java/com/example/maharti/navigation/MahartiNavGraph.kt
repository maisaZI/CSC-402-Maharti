package com.example.maharti.navigation

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.launch
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import com.example.maharti.ui.screens.ExchangeRequestReceiverRoute
import com.example.maharti.ui.screens.FiltersScreen
import com.example.maharti.ui.screens.ForgotPasswordScreen
import com.example.maharti.ui.screens.HomeRoute
import com.example.maharti.ui.screens.LoginScreen
import com.example.maharti.ui.screens.MyExchangesRoute
import com.example.maharti.ui.screens.NotificationsScreen
import com.example.maharti.ui.screens.NotificationItem
import com.example.maharti.ui.screens.NotificationType
import com.example.maharti.ui.screens.ReceiverProfileRoute
import com.example.maharti.ui.screens.ReviewExchangeRoute
import com.example.maharti.ui.screens.ReviewsRoute
import com.example.maharti.ui.screens.SearchScreen
import com.example.maharti.ui.screens.SenderProfileRoute
import com.example.maharti.ui.screens.SessionSchedulingRoute
import com.example.maharti.ui.screens.SignUpScreen

@Composable
fun MahartiNavGraph(
    navController: NavHostController,
    repository: MahartiRepository,
    currentUserId: Long = MahartiDemoAccount.USER_ID
) {
    var currentUserId by rememberSaveable { mutableStateOf(currentUserId) }
    val coroutineScope = rememberCoroutineScope()

    val searchViewModel: SearchViewModel = viewModel(key = "search-$currentUserId") {
        SearchViewModel(repository, currentUserId)
    }
    val searchState by searchViewModel.uiState.collectAsStateWithLifecycle()
    val incomingRequestsFlow = remember(repository, currentUserId) {
        repository.observePendingRequests(currentUserId)
    }
    val incomingRequests by incomingRequestsFlow
        .collectAsStateWithLifecycle(initialValue = emptyList())

    var exchangeStatus by remember { mutableStateOf(ExchangeStatus.IDLE) }
    var exchangeRequest by remember { mutableStateOf<ExchangeRequest?>(null) }
    var exchangeReceiverId by rememberSaveable { mutableStateOf<Long?>(null) }

    NavHost(navController = navController, startDestination = Routes.LOGIN) {

        composable(Routes.LOGIN) {
            LoginScreen(
                repository = repository,
                onLoginSuccess = { userId ->
                    currentUserId = userId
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
                onCreateAccountClick = { fullName, email, major, _, _ ->
                    coroutineScope.launch {
                        val userId = repository.registerUser(fullName, email, major)
                        currentUserId = userId
                        navController.navigate(Routes.BUILD_PROFILE) {
                            popUpTo(Routes.LOGIN) { inclusive = true }
                        }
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
                pendingRequestCount = incomingRequests.size,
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
        ) { backStackEntry ->
            val studentId = requireNotNull(
                backStackEntry.arguments?.getString("studentId")?.toLongOrNull()
            ) { "Student profile ID must be numeric" }

            ReceiverProfileRoute(
                repository = repository,
                studentId = studentId,
                onBackClick = { navController.popBackStack() },
                onRequestExchange = {
                    exchangeReceiverId = studentId
                    exchangeStatus = ExchangeStatus.IDLE
                    exchangeRequest = null
                    navController.navigate(Routes.EXCHANGE)
                },
                onSeeAllReviews = { navController.navigate(Routes.reviews(studentId.toString())) }
            )
        }

        composable(Routes.EXCHANGE) {
            val receiverId = exchangeReceiverId
            if (receiverId == null) {
                Text("Select a student profile first.")
            } else {
                val senderProfileFlow = remember(repository, currentUserId) {
                    repository.observeUserProfile(currentUserId)
                }
                val receiverProfileFlow = remember(repository, receiverId) {
                    repository.observeUserProfile(receiverId)
                }
                val senderProfile by senderProfileFlow.collectAsStateWithLifecycle(initialValue = null)
                val receiverProfile by receiverProfileFlow.collectAsStateWithLifecycle(initialValue = null)

                if (senderProfile != null && receiverProfile != null) {
                    MahartiExchangeFlow(
                        status = exchangeStatus,
                        request = exchangeRequest,
                        wantedSkills = receiverProfile!!.offeredSkills,
                        offeredSkills = senderProfile!!.offeredSkills,
                        recipientName = receiverProfile!!.name,
                        availableDates = listOf("October 4, 2026", "October 5, 2026", "October 6, 2026"),
                        availableTimes = listOf("4:00 PM", "5:30 PM", "7:00 PM"),
                        onSend = { wanted, offered, proposedSlots, contactPreference ->
                            exchangeStatus = ExchangeStatus.SENDING
                            coroutineScope.launch {
                                try {
                                    val requestId = repository.createExchangeRequest(
                                        senderId = currentUserId,
                                        receiverId = receiverId,
                                        wantedSkill = wanted,
                                        offeredSkill = offered,
                                        proposedSlots = proposedSlots,
                                        senderContactPreference = contactPreference
                                    )
                                    exchangeRequest = ExchangeRequest(requestId.toString(), wanted, offered)
                                    exchangeStatus = ExchangeStatus.PENDING
                                } catch (_: Exception) {
                                    exchangeStatus = ExchangeStatus.FAILED
                                }
                            }
                        },
                        onConfirm = { _, _, onResult -> onResult(true) },
                        onReset = {
                            exchangeRequest = null
                            exchangeStatus = ExchangeStatus.IDLE
                        },
                        onBack = { navController.popBackStack() }
                    )
                } else {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
            }
        }

        composable(Routes.EXCHANGE_REQUEST) {
            ExchangeRequestReceiverRoute(
                repository = repository,
                userId = currentUserId,
                onBackClick = { navController.popBackStack() },
                onAcceptExchangeClick = { navController.navigateToTab(Routes.MY_EXCHANGES) },
                onBottomNavClick = { tabName ->
                    navController.navigateToTab(Routes.tabToRoute(tabName.replaceFirstChar { it.uppercase() }))
                }
            )
        }

        composable(Routes.MY_EXCHANGES) {
            val context = LocalContext.current
            MyExchangesRoute(
                repository = repository,
                userId = currentUserId,
                onExploreSkills = { navController.navigateToTab(Routes.SEARCH) },
                onExchangeClick = { item ->
                    if (item.status == "Completed") navController.navigate(Routes.review(item.requestId.toString()))
                    if (item.status == "Upcoming") navController.navigate(Routes.session(item.requestId))
                },
                onEmailPartner = { item -> openExchangeEmail(context, item) }
            )
        }

        composable(
            route = Routes.SESSION,
            arguments = listOf(navArgument("requestId") { type = NavType.LongType })
        ) { backStackEntry ->
            SessionSchedulingRoute(
                repository = repository,
                userId = currentUserId,
                requestId = backStackEntry.arguments?.getLong("requestId") ?: 0L,
                onBack = { navController.popBackStack() }
            )
        }

        composable(Routes.MY_PROFILE) {
            SenderProfileRoute(
                repository = repository,
                userId = currentUserId,
                onEditProfile = { navController.navigate(Routes.BUILD_PROFILE) },
                onSeeAllReviews = { navController.navigate(Routes.reviews(currentUserId.toString())) },
                onLogOut = {
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable(Routes.NOTIFICATIONS) {
            NotificationsScreen(
                notifications = incomingRequests.map { request ->
                    NotificationItem(
                        type = NotificationType.EXCHANGE_REQUEST,
                        title = "New exchange request",
                        body = "${request.senderName} offers ${request.skillOffer} and wants ${request.skillWant}.",
                        time = "Just now",
                        unread = true
                    )
                },
                onBackClick = { navController.popBackStack() },
                onExchangeRequestClick = { navController.navigate(Routes.EXCHANGE_REQUEST) },
                onReviewClick = { navController.navigate(Routes.review("2")) }
            )
        }

        composable(
            route = Routes.REVIEW,
            arguments = listOf(navArgument("exchangeId") { type = NavType.StringType })
        ) { backStackEntry ->
            val requestId = backStackEntry.arguments?.getString("exchangeId")?.toLongOrNull()
            if (requestId != null) {
                ReviewExchangeRoute(
                    repository = repository,
                    requestId = requestId,
                    reviewerId = currentUserId,
                    onBackClick = { navController.popBackStack() }
                )
            } else {
                Text("This exchange could not be found.")
            }
        }

        composable(
            route = Routes.REVIEWS,
            arguments = listOf(navArgument("studentId") { type = NavType.StringType })
        ) { backStackEntry ->
            val studentId = backStackEntry.arguments?.getString("studentId")?.toLongOrNull()
            if (studentId != null) {
                ReviewsRoute(repository, studentId) { navController.popBackStack() }
            } else {
                Text("Student reviews could not be loaded.")
            }
        }
    }
}

private fun openExchangeEmail(context: Context, item: com.example.maharti.ui.screens.ExchangeListItem) {
    val subject = "Maharti exchange: ${item.wantedSkill} ⇌ ${item.offeredSkill}"
    val proposedTimes = if (item.scheduledDate != null) {
        "Agreed session: ${item.scheduledDate} ${item.scheduledTime.orEmpty()}"
    } else {
        "Proposed times: ${item.proposedSlots.joinToString { "${it.date} ${it.time}" }.ifBlank { "To be agreed by email" }}"
    }
    val body = buildString {
        appendLine("Hello ${item.studentName},")
        appendLine()
        appendLine("I am contacting you about our Maharti skill exchange.")
        appendLine("Skill I want: ${item.wantedSkill}")
        appendLine("Skill I offer: ${item.offeredSkill}")
        appendLine(proposedTimes)
        appendLine("Preferred contact methods: ${item.contactPreference}")
        item.alternateScheduleComment?.takeIf { it.isNotBlank() }?.let {
            appendLine("Scheduling note: $it")
        }
        appendLine()
        append("Please reply so we can coordinate the session.")
    }
    val uri = Uri.parse("mailto:${item.partnerEmail}?subject=${Uri.encode(subject)}&body=${Uri.encode(body)}")
    val intent = Intent.createChooser(Intent(Intent.ACTION_SENDTO, uri), "Email exchange partner")
    try {
        context.startActivity(intent)
    } catch (_: ActivityNotFoundException) {
        Toast.makeText(context, "No email app is available on this device.", Toast.LENGTH_LONG).show()
    }
}
