package com.example.maharti.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.maharti.R
import com.example.maharti.data.repository.CategoryOption
import com.example.maharti.data.repository.RecommendedStudent
import com.example.maharti.ui.theme.BrandPurple
import com.example.maharti.ui.theme.CardLavender
import com.example.maharti.ui.theme.MahartiTheme
import com.example.maharti.ui.theme.MutedText
import com.example.maharti.ui.theme.PrimaryDarkText
import com.example.maharti.ui.theme.ScreenBackground
import com.example.maharti.ui.theme.SoftMint
import com.example.maharti.viewmodel.HomeUiState

@Composable
fun HomeScreen(
    uiState: HomeUiState,
    onRetry: () -> Unit,
    onNavigateToSearch: () -> Unit,
    onNotificationsClick: () -> Unit,
    onEditSkillsClick: () -> Unit,
    onStudentClick: (Long) -> Unit,
    pendingRequestCount: Int = 0,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()
    val categoryColors = listOf(
        CardLavender,
        Color(0xFFFCE4EC),
        Color(0xFFFFF4D6),
        Color(0xFFE4F3E7),
        Color(0xFFE3F2FD)
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ScreenBackground)
            .statusBarsPadding()
            .verticalScroll(scrollState)
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            val firstName = uiState.userName?.substringBefore(' ')
            Text(
                text = if (firstName.isNullOrBlank()) {
                    stringResource(R.string.home_greeting_generic)
                } else {
                    stringResource(R.string.home_greeting, firstName)
                },
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                color = PrimaryDarkText
            )

            Box(Modifier.size(48.dp)) {
                IconButton(
                    onClick = onNotificationsClick,
                    modifier = Modifier
                        .size(44.dp)
                        .align(Alignment.Center)
                        .background(Color.White, CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Default.Notifications,
                        contentDescription = stringResource(R.string.home_notifications_description),
                        tint = BrandPurple
                    )
                }
                if (pendingRequestCount > 0) {
                    androidx.compose.material3.Badge(
                        modifier = Modifier.align(Alignment.TopEnd),
                        containerColor = Color(0xFFE57373)
                    ) {
                        Text(
                            text = if (pendingRequestCount > 99) "99+" else pendingRequestCount.toString(),
                            color = Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        if (uiState.isLoading) {
            Spacer(Modifier.height(8.dp))
            androidx.compose.material3.LinearProgressIndicator(Modifier.fillMaxWidth())
        }
        if (uiState.hasLoadError) {
            Text(
                text = stringResource(R.string.home_load_error),
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(top = 8.dp)
            )
            TextButton(onClick = onRetry) {
                Text(stringResource(R.string.common_retry))
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.Transparent)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(Color(0xFFEAE1F8), Color(0xFFFBF4DC))
                        )
                    )
                    .padding(20.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.home_banner_title),
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF3F2B63)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = stringResource(R.string.home_banner_subtitle),
                            fontSize = 15.sp,
                            color = MutedText
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(60.dp)
                            .background(BrandPurple.copy(alpha = 0.1f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.SwapHoriz,
                            contentDescription = stringResource(R.string.home_exchange_illustration_description),
                            tint = BrandPurple,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = stringResource(R.string.home_intro),
            fontSize = 14.sp,
            color = MutedText
        )

        Spacer(modifier = Modifier.height(16.dp))
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = stringResource(R.string.home_my_exchange),
                    modifier = Modifier.fillMaxWidth(),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = BrandPurple
                )
                Spacer(modifier = Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SkillPill(
                        text = stringResource(
                            R.string.home_teach_skill,
                            uiState.teachSkills.firstOrNull() ?: stringResource(R.string.home_choose_skills)
                        ),
                        background = CardLavender,
                        foreground = BrandPurple,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .background(ScreenBackground, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.SwapHoriz,
                            contentDescription = stringResource(R.string.home_skill_swap_description),
                            tint = BrandPurple,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    SkillPill(
                        text = stringResource(
                            R.string.home_learn_skill,
                            uiState.learnSkills.firstOrNull() ?: stringResource(R.string.home_choose_skills)
                        ),
                        background = SoftMint,
                        foreground = Color(0xFF006064),
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(modifier = Modifier.height(20.dp))
                Button(
                    onClick = onNavigateToSearch,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = BrandPurple)
                ) {
                    Text(
                        text = stringResource(R.string.home_find_match),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                TextButton(onClick = onEditSkillsClick) {
                    Text(
                        text = stringResource(R.string.home_edit_skills),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = BrandPurple
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
        Text(
            text = stringResource(R.string.home_search_label),
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            color = MutedText
        )
        Spacer(modifier = Modifier.height(8.dp))
        Surface(
            onClick = onNavigateToSearch,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = Color.White,
            border = BorderStroke(1.dp, Color(0xFFE0D8EC))
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = null,
                    tint = BrandPurple
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = stringResource(R.string.home_search_placeholder),
                    color = Color(0xFF9E9E9E)
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
        Text(
            text = stringResource(R.string.home_explore_skills),
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = PrimaryDarkText
        )
        Spacer(modifier = Modifier.height(12.dp))
        if (uiState.categories.isEmpty()) {
            Text(stringResource(R.string.home_no_categories), color = MutedText)
        } else {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                uiState.categories.forEachIndexed { index, category ->
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = categoryColors[index % categoryColors.size],
                        modifier = Modifier.height(40.dp)
                    ) {
                        Box(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = category.name,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color(0xFF3F2B63)
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
        Text(
            text = stringResource(R.string.home_recommended_students),
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = PrimaryDarkText
        )
        Spacer(modifier = Modifier.height(12.dp))

        if (uiState.recommendations.isEmpty() && !uiState.isLoading) {
            Text(
                text = stringResource(R.string.home_no_recommendations),
                color = MutedText,
                lineHeight = 20.sp
            )
        } else {
            uiState.recommendations.forEach { recommendation ->
                RecommendationCard(
                    recommendation = recommendation,
                    onClick = { onStudentClick(recommendation.id) }
                )
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun SkillPill(
    text: String,
    background: Color,
    foreground: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = background,
        modifier = modifier
    ) {
        Text(
            text = text,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            color = foreground,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
        )
    }
}

@Composable
private fun RecommendationCard(
    recommendation: RecommendedStudent,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(
                text = recommendation.name,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = PrimaryDarkText
            )
            if (recommendation.major.isNotBlank()) {
                Text(
                    text = recommendation.major,
                    fontSize = 13.sp,
                    color = MutedText,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(top = 6.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Star,
                    contentDescription = null,
                    tint = Color(0xFFFFB300),
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                val ratingText = recommendation.rating?.let {
                    stringResource(R.string.home_rating, it, recommendation.reviewCount)
                } ?: stringResource(R.string.home_no_rating)
                Text(text = ratingText, fontSize = 13.sp, color = MutedText)
            }

            recommendation.teachesSkill?.let { teachesSkill ->
                Spacer(modifier = Modifier.height(12.dp))
                Surface(shape = RoundedCornerShape(12.dp), color = CardLavender) {
                    Text(
                        text = stringResource(R.string.home_student_teaches, teachesSkill),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = BrandPurple,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = stringResource(R.string.home_why_match),
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = BrandPurple
            )
            Spacer(modifier = Modifier.height(4.dp))
            val reason = when {
                recommendation.teachesMatch != null && recommendation.learnsMatch != null ->
                    stringResource(
                        R.string.home_match_reason_both,
                        recommendation.teachesMatch,
                        recommendation.learnsMatch
                    )
                recommendation.teachesMatch != null ->
                    stringResource(R.string.home_match_reason_teaches, recommendation.teachesMatch)
                recommendation.learnsMatch != null ->
                    stringResource(R.string.home_match_reason_learns, recommendation.learnsMatch)
                else -> stringResource(R.string.home_match_reason_general)
            }
            Text(text = reason, fontSize = 13.sp, color = MutedText, lineHeight = 18.sp)
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun HomeScreenPreview() {
    MahartiTheme {
        HomeScreen(
            uiState = HomeUiState(
                userName = "Sara Alqahtani",
                categories = listOf(
                    CategoryOption(1, "Office Tools"),
                    CategoryOption(2, "Design"),
                    CategoryOption(3, "Programming")
                ),
                teachSkills = listOf("PowerPoint", "Excel"),
                learnSkills = listOf("Logo Design"),
                recommendations = listOf(
                    RecommendedStudent(
                        id = 2,
                        name = "Layan Ahmed",
                        major = "Graphic Design",
                        rating = 4.9,
                        reviewCount = 1,
                        teachesSkill = "Logo Design",
                        learnsSkill = "PowerPoint",
                        teachesMatch = "Logo Design",
                        learnsMatch = "PowerPoint",
                        matchCount = 2
                    )
                ),
                isLoading = false
            ),
            onRetry = {},
            onNavigateToSearch = {},
            onNotificationsClick = {},
            onEditSkillsClick = {},
            onStudentClick = {}
        )
    }
}
