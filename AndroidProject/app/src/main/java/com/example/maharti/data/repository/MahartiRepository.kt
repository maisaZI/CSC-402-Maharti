package com.example.maharti.data.repository

import com.example.maharti.data.local.SkillType
import com.example.maharti.data.ExchangeTimeOption
import com.example.maharti.data.SessionChoice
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

data class SearchStudent(
    val id: Long,
    val name: String,
    val major: String,
    val skills: List<ProfileSkillSelection>,
    val rating: Double?
)

data class SearchSnapshot(
    val categories: List<CategoryOption>,
    val offeredSkillIds: Set<Long>,
    val students: List<SearchStudent>
)

data class ReviewItem(
    val reviewerName: String,
    val ratingValue: Double,
    val comment: String,
    val skillName: String = ""
)

data class ReviewExchangeSnapshot(
    val requestId: Long,
    val partnerName: String,
    val partnerSkill: String,
    val otherSkill: String,
    val hasAlreadyReviewed: Boolean,
    val isCompleted: Boolean
)

data class UserProfileSnapshot(
    val name: String,
    val major: String,
    val rating: Double?,
    val reviewCount: Int,
    val exchangesCount: Int,
    val isVerified: Boolean,
    val offeredSkills: List<String>,
    val learningSkills: List<String>,
    val reviews: List<ReviewItem>
)

data class ExchangeItem(
    val requestId: Long,
    val partnerName: String,
    val wantedSkill: String,
    val offeredSkill: String,
    val description: String,
    val status: String,
    val partnerEmail: String = "",
    val proposedSlots: List<ExchangeTimeOption> = emptyList(),
    val scheduledDate: String? = null,
    val scheduledTime: String? = null,
    val alternateScheduleComment: String? = null,
    val contactPreference: String = "Email",
    val alreadyReviewed: Boolean = false
)

interface MahartiRepository {
    fun observeSearch(userId: Long): Flow<SearchSnapshot>
    suspend fun requestPasswordReset(email: String)

    fun observeHome(userId: Long): Flow<HomeSnapshot>
    fun observeBuildProfile(userId: Long): Flow<BuildProfileSnapshot>
    fun observeUserProfile(userId: Long): Flow<UserProfileSnapshot?>
    fun observeReviewExchange(requestId: Long, currentUserId: Long): Flow<ReviewExchangeSnapshot?>
    fun observePendingRequests(userId: Long): Flow<List<com.example.maharti.data.local.PendingRequestRow>>
    fun observeMyExchanges(userId: Long): Flow<List<ExchangeItem>>
    suspend fun createExchangeRequest(
        senderId: Long,
        receiverId: Long,
        wantedSkill: String,
        offeredSkill: String,
        proposedSlots: List<ExchangeTimeOption>,
        senderContactPreference: String
    ): Long
    suspend fun acceptExchangeRequest(
        requestId: Long,
        receiverId: Long,
        agreedSlot: ExchangeTimeOption?,
        alternateScheduleComment: String,
        receiverContactPreference: String
    )
    suspend fun rescheduleExchange(requestId: Long, choice: SessionChoice)
    suspend fun submitReview(requestId: Long, reviewerId: Long, rating: Int, comment: String)
    suspend fun saveProfile(userId: Long, skills: List<ProfileSkillSelection>)
    suspend fun updateRequestStatus(requestId: Long, status: com.example.maharti.data.local.RequestStatus)
    suspend fun registerUser(fullName: String, email: String, major: String): Long
    suspend fun findUserByEmail(email: String): Long?
    suspend fun seedSampleDataIfNeeded()
}

object MahartiDemoAccount {
    const val USER_ID: Long = 1L
}
