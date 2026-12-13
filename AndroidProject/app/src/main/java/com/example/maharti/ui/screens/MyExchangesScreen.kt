package com.example.maharti.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.maharti.data.SessionChoice
import java.time.LocalDate

private val ExchangesBackground = Color(0xFFFFFBF4)
private val ExchangesPurple = Color(0xFF6121AB)
private val ExchangesInk = Color(0xFF291F38)
private val ExchangesMuted = Color(0xFF51465E)

data class ExchangeListItem(
    val studentName: String,
    val wantedSkill: String,
    val offeredSkill: String,
    val description: String,
    val status: String,
    val requestId: Long = 0L,
    val partnerEmail: String = "",
    val proposedSlots: List<com.example.maharti.data.ExchangeTimeOption> = emptyList(),
    val contactPreference: String = "Email",
    val scheduledDate: String? = null,
    val scheduledTime: String? = null,
    val alternateScheduleComment: String? = null,
    val alreadyReviewed: Boolean = false
)
/**
 * Maharti - CSC 402
 * Milestone 3 - Stage 2
 *
 * Screen: My Exchanges (08)
 * Developer: Samar Alasmakh
 */
@Composable
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
fun MyExchangesScreen(
    exchanges: List<ExchangeListItem> = emptyList(),
    isLoading: Boolean = false,
    onExploreSkills: () -> Unit = {},
    onExchangeClick: (ExchangeListItem) -> Unit = {},
    onMarkCompleted: (Long) -> Unit = {},
    onEmailPartner: (ExchangeListItem) -> Unit = {},
    onReschedule: (Long, com.example.maharti.data.SessionChoice) -> Unit = { _, _ -> },
    modifier: Modifier = Modifier
) {
    var selectedTab by rememberSaveable { mutableStateOf("Pending") }
    var rescheduleRequestId by rememberSaveable { mutableStateOf<Long?>(null) }
    var rescheduleDate by rememberSaveable { mutableStateOf<String?>(null) }
    var rescheduleTime by rememberSaveable { mutableStateOf<String?>(null) }
    var rescheduleLocation by rememberSaveable { mutableStateOf("Online") }
    var showDatePicker by remember { mutableStateOf(false) }
    val datePickerState = rememberDatePickerState()
    val rescheduleTimes = listOf("09:00", "11:00", "13:00", "15:00", "17:00")
    val visible = exchanges.filter { it.status.equals(selectedTab, ignoreCase = true) }

    Column(
        modifier = modifier.fillMaxSize().background(ExchangesBackground)
            .verticalScroll(rememberScrollState()).padding(horizontal = 32.dp, vertical = 32.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("My Exchanges", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = ExchangesInk)
        Text("Your learning journey in one place.", fontSize = 12.sp, color = ExchangesMuted)
        Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
            listOf("Pending", "Upcoming", "Completed").forEach { tab ->
                val chosen = tab == selectedTab
                Surface(
                    color = if (chosen) ExchangesPurple else when (tab) {
                        "Upcoming" -> Color(0xFFE5F2FF)
                        "Completed" -> Color(0xFFFFE8F5)
                        else -> Color(0xFFF6F0FF)
                    },
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.clickable { selectedTab = tab }
                ) {
                    Text(
                        text = tab, fontSize = 11.sp, fontWeight = FontWeight.SemiBold,
                        color = if (chosen) Color.White else ExchangesPurple,
                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 8.dp)
                    )
                }
            }
        }

        if (isLoading) {
            Spacer(Modifier.height(32.dp))
            CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
        } else if (visible.isEmpty()) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(top = 68.dp, bottom = 32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {

                Box(
                    modifier = Modifier.size(220.dp).background(Color(0xFFFFF5D6), RoundedCornerShape(32.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Box(modifier = Modifier.size(164.dp).background(Color(0xFFFFE8F5), CircleShape), contentAlignment = Alignment.Center) {
                        Box(modifier = Modifier.size(128.dp).background(Color(0xFFEDE2FF), CircleShape), contentAlignment = Alignment.Center) {
                            Box(modifier = Modifier.size(104.dp).background(Color.White, CircleShape), contentAlignment = Alignment.Center) {
                                Box(modifier = Modifier.size(72.dp).background(ExchangesPurple, CircleShape), contentAlignment = Alignment.Center) {
                                    Text("✦", fontSize = 36.sp, color = Color.White)
                                }
                            }
                        }
                    }
                    Text("✧", color = ExchangesPurple, fontSize = 24.sp, modifier = Modifier.align(Alignment.TopStart).padding(20.dp))
                    Text("★", color = ExchangesPurple, fontSize = 22.sp, modifier = Modifier.align(Alignment.BottomEnd).padding(20.dp))
                }
                Text("No active exchanges yet", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = ExchangesInk, textAlign = TextAlign.Center)
                Text(
                    "Browse available skills to start your first exchange and bring your learning journey to life.",
                    fontSize = 12.sp, lineHeight = 18.sp, color = ExchangesMuted, textAlign = TextAlign.Center
                )
                Button(
                    onClick = onExploreSkills,
                    colors = ButtonDefaults.buttonColors(containerColor = ExchangesPurple),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().height(50.dp)
                ) { Text("Explore Available Skills", color = Color.White, fontSize = 13.sp) }
            }
        } else {
        visible.forEach { item ->
                Surface(
                    modifier = Modifier.fillMaxWidth().clickable { onExchangeClick(item) },
                    color = Color(0xFFF6F0FF), shape = RoundedCornerShape(16.dp)
                ) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(item.studentName, color = ExchangesInk, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Text("You want: ${item.wantedSkill}", color = ExchangesPurple, fontSize = 12.sp)
                        Text("You offer: ${item.offeredSkill}", color = ExchangesMuted, fontSize = 12.sp)
                        Text(item.description, color = ExchangesMuted, fontSize = 11.sp)
                        item.alternateScheduleComment?.takeIf { it.isNotBlank() }?.let {
                            Text("Scheduling note: $it", color = ExchangesMuted, fontSize = 11.sp)
                        }
                        item.scheduledDate?.let { date ->
                            Text("Agreed time: $date ${item.scheduledTime.orEmpty()}", color = ExchangesPurple, fontSize = 11.sp)
                        }
                        Text(item.status, color = ExchangesPurple, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        if (item.status.equals("Upcoming", ignoreCase = true)) {
                            Button(
                                onClick = { onEmailPartner(item) },
                                enabled = item.partnerEmail.isNotBlank(),
                                colors = ButtonDefaults.buttonColors(containerColor = ExchangesPurple),
                                shape = RoundedCornerShape(12.dp)
                            ) { Text("Email partner", color = Color.White, fontSize = 12.sp) }
                            Button(
                                onClick = {
                                    rescheduleRequestId = item.requestId
                                    rescheduleDate = null
                                    rescheduleTime = null
                                },
                                enabled = item.requestId > 0L,
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF8063A6)),
                                shape = RoundedCornerShape(12.dp)
                            ) { Text("Reschedule", color = Color.White, fontSize = 12.sp) }
                            Button(
                                onClick = { onMarkCompleted(item.requestId) },
                                enabled = item.requestId > 0L,
                                colors = ButtonDefaults.buttonColors(containerColor = ExchangesPurple),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("Mark as completed", color = Color.White, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
        }

        if (rescheduleRequestId != null) {
            AlertDialog(
                onDismissRequest = { rescheduleRequestId = null },
                title = { Text("Reschedule exchange") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Choose the date and time you agreed on with your partner.", color = ExchangesMuted)
                        Button(onClick = { showDatePicker = true }) {
                            Text(rescheduleDate ?: "Choose date")
                        }
                        Text("Time", fontWeight = FontWeight.SemiBold, color = ExchangesInk)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            rescheduleTimes.forEach { time ->
                                FilterChip(
                                    selected = rescheduleTime == time,
                                    onClick = { rescheduleTime = time },
                                    label = { Text(time) }
                                )
                            }
                        }
                        Text("Meeting method", fontWeight = FontWeight.SemiBold, color = ExchangesInk)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf("Online", "Campus").forEach { location ->
                                FilterChip(
                                    selected = rescheduleLocation == location,
                                    onClick = { rescheduleLocation = location },
                                    label = { Text(location) }
                                )
                            }
                        }
                    }
                },
                confirmButton = {
                    TextButton(
                        enabled = rescheduleDate != null && rescheduleTime != null,
                        onClick = {
                            val requestId = rescheduleRequestId ?: return@TextButton
                            onReschedule(requestId, SessionChoice(rescheduleDate!!, rescheduleTime!!, rescheduleLocation))
                            rescheduleRequestId = null
                        }
                    ) { Text("Save new time") }
                },
                dismissButton = { TextButton(onClick = { rescheduleRequestId = null }) { Text("Cancel") } }
            )
        }
        if (showDatePicker) {
            DatePickerDialog(
                onDismissRequest = { showDatePicker = false },
                confirmButton = {
                    TextButton(onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            rescheduleDate = LocalDate.ofEpochDay(millis / 86_400_000L).toString()
                        }
                        showDatePicker = false
                    }) { Text("Select") }
                },
                dismissButton = { TextButton(onClick = { showDatePicker = false }) { Text("Cancel") } }
            ) { DatePicker(state = datePickerState) }
        }
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun MyExchangesEmptyPreview() { MyExchangesScreen() }

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun MyExchangesSamplePreview() {
    MyExchangesScreen(exchanges = listOf(ExchangeListItem("Layan Ahmed", "Logo Design", "PowerPoint", "Exchange request awaiting response", "Pending")))
}
