package com.example.maharti.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.maharti.data.ExchangeRepository
import com.example.maharti.data.ExchangeRequest
import com.example.maharti.data.ExchangeStatus
import com.example.maharti.data.SessionChoice
import com.example.maharti.data.local.ExchangeRequestEntity
import com.example.maharti.data.local.MahartiDatabase
import com.example.maharti.data.local.RequestStatus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ExchangeUiState(
    val status: ExchangeStatus = ExchangeStatus.IDLE,
    val request: ExchangeRequest? = null,
    val availableDates: List<String> = emptyList(),
    val availableTimes: List<String> = emptyList()
)

private enum class SendState { IDLE, SENDING, FAILED }

class ExchangeViewModel(
    private val repository: ExchangeRepository,
    private val currentUserId: Long,
    private val partnerId: Long
) : ViewModel() {

    private val sendState = MutableStateFlow(SendState.IDLE)

    /** Keeps the request on screen after the session is booked, until "Make Another Request". */
    private val heldRequest = MutableStateFlow<ExchangeRequest?>(null)

    val uiState: StateFlow<ExchangeUiState> = combine(
        repository.observeActiveRequest(currentUserId, partnerId),
        repository.observeFreeSlots(partnerId),
        sendState,
        heldRequest
    ) { active, slots, send, held ->
        ExchangeUiState(
            status = statusOf(active, send, held),
            request = held ?: active?.toUiModel(),
            availableDates = slots.map { it.availableDate }.distinct(),
            availableTimes = slots.map { it.startTime }.distinct()
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ExchangeUiState())

    init {
        viewModelScope.launch { repository.seedDemoAvailability(partnerId) }
    }

    fun onSendRequest(wanted: String, offered: String) {
        viewModelScope.launch {
            sendState.value = SendState.SENDING
            val result = repository.sendRequest(currentUserId, partnerId, wanted, offered)
            sendState.value = if (result.isSuccess) SendState.IDLE else SendState.FAILED
        }
    }

    fun onConfirmSession(request: ExchangeRequest, choice: SessionChoice, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            heldRequest.value = request
            val booked = repository.confirmSession(
                requestId = request.id.toLong(),
                partnerId = partnerId,
                date = choice.date,
                time = choice.time,
                location = choice.location
            ).isSuccess
            if (!booked) heldRequest.value = null
            onResult(booked)
        }
    }

    fun onReset() {
        heldRequest.value = null
        sendState.value = SendState.IDLE
    }

    private fun statusOf(active: ExchangeRequestEntity?, send: SendState, held: ExchangeRequest?): ExchangeStatus =
        when {
            held != null -> ExchangeStatus.ACCEPTED
            send == SendState.SENDING -> ExchangeStatus.SENDING
            active == null -> if (send == SendState.FAILED) ExchangeStatus.FAILED else ExchangeStatus.IDLE
            active.status == RequestStatus.PENDING -> ExchangeStatus.PENDING
            active.status == RequestStatus.ACCEPTED -> ExchangeStatus.ACCEPTED
            else -> ExchangeStatus.IDLE
        }

    private fun ExchangeRequestEntity.toUiModel() =
        ExchangeRequest(id = requestId.toString(), wanted = skillWant, offered = skillOffer)

    companion object {
        fun factory(context: Context, currentUserId: Long, partnerId: Long) = viewModelFactory {
            initializer {
                val database = MahartiDatabase.getInstance(context)
                ExchangeViewModel(
                    repository = ExchangeRepository(
                        database.exchangeRequestDao(),
                        database.sessionSchedulingDao(),
                        database.availabilityDao()
                    ),
                    currentUserId = currentUserId,
                    partnerId = partnerId
                )
            }
        }
    }
}
