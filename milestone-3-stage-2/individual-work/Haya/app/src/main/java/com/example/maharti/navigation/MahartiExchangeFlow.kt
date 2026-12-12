package com.example.maharti.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.maharti.data.ExchangeRequest
import com.example.maharti.data.ExchangeStatus
import com.example.maharti.data.SessionChoice
import com.example.maharti.ui.screens.ExchangeSkillsScreen
import com.example.maharti.ui.screens.SessionSchedulingScreen

/**
 * Inner navigation between Exchange Skills and Session Scheduling.
 * State comes from ExchangeFlowRoute; events (send, confirm, reset) go back up to it.
 */
@Composable
fun MahartiExchangeFlow(
    status: ExchangeStatus,
    request: ExchangeRequest?,
    partnerName: String,
    wantedSkills: List<String>,
    offeredSkills: List<String>,
    availableDates: List<String>,
    availableTimes: List<String>,
    onSend: (wanted: String, offered: String) -> Unit,
    onConfirm: (ExchangeRequest, SessionChoice, onResult: (Boolean) -> Unit) -> Unit,
    onReset: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val nav = rememberNavController()
    var confirmed by rememberSaveable { mutableStateOf(false) }
    var confirming by rememberSaveable { mutableStateOf(false) }
    var bookingFailed by rememberSaveable { mutableStateOf(false) }

    // A lost or revoked acceptance must immediately make the schedule inaccessible.
    LaunchedEffect(status, request?.id) {
        if ((status != ExchangeStatus.ACCEPTED || request == null) && !confirmed) {
            nav.popBackStack("exchange", false)
        }
    }

    NavHost(navController = nav, startDestination = "exchange", modifier = modifier) {
        composable("exchange") {
            ExchangeSkillsScreen(
                status = status,
                wantedSkills = wantedSkills,
                offeredSkills = offeredSkills,
                onBack = onBack,
                onSend = onSend,
                onSchedule = {
                    if (status == ExchangeStatus.ACCEPTED && request != null) {
                        nav.navigate("schedule") { launchSingleTop = true }
                    }
                }
            )
        }
        composable("schedule") {
            val active = request
            if (active != null && (status == ExchangeStatus.ACCEPTED || confirmed)) {
                SessionSchedulingScreen(
                    request = active,
                    partnerName = partnerName,
                    dates = availableDates,
                    times = availableTimes,
                    confirmed = confirmed,
                    confirming = confirming,
                    bookingFailed = bookingFailed,
                    onBack = { nav.popBackStack() },
                    onConfirm = { choice ->
                        if (!confirming && status == ExchangeStatus.ACCEPTED) {
                            confirming = true
                            bookingFailed = false
                            onConfirm(active, choice) { success ->
                                confirming = false
                                confirmed = success
                                bookingFailed = !success
                            }
                        }
                    },
                    onAnother = {
                        confirmed = false
                        confirming = false
                        bookingFailed = false
                        onReset()
                        nav.popBackStack("exchange", false)
                    }
                )
            }
        }
    }
}
