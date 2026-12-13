package com.example.maharti.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.maharti.ui.theme.MahartiTheme
import com.example.maharti.viewmodel.ReceiverProfileUiState
import com.example.maharti.data.repository.UserProfileSnapshot
import com.example.maharti.data.repository.ReviewItem

val ProfileWarmCream = Color(0xFFFCF8F2)
val ProfilePurpleAccent = Color(0xFF5F1BA9)
val ProfileDarkPlum = Color(0xFF281E39)
val ProfileMutedPurpleGray = Color(0xFF51465E)
val ProfileLightLavenderChip = Color(0xFFF2ECFC)
val ProfileLavenderReviewCard = Color(0xFFF2ECFC)
val ProfileMintBadgeBg = Color(0xFFDFF8F3)
val ProfileMintBadgeText = Color(0xFF00695F)
val ProfileCardWhite = Color(0xFFFFFFFF)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ReceiverProfileScreen(
    uiState: ReceiverProfileUiState,
    modifier: Modifier = Modifier,
    onRetry: () -> Unit = {},
    onBackClick: () -> Unit = {},
    onRequestExchange: () -> Unit = {},
    onSeeAllReviews: () -> Unit = {}
) {
    val profile = uiState.profile
    val reviewCount = profile?.reviewCount ?: 0
    val ratingVal = profile?.rating ?: 0.0
    val ratingStr = if (reviewCount > 0) String.format(java.util.Locale.ROOT, "%.1f", ratingVal) else "0.0"

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ProfileWarmCream)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        if (uiState.isLoading) {
            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
        }
        if (uiState.hasError) {
            Text("Failed to load profile", color = MaterialTheme.colorScheme.error)
            TextButton(onClick = onRetry) { Text("Retry") }
        }

        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(ProfileCardWhite)
                .clickable(onClick = onBackClick),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Back",
                tint = ProfileDarkPlum,
                modifier = Modifier.size(20.dp),
            )
        }

        val name = profile?.name ?: "Loading..."
        val initials = name.split(" ").mapNotNull { it.firstOrNull()?.toString() }.take(2).joinToString("").uppercase()

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(68.dp)
                    .clip(CircleShape)
                    .background(ProfileLightLavenderChip),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = initials.ifBlank { "ST" },
                    color = ProfilePurpleAccent,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                )
            }

            Column(
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = name,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = ProfileDarkPlum,
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = profile?.major ?: "General",
                        fontSize = 14.sp,
                        color = ProfileMutedPurpleGray,
                        fontWeight = FontWeight.Medium,
                    )
                    Text(
                        text = "•",
                        fontSize = 14.sp,
                        color = ProfileMutedPurpleGray,
                    )
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = "Rating",
                        tint = Color(0xFFFFB300),
                        modifier = Modifier.size(14.dp),
                    )
                    Text(
                        text = "$ratingStr ($reviewCount reviews)",
                        fontSize = 14.sp,
                        color = ProfileMutedPurpleGray,
                        fontWeight = FontWeight.Medium,
                    )
                }
            }
        }

        if (profile?.isVerified != false) {
            Surface(
                shape = RoundedCornerShape(50.dp),
                color = ProfileMintBadgeBg,
                modifier = Modifier.wrapContentWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = "✓",
                        color = ProfileMintBadgeText,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                    )
                    Text(
                        text = "Verified University Student",
                        color = ProfileMintBadgeText,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp,
                    )
                }
            }
        }

        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = "Skills I Offer",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = ProfileDarkPlum,
            )

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                val offered = profile?.offeredSkills.orEmpty()
                if (offered.isEmpty()) {
                    Text("No skills offered yet", color = ProfileMutedPurpleGray, fontSize = 13.sp)
                } else {
                    offered.forEach { skill ->
                        ProfileSkillChip(text = skill)
                    }
                }
            }
        }

        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = "Skills I Want to Learn",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = ProfileDarkPlum,
            )

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                val learning = profile?.learningSkills.orEmpty()
                if (learning.isEmpty()) {
                    Text("No skills wanted yet", color = ProfileMutedPurpleGray, fontSize = 13.sp)
                } else {
                    learning.forEach { skill ->
                        ProfileSkillChip(text = skill)
                    }
                }
            }
        }

        Surface(
            shape = RoundedCornerShape(16.dp),
            color = ProfileLavenderReviewCard,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Student reviews",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = ProfileDarkPlum,
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = "Rating",
                            tint = Color(0xFFFFB300),
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = ratingStr,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = ProfileDarkPlum,
                        )
                    }
                }

                val reviews = profile?.reviews.orEmpty()
                if (reviews.isEmpty()) {
                    Text("No reviews yet.", fontSize = 13.sp, color = ProfileMutedPurpleGray, fontStyle = FontStyle.Italic)
                } else {
                    reviews.take(1).forEach { rev ->
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text("${rev.reviewerName} (★ ${rev.ratingValue})", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = ProfileDarkPlum)
                            if (rev.skillName.isNotBlank()) {
                                Text("Skill: ${rev.skillName}", fontSize = 12.sp, color = ProfileMutedPurpleGray)
                            }
                            if (rev.comment.isNotBlank()) {
                                Text("“${rev.comment}”", fontSize = 13.sp, fontStyle = FontStyle.Italic, color = ProfileMutedPurpleGray)
                            }
                        }
                    }
                    if (reviews.size > 1) {
                        TextButton(onClick = onSeeAllReviews) { Text("See all reviews (${reviews.size})") }
                    }
                }
            }
        }

        Button(
            onClick = onRequestExchange,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = ProfilePurpleAccent),
        ) {
            Text(
                text = "Request Exchange",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
            )
        }
    }
}

@Composable
fun ProfileSkillChip(text: String) {
    Surface(
        shape = RoundedCornerShape(50.dp),
        color = ProfileLightLavenderChip,
    ) {
        Text(
            text = text,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            color = ProfilePurpleAccent,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
        )
    }
}

@Preview(widthDp = 390, heightDp = 844, showBackground = true)
@Composable
fun ReceiverProfileScreenPreview() {
    MahartiTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = ProfileWarmCream,
        ) {
            ReceiverProfileScreen(
                uiState = ReceiverProfileUiState(
                    profile = UserProfileSnapshot(
                        name = "Layan Ahmed",
                        major = "Graphic Design",
                        rating = 4.9,
                        reviewCount = 24,
                        exchangesCount = 5,
                        isVerified = true,
                        offeredSkills = listOf("Logo Design", "Figma"),
                        learningSkills = listOf("PowerPoint", "Excel"),
                        reviews = listOf(ReviewItem("Sara", 5.0, "Friendly and patient."))
                    ),
                    isLoading = false
                )
            )
        }
    }
}
