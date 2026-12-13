package com.example.maharti.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.maharti.data.ExchangeTimeOption
import com.example.maharti.data.local.PendingRequestRow
import com.example.maharti.data.local.RequestStatus
import com.example.maharti.data.repository.MahartiRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ExchangeRequestReceiverUiState(
    val requests: List<PendingRequestRow> = emptyList(),
    val currentIndex: Int = 0,
    val isLoading: Boolean = true,
    val showDeclineDialog: Boolean = false,
    val requestToDecline: PendingRequestRow? = null,
    val actionError: String? = null
)

class ExchangeRequestReceiverViewModel(
    private val repository: MahartiRepository,
    private val userId: Long
) : ViewModel() {
    private val _uiState = MutableStateFlow(ExchangeRequestReceiverUiState())
    val uiState: StateFlow<ExchangeRequestReceiverUiState> = _uiState.asStateFlow()

    init {
        observeRequests()
    }

    private fun observeRequests() {
        viewModelScope.launch {
            repository.observePendingRequests(userId)
                .catch { _ ->
                    _uiState.update { it.copy(isLoading = false) }
                }
                .collect { requests ->
                    _uiState.update { state ->
                        val newIndex = if (state.currentIndex >= requests.size) {
                            maxOf(0, requests.size - 1)
                        } else {
                            state.currentIndex
                        }
                        state.copy(
                            requests = requests,
                            currentIndex = newIndex,
                            isLoading = false
                        )
                    }
                }
        }
    }

    fun acceptRequest(
        requestId: Long,
        agreedSlot: ExchangeTimeOption?,
        alternateScheduleComment: String,
        receiverContactPreference: String,
        onAccepted: () -> Unit
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(actionError = null) }
            runCatching {
                repository.acceptExchangeRequest(
                    requestId = requestId,
                    receiverId = userId,
                    agreedSlot = agreedSlot,
                    alternateScheduleComment = alternateScheduleComment,
                    receiverContactPreference = receiverContactPreference
                )
            }.onSuccess {
                onAccepted()
            }.onFailure { error ->
                _uiState.update { it.copy(actionError = error.message ?: "The request could not be accepted.") }
            }
        }
    }

    fun promptDecline(request: PendingRequestRow) {
        _uiState.update { it.copy(showDeclineDialog = true, requestToDecline = request) }
    }

    fun dismissDecline() {
        _uiState.update { it.copy(showDeclineDialog = false, requestToDecline = null) }
    }

    fun confirmDecline() {
        val request = _uiState.value.requestToDecline ?: return
        viewModelScope.launch {
            repository.updateRequestStatus(request.requestId, RequestStatus.REJECTED)
            _uiState.update { it.copy(showDeclineDialog = false, requestToDecline = null) }
        }
    }

    class Factory(
        private val repository: MahartiRepository,
        private val userId: Long
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(ExchangeRequestReceiverViewModel::class.java)) {
                return ExchangeRequestReceiverViewModel(repository, userId) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}
