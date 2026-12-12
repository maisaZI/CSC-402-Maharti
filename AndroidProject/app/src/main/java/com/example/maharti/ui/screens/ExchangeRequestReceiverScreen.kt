package com.example.maharti.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.CompareArrows
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Inbox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.maharti.R
import com.example.maharti.ui.theme.CardLavender
import com.example.maharti.ui.theme.MahartiTheme
import com.example.maharti.ui.theme.Mint
import com.example.maharti.ui.theme.Red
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

private enum class ReceiverBottomTab(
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

private fun defaultReceiverRequest(): ReceiverRequestUiModel = ReceiverRequestUiModel(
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

@Composable
fun ExchangeRequestReceiverScreen(
    modifier: Modifier = Modifier,
    viewModel: ExchangeRequestReceiverViewModel = viewModel(),
    onBackClick: () -> Unit = {},
    onNavigateToSchedule: (requestId: Int) -> Unit = {},
    onBottomNavClick: (routeName: String) -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(uiState.navigateToScheduleRequestId) {
        val targetId = uiState.navigateToScheduleRequestId
        if (targetId != null) {
            viewModel.consumeScheduleNavigation()
            onNavigateToSchedule(targetId)
        }
    }

    ExchangeRequestReceiverContent(
        uiState = uiState,
        onBackClick = onBackClick,
        onAcceptExchangeClick = viewModel::onAcceptExchangeClick,
        onDeclineClick = viewModel::onDeclineClick,
        onCancelDeclineClick = viewModel::onCancelDeclineClick,
        onConfirmDeclineClick = viewModel::onConfirmDeclineClick,
        onReportRequestClick = viewModel::onReportRequestClick,
        onBottomNavClick = { route ->
            viewModel.onBottomNavClick(route)
            onBottomNavClick(route)
        },
        modifier = modifier
    )
}

@Composable
fun ExchangeRequestReceiverContent(
    uiState: ReceiverRequestUiState,
    onBackClick: () -> Unit,
    onAcceptExchangeClick: () -> Unit,
    onDeclineClick: () -> Unit,
    onCancelDeclineClick: () -> Unit,
    onConfirmDeclineClick: () -> Unit,
    onReportRequestClick: () -> Unit,
    onBottomNavClick: (routeName: String) -> Unit,
    modifier: Modifier = Modifier
) {
    val requestData = uiState.requestData
    val colorScheme = MaterialTheme.colorScheme
    val scrollState = rememberScrollState()

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = colorScheme.background,
        bottomBar = {
            NavigationBar(
                containerColor = colorScheme.surface,
                tonalElevation = 0.dp
            ) {
                ReceiverBottomTab.entries.forEach { tab ->
                    val isSelected = uiState.selectedTabRoute == tab.routeKey
                    NavigationBarItem(
                        selected = isSelected,
                        onClick = { onBottomNavClick(tab.routeKey) },
                        icon = {
                            Icon(
                                imageVector = tab.icon,
                                contentDescription = stringResource(tab.labelResId),
                                modifier = Modifier.size(22.dp)
                            )
                        },
                        label = {
                            Text(
                                text = stringResource(tab.labelResId),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                maxLines = 1
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = colorScheme.primary,
                            selectedTextColor = colorScheme.primary,
                            indicatorColor = CardLavender,
                            unselectedIconColor = colorScheme.onSurfaceVariant,
                            unselectedTextColor = colorScheme.onSurfaceVariant
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .statusBarsPadding()
                .verticalScroll(scrollState)
                .padding(horizontal = 20.dp, vertical = 14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    onClick = onBackClick,
                    modifier = Modifier.size(44.dp),
                    shape = RoundedCornerShape(12.dp),
                    color = CardLavender
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.cd_navigate_back),
                            tint = colorScheme.primary
                        )
                    }
                }

                Spacer(modifier = Modifier.width(14.dp))

                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = colorScheme.primary
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            Text(
                text = stringResource(R.string.receiver_request_title),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = colorScheme.onBackground
            )

            Spacer(modifier = Modifier.height(4.dp))

            val senderFirstName = requestData.senderName.substringBefore(" ")
            Text(
                text = stringResource(R.string.receiver_request_subtitle, senderFirstName),
                style = MaterialTheme.typography.bodyMedium,
                color = colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(16.dp))

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = CardLavender
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = requestData.senderName,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = colorScheme.onSurface
                        )
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = stringResource(R.string.cd_verified_student),
                            tint = colorScheme.onSurface,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = requestData.badgeText,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = colorScheme.onSurface
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = requestData.majorAndRating.substringBefore("★").trimEnd(' ', '•'),
                            style = MaterialTheme.typography.bodySmall,
                            color = colorScheme.onSurfaceVariant
                        )
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = stringResource(R.string.cd_rating_star),
                            tint = colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = requestData.majorAndRating.substringAfter("★", "").trim(),
                            style = MaterialTheme.typography.bodySmall,
                            color = colorScheme.onSurfaceVariant
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = requestData.teachesSkill,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            color = colorScheme.primary,
                            maxLines = 1
                        )

                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.CompareArrows,
                            contentDescription = stringResource(R.string.cd_skill_exchange_arrows),
                            tint = colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )

                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Mint
                        ) {
                            Text(
                                text = requestData.youTeachSkill,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.SemiBold,
                                color = colorScheme.onTertiaryContainer,
                                maxLines = 1,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = requestData.message,
                        style = MaterialTheme.typography.bodyMedium,
                        fontStyle = FontStyle.Italic,
                        color = colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = colorScheme.surface,
                shadowElevation = 1.dp
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = stringResource(R.string.label_availability),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = requestData.availability,
                        style = MaterialTheme.typography.bodyMedium,
                        color = colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            Button(
                onClick = onAcceptExchangeClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colorScheme.tertiary,
                    contentColor = colorScheme.onTertiary
                ),
                contentPadding = PaddingValues(horizontal = 16.dp)
            ) {
                Text(
                    text = stringResource(R.string.btn_accept_exchange),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = onDeclineClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Red,
                    contentColor = colorScheme.onPrimary
                ),
                contentPadding = PaddingValues(horizontal = 16.dp)
            ) {
                Text(
                    text = stringResource(R.string.btn_decline),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = stringResource(R.string.action_report_request),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = Red,
                modifier = Modifier
                    .padding(vertical = 4.dp)
                    .clickable(onClick = onReportRequestClick)
            )

            if (uiState.feedbackMessageResId != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = stringResource(uiState.feedbackMessageResId),
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.SemiBold,
                    color = colorScheme.primary
                )
            }

            if (uiState.showDeclineConfirm) {
                Spacer(modifier = Modifier.height(12.dp))
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = CardLavender,
                    shadowElevation = 1.dp
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = stringResource(R.string.confirm_decline_title),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.action_cancel),
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium,
                                color = Red,
                                modifier = Modifier.clickable(onClick = onCancelDeclineClick)
                            )
                            Text(
                                text = "•",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Red
                            )
                            Text(
                                text = stringResource(R.string.action_yes_decline),
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = Red,
                                modifier = Modifier.clickable(onClick = onConfirmDeclineClick)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun ExchangeRequestReceiverScreenPreview() {
    MahartiTheme {
        ExchangeRequestReceiverContent(
            uiState = ReceiverRequestUiState(showDeclineConfirm = false),
            onBackClick = {},
            onAcceptExchangeClick = {},
            onDeclineClick = {},
            onCancelDeclineClick = {},
            onConfirmDeclineClick = {},
            onReportRequestClick = {},
            onBottomNavClick = {}
        )
    }
}
