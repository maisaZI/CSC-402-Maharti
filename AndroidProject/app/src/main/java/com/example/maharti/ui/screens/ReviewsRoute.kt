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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.maharti.data.repository.MahartiRepository

@Composable
fun ReviewsRoute(repository: MahartiRepository, userId: Long, onBack: () -> Unit) {
    val profileFlow = remember(repository, userId) { repository.observeUserProfile(userId) }
    val profile by profileFlow.collectAsStateWithLifecycle(initialValue = null)
    Column(
        modifier = Modifier.fillMaxSize().background(Color(0xFFFCF8F2)).verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") }
            Text("Reviews for ${profile?.name ?: "student"}", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color(0xFF281E39))
        }
        if (profile == null) LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
        val reviews = profile?.reviews.orEmpty()
        if (reviews.isEmpty() && profile != null) Text("No reviews yet.", color = Color(0xFF51465E))
        reviews.forEach { review ->
            Surface(color = Color.White, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        Text(review.reviewerName, fontWeight = FontWeight.Bold, color = Color(0xFF281E39))
                        Icon(Icons.Default.Star, contentDescription = "Rating", tint = Color(0xFFFFB300))
                        Text("${review.ratingValue}", fontWeight = FontWeight.SemiBold, color = Color(0xFF281E39))
                    }
                    if (review.skillName.isNotBlank()) Text("Skill: ${review.skillName}", color = Color(0xFF5F1BA9), fontSize = 13.sp)
                    if (review.comment.isNotBlank()) Text(review.comment, color = Color(0xFF51465E), fontSize = 14.sp)
                }
            }
        }
        Spacer(Modifier.height(8.dp))
    }
}
