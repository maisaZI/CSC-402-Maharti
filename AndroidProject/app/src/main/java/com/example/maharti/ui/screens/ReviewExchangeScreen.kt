package com.example.maharti.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.maharti.data.repository.ReviewExchangeSnapshot

private val ReviewBgWarmCream = Color(0xFFFCF8F2)
private val ReviewPurpleAccent = Color(0xFF5F1BA9)
private val ReviewMainText = Color(0xFF281E39)
private val ReviewSecondaryText = Color(0xFF51465E)
private val ReviewLavenderCard = Color(0xFFF2ECFC)
private val ReviewCardWhite = Color.White
private val ReviewBorderLavender = Color(0xFFE8E2EE)

@Composable
fun ReviewExchangeScreen(
    snapshot: ReviewExchangeSnapshot? = null,
    isLoading: Boolean = false,
    isSubmitting: Boolean = false,
    errorMessage: String? = null,
    onBackClick: () -> Unit = {},
    onReviewSubmitted: (rating: Int, comment: String) -> Unit = { _, _ -> }
) {
    var rating by remember(snapshot?.requestId) { mutableIntStateOf(0) }
    var reviewText by remember(snapshot?.requestId) { mutableStateOf("") }
    var localError by remember(snapshot?.requestId) { mutableStateOf<String?>(null) }
    val canSubmit = snapshot?.isCompleted == true && !snapshot.hasAlreadyReviewed && !isSubmitting

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ReviewBgWarmCream)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(ReviewCardWhite)
                    .clickable(onClick = onBackClick),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = ReviewMainText)
            }
            Text("Maharti", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = ReviewPurpleAccent)
        }

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("How was your exchange?", fontSize = 25.sp, fontWeight = FontWeight.Bold, color = ReviewMainText)
            Text(
                text = snapshot?.let { "Rate ${it.partnerName} for the skill you exchanged." }
                    ?: "Your review helps students find great skill partners.",
                fontSize = 14.sp,
                color = ReviewSecondaryText
            )
        }

        if (isLoading) {
            androidx.compose.material3.LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
        }

        snapshot?.let { exchange ->
            Surface(shape = RoundedCornerShape(16.dp), color = ReviewLavenderCard, modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("${exchange.partnerSkill} ⇌ ${exchange.otherSkill}", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = ReviewMainText)
                    Text("Skill to review: ${exchange.partnerSkill}", fontSize = 13.sp, color = ReviewSecondaryText)
                }
            }

            when {
                exchange.hasAlreadyReviewed -> StatusMessage("You already reviewed this exchange.")
                !exchange.isCompleted -> StatusMessage("Complete the exchange before leaving a review.")
            }
        }

        Surface(
            shape = RoundedCornerShape(16.dp),
            color = ReviewCardWhite,
            border = BorderStroke(1.dp, ReviewBorderLavender),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = snapshot?.let { "${it.partnerSkill} rating" } ?: "Skill rating",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                    color = ReviewMainText
                )
                StarRatingRow(rating = rating, onRatingChanged = { rating = it; localError = null })
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Your review (optional)", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = ReviewMainText)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(130.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(ReviewCardWhite)
                    .border(1.dp, ReviewBorderLavender, RoundedCornerShape(16.dp))
                    .padding(16.dp)
            ) {
                if (reviewText.isEmpty()) Text("Write a short review...", fontSize = 14.sp, color = ReviewSecondaryText.copy(alpha = .6f))
                BasicTextField(
                    value = reviewText,
                    onValueChange = { if (it.length <= 300) reviewText = it },
                    modifier = Modifier.fillMaxSize(),
                    textStyle = TextStyle(fontSize = 14.sp, color = ReviewMainText),
                    enabled = canSubmit
                )
                Text("${reviewText.length} / 300", fontSize = 12.sp, color = ReviewSecondaryText, modifier = Modifier.align(Alignment.BottomEnd))
            }
        }

        (errorMessage ?: localError)?.let { Text(it, fontSize = 13.sp, color = Color(0xFFD32F2F), fontWeight = FontWeight.Medium) }

        Button(
            onClick = {
                if (rating == 0) localError = "Choose a star rating before submitting."
                else {
                    localError = null
                    onReviewSubmitted(rating, reviewText)
                }
            },
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = RoundedCornerShape(16.dp),
            enabled = canSubmit,
            colors = ButtonDefaults.buttonColors(containerColor = ReviewPurpleAccent)
        ) {
            Text(if (isSubmitting) "Submitting…" else "Submit Review", fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
        }
    }
}

@Composable
private fun StatusMessage(text: String) {
    Surface(shape = RoundedCornerShape(12.dp), color = Color(0xFFE8F5E9), modifier = Modifier.fillMaxWidth()) {
        Text(text, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF2E7D32), modifier = Modifier.padding(14.dp), textAlign = TextAlign.Center)
    }
}

@Composable
fun StarRatingRow(rating: Int, onRatingChanged: (Int) -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
        for (i in 1..5) {
            Icon(
                imageVector = if (i <= rating) Icons.Default.Star else Icons.Outlined.StarBorder,
                contentDescription = "$i Star",
                tint = ReviewPurpleAccent,
                modifier = Modifier.size(36.dp).clickable { onRatingChanged(i) }
            )
        }
    }
}
