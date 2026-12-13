package com.example.maharti.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.maharti.data.SessionChoice
import com.example.maharti.data.repository.MahartiRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SessionSchedulingUiState(
    val partnerName: String = "",
    val wantedSkill: String = "",
    val offeredSkill: String = "",
    val isLoading: Boolean = true,
    val confirming: Boolean = false,
    val confirmed: Boolean = false,
    val failed: Boolean = false
)

class SessionSchedulingViewModel(
    private val repository: MahartiRepository,
    userId: Long,
    private val requestId: Long
) : ViewModel() {
    private val _uiState = MutableStateFlow(SessionSchedulingUiState())
    val uiState: StateFlow<SessionSchedulingUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.observeMyExchanges(userId)
                .catch { _uiState.update { it.copy(isLoading = false) } }
                .collect { exchanges ->
                    val item = exchanges.firstOrNull { it.requestId == requestId }
                    _uiState.update {
                        it.copy(
                            partnerName = item?.partnerName.orEmpty(),
                            wantedSkill = item?.wantedSkill.orEmpty(),
                            offeredSkill = item?.offeredSkill.orEmpty(),
                            isLoading = false
                        )
                    }
                }
        }
    }

    fun confirm(choice: SessionChoice) {
        if (_uiState.value.confirming) return
        _uiState.update { it.copy(confirming = true, failed = false) }
        viewModelScope.launch {
            val saved = runCatching { repository.rescheduleExchange(requestId, choice) }.isSuccess
            _uiState.update { it.copy(confirming = false, confirmed = saved, failed = !saved) }
        }
    }
}
