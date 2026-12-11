package com.example.maharti.data.repository

import com.example.maharti.data.local.SkillType
import kotlinx.coroutines.flow.Flow

data class CategoryOption(
    val id: Long,
    val name: String
)

data class SkillOption(
    val id: Long,
    val name: String,
    val categoryId: Long,
    val categoryName: String
)

data class ProfileSkillSelection(
    val skillId: Long,
    val name: String,
    val categoryId: Long,
    val type: SkillType
)

data class RecommendedStudent(
    val id: Long,
    val name: String,
    val major: String,
    val rating: Double?,
    val reviewCount: Int,
    val teachesSkill: String?,
    val learnsSkill: String?,
    val teachesMatch: String?,
    val learnsMatch: String?,
    val matchCount: Int
)

data class HomeSnapshot(
    val userName: String?,
    val categories: List<CategoryOption>,
    val teachSkills: List<String>,
    val learnSkills: List<String>,
    val recommendations: List<RecommendedStudent>
)

data class BuildProfileSnapshot(
    val categories: List<CategoryOption>,
    val skills: List<SkillOption>,
    val selectedSkills: List<ProfileSkillSelection>
)

interface MahartiRepository {
    fun observeHome(userId: Long): Flow<HomeSnapshot>
    fun observeBuildProfile(userId: Long): Flow<BuildProfileSnapshot>
    suspend fun saveProfile(userId: Long, skills: List<ProfileSkillSelection>)
    suspend fun seedSampleDataIfNeeded()
    fun observeReceiverProfile(studentId: Long): Flow<ReceiverProfileSnapshot?>
    fun observeReviewExchange(exchangeId: Long, reviewerId: Long): Flow<ReviewExchangeSnapshot?>
    suspend fun submitReview(
        requestId: Long,
        reviewerId: Long,
        reviewedUserId: Long,
        ratingValue: Double,
        reviewText: String?
    )
}

object MahartiDemoAccount {
    const val USER_ID: Long = 1L
}
data class StudentReviewItem(
    val id: Long,
    val reviewerName: String,
    val ratingValue: Double,
    val reviewText: String?
)

data class AvailabilitySlotItem(
    val id: Long,
    val dateText: String,
    val timeRangeText: String
)

data class ReceiverProfileSnapshot(
    val studentId: Long,
    val fullName: String,
    val major: String,
    val isVerified: Boolean,
    val availabilitySummary: String,
    val averageRating: Double?,
    val reviewCount: Int,
    val teachSkills: List<String>,
    val learnSkills: List<String>,
    val availabilitySlots: List<AvailabilitySlotItem>,
    val reviews: List<StudentReviewItem>
)

data class ReviewExchangeSnapshot(
    val requestId: Long,
    val partnerId: Long,
    val partnerName: String,
    val partnerMajor: String,
    val skillOffered: String,
    val skillLearned: String,
    val sessionDateText: String?,
    val existingReview: StudentReviewItem?
)
