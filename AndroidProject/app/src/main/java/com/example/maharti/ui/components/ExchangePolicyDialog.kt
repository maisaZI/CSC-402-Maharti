package com.example.maharti.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.maharti.ui.theme.CardLavender
import com.example.maharti.ui.theme.Red

data class PolicyRuleItem(
    val id: Int,
    val title: String,
    val description: String
)

val defaultExchangePolicyRules = listOf(
    PolicyRuleItem(
        id = 1,
        title = "48-Hour Cancellation Notice",
        description = "I agree to notify the other student and cancel at least 2 days (48 hours) in advance. The sender/receiver will be automatically notified upon cancellation."
    ),
    PolicyRuleItem(
        id = 2,
        title = "Respectful & Ethical Communication",
        description = "I commit to maintaining academic ethics, respect, and professional behavior during all communications and sessions."
    ),
    PolicyRuleItem(
        id = 3,
        title = "Punctuality & Commitment",
        description = "I will attend on time and fulfill the agreed skill exchange honestly and responsibly."
    ),
    PolicyRuleItem(
        id = 4,
        title = "Care & Return of Borrowed Items",
        description = "If any tools, books, or materials are shared, I take full responsibility for keeping them safe and returning them on time."
    )
)

@Composable
fun ExchangePolicyDialog(
    visible: Boolean,
    isSender: Boolean,
    onDismiss: () -> Unit,
    onConfirmAgreement: () -> Unit,
    rules: List<PolicyRuleItem> = defaultExchangePolicyRules
) {
    if (!visible) return

    val checkedStates = remember(visible, rules) {
        mutableStateListOf<Boolean>().apply {
            repeat(rules.size) { add(false) }
        }
    }
    val allChecked = checkedStates.all { it }
    val colorScheme = MaterialTheme.colorScheme

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(20.dp),
        containerColor = colorScheme.surface,
        title = {
            Column {
                Text(
                    text = "Exchange Policy & Pledge",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = colorScheme.primary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = if (isSender) {
                        "Please review and accept all terms before sending your request:"
                    } else {
                        "Please review and accept all terms before accepting this exchange:"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = colorScheme.onSurfaceVariant
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                rules.forEachIndexed { index, rule ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = CardLavender,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { checkedStates[index] = !checkedStates[index] }
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Checkbox(
                                checked = checkedStates[index],
                                onCheckedChange = { checkedStates[index] = it },
                                colors = CheckboxDefaults.colors(checkedColor = colorScheme.primary)
                            )
                            Column(modifier = Modifier.padding(start = 4.dp, top = 4.dp)) {
                                Text(
                                    text = rule.title,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = rule.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onConfirmAgreement,
                enabled = allChecked,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colorScheme.primary,
                    contentColor = colorScheme.onPrimary
                )
            ) {
                Text("I Agree & Confirm", fontWeight = FontWeight.SemiBold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = Red, fontWeight = FontWeight.Medium)
            }
        }
    )
}
