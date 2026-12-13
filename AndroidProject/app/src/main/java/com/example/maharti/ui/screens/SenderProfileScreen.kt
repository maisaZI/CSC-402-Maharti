package com.example.maharti.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.maharti.viewmodel.SenderProfileUiState
import com.example.maharti.data.repository.UserProfileSnapshot
import com.example.maharti.data.repository.ReviewItem

private val SenderCream = Color(0xFFFFFBF4)
private val SenderPurple = Color(0xFF6121AB)
private val SenderInk = Color(0xFF291F38)
private val SenderMuted = Color(0xFF51465E)

/**
 * Maharti - CSC 402
 * Milestone 3 - Stage 2
 *
 * Screen: Sender Profile (09)
 * Developer: Samar Alasmakh
 */
@Composable
@OptIn(ExperimentalLayoutApi::class)
fun SenderProfileScreen(
    uiState: SenderProfileUiState,
    onRetry: () -> Unit,
    onEditProfile: () -> Unit,
    onLogOut: () -> Unit = {},
    onSeeAllReviews: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val profile = uiState.profile
    Column(
        modifier = modifier.fillMaxSize().background(SenderCream)
            .verticalScroll(rememberScrollState()).padding(horizontal = 32.dp, vertical = 32.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        if (uiState.isLoading) {
            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
        }
        if (uiState.hasError) {
            Text("Failed to load profile", color = MaterialTheme.colorScheme.error)
            TextButton(onClick = onRetry) { Text("Retry") }
        }

        Text("✦", fontSize = 38.sp, color = SenderPurple, fontWeight = FontWeight.Black)
        Text(profile?.name ?: "Loading...", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = SenderInk)

        val reviewCount = profile?.reviewCount ?: 0
        val ratingVal = profile?.rating ?: 0.0
        val ratingStr = if (reviewCount > 0) String.format(java.util.Locale.ROOT, "%.1f", ratingVal) else "0.0"

        Text("${profile?.major ?: "General"} • ★ $ratingStr ($reviewCount reviews)", color = SenderMuted, fontSize = 12.sp)

        if (profile?.isVerified != false) {
            Surface(shape = RoundedCornerShape(15.dp), color = Color(0xFFE3FAF7)) {
                Text("✓ Verified University Student", modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp), color = Color(0xFF00695F), fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
            }
        }

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            SenderStatCard((profile?.exchangesCount ?: 0).toString(), "Exchanges", Color(0xFFF6F0FF), Modifier.weight(1f))
            SenderStatCard("${(profile?.offeredSkills?.size ?: 0) + (profile?.learningSkills?.size ?: 0)}", "Skills", Color(0xFFFFF5D6), Modifier.weight(1f))
            SenderStatCard(ratingStr, "Rating", Color(0xFFE3FAF7), Modifier.weight(1f))
        }

        Text("Skills I Offer", color = SenderInk, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
        if (profile?.offeredSkills.isNullOrEmpty()) {
            Text("No skills offered yet", color = SenderMuted, fontSize = 12.sp)
        } else {
            SenderSkillRow(profile.offeredSkills, listOf(Color(0xFFF6F0FF), Color(0xFFFFE8F5)))
        }

        Text("Skills I Want to Learn", color = SenderInk, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
        if (profile?.learningSkills.isNullOrEmpty()) {
            Text("No skills wanted yet", color = SenderMuted, fontSize = 12.sp)
        } else {
            SenderSkillRow(profile.learningSkills, listOf(Color(0xFFFFF5D6), Color(0xFFE3FAF7)))
        }

        Surface(color = Color(0xFFFFE8F5), shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Exchange history & Reviews", color = SenderInk, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Text("${profile?.exchangesCount ?: 0} completed exchanges", color = SenderMuted, fontSize = 12.sp)
                Text("★ $ratingStr average rating ($reviewCount reviews)", color = SenderPurple, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            }
        }

        Text("Reviews from peers", color = SenderInk, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
        if (profile?.reviews.isNullOrEmpty()) {
            Surface(color = Color(0xFFF6F0FF), shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                Text("No reviews yet. Complete exchanges to receive reviews!", color = SenderMuted, fontSize = 12.sp, modifier = Modifier.padding(16.dp))
            }
        } else {
            profile.reviews.take(1).forEach { review ->
                Surface(color = Color.White, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(review.reviewerName, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = SenderInk)
                            Text("★ ${review.ratingValue}", fontWeight = FontWeight.SemiBold, fontSize = 12.sp, color = SenderPurple)
                        }
                        if (review.skillName.isNotBlank()) {
                            Text("Skill: ${review.skillName}", fontSize = 12.sp, color = SenderMuted)
                        }
                        if (review.comment.isNotBlank()) {
                            Text(review.comment, fontSize = 12.sp, color = SenderMuted)
                        }
                    }
                }
            }
            if (profile.reviews.size > 1) {
                TextButton(onClick = onSeeAllReviews) { Text("See all reviews (${profile.reviews.size})") }
            }
        }

        Button(
            onClick = onEditProfile,
            modifier = Modifier.fillMaxWidth().height(50.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = SenderPurple)
        ) { Text("Edit Profile / Skills", fontSize = 13.sp, color = Color.White) }

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedButton(
            onClick = onLogOut,
            modifier = Modifier.fillMaxWidth().height(50.dp),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, Color(0xFFB91C1C)),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFB91C1C))
        ) { Text("Log Out", fontSize = 13.sp, fontWeight = FontWeight.Bold) }
    }
}

@Composable
private fun SenderStatCard(number: String, caption: String, bg: Color, modifier: Modifier = Modifier) {
    Surface(modifier = modifier.height(66.dp), shape = RoundedCornerShape(16.dp), color = bg) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            Text(number, color = SenderPurple, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Text(caption, color = SenderMuted, fontWeight = FontWeight.SemiBold, fontSize = 9.sp)
        }
    }
}

@Composable
@OptIn(ExperimentalLayoutApi::class)
private fun SenderSkillRow(skills: List<String>, backgrounds: List<Color>) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(7.dp),
        verticalArrangement = Arrangement.spacedBy(7.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        skills.forEachIndexed { index, skill ->
            Surface(color = backgrounds[index % backgrounds.size], shape = RoundedCornerShape(18.dp)) {
                Text(skill, color = SenderPurple, fontSize = 11.sp, fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 8.dp))
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun SenderProfilePreview() {
    SenderProfileScreen(
        uiState = SenderProfileUiState(
            profile = UserProfileSnapshot(
                name = "Sara Alqahtani",
                major = "Computer Science",
                rating = 4.8,
                reviewCount = 12,
                exchangesCount = 3,
                isVerified = true,
                offeredSkills = listOf("PowerPoint", "Excel"),
                learningSkills = listOf("Logo Design", "Photography"),
                reviews = listOf(ReviewItem("Layan Ahmed", 5.0, "Great instructor!"))
            ),
            isLoading = false
        ),
        onRetry = {},
        onEditProfile = {},
        onLogOut = {}
    )
}
