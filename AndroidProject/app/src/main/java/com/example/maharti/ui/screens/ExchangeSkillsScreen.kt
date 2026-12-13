package com.example.maharti.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.maharti.data.ExchangeStatus
import com.example.maharti.data.ExchangeTimeOption
import com.example.maharti.ui.components.CardBlock
import com.example.maharti.ui.components.ExchangePolicyDialog
import com.example.maharti.ui.components.Header
import com.example.maharti.ui.components.Page
import com.example.maharti.ui.components.PrimaryButton
import com.example.maharti.ui.components.SectionTitle
import com.example.maharti.ui.components.SkillMenu
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ExchangeSkillsScreen(
    status: ExchangeStatus,
    wantedSkills: List<String>,
    offeredSkills: List<String>,
    onBack: () -> Unit,
    onSend: (wanted: String, offered: String, slots: List<ExchangeTimeOption>, contactPreference: String) -> Unit,
    onSchedule: () -> Unit,
    recipientName: String? = null
) {
    var wanted by rememberSaveable(wantedSkills) { mutableStateOf(wantedSkills.firstOrNull().orEmpty()) }
    var offered by rememberSaveable(offeredSkills) { mutableStateOf(offeredSkills.firstOrNull().orEmpty()) }
    var chosenDate by rememberSaveable { mutableStateOf<String?>(null) }
    var showDatePicker by remember { mutableStateOf(false) }
    var showPolicy by remember { mutableStateOf(false) }
    var contactPreference by rememberSaveable { mutableStateOf("Email") }
    val proposedSlots = remember { mutableStateListOf<ExchangeTimeOption>() }
    val datePickerState = rememberDatePickerState()
    val dateFormatter = remember { DateTimeFormatter.ofPattern("MMM d, yyyy", Locale.getDefault()) }
    val timeFormatter = remember { DateTimeFormatter.ofPattern("h:mm a", Locale.getDefault()) }
    val timeOptions = listOf("09:00", "11:00", "13:00", "15:00", "17:00")
    val canEdit = status == ExchangeStatus.IDLE || status == ExchangeStatus.FAILED

    fun displayDate(value: String): String = runCatching { LocalDate.parse(value).format(dateFormatter) }.getOrDefault(value)
    fun displayTime(value: String): String = runCatching { LocalTime.parse(value).format(timeFormatter) }.getOrDefault(value)

    Page {
        Header("Exchange skills", "Choose the skills and times that work for you.", onBack)
        Spacer(Modifier.height(18.dp))
        CardBlock {
            SkillMenu("Skill I want", wanted, wantedSkills, canEdit) { wanted = it }
            SkillMenu("Skill I offer", offered, offeredSkills, canEdit) { offered = it }
            Text("Options are limited to profile skills.", color = Color(0xFF51465E), fontSize = 12.sp)
        }

        Spacer(Modifier.height(18.dp))
        SectionTitle("Choose available dates and times")
        Spacer(Modifier.height(10.dp))
        Button(onClick = { showDatePicker = true }, enabled = canEdit, modifier = Modifier.fillMaxWidth()) {
            Text(chosenDate?.let { "Add time for ${displayDate(it)}" } ?: "Choose a date")
        }
        chosenDate?.let { date ->
            Spacer(Modifier.height(8.dp))
            Text("Select one or more times on ${displayDate(date)}", fontSize = 13.sp, color = Color(0xFF51465E))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                timeOptions.forEach { time ->
                    val slot = ExchangeTimeOption(date, time)
                    FilterChip(
                        selected = slot in proposedSlots,
                        onClick = {
                            if (slot in proposedSlots) proposedSlots.remove(slot) else proposedSlots.add(slot)
                        },
                        enabled = canEdit,
                        label = { Text(displayTime(time)) }
                    )
                }
            }
        }
        if (proposedSlots.isEmpty()) {
            Text("Choose at least one time before sending your request.", fontSize = 12.sp, color = Color(0xFF51465E))
        } else {
            Text("Your proposed times", fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
            proposedSlots.forEach { slot ->
                TextButton(onClick = { proposedSlots.remove(slot) }, enabled = canEdit) {
                    Text("${displayDate(slot.date)} • ${displayTime(slot.time)}  ×")
                }
            }
        }

        Spacer(Modifier.height(10.dp))
        SectionTitle("Preferred contact method")
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Email", "Microsoft Teams", "In person").forEach { option ->
                FilterChip(
                    selected = contactPreference == option,
                    onClick = { contactPreference = option },
                    enabled = canEdit,
                    label = { Text(option) }
                )
            }
        }

        Spacer(Modifier.height(14.dp))
        PrimaryButton(
            if (status == ExchangeStatus.SENDING) "Sending…" else "Send Request",
            canEdit && wanted.isNotBlank() && offered.isNotBlank() && proposedSlots.isNotEmpty()
        ) { showPolicy = true }

        when (status) {
            ExchangeStatus.PENDING -> Text(
                "✓ Request sent${recipientName?.let { " to $it" }.orEmpty()} — awaiting acceptance",
                color = Color(0xFF00695F), fontWeight = FontWeight.SemiBold
            )
            ExchangeStatus.ACCEPTED -> {
                Text("✓ Accepted — choose an available slot", color = Color(0xFF00695F), fontWeight = FontWeight.SemiBold)
                PrimaryButton("Schedule session", true, onSchedule)
            }
            ExchangeStatus.FAILED -> Text("Could not send request. Please try again.", color = MaterialTheme.colorScheme.error)
            else -> Unit
        }
    }

    if (showDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { millis ->
                        chosenDate = LocalDate.ofEpochDay(millis / 86_400_000L).toString()
                    }
                    showDatePicker = false
                }) { Text("Add date") }
            },
            dismissButton = { TextButton(onClick = { showDatePicker = false }) { Text("Cancel") } }
        ) { DatePicker(state = datePickerState) }
    }

    ExchangePolicyDialog(
        visible = showPolicy,
        isSender = true,
        onDismiss = { showPolicy = false },
        onConfirmAgreement = {
            showPolicy = false
            onSend(wanted, offered, proposedSlots.toList(), contactPreference)
        }
    )
}
