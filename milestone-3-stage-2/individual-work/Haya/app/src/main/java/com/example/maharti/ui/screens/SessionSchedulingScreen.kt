package com.example.maharti.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.maharti.R
import com.example.maharti.data.ExchangeRequest
import com.example.maharti.data.SessionChoice
import com.example.maharti.ui.components.Badge
import com.example.maharti.ui.components.CardBlock
import com.example.maharti.ui.components.Choice
import com.example.maharti.ui.components.Header
import com.example.maharti.ui.components.PrimaryButton
import com.example.maharti.ui.components.SectionTitle
import com.example.maharti.ui.theme.Cream
import com.example.maharti.ui.theme.Ink
import com.example.maharti.ui.theme.Purple

private const val LOCATION_ONLINE = "Online"
private const val LOCATION_CAMPUS = "Campus"

@Composable
fun SessionSchedulingScreen(
    request: ExchangeRequest,
    partnerName: String,
    dates: List<String>,
    times: List<String>,
    confirmed: Boolean,
    confirming: Boolean,
    bookingFailed: Boolean,
    onBack: () -> Unit,
    onConfirm: (SessionChoice) -> Unit,
    onAnother: () -> Unit
) {
    var date by rememberSaveable(request.id) { mutableStateOf("") }
    var time by rememberSaveable(request.id) { mutableStateOf("") }
    var location by rememberSaveable(request.id) { mutableStateOf(LOCATION_ONLINE) }
    val canEdit = !confirmed && !confirming
    val locations = listOf(
        LOCATION_ONLINE to R.string.session_online,
        LOCATION_CAMPUS to R.string.session_campus
    )

    Column(Modifier.fillMaxSize().background(Cream)) {
        // Scrollable content. The action button below is pinned, so it is always visible.
        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(start = 28.dp, end = 28.dp, top = 32.dp, bottom = 16.dp)
        ) {
            Header(stringResource(R.string.session_title), null, onBack)
            Spacer(Modifier.height(8.dp))
            Badge(stringResource(R.string.exchange_accepted))
            Spacer(Modifier.height(16.dp))
            Text(
                stringResource(R.string.session_exchange_pair, request.wanted, request.offered),
                color = Ink.copy(alpha = .75f),
                fontSize = 16.sp
            )
            Spacer(Modifier.height(8.dp))
            CardBlock {
                Text(stringResource(R.string.session_plan_title), color = Purple, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Spacer(Modifier.height(8.dp))
                Text(
                    stringResource(R.string.session_plan_partner_teaches, partnerName, request.wanted),
                    color = Ink,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    stringResource(R.string.session_plan_you_teach, partnerName, request.offered),
                    color = Ink,
                    fontWeight = FontWeight.SemiBold
                )
            }
            Spacer(Modifier.height(24.dp))
            SectionTitle(stringResource(R.string.session_choose_date))
            Spacer(Modifier.height(12.dp))
            CardBlock {
                Text(stringResource(R.string.session_partner_availability), color = Ink, fontWeight = FontWeight.SemiBold)
                if (dates.isEmpty()) Text(stringResource(R.string.session_no_dates), color = Ink)
                dates.forEach { option -> Choice(option, date == option, canEdit) { date = option } }
            }
            Spacer(Modifier.height(24.dp))
            SectionTitle(stringResource(R.string.session_available_times))
            if (times.isEmpty()) Text(stringResource(R.string.session_no_times), color = Ink)
            times.forEach { option -> Choice(option, time == option, canEdit) { time = option } }
            Spacer(Modifier.height(16.dp))
            SectionTitle(stringResource(R.string.session_where))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                locations.forEach { (value, label) ->
                    Choice(stringResource(label), location == value, canEdit) { location = value }
                }
            }
        }

        // Pinned action area.
        Column(
            Modifier
                .fillMaxWidth()
                .background(Cream)
                .padding(horizontal = 28.dp, vertical = 12.dp)
        ) {
            if (!confirmed) {
                if (bookingFailed) {
                    Text(stringResource(R.string.session_confirm_failed), color = MaterialTheme.colorScheme.error)
                    Spacer(Modifier.height(8.dp))
                }
                PrimaryButton(
                    stringResource(if (confirming) R.string.session_confirming else R.string.session_confirm),
                    !confirming && date in dates && time in times
                ) { onConfirm(SessionChoice(date, time, location)) }
            } else {
                Badge(stringResource(R.string.session_confirmed))
                Spacer(Modifier.height(12.dp))
                PrimaryButton(stringResource(R.string.session_make_another), true, onAnother)
            }
        }
    }
}
