package com.example.maharti.ui.screens

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.CompareArrows
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.Inbox
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.maharti.R
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ReceiverRequestUiModel(
    val requestId: Int = 1,
    val senderName: String,
    val badgeText: String,
    val majorAndRating: String,
    val teachesSkill: String,
    val youTeachSkill: String,
    val message: String,
    val availability: String,
    val status: String = "PENDING"
)

internal enum class ReceiverBottomTab(
    val routeKey: String,
    val labelResId: Int,
    val icon: ImageVector
) {
    HOME("home", R.string.nav_home, Icons.Default.Home),
    PROFILE("profile", R.string.nav_profile, Icons.Default.Person),
    EXCHANGES("exchanges", R.string.nav_exchanges, Icons.AutoMirrored.Filled.CompareArrows),
    SEARCH("search", R.string.nav_search, Icons.Default.Search),
    REQUESTS("requests", R.string.nav_requests, Icons.Outlined.Inbox)
}

data class ReceiverRequestUiState(
    val requestData: ReceiverRequestUiModel = defaultReceiverRequest(),
    val showDeclineConfirm: Boolean = false,
    val selectedTabRoute: String = ReceiverBottomTab.REQUESTS.routeKey,
    val navigateToScheduleRequestId: Int? = null,
    val feedbackMessageResId: Int? = null
)

fun interface ExchangeRequestReceiverRepository {
    suspend fun updateRequestStatus(requestId: Int, status: String)
}

class ExchangeRequestReceiverViewModel(
    private val repository: ExchangeRequestReceiverRepository? = null,
    initialRequest: ReceiverRequestUiModel = defaultReceiverRequest()
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        ReceiverRequestUiState(requestData = initialRequest)
    )
    val uiState: StateFlow<ReceiverRequestUiState> = _uiState.asStateFlow()

    fun onAcceptExchangeClick() {
        val reqId = _uiState.value.requestData.requestId
        viewModelScope.launch {
            repository?.updateRequestStatus(reqId, "ACCEPTED")
            _uiState.update {
                it.copy(
                    requestData = it.requestData.copy(status = "ACCEPTED"),
                    showDeclineConfirm = false,
                    navigateToScheduleRequestId = reqId,
                    feedbackMessageResId = R.string.msg_request_accepted
                )
            }
        }
    }

    fun onDeclineClick() {
        _uiState.update { it.copy(showDeclineConfirm = true) }
    }

    fun onCancelDeclineClick() {
        _uiState.update { it.copy(showDeclineConfirm = false) }
    }

    fun onConfirmDeclineClick() {
        val reqId = _uiState.value.requestData.requestId
        viewModelScope.launch {
            repository?.updateRequestStatus(reqId, "DECLINED")
            _uiState.update {
                it.copy(
                    requestData = it.requestData.copy(status = "DECLINED"),
                    showDeclineConfirm = false,
                    feedbackMessageResId = R.string.msg_request_declined
                )
            }
        }
    }

    fun onReportRequestClick() {
        _uiState.update { it.copy(feedbackMessageResId = R.string.msg_request_reported) }
    }

    fun onBottomNavClick(routeKey: String) {
        _uiState.update { it.copy(selectedTabRoute = routeKey) }
    }

    fun consumeScheduleNavigation() {
        _uiState.update { it.copy(navigateToScheduleRequestId = null) }
    }
}

internal fun defaultReceiverRequest(): ReceiverRequestUiModel = ReceiverRequestUiModel(
    requestId = 1,
    senderName = "Layan Alharbi",
    badgeText = "University Student",
    majorAndRating = "Computer Science • ★ 4.9",
    teachesSkill = "She teaches: Logo Design",
    youTeachSkill = "You teach: PowerPoint",
    message = "“I’d love to exchange these skills this week!”",
    availability = "Sun–Tue • 4:00–8:00 PM",
    status = "PENDING"
)
