package com.example.maharti.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.CompareArrows
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.Inbox
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.maharti.data.local.PendingRequestRow
import com.example.maharti.data.ExchangeTimeOption
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import java.util.Locale
import com.example.maharti.viewmodel.ExchangeRequestReceiverUiState

private enum class ReceiverBottomTab(val label: String, val icon: ImageVector) {
    HOME("Home", Icons.Default.Home),
    PROFILE("Profile", Icons.Default.Person),
    EXCHANGES("Exchanges", Icons.AutoMirrored.Filled.CompareArrows),
    SEARCH("Search", Icons.Default.Search),
    REQUESTS("Requests", Icons.Outlined.Inbox)
}

@Composable
fun ExchangeRequestReceiverScreen(
    uiState: ExchangeRequestReceiverUiState,
    onBackClick: () -> Unit = {},
    onAccept: (PendingRequestRow, ExchangeTimeOption?, String, String) -> Unit = { _, _, _, _ -> },
    onDeclinePrompt: (PendingRequestRow) -> Unit = {},
    onDismissDecline: () -> Unit = {},
    onConfirmDecline: () -> Unit = {},
    onBottomNavClick: (routeName: String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableStateOf(ReceiverBottomTab.REQUESTS) }

    val screenBackground = Color(0xFFFFFDF8)
    val surfaceWhite = Color(0xFFFFFFFF)
    val cardLavender = Color(0xFFF3EDF7)
    val backButtonBg = Color(0xFFF3EDF7)
    val primaryPurple = Color(0xFF671AB6)
    val acceptGreen = Color(0xFF065F46)
    val declineRed = Color(0xFFB91C1C)
    val textDark = Color(0xFF1D1B20)
    val textMuted = Color(0xFF6E6A73)

    if (uiState.showDeclineDialog) {
        AlertDialog(
            onDismissRequest = onDismissDecline,
            title = { Text("Decline Request") },
            text = { Text("Are you sure you want to decline this request?") },
            confirmButton = {
                TextButton(onClick = onConfirmDecline) {
                    Text("Yes", color = declineRed, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = onDismissDecline) {
                    Text("Cancel", color = textDark)
                }
            }
        )
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = screenBackground,
        bottomBar = {
            NavigationBar(
                containerColor = surfaceWhite,
                tonalElevation = 0.dp
            ) {
                ReceiverBottomTab.entries.forEach { tab ->
                    val isSelected = selectedTab == tab
                    NavigationBarItem(
                        selected = isSelected,
                        onClick = {
                            selectedTab = tab
                            onBottomNavClick(tab.name.lowercase())
                        },
                        icon = {
                            Icon(
                                imageVector = tab.icon,
                                contentDescription = tab.label,
                                modifier = Modifier.size(22.dp)
                            )
                        },
                        label = {
                            Text(
                                text = tab.label,
                                fontSize = 11.sp,
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                maxLines = 1
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = primaryPurple,
                            selectedTextColor = primaryPurple,
                            indicatorColor = cardLavender,
                            unselectedIconColor = textMuted,
                            unselectedTextColor = textMuted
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
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 14.dp)
        ) {
            // Top bar: Back button + Brand title
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    onClick = onBackClick,
                    modifier = Modifier.size(44.dp),
                    shape = RoundedCornerShape(12.dp),
                    color = backButtonBg
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = primaryPurple
                        )
                    }
                }

                Spacer(modifier = Modifier.width(14.dp))

                Text(
                    text = "Maharti",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp
                    ),
                    color = primaryPurple
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            Text(
                text = "Exchange requests",
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 26.sp
                ),
                color = textDark
            )

            Spacer(modifier = Modifier.height(6.dp))

            val requests = uiState.requests
            if (uiState.isLoading) {
                Spacer(modifier = Modifier.height(32.dp))
                androidx.compose.material3.CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
            } else if (requests.isEmpty()) {
                Spacer(modifier = Modifier.height(48.dp))
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(120.dp)
                            .background(cardLavender, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Inbox,
                            contentDescription = null,
                            tint = primaryPurple,
                            modifier = Modifier.size(56.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(20.dp))
                    Text(
                        text = "You don't have any requests yet",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        ),
                        color = textDark,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "When other students want to exchange skills with you, their requests will appear right here.",
                        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.sp),
                        color = textMuted,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 24.dp)
                    )
                }
            } else {
                val currentRequest = requests.getOrNull(uiState.currentIndex) ?: requests.first()
                val proposedSlots = parseProposedSlots(currentRequest.proposedSlots)
                var selectedSlot by remember(currentRequest.requestId) { mutableStateOf(proposedSlots.firstOrNull()) }
                var noProposedTimeWorks by rememberSaveable(currentRequest.requestId) { mutableStateOf(false) }
                var scheduleComment by rememberSaveable(currentRequest.requestId) { mutableStateOf("") }
                var receiverContactPreference by rememberSaveable(currentRequest.requestId) { mutableStateOf("Email") }
                val timeFormatter = DateTimeFormatter.ofPattern("h:mm a", Locale.getDefault())
                val dateFormatter = DateTimeFormatter.ofPattern("MMM d, yyyy", Locale.getDefault())

                Text(
                    text = "${currentRequest.senderName.substringBefore(" ")} wants to swap skills with you.",
                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.sp),
                    color = textMuted
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Sender & Skill Exchange Card
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = cardLavender
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = currentRequest.senderName,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = textDark
                            )
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = null,
                                tint = textDark,
                                modifier = Modifier.size(15.sp.value.dp)
                            )
                            Text(
                                text = "University Student",
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp,
                                color = textDark
                            )
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = "${currentRequest.senderMajor} • ${currentRequest.senderEmail}",
                            fontSize = 13.sp,
                            color = textMuted
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        // Exchange details
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            color = surfaceWhite
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    text = "They offer: ${currentRequest.skillOffer}",
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 14.sp,
                                    color = textDark
                                )
                                Text(
                                    text = "They want: ${currentRequest.skillWant}",
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 14.sp,
                                    color = textDark
                                )
                                Text("Preferred contact: ${currentRequest.senderContactPreference}", fontSize = 12.sp, color = textMuted)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))
                Text("Times proposed by ${currentRequest.senderName.substringBefore(" ")}", fontWeight = FontWeight.Bold, color = textDark)
                if (proposedSlots.isEmpty()) {
                    Text("No times were included. Contact the sender to agree on a time.", fontSize = 13.sp, color = textMuted)
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        proposedSlots.forEach { slot ->
                            val dateText = runCatching { LocalDate.parse(slot.date).format(dateFormatter) }.getOrDefault(slot.date)
                            val timeText = runCatching { LocalTime.parse(slot.time).format(timeFormatter) }.getOrDefault(slot.time)
                            FilterChip(
                                selected = !noProposedTimeWorks && selectedSlot == slot,
                                onClick = { noProposedTimeWorks = false; selectedSlot = slot },
                                label = { Text("$dateText • $timeText") },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }

                FilterChip(
                    selected = noProposedTimeWorks,
                    onClick = {
                        noProposedTimeWorks = !noProposedTimeWorks
                        if (noProposedTimeWorks) selectedSlot = null
                    },
                    label = { Text("None of these times work for me") }
                )
                if (noProposedTimeWorks) {
                    OutlinedTextField(
                        value = scheduleComment,
                        onValueChange = { scheduleComment = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Explain and ask to arrange another time") },
                        placeholder = { Text("Please contact me by email so we can choose a suitable time.") },
                        minLines = 2
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))
                Text("Your preferred contact method", fontWeight = FontWeight.SemiBold, color = textDark)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("Email", "Microsoft Teams", "In person").forEach { method ->
                        FilterChip(
                            selected = receiverContactPreference == method,
                            onClick = { receiverContactPreference = method },
                            label = { Text(method, fontSize = 11.sp) }
                        )
                    }
                }
                uiState.actionError?.let { Text(it, color = MaterialTheme.colorScheme.error, fontSize = 13.sp) }

                Spacer(modifier = Modifier.height(24.dp))

                // Action Buttons: Accept & Decline
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = { onDeclinePrompt(currentRequest) },
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFFEE2E2),
                            contentColor = declineRed
                        )
                    ) {
                        Text(
                            text = "Decline",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                    }

                    Button(
                        onClick = {
                            onAccept(
                                currentRequest,
                                if (noProposedTimeWorks) null else selectedSlot,
                                scheduleComment,
                                receiverContactPreference
                            )
                        },
                        enabled = if (noProposedTimeWorks) scheduleComment.isNotBlank() else selectedSlot != null,
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = acceptGreen,
                            contentColor = Color.White
                        )
                    ) {
                        Text(
                            text = "Accept",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                    }
                }
            }
        }
    }
}

private fun parseProposedSlots(value: String): List<ExchangeTimeOption> = value
    .lineSequence()
    .mapNotNull { line ->
        val parts = line.split('|', limit = 2)
        if (parts.size == 2 && parts[0].isNotBlank() && parts[1].isNotBlank()) {
            ExchangeTimeOption(parts[0], parts[1])
        } else null
    }
    .toList()
