package com.example.maharti.ui.screens

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.maharti.R
import com.example.maharti.data.ExchangeStatus
import com.example.maharti.ui.components.Badge
import com.example.maharti.ui.components.CardBlock
import com.example.maharti.ui.components.Header
import com.example.maharti.ui.components.Page
import com.example.maharti.ui.components.PrimaryButton
import com.example.maharti.ui.components.SkillMenu
import com.example.maharti.ui.theme.Ink

@Composable
fun ExchangeSkillsScreen(
    status: ExchangeStatus,
    wantedSkills: List<String>,
    offeredSkills: List<String>,
    onBack: () -> Unit,
    onSend: (String, String) -> Unit,
    onSchedule: () -> Unit
) {
    var wanted by rememberSaveable(wantedSkills) { mutableStateOf(wantedSkills.firstOrNull().orEmpty()) }
    var offered by rememberSaveable(offeredSkills) { mutableStateOf(offeredSkills.firstOrNull().orEmpty()) }
    val canEdit = status == ExchangeStatus.IDLE || status == ExchangeStatus.FAILED

    Page {
        Header(stringResource(R.string.exchange_title), stringResource(R.string.exchange_subtitle), onBack)
        Spacer(Modifier.height(24.dp))
        PrimaryButton(
            stringResource(if (status == ExchangeStatus.SENDING) R.string.exchange_sending else R.string.exchange_send_request),
            canEdit && wanted.isNotBlank() && offered.isNotBlank()
        ) { onSend(wanted, offered) }
        Spacer(Modifier.height(18.dp))
        CardBlock {
            SkillMenu(stringResource(R.string.exchange_skill_want), wanted, wantedSkills, canEdit) { wanted = it }
            SkillMenu(stringResource(R.string.exchange_skill_offer), offered, offeredSkills, canEdit) { offered = it }
            Text(stringResource(R.string.exchange_profile_skills_hint), color = Ink.copy(alpha = .7f), fontSize = 12.sp)
        }
        Spacer(Modifier.height(18.dp))
        when (status) {
            ExchangeStatus.PENDING -> Badge(stringResource(R.string.exchange_request_sent))
            ExchangeStatus.ACCEPTED -> {
                Badge(stringResource(R.string.exchange_accepted))
                Spacer(Modifier.height(16.dp))
                PrimaryButton(stringResource(R.string.exchange_schedule_session), true, onSchedule)
            }
            ExchangeStatus.FAILED -> Text(
                stringResource(R.string.exchange_send_failed),
                color = MaterialTheme.colorScheme.error
            )
            else -> Unit
        }
    }
}
